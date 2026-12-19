package com.pragma.trazabilidad.usecase.registertraceability;

import com.pragma.trazabilidad.model.traceability.Traceability;
import com.pragma.trazabilidad.model.traceability.gateways.TraceabilityRepository;
import lombok.RequiredArgsConstructor;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

@RequiredArgsConstructor
public class RegisterTraceabilityUseCase {

    private final TraceabilityRepository traceabilityRepository;


    public Traceability execute(Traceability traceability) {

        traceability.validate();

        Traceability withDate = traceability.toBuilder()
                .fecha(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .build();


        return traceabilityRepository.save(withDate);

    }

}
