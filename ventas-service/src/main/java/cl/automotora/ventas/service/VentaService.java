package cl.automotora.ventas.service;

import cl.automotora.ventas.dto.VentaRequest;
import cl.automotora.ventas.dto.VentaResponse;
import cl.automotora.ventas.entity.Venta;
import cl.automotora.ventas.exception.RecursoNoEncontradoException;
import cl.automotora.ventas.repository.VentaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class VentaService {
    private final VentaRepository repository;

    public VentaService(VentaRepository repository) { this.repository = repository; }

    @Transactional(readOnly = true)
    public List<VentaResponse> findAll() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public VentaResponse findById(Long id) { return toResponse(getEntity(id)); }

    public VentaResponse create(VentaRequest request) {
        return toResponse(repository.save(apply(new Venta(), request)));
    }

    public VentaResponse update(Long id, VentaRequest request) {
        return toResponse(repository.save(apply(getEntity(id), request)));
    }

    public void delete(Long id) { repository.delete(getEntity(id)); }

    private Venta getEntity(Long id) {
        return repository.findById(id).orElseThrow(() ->
                new RecursoNoEncontradoException("No existe la venta con id " + id));
    }

    private Venta apply(Venta entity, VentaRequest request) {
        entity.setVehiculoId(request.vehiculoId());
        entity.setClienteRut(request.clienteRut().trim());
        entity.setClienteNombre(request.clienteNombre().trim());
        entity.setMonto(request.monto());
        entity.setEstado(request.estado());
        entity.setFecha(request.fecha() == null ? LocalDateTime.now() : request.fecha());
        return entity;
    }

    private VentaResponse toResponse(Venta entity) {
        return new VentaResponse(entity.getId(), entity.getVehiculoId(), entity.getClienteRut(),
                entity.getClienteNombre(), entity.getMonto(), entity.getEstado(), entity.getFecha());
    }
}
