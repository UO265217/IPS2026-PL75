package giis.ips.vacaciones;

import lombok.Getter;
import lombok.Setter;

/**
 * Periodo de vacaciones de un empleado (tabla vacaciones). Las fechas se guardan como String en formato ISO
 * (aaaa-mm-dd) y ambas estan incluidas
 */
@Getter
@Setter
public class VacacionesEntity {

	private int id;
	private int empleadoId;
	private String fechaInicio;
	private String fechaFin;

}
