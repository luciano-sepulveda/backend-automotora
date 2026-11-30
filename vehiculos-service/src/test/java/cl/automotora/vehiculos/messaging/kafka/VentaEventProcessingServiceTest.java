package cl.automotora.vehiculos.messaging.kafka;

import cl.automotora.vehiculos.messaging.kafka.dto.VentaEventDTO;
import cl.automotora.vehiculos.messaging.kafka.service.VentaEventProcessingService;
import cl.automotora.vehiculos.service.VehiculoService;
import jakarta.validation.Validation;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class VentaEventProcessingServiceTest {
    @Test
    void rejectsInvalidSaleWithoutChangingVehicleOrPublishingStock() {
        VehiculoService vehiculoService = mock(VehiculoService.class);
        StockEventProducer stockEventProducer = mock(StockEventProducer.class);

        try (ValidatorFactory factory = Validation.buildDefaultValidatorFactory()) {
            VentaEventProcessingService service = new VentaEventProcessingService(
                    factory.getValidator(), vehiculoService, stockEventProducer);

            VentaEventDTO invalidEvent = new VentaEventDTO(1L, null, null, "", null);

            assertThrows(IllegalArgumentException.class, () -> service.process(invalidEvent));
            verifyNoInteractions(vehiculoService, stockEventProducer);
        }
    }

    @Test
    void rejectsNullSaleWithoutChangingVehicleOrPublishingStock() {
        VehiculoService vehiculoService = mock(VehiculoService.class);
        StockEventProducer stockEventProducer = mock(StockEventProducer.class);

        try (ValidatorFactory factory = Validation.buildDefaultValidatorFactory()) {
            VentaEventProcessingService service = new VentaEventProcessingService(
                    factory.getValidator(), vehiculoService, stockEventProducer);

            assertThrows(IllegalArgumentException.class, () -> service.process(null));
            verifyNoInteractions(vehiculoService, stockEventProducer);
        }
    }
}
