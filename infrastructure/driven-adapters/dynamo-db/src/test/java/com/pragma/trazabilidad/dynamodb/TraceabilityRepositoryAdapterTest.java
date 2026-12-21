package com.pragma.trazabilidad.dynamodb;

import com.pragma.trazabilidad.model.traceability.Traceability;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbIndex;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;
import software.amazon.awssdk.enhanced.dynamodb.model.Page;
import software.amazon.awssdk.enhanced.dynamodb.model.PageIterable;
import software.amazon.awssdk.enhanced.dynamodb.model.QueryConditional;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TraceabilityRepositoryAdapterTest {

    private static final LocalDateTime NOON = LocalDateTime.of(2026, 12, 17, 12, 0, 0, 123_000_000);

    @Mock
    private DynamoDbEnhancedClient client;
    @Mock
    private DynamoDbTable<TraceabilityData> table;

    private TraceabilityRepositoryAdapter adapter;

    @BeforeEach
    @SuppressWarnings("unchecked")
    void setUp() {
        when(client.table(eq("trazabilidad"), any(TableSchema.class))).thenReturn(table);
        adapter = new TraceabilityRepositoryAdapter(client, "trazabilidad");
    }

    @Test
    void shouldSaveAllFieldsWithSortableId() {
        Traceability saved = adapter.save(Traceability.builder().idPedido(1L).idCliente(9L).correoCliente("c@mail.com")
                .fecha(NOON).estadoAnterior("PENDIENTE").estadoNuevo("EN_PREPARACION").idEmpleado(20L)
                .correoEmpleado("e@mail.com").idRestaurante(5L).build());

        ArgumentCaptor<TraceabilityData> captor = ArgumentCaptor.forClass(TraceabilityData.class);
        verify(table).putItem(captor.capture());
        TraceabilityData data = captor.getValue();
        assertTrue(data.getId().startsWith("2026-12-17T12:00:00.123#"), data.getId());
        assertEquals(1L, data.getIdPedido());
        assertEquals(9L, data.getIdCliente());
        assertEquals("c@mail.com", data.getCorreoCliente());
        assertEquals(NOON, data.getFecha());
        assertEquals("PENDIENTE", data.getEstadoAnterior());
        assertEquals("EN_PREPARACION", data.getEstadoNuevo());
        assertEquals(20L, data.getIdEmpleado());
        assertEquals("e@mail.com", data.getCorreoEmpleado());
        assertEquals(5L, data.getIdRestaurante());
        assertEquals(data.getId(), saved.getId());
        assertEquals("e@mail.com", saved.getCorreoEmpleado());
    }

    @Test
    @SuppressWarnings("unchecked")
    void shouldQueryLogsOfOneOrder() {
        TraceabilityData data = new TraceabilityData();
        data.setIdPedido(1L);
        data.setId("2026-12-17T12:00:00.123#x");
        data.setIdCliente(9L);
        data.setEstadoNuevo("PENDIENTE");
        data.setIdRestaurante(5L);
        data.setFecha(NOON);
        when(table.query(any(QueryConditional.class))).thenReturn(PageIterable.create(() -> List.of(Page.create(List.of(data))).iterator()));

        List<Traceability> logs = adapter.findByOrder(1L);

        assertEquals(1, logs.size());
        assertEquals("2026-12-17T12:00:00.123#x", logs.get(0).getId());
        assertEquals(9L, logs.get(0).getIdCliente());
        assertEquals(NOON, logs.get(0).getFecha());
    }

    @Test
    @SuppressWarnings("unchecked")
    void shouldQueryLogsOfOneRestaurantThroughTheIndex() {
        DynamoDbIndex<TraceabilityData> index = org.mockito.Mockito.mock(DynamoDbIndex.class);
        TraceabilityData first = new TraceabilityData();
        first.setIdPedido(1L);
        first.setIdRestaurante(5L);
        first.setEstadoNuevo("PENDIENTE");
        TraceabilityData second = new TraceabilityData();
        second.setIdPedido(2L);
        second.setIdRestaurante(5L);
        second.setEstadoNuevo("ENTREGADO");
        when(table.index("por_restaurante")).thenReturn(index);
        when(index.query(any(QueryConditional.class))).thenReturn(() -> List.of(
                Page.create(List.of(first)), Page.create(List.of(second))).iterator());

        List<Traceability> logs = adapter.findByRestaurant(5L);

        assertEquals(2, logs.size());
        assertEquals(1L, logs.get(0).getIdPedido());
        assertEquals("ENTREGADO", logs.get(1).getEstadoNuevo());
    }
}
