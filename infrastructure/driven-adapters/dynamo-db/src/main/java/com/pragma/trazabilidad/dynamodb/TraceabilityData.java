package com.pragma.trazabilidad.dynamodb;


import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.*;

import java.time.LocalDateTime;

@DynamoDbBean
@Getter
@Setter
@NoArgsConstructor
public class TraceabilityData {


    public static final String BY_RESTAURANT = "por_restaurante";

    private Long idPedido;
    private String id;
    private Long idCliente;
    private String correoCliente;
    private LocalDateTime fecha;
    private String estadoAnterior;
    private String estadoNuevo;
    private Long idEmpleado;
    private String correoEmpleado;
    private Long idRestaurante;

    @DynamoDbPartitionKey
    public Long getIdPedido() {
        return idPedido;
    }

    @DynamoDbSortKey
    @DynamoDbSecondarySortKey(indexNames = BY_RESTAURANT)
    public String getId() {
        return id;
    }

    @DynamoDbSecondaryPartitionKey(indexNames = BY_RESTAURANT)
    public Long getIdRestaurante(){
        return idRestaurante;
    }

}
