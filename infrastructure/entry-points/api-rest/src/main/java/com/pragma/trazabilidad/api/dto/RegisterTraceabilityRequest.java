package com.pragma.trazabilidad.api.dto;

import com.pragma.trazabilidad.model.traceability.Traceability;

public record RegisterTraceabilityRequest(
        Long idPedido,
        Long idCliente,
        String correoCliente,
        String estadoAnterior,
        String estadoNuevo,
        Long idEmpleado,
        String correoEmpleado,
        Long idRestaurante
) {

    public Traceability toDomain() {
        return Traceability.builder()
                .idPedido(idPedido)
                .idCliente(idCliente)
                .correoCliente(correoCliente)
                .estadoAnterior(estadoAnterior)
                .estadoNuevo(estadoNuevo)
                .idEmpleado(idEmpleado)
                .correoEmpleado(correoEmpleado)
                .idRestaurante(idRestaurante)
                .build();
    }

}
