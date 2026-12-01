package cl.automotora.ventas.service;

import cl.automotora.ventas.dto.VentaRequest;
import cl.automotora.ventas.entity.EstadoVenta;
import cl.automotora.ventas.entity.Venta;
import cl.automotora.ventas.repository.VentaRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VentaServiceTest {
    @Mock VentaRepository repository;

    @Test
    void createsSaleWithCurrentDateWhenRequestDateIsMissing() {
        VentaService service = new VentaService(repository);
        VentaRequest request = new VentaRequest(501L, "12345678-5", "Test",
                new BigDecimal("12500000"), EstadoVenta.PENDIENTE, null);
        LocalDateTime beforeCreate = LocalDateTime.now();
        when(repository.save(any(Venta.class))).thenAnswer(invocation -> invocation.getArgument(0));

        service.create(request);

        ArgumentCaptor<Venta> savedSale = ArgumentCaptor.forClass(Venta.class);
        verify(repository).save(savedSale.capture());
        LocalDateTime savedDate = savedSale.getValue().getFecha();
        assertNotNull(savedDate);
        assertFalse(savedDate.isBefore(beforeCreate));
        assertFalse(savedDate.isAfter(LocalDateTime.now()));
    }
}
