package cl.automotora.bff.service;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.StreamUtils;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;
import java.io.IOException;
import java.net.URI;
import java.util.Set;

@Service
public class ProxyService {
    private static final Set<String> HOP_BY_HOP_HEADERS =
            Set.of("connection", "transfer-encoding", "content-length", "host");

    private final RestClient restClient;
    private final String vehiculosUrl;
    private final String ventasUrl;
    private final String rabbitAdminUrl;
    private final String kafkaAdminUrl;

    public ProxyService(RestClient.Builder builder,
                        @Value("${services.vehiculos.url}") String vehiculosUrl,
                        @Value("${services.ventas.url}") String ventasUrl,
                        @Value("${services.rabbitadmin.url}") String rabbitAdminUrl,
                        @Value("${services.kafkaadmin.url}") String kafkaAdminUrl) {
        this.restClient = builder.build();
        this.vehiculosUrl = vehiculosUrl;
        this.ventasUrl = ventasUrl;
        this.rabbitAdminUrl = rabbitAdminUrl;
        this.kafkaAdminUrl = kafkaAdminUrl;
    }

    public ResponseEntity<byte[]> proxyVehiculos(HttpServletRequest request) throws IOException {
        return proxy(request, vehiculosUrl);
    }

    public ResponseEntity<byte[]> proxyVentas(HttpServletRequest request) throws IOException {
        return proxy(request, ventasUrl);
    }

    public ResponseEntity<byte[]> proxyRabbitAdmin(HttpServletRequest request) throws IOException {
        return proxy(request, rabbitAdminUrl);
    }

    public ResponseEntity<byte[]> proxyKafkaAdmin(HttpServletRequest request) throws IOException {
        return proxy(request, kafkaAdminUrl);
    }

    private ResponseEntity<byte[]> proxy(HttpServletRequest request, String baseUrl) throws IOException {
        byte[] body = StreamUtils.copyToByteArray(request.getInputStream());
        URI target = UriComponentsBuilder.fromUriString(baseUrl)
                .path(request.getRequestURI())
                .query(request.getQueryString())
                .build(true)
                .toUri();

        var outbound = restClient.method(HttpMethod.valueOf(request.getMethod()))
                .uri(target)
                .headers(headers -> {
                    if (request.getHeader("Authorization") != null) {
                        headers.set("Authorization", request.getHeader("Authorization"));
                    }
                    if (request.getContentType() != null) {
                        headers.set("Content-Type", request.getContentType());
                    }
                    if (request.getHeader("Accept") != null) {
                        headers.set("Accept", request.getHeader("Accept"));
                    }
                });
        if (body.length > 0) {
            outbound.body(body);
        }
        return outbound.exchange((clientRequest, clientResponse) -> {
            var responseHeaders = new org.springframework.http.HttpHeaders();
            clientResponse.getHeaders().forEach((name, values) -> {
                if (!HOP_BY_HOP_HEADERS.contains(name.toLowerCase(java.util.Locale.ROOT))) {
                    responseHeaders.put(name, values);
                }
            });
            return ResponseEntity.status(clientResponse.getStatusCode())
                    .headers(responseHeaders)
                    .body(clientResponse.getBody().readAllBytes());
        });
    }
}
