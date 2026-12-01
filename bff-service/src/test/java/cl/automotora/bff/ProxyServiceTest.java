package cl.automotora.bff;

import cl.automotora.bff.service.ProxyService;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class ProxyServiceTest {
    @Test
    void forwardsAuthorizationAndQueryToVehiculosService() throws Exception {
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        server.expect(requestTo("http://vehiculos.test/api/vehiculos?estado=DISPONIBLE"))
                .andExpect(header("Authorization", "Bearer test-token"))
                .andRespond(withSuccess("[]", MediaType.APPLICATION_JSON));
        ProxyService service = new ProxyService(builder, "http://vehiculos.test", "http://ventas.test",
                "http://rabbitadmin.test", "http://kafkaadmin.test");

        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/vehiculos");
        request.setQueryString("estado=DISPONIBLE");
        request.addHeader("Authorization", "Bearer test-token");

        var response = service.proxyVehiculos(request);

        assertThat(response.getStatusCode().value()).isEqualTo(200);
        assertThat(response.getBody()).isEqualTo("[]".getBytes(java.nio.charset.StandardCharsets.UTF_8));
        server.verify();
    }

    @Test
    void forwardsQueuesRequestsToRabbitAdminService() throws Exception {
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        server.expect(requestTo("http://rabbitadmin.test/api/queues"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("[]", MediaType.APPLICATION_JSON));
        ProxyService service = new ProxyService(builder, "http://vehiculos.test", "http://ventas.test",
                "http://rabbitadmin.test", "http://kafkaadmin.test");

        var response = service.proxyRabbitAdmin(new MockHttpServletRequest("GET", "/api/queues"));

        assertThat(response.getStatusCode().value()).isEqualTo(200);
        server.verify();
    }

    @Test
    void forwardsExchangesRequestsToRabbitAdminService() throws Exception {
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        server.expect(requestTo("http://rabbitadmin.test/api/exchanges/ventas.exchange"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("{}", MediaType.APPLICATION_JSON));
        ProxyService service = new ProxyService(builder, "http://vehiculos.test", "http://ventas.test",
                "http://rabbitadmin.test", "http://kafkaadmin.test");

        var response = service.proxyRabbitAdmin(
                new MockHttpServletRequest("GET", "/api/exchanges/ventas.exchange"));

        assertThat(response.getStatusCode().value()).isEqualTo(200);
        server.verify();
    }

    @Test
    void forwardsDeleteBindingsBodyToRabbitAdminService() throws Exception {
        String requestBody = "{\"source\":\"ventas.exchange\",\"destination\":\"ventas\"}";
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        server.expect(requestTo("http://rabbitadmin.test/api/bindings"))
                .andExpect(method(HttpMethod.DELETE))
                .andExpect(content().json(requestBody))
                .andRespond(withSuccess());
        ProxyService service = new ProxyService(builder, "http://vehiculos.test", "http://ventas.test",
                "http://rabbitadmin.test", "http://kafkaadmin.test");
        MockHttpServletRequest request = new MockHttpServletRequest("DELETE", "/api/bindings");
        request.setContentType(MediaType.APPLICATION_JSON_VALUE);
        request.setContent(requestBody.getBytes(java.nio.charset.StandardCharsets.UTF_8));

        var response = service.proxyRabbitAdmin(request);

        assertThat(response.getStatusCode().value()).isEqualTo(200);
        server.verify();
    }

    @Test
    void forwardsKafkaRequestsToKafkaAdminService() throws Exception {
        String requestBody = "{\"name\":\"ventas.eventos\",\"partitions\":3,\"replicationFactor\":3}";
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        server.expect(requestTo("http://kafkaadmin.test/api/kafka/topics"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(content().json(requestBody))
                .andRespond(withSuccess());
        ProxyService service = new ProxyService(builder, "http://vehiculos.test", "http://ventas.test",
                "http://rabbitadmin.test", "http://kafkaadmin.test");
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/kafka/topics");
        request.setContentType(MediaType.APPLICATION_JSON_VALUE);
        request.setContent(requestBody.getBytes(java.nio.charset.StandardCharsets.UTF_8));

        var response = service.proxyKafkaAdmin(request);

        assertThat(response.getStatusCode().value()).isEqualTo(200);
        server.verify();
    }
}
