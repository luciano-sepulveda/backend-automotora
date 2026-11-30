package cl.automotora.rabbitadmin.controller;

import cl.automotora.rabbitadmin.dto.BindingRequest;
import cl.automotora.rabbitadmin.dto.ExchangeRequest;
import cl.automotora.rabbitadmin.dto.QueueRequest;
import cl.automotora.rabbitadmin.dto.QueueSummary;
import cl.automotora.rabbitadmin.service.RabbitResourceService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class RabbitAdminController {
    private final RabbitResourceService service;

    public RabbitAdminController(RabbitResourceService service) {
        this.service = service;
    }

    @GetMapping("/queues")
    public List<QueueSummary> listQueues() {
        return service.listQueues();
    }

    @PostMapping("/queues")
    @ResponseStatus(HttpStatus.CREATED)
    public void createQueue(@Valid @RequestBody QueueRequest request) {
        service.createQueue(request);
    }

    @DeleteMapping("/queues/{name}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteQueue(@PathVariable String name) {
        service.deleteQueue(name);
    }

    @PostMapping("/exchanges")
    @ResponseStatus(HttpStatus.CREATED)
    public void createExchange(@Valid @RequestBody ExchangeRequest request) {
        service.createExchange(request);
    }

    @DeleteMapping("/exchanges/{name}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteExchange(@PathVariable String name) {
        service.deleteExchange(name);
    }

    @PostMapping("/bindings")
    @ResponseStatus(HttpStatus.CREATED)
    public void createBinding(@Valid @RequestBody BindingRequest request) {
        service.createBinding(request);
    }

    @DeleteMapping("/bindings")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteBinding(@Valid @RequestBody BindingRequest request) {
        service.deleteBinding(request);
    }
}
