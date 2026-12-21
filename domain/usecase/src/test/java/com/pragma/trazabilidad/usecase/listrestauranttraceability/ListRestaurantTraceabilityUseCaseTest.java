package com.pragma.trazabilidad.usecase.listrestauranttraceability;

import com.pragma.trazabilidad.model.traceability.Traceability;
import com.pragma.trazabilidad.model.traceability.gateways.TraceabilityRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

// HU-18: Trazabilidad entrega todos los registros de un restaurante; el dueño lo valida Plazoleta.
@ExtendWith(MockitoExtension.class)
class ListRestaurantTraceabilityUseCaseTest {

    @Mock
    private TraceabilityRepository traceabilityRepository;

    @InjectMocks
    private ListRestaurantTraceabilityUseCase useCase;

    @Test
    void shouldReturnLogsOfTheRestaurant() {
        List<Traceability> logs = List.of(Traceability.builder().idPedido(1L).idRestaurante(5L).estadoNuevo("PENDIENTE").build());
        when(traceabilityRepository.findByRestaurant(5L)).thenReturn(logs);

        assertEquals(logs, useCase.execute(5L));
    }
}
