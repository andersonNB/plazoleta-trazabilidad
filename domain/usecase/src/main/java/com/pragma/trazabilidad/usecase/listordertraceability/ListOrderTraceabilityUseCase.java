package com.pragma.trazabilidad.usecase.listordertraceability;

import com.pragma.trazabilidad.model.constants.ErrorMessages;
import com.pragma.trazabilidad.model.exception.ForbiddenException;
import com.pragma.trazabilidad.model.traceability.Traceability;
import com.pragma.trazabilidad.model.traceability.gateways.TraceabilityRepository;
import lombok.RequiredArgsConstructor;

import java.util.List;

@RequiredArgsConstructor
public class ListOrderTraceabilityUseCase {

    private final TraceabilityRepository traceabilityRepository;

    public List<Traceability> execute(Long idPedido, Long idCliente) {

        List<Traceability> logs = traceabilityRepository.findByOrder(idPedido);


        if (logs.stream().anyMatch(log -> !log.belongsTo(idCliente))) {
            throw new ForbiddenException(ErrorMessages.ORDER_FROM_OTHER_CLIENT);
        }


        return logs;

    }

}
