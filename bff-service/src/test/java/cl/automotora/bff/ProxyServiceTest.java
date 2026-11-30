package cl.automotora.bff;

import cl.automotora.bff.service.ProxyService;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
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
        ProxyService service = new ProxyService(builder, "http://vehiculos.test", "http://ventas.test");

        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/vehiculos");
        request.setQueryString("estado=DISPONIBLE");
        request.addHeader("Authorization", "Bearer test-token");

        var response = service.proxyVehiculos(request);

        assertThat(response.getStatusCode().value()).isEqualTo(200);
        assertThat(response.getBody()).isEqualTo("[]".getBytes(java.nio.charset.StandardCharsets.UTF_8));
        server.verify();
    }
}
