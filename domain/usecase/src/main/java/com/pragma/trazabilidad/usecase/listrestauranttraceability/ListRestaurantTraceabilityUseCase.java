package com.pragma.trazabilidad.usecase.listrestauranttraceability;

import com.pragma.trazabilidad.model.traceability.Traceability;
import com.pragma.trazabilidad.model.traceability.gateways.TraceabilityRepository;
import lombok.RequiredArgsConstructor;

import java.util.List;

@RequiredArgsConstructor
public class ListRestaurantTraceabilityUseCase {

    private final TraceabilityRepository traceabilityRepository;

    public List<Traceability> execute(Long idRestaurante) {
        return traceabilityRepository.findByRestaurant(idRestaurante);
    }

}
