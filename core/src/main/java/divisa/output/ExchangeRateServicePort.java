package divisa.output;

import divisa.modelo.Cotizacion;
import divisa.modelo.Moneda;

public interface ExchangeRateServicePort {
    Cotizacion obtenerCotizacion(Moneda origen, Moneda destino);
}
