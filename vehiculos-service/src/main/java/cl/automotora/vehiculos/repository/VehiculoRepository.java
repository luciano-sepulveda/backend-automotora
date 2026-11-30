package cl.automotora.vehiculos.repository;

import cl.automotora.vehiculos.entity.Vehiculo;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VehiculoRepository extends JpaRepository<Vehiculo, Long> {
    boolean existsByPatente(String patente);
    boolean existsByPatenteAndIdNot(String patente, Long id);
}
