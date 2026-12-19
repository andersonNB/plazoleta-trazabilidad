package com.pragma.trazabilidad.api.dto;

import com.pragma.trazabilidad.model.traceability.Traceability;

import java.time.LocalDateTime;

public record TraceabilityResponse(
        String id,
        Long idPedido,
        Long idCliente,
        String correoCliente,
        LocalDateTime fecha,
        String estadoAnterior,
        String estadoNuevo,
        Long idEmpleado,
        String correoEmpleado,
        Long idRestaurante
) {

    public static TraceabilityResponse from(Traceability log) {

        return new TraceabilityResponse(
                log.getId(),
                log.getIdPedido(),
                log.getIdCliente(),
                log.getCorreoCliente(),
                log.getFecha(),
                log.getEstadoAnterior(),
                log.getEstadoNuevo(),
                log.getIdEmpleado(),
                log.getCorreoEmpleado(),
                log.getIdRestaurante()
        );

    }
}
