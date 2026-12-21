package com.pragma.trazabilidad.api;

import com.pragma.trazabilidad.model.traceability.Traceability;
import com.pragma.trazabilidad.model.traceability.gateways.TraceabilityRepository;
import com.pragma.trazabilidad.usecase.listordertraceability.ListOrderTraceabilityUseCase;
import com.pragma.trazabilidad.usecase.listrestauranttraceability.ListRestaurantTraceabilityUseCase;
import com.pragma.trazabilidad.usecase.registertraceability.RegisterTraceabilityUseCase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// HU-17: casos de uso reales y el repositorio simulado.
@SpringBootTest(classes = TestConfig.class, properties = "jwt.secret=" + JwtTestTokens.SECRET)
@Import({RegisterTraceabilityUseCase.class, ListOrderTraceabilityUseCase.class, ListRestaurantTraceabilityUseCase.class})
class ApiRestTest {

    private static final String BODY = """
            {"idPedido": 1, "idCliente": 9, "correoCliente": "c@mail.com", "estadoAnterior": "PENDIENTE",
             "estadoNuevo": "EN_PREPARACION", "idEmpleado": 20, "correoEmpleado": "e@mail.com", "idRestaurante": 5}
            """;

    @Autowired
    private WebApplicationContext context;

    @MockitoBean
    private TraceabilityRepository traceabilityRepository;

    private MockMvc mvc;

    @BeforeEach
    void setup() {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
    }

    private static MockHttpServletRequestBuilder register(String rol, String body) {
        return post("/api/trazabilidad").header("Authorization", JwtTestTokens.bearer(20L, rol))
                .contentType(MediaType.APPLICATION_JSON).content(body);
    }

    private static MockHttpServletRequestBuilder listAs(long user, String rol) {
        return get("/api/trazabilidad/pedido/1").header("Authorization", JwtTestTokens.bearer(user, rol));
    }

    @ParameterizedTest
    @ValueSource(strings = {"EMPLEADO", "CLIENTE"})
    void shouldRegisterLogFromEmployeeOrClient(String rol) throws Exception {
        when(traceabilityRepository.save(any(Traceability.class))).thenAnswer(invocation ->
                ((Traceability) invocation.getArgument(0)).toBuilder().id("x").build());

        mvc.perform(register(rol, BODY))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value("x"))
                .andExpect(jsonPath("$.estadoNuevo").value("EN_PREPARACION"))
                .andExpect(jsonPath("$.fecha").exists());
    }

    @Test
    void shouldReturn400WhenNewStatusIsMissing() throws Exception {
        mvc.perform(register("EMPLEADO", "{\"idPedido\": 1, \"idCliente\": 9, \"idRestaurante\": 5}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("El estado nuevo es obligatorio"));
        verifyNoInteractions(traceabilityRepository);
    }

    @Test
    void shouldForbidOwnerToRegister() throws Exception {
        mvc.perform(register("PROPIETARIO", BODY)).andExpect(status().isForbidden());
        verifyNoInteractions(traceabilityRepository);
    }

    @Test
    void shouldRejectRequestWithoutToken() throws Exception {
        mvc.perform(get("/api/trazabilidad/pedido/1")).andExpect(status().isUnauthorized());
    }

    @Test
    void shouldListLogsOfOwnOrder() throws Exception {
        when(traceabilityRepository.findByOrder(1L)).thenReturn(List.of(
                Traceability.builder().id("a").idPedido(1L).idCliente(9L).idRestaurante(5L).estadoNuevo("PENDIENTE")
                        .fecha(LocalDateTime.of(2026, 12, 17, 12, 0)).build(),
                Traceability.builder().id("b").idPedido(1L).idCliente(9L).idRestaurante(5L).estadoAnterior("PENDIENTE")
                        .estadoNuevo("EN_PREPARACION").idEmpleado(20L).fecha(LocalDateTime.of(2026, 12, 17, 12, 5)).build()));

        mvc.perform(listAs(9L, "CLIENTE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].estadoNuevo").value("PENDIENTE"))
                .andExpect(jsonPath("$[1].estadoAnterior").value("PENDIENTE"))
                .andExpect(jsonPath("$[1].idEmpleado").value(20));
    }

    @Test
    void shouldReturn403ForOrderOfAnotherClient() throws Exception {
        when(traceabilityRepository.findByOrder(1L)).thenReturn(List.of(
                Traceability.builder().idPedido(1L).idCliente(9L).idRestaurante(5L).estadoNuevo("PENDIENTE").build()));

        mvc.perform(listAs(10L, "CLIENTE"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value("El pedido no es tuyo"));
    }

    @Test
    void shouldForbidEmployeeToList() throws Exception {
        mvc.perform(listAs(20L, "EMPLEADO")).andExpect(status().isForbidden());
    }

    @Test
    void shouldListLogsOfRestaurantForOwner() throws Exception {
        when(traceabilityRepository.findByRestaurant(5L)).thenReturn(List.of(
                Traceability.builder().id("a").idPedido(1L).idCliente(9L).idRestaurante(5L).estadoNuevo("ENTREGADO")
                        .idEmpleado(20L).fecha(LocalDateTime.of(2026, 12, 17, 12, 30)).build()));

        mvc.perform(get("/api/trazabilidad/restaurante/5").header("Authorization", JwtTestTokens.bearer(7L, "PROPIETARIO")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].estadoNuevo").value("ENTREGADO"))
                .andExpect(jsonPath("$[0].fecha").exists());
    }

    @Test
    void shouldForbidClientToListRestaurantLogs() throws Exception {
        mvc.perform(get("/api/trazabilidad/restaurante/5").header("Authorization", JwtTestTokens.bearer(9L, "CLIENTE")))
                .andExpect(status().isForbidden());
        verifyNoInteractions(traceabilityRepository);
    }
}
