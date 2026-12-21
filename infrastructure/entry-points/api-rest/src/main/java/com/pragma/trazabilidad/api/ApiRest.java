package com.pragma.trazabilidad.api;

import com.pragma.trazabilidad.api.dto.RegisterTraceabilityRequest;
import com.pragma.trazabilidad.api.dto.TraceabilityResponse;
import com.pragma.trazabilidad.usecase.listordertraceability.ListOrderTraceabilityUseCase;
import com.pragma.trazabilidad.usecase.listrestauranttraceability.ListRestaurantTraceabilityUseCase;
import com.pragma.trazabilidad.usecase.registertraceability.RegisterTraceabilityUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping(value = "/api", produces = MediaType.APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
public class ApiRest {

    private final RegisterTraceabilityUseCase registerTraceabilityUseCase;
    private final ListOrderTraceabilityUseCase listOrderTraceabilityUseCase;
    private final ListRestaurantTraceabilityUseCase listRestaurantTraceabilityUseCase;


    @PostMapping("/trazabilidad")
    public ResponseEntity<TraceabilityResponse> register(@RequestBody RegisterTraceabilityRequest request) {

        TraceabilityResponse saved = TraceabilityResponse.from(registerTraceabilityUseCase.execute(request.toDomain()));


        return ResponseEntity.status(HttpStatus.CREATED).body(saved);

    }

    @GetMapping("/trazabilidad/pedido/{idPedido}")
    public ResponseEntity<List<TraceabilityResponse>> listByOrder(@PathVariable("idPedido") Long idPedido, @AuthenticationPrincipal Jwt jwt) {

        List<TraceabilityResponse> logs = listOrderTraceabilityUseCase.execute(idPedido, Long.valueOf((jwt.getSubject()))).stream().map(TraceabilityResponse::from).toList();

        return ResponseEntity.ok(logs);

    }

    @GetMapping("/trazabilidad/restaurante/{idRestaurante}")
    public ResponseEntity<List<TraceabilityResponse>> listByRestaurant(@PathVariable("idRestaurante") Long idRestaurante) {

        List<TraceabilityResponse> logs = listRestaurantTraceabilityUseCase.execute(idRestaurante).stream().map(TraceabilityResponse::from).toList();

        return ResponseEntity.ok(logs);
    }

}
