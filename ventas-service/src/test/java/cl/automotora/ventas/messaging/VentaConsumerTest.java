package cl.automotora.ventas.messaging;

import cl.automotora.ventas.dto.VentaEventDTO;
import cl.automotora.ventas.service.VentaSqsPublisher;
import com.rabbitmq.client.Channel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VentaConsumerTest {
    @Mock VentaSqsPublisher sqsPublisher;
    @Mock Channel channel;

    private VentaConsumer consumer;

    @BeforeEach
    void setUp() {
        consumer = new VentaConsumer(sqsPublisher);
    }

    @Test
    void validSaleIsForwardedToSqsAndAcknowledged() throws Exception {
        VentaEventDTO event = event(17L, new BigDecimal("125000.00"));

        assertDoesNotThrow(() -> consumer.consume(event, channel, 42L));

        verify(sqsPublisher).publish(event);
        verify(channel).basicAck(42L, false);
        verify(channel, never()).basicNack(anyLong(), anyBoolean(), anyBoolean());
    }

    @Test
    void invalidSaleIsRejectedWithoutRequeueOrSqsSend() throws Exception {
        VentaEventDTO zeroAmount = event(17L, BigDecimal.ZERO);
        VentaEventDTO missingVehicle = event(null, new BigDecimal("125000.00"));

        consumer.consume(zeroAmount, channel, 42L);
        consumer.consume(missingVehicle, channel, 43L);

        verify(channel).basicNack(42L, false, false);
        verify(channel).basicNack(43L, false, false);
        verify(channel, never()).basicAck(anyLong(), anyBoolean());
        verifyNoInteractions(sqsPublisher);
    }

    private VentaEventDTO event(Long vehicleId, BigDecimal amount) {
        return new VentaEventDTO(1L, vehicleId, "12345678-5", "Test", amount,
                null, null);
    }
}
