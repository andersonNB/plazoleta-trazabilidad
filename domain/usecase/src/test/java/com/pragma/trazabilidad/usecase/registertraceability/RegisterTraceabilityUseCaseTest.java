package com.pragma.trazabilidad.usecase.registertraceability;

import com.pragma.trazabilidad.model.exception.BusinessException;
import com.pragma.trazabilidad.model.traceability.Traceability;
import com.pragma.trazabilidad.model.traceability.gateways.TraceabilityRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

// HU-17: Trazabilidad pone la fecha del registro; no confía en la de quien llama.
@ExtendWith(MockitoExtension.class)
class RegisterTraceabilityUseCaseTest {

    @Mock
    private TraceabilityRepository traceabilityRepository;

    @InjectMocks
    private RegisterTraceabilityUseCase useCase;

    @Test
    void shouldSaveLogWithCurrentDate() {
        when(traceabilityRepository.save(any(Traceability.class))).thenAnswer(invocation -> invocation.getArgument(0));
        LocalDateTime before = LocalDateTime.now().minusSeconds(1);

        useCase.execute(Traceability.builder().idPedido(1L).idCliente(9L).idRestaurante(5L)
                .estadoAnterior("PENDIENTE").estadoNuevo("EN_PREPARACION").idEmpleado(20L)
                .fecha(LocalDateTime.of(2000, 1, 1, 0, 0)).build());

        ArgumentCaptor<Traceability> captor = ArgumentCaptor.forClass(Traceability.class);
        verify(traceabilityRepository).save(captor.capture());
        Traceability saved = captor.getValue();
        assertTrue(saved.getFecha().isAfter(before));
        assertFalse(saved.getFecha().isAfter(LocalDateTime.now()));
        assertEquals(0, saved.getFecha().getNano() % 1_000_000);
        assertEquals("EN_PREPARACION", saved.getEstadoNuevo());
        assertEquals(20L, saved.getIdEmpleado());
    }

    @Test
    void shouldNotSaveInvalidLog() {
        Traceability log = Traceability.builder().idPedido(1L).idCliente(9L).idRestaurante(5L).build();

        assertThrows(BusinessException.class, () -> useCase.execute(log));

        verifyNoInteractions(traceabilityRepository);
    }
}
