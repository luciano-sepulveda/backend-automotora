package cl.automotora.bff.proxy;

import jakarta.servlet.http.HttpServletRequest;
import cl.automotora.bff.service.ProxyService;
import java.io.IOException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ProxyController {
    private final ProxyService proxyService;

    public ProxyController(ProxyService proxyService) {
        this.proxyService = proxyService;
    }

    @RequestMapping("/api/vehiculos/**")
    public ResponseEntity<byte[]> proxyVehiculos(HttpServletRequest request) throws IOException {
        return proxyService.proxyVehiculos(request);
    }

    @RequestMapping("/api/ventas/**")
    public ResponseEntity<byte[]> proxyVentas(HttpServletRequest request) throws IOException {
        return proxyService.proxyVentas(request);
    }

    @RequestMapping("/api/queues/**")
    public ResponseEntity<byte[]> proxyQueues(HttpServletRequest request) throws IOException {
        return proxyService.proxyRabbitAdmin(request);
    }

    @RequestMapping("/api/exchanges/**")
    public ResponseEntity<byte[]> proxyExchanges(HttpServletRequest request) throws IOException {
        return proxyService.proxyRabbitAdmin(request);
    }

    @RequestMapping("/api/bindings/**")
    public ResponseEntity<byte[]> proxyBindings(HttpServletRequest request) throws IOException {
        return proxyService.proxyRabbitAdmin(request);
    }

    @RequestMapping("/api/kafka/**")
    public ResponseEntity<byte[]> proxyKafka(HttpServletRequest request) throws IOException {
        return proxyService.proxyKafkaAdmin(request);
    }
}
