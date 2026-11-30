package cl.automotora.ventas.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.sqs.SqsClient;

import java.net.URI;

@Configuration
public class SqsConfiguration {
    @Bean(destroyMethod = "close")
    SqsClient sqsClient(@Value("${aws.sqs.endpoint}") String endpoint,
                        @Value("${aws.sqs.region}") String region,
                        @Value("${aws.sqs.access-key}") String accessKey,
                        @Value("${aws.sqs.secret-key}") String secretKey) {
        return SqsClient.builder()
                .endpointOverride(URI.create(endpoint))
                .region(Region.of(region))
                .credentialsProvider(StaticCredentialsProvider.create(
                        AwsBasicCredentials.create(accessKey, secretKey)))
                .build();
    }
}
