package com.pragma.trazabilidad.model.traceability;

import com.pragma.trazabilidad.model.exception.BusinessException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TraceabilityTest {

    private static Traceability.TraceabilityBuilder valid() {
        return Traceability.builder().idPedido(1L).idCliente(9L).idRestaurante(5L).estadoNuevo("PENDIENTE");
    }

    private static void assertInvalid(Traceability log, String message) {
        assertEquals(message, assertThrows(BusinessException.class, log::validate).getMessage());
    }

    @Test
    void shouldAcceptLogWithoutPreviousStatusOrEmployee() {
        assertDoesNotThrow(valid().build()::validate);
    }

    @Test
    void shouldRequireOrderClientAndRestaurant() {
        assertInvalid(valid().idPedido(null).build(), "El id del pedido es obligatorio");
        assertInvalid(valid().idCliente(null).build(), "El id del cliente es obligatorio");
        assertInvalid(valid().idRestaurante(null).build(), "El id del restaurante es obligatorio");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = "  ")
    void shouldRequireNewStatus(String estado) {
        assertInvalid(valid().estadoNuevo(estado).build(), "El estado nuevo es obligatorio");
    }

    @Test
    void shouldKnowItsClient() {
        Traceability log = valid().build();

        assertTrue(log.belongsTo(9L));
        assertFalse(log.belongsTo(10L));
    }
}
