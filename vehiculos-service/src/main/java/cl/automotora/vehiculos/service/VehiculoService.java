package cl.automotora.vehiculos.service;

import cl.automotora.vehiculos.dto.VehiculoRequest;
import cl.automotora.vehiculos.dto.VehiculoResponse;
import cl.automotora.vehiculos.entity.EstadoVehiculo;
import cl.automotora.vehiculos.entity.Vehiculo;
import cl.automotora.vehiculos.exception.ConflictoException;
import cl.automotora.vehiculos.exception.RecursoNoEncontradoException;
import cl.automotora.vehiculos.repository.VehiculoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional
public class VehiculoService {
    private final VehiculoRepository repository;

    public VehiculoService(VehiculoRepository repository) { this.repository = repository; }

    @Transactional(readOnly = true)
    public List<VehiculoResponse> findAll() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public VehiculoResponse findById(Long id) { return toResponse(getEntity(id)); }

    public VehiculoResponse create(VehiculoRequest request) {
        if (repository.existsByPatente(request.patente())) {
            throw new ConflictoException("Ya existe un vehículo con esa patente");
        }
        return toResponse(repository.save(apply(new Vehiculo(), request)));
    }

    public VehiculoResponse update(Long id, VehiculoRequest request) {
        Vehiculo vehiculo = getEntity(id);
        if (repository.existsByPatenteAndIdNot(request.patente(), id)) {
            throw new ConflictoException("Ya existe un vehículo con esa patente");
        }
        return toResponse(repository.save(apply(vehiculo, request)));
    }

    public void delete(Long id) { repository.delete(getEntity(id)); }

    public void markAsSold(Long id) {
        Vehiculo vehiculo = getEntity(id);
        vehiculo.setEstado(EstadoVehiculo.VENDIDO);
        repository.save(vehiculo);
    }

    private Vehiculo getEntity(Long id) {
        return repository.findById(id).orElseThrow(() ->
                new RecursoNoEncontradoException("No existe el vehículo con id " + id));
    }

    private Vehiculo apply(Vehiculo entity, VehiculoRequest request) {
        entity.setPatente(request.patente().trim().toUpperCase());
        entity.setMarca(request.marca().trim());
        entity.setModelo(request.modelo().trim());
        entity.setAnio(request.anio());
        entity.setPrecio(request.precio());
        entity.setKilometraje(request.kilometraje());
        entity.setEstado(request.estado());
        return entity;
    }

    private VehiculoResponse toResponse(Vehiculo entity) {
        return new VehiculoResponse(entity.getId(), entity.getPatente(), entity.getMarca(), entity.getModelo(),
                entity.getAnio(), entity.getPrecio(), entity.getKilometraje(), entity.getEstado());
    }
}
