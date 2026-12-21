package com.pragma.trazabilidad.dynamodb;

import com.pragma.trazabilidad.model.traceability.Traceability;
import com.pragma.trazabilidad.model.traceability.gateways.TraceabilityRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.Key;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;
import software.amazon.awssdk.enhanced.dynamodb.model.QueryConditional;

import java.util.List;
import java.util.UUID;

@Repository
public class TraceabilityRepositoryAdapter implements TraceabilityRepository {


    private static final String ID_SEPARATOR = "#";
    private final DynamoDbTable<TraceabilityData> table;


    public TraceabilityRepositoryAdapter(DynamoDbEnhancedClient client, @Value("${aws.dynamodb.table}") String tableName) {
        this.table = client.table(tableName, TableSchema.fromBean(TraceabilityData.class));
    }

    @Override
    public Traceability save(Traceability traceability) {
        TraceabilityData data = toData(traceability);
        data.setId(traceability.getFecha() + ID_SEPARATOR + UUID.randomUUID());

        table.putItem(data);
        return toModel(data);
    }

    @Override
    public List<Traceability> findByOrder(Long idPedido) {

        QueryConditional byOrder = QueryConditional.keyEqualTo(Key.builder().partitionValue(idPedido).build());

        return table.query(byOrder).items().stream().map(this::toModel).toList();
    }

    @Override
    public List<Traceability> findByRestaurant(Long idRestaurante) {

        QueryConditional byRestaurant = QueryConditional.keyEqualTo(
                Key.builder().partitionValue(idRestaurante).build()
        );

        return table.index(TraceabilityData.BY_RESTAURANT).query(byRestaurant).stream()
                .flatMap(page -> page.items().stream())
                .map(this::toModel)
                .toList();
    }


    private TraceabilityData toData(Traceability traceability) {
        TraceabilityData data = new TraceabilityData();
        data.setIdPedido(traceability.getIdPedido());
        data.setIdCliente(traceability.getIdCliente());
        data.setCorreoCliente(traceability.getCorreoCliente());
        data.setFecha(traceability.getFecha());
        data.setEstadoAnterior(traceability.getEstadoAnterior());
        data.setEstadoNuevo(traceability.getEstadoNuevo());
        data.setIdEmpleado(traceability.getIdEmpleado());
        data.setCorreoEmpleado(traceability.getCorreoEmpleado());
        data.setIdRestaurante(traceability.getIdRestaurante());
        return data;
    }


    private Traceability toModel(TraceabilityData data) {
        return Traceability.builder()
                .id(data.getId())
                .idPedido(data.getIdPedido())
                .idCliente(data.getIdCliente())
                .correoCliente(data.getCorreoCliente())
                .fecha(data.getFecha())
                .estadoAnterior(data.getEstadoAnterior())
                .estadoNuevo(data.getEstadoNuevo())
                .idEmpleado(data.getIdEmpleado())
                .correoEmpleado(data.getCorreoEmpleado())
                .idRestaurante(data.getIdRestaurante())
                .build();
    }
}
