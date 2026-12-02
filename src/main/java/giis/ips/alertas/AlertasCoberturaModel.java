package giis.ips.alertas;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import giis.ips.empleados.EmpleadoEntity;
import giis.ips.empleados.HorarioEntity;
import giis.ips.empleados.HorarioEspecificoEntity;
import giis.ips.empleados.Posicion;
import giis.ips.util.ApplicationException;
import giis.ips.util.Database;
import giis.ips.vacaciones.VacacionesEntity;
import giis.ips.vacaciones.VacacionesModel;

/**
 * Deteccion de las franjas de los proximos dias en las que trabajan menos de {@value #MIN_EMPLEADOS} empleados
 * de la tienda a la vez (HU 37119).
 * <ul>
 * <li>Empleados de la tienda: los de posicion encargado de tienda y empleado de tienda.</li>
 * <li>Un empleado trabaja en una franja si esta queda dentro de uno de sus turnos de ese dia: los del horario de
 * dia especifico si tiene alguno en esa fecha y, si no, los del horario periodico de ese dia de la semana.</li>
 * <li>Los empleados de vacaciones (HU 37118) no cuentan ese dia.</li>
 * <li>Solo se miran dias futuros: desde el dia siguiente a hoy.</li>
 * </ul>
 */
public class AlertasCoberturaModel {
	public static final int MIN_EMPLEADOS = 2;
	/** Dias futuros que se revisan por defecto */
	public static final int DIAS_ANALIZADOS = 14;

	private Database db = new Database();
	private VacacionesModel vacaciones = new VacacionesModel();

	/** Alertas de los proximos {@value #DIAS_ANALIZADOS} dias, ordenadas por fecha y franja */
	public List<AlertaCobertura> getAlertas(LocalDate hoy) {
		return getAlertas(hoy, DIAS_ANALIZADOS);
	}

	/** Alertas de los {@code dias} dias siguientes a hoy, ordenadas por fecha y franja; vacia si no hay ninguna */
	public List<AlertaCobertura> getAlertas(LocalDate hoy, int dias) {
		if (dias < 1)
			throw new ApplicationException("Hay que revisar al menos un día");
		LocalDate primero = hoy.plusDays(1);

		List<EmpleadoEntity> tienda = db.executeQueryPojo(EmpleadoEntity.class,
				"select id from empleado where posicion in (?, ?)", Posicion.ENCARGADO_TIENDA.name(),
				Posicion.EMPLEADO_TIENDA.name());
		// turnos.get(i).get(d): turnos del empleado i el dia d (0 = el primer dia futuro)
		List<List<List<int[]>>> turnos = new ArrayList<>();
		for (EmpleadoEntity e : tienda)
			turnos.add(turnosDeLosDias(e.getId(), primero, dias));

		List<AlertaCobertura> alertas = new ArrayList<>();
		for (int d = 0; d < dias; d++)
			for (FranjaTienda franja : FranjaTienda.values()) {
				int trabajan = 0;
				for (List<List<int[]>> empleado : turnos)
					if (cubre(empleado.get(d), franja))
						trabajan++;
				if (trabajan < MIN_EMPLEADOS)
					alertas.add(new AlertaCobertura(primero.plusDays(d), franja, trabajan));
			}
		return alertas;
	}

	/** Turnos {inicio, fin} del empleado en cada uno de los dias a partir de la fecha */
	private List<List<int[]>> turnosDeLosDias(int empleadoId, LocalDate desde, int dias) {
		List<HorarioEntity> periodicos = db.executeQueryPojo(HorarioEntity.class,
				"select id, empleadoId, diaSemana, horaInicio, horaFin from horario where empleadoId = ?", empleadoId);
		Map<String, List<int[]>> especificos = new HashMap<>();
		for (HorarioEspecificoEntity h : db.executeQueryPojo(HorarioEspecificoEntity.class,
				"select id, empleadoId, fecha, horaInicio, horaFin from horario_especifico"
						+ " where empleadoId = ? and fecha between ? and ?",
				empleadoId, desde.toString(), desde.plusDays(dias - 1L).toString()))
			especificos.computeIfAbsent(h.getFecha(), f -> new ArrayList<>())
					.add(new int[] { h.getHoraInicio(), h.getHoraFin() });

		List<VacacionesEntity> deVacaciones = vacaciones.getVacaciones(empleadoId);
		List<List<int[]>> resultado = new ArrayList<>();
		for (int d = 0; d < dias; d++) {
			LocalDate fecha = desde.plusDays(d);
			if (VacacionesModel.contiene(deVacaciones, fecha)) { // de vacaciones no trabaja
				resultado.add(new ArrayList<>());
				continue;
			}
			List<int[]> delDia = especificos.get(fecha.toString());
			if (delDia == null) { // sin horario de dia especifico: el periodico de ese dia de la semana
				delDia = new ArrayList<>();
				for (HorarioEntity h : periodicos)
					if (h.getDiaSemana() == fecha.getDayOfWeek().getValue())
						delDia.add(new int[] { h.getHoraInicio(), h.getHoraFin() });
			}
			resultado.add(delDia);
		}
		return resultado;
	}

	/** La franja esta cubierta si queda entera dentro de alguno de los turnos */
	private static boolean cubre(List<int[]> turnosDelDia, FranjaTienda franja) {
		for (int[] t : turnosDelDia)
			if (t[0] <= franja.getInicio() && franja.getFin() <= t[1])
				return true;
		return false;
	}
}
