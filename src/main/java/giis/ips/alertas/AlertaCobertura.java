package giis.ips.alertas;

import java.time.LocalDate;

import lombok.Getter;

/**
 * Alerta de una franja de un dia en la que trabajan menos empleados de la tienda de los necesarios (HU 37119)
 */
@Getter
public class AlertaCobertura {

	private final LocalDate fecha;
	private final FranjaTienda franja;
	private final int empleados;

	public AlertaCobertura(LocalDate fecha, FranjaTienda franja, int empleados) {
		this.fecha = fecha;
		this.franja = franja;
		this.empleados = empleados;
	}
}
