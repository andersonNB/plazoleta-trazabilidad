package com.pragma.trazabilidad.usecase.listordertraceability;

import com.pragma.trazabilidad.model.exception.ForbiddenException;
import com.pragma.trazabilidad.model.traceability.Traceability;
import com.pragma.trazabilidad.model.traceability.gateways.TraceabilityRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

// HU-17: el cliente solo ve la trazabilidad de sus propios pedidos.
@ExtendWith(MockitoExtension.class)
class ListOrderTraceabilityUseCaseTest {

    @Mock
    private TraceabilityRepository traceabilityRepository;

    @InjectMocks
    private ListOrderTraceabilityUseCase useCase;

    private static Traceability log(long cliente, String estado) {
        return Traceability.builder().idPedido(1L).idCliente(cliente).idRestaurante(5L).estadoNuevo(estado).build();
    }

    @Test
    void shouldReturnLogsOfOwnOrderInRepositoryOrder() {
        List<Traceability> logs = List.of(log(9, "PENDIENTE"), log(9, "EN_PREPARACION"));
        when(traceabilityRepository.findByOrder(1L)).thenReturn(logs);

        assertEquals(logs, useCase.execute(1L, 9L));
    }

    @Test
    void shouldRejectOrderOfAnotherClient() {
        when(traceabilityRepository.findByOrder(1L)).thenReturn(List.of(log(9, "PENDIENTE")));

        ForbiddenException ex = assertThrows(ForbiddenException.class, () -> useCase.execute(1L, 10L));

        assertEquals("El pedido no es tuyo", ex.getMessage());
    }

    @Test
    void shouldReturnEmptyListWhenOrderHasNoLogs() {
        when(traceabilityRepository.findByOrder(1L)).thenReturn(List.of());

        assertTrue(useCase.execute(1L, 9L).isEmpty());
    }
}
