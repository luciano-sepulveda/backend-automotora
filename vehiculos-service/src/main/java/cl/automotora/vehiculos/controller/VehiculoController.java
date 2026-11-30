package cl.automotora.vehiculos.controller;

import cl.automotora.vehiculos.dto.VehiculoRequest;
import cl.automotora.vehiculos.dto.VehiculoResponse;
import cl.automotora.vehiculos.service.VehiculoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/vehiculos")
public class VehiculoController {
    private final VehiculoService service;

    public VehiculoController(VehiculoService service) { this.service = service; }

    @GetMapping
    public List<VehiculoResponse> findAll() { return service.findAll(); }

    @GetMapping("/{id}")
    public VehiculoResponse findById(@PathVariable Long id) { return service.findById(id); }

    @PostMapping
    public ResponseEntity<VehiculoResponse> create(@Valid @RequestBody VehiculoRequest request) {
        VehiculoResponse created = service.create(request);
        return ResponseEntity.created(URI.create("/api/vehiculos/" + created.id())).body(created);
    }

    @PutMapping("/{id}")
    public VehiculoResponse update(@PathVariable Long id, @Valid @RequestBody VehiculoRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) { service.delete(id); }
}
