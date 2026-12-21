package com.pragma.trazabilidad.model.traceability.gateways;

import com.pragma.trazabilidad.model.traceability.Traceability;

import java.util.List;

public interface TraceabilityRepository {

    Traceability save(Traceability traceability);

    List<Traceability> findByOrder(Long idPedido);

    List<Traceability> findByRestaurant(Long idRestaurante);
}
