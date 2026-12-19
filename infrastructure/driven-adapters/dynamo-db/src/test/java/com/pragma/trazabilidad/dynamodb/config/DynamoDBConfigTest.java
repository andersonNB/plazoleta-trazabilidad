package com.pragma.trazabilidad.dynamodb.config;

import org.junit.jupiter.api.Test;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;

import java.net.URI;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class DynamoDBConfigTest {

    @Test
    void shouldPointClientToConfiguredRegionAndEndpoint() {
        DynamoDBConfig config = new DynamoDBConfig();
        try (DynamoDbClient client = config.dynamoDbClient("us-east-1", "https://127.0.0.1:9297")) {
            assertEquals(Region.US_EAST_1, client.serviceClientConfiguration().region());
            assertEquals(URI.create("https://127.0.0.1:9297"), client.serviceClientConfiguration().endpointOverride().orElseThrow());
            assertNotNull(config.dynamoDbEnhancedClient(client));
        }
    }
}
