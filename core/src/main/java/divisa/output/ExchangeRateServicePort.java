package divisa.output;

import java.math.BigDecimal;

public interface ExchangeRateServicePort {
    BigDecimal obtenerTasaCambio(String monedaOrigen, String monedaDestino);
}
