package com.pragma.trazabilidad.config;

import com.pragma.trazabilidad.model.traceability.gateways.TraceabilityRepository;
import com.pragma.trazabilidad.usecase.listordertraceability.ListOrderTraceabilityUseCase;
import com.pragma.trazabilidad.usecase.registertraceability.RegisterTraceabilityUseCase;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import static org.junit.jupiter.api.Assertions.assertNotNull;

class UseCasesConfigTest {

    @Test
    void shouldRegisterUseCases() {
        try (AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext()) {
            context.registerBean(TraceabilityRepository.class, () -> Mockito.mock(TraceabilityRepository.class));
            context.register(UseCasesConfig.class);
            context.refresh();

            assertNotNull(context.getBean(RegisterTraceabilityUseCase.class));
            assertNotNull(context.getBean(ListOrderTraceabilityUseCase.class));
        }
    }
}
