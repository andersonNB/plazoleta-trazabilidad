package com.pragma.trazabilidad.model.traceability;

import com.pragma.trazabilidad.model.constants.ErrorMessages;
import com.pragma.trazabilidad.model.validation.DomainValidator;
import lombok.Builder;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
@Builder(toBuilder = true)
public class Traceability {

    private final String id;
    private final Long idPedido;
    private final Long idCliente;
    private final String correoCliente;
    private final LocalDateTime fecha;
    private final String estadoAnterior;
    private final String estadoNuevo;
    private final Long idEmpleado;
    private final String correoEmpleado;
    private final Long idRestaurante;


    public void validate() {
        DomainValidator.requireNotNull(idPedido, ErrorMessages.ORDER_REQUIRED);
        DomainValidator.requireNotNull(idCliente, ErrorMessages.CLIENT_REQUIRED);
        DomainValidator.requireNotNull(idRestaurante, ErrorMessages.RESTAURANT_REQUIRED);
        DomainValidator.requireText(estadoNuevo, ErrorMessages.NEW_STATUS_REQUIRED);
    }


    public boolean belongsTo(Long cliente) {
        return idCliente.equals(cliente);
    }

}
