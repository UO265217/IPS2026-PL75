package giis.ips.vacaciones;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import giis.ips.empleados.EmpleadoEntity;
import giis.ips.empleados.TipoEmpleado;
import giis.ips.util.ApplicationException;
import giis.ips.util.Database;

/**
 * Acceso a datos y reglas de negocio de las vacaciones de los empleados no deportivos (HU 37118).
 * Un periodo no puede empezar antes de hoy, no puede solaparse con otros del mismo empleado, no puede dejar
 * al empleado con mas de {@value #DIAS_ANUALES} dias de vacaciones en un año (se cuentan los dias naturales de cada
 * año; un periodo que cruza de año se reparte) y no puede tapar una labor ni un horario de dia especifico ya
 * programados.
 */
public class VacacionesModel {
	public static final int DIAS_ANUALES = 22;
	private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

	private Database db = new Database();
	private final LocalDate hoy;

	public VacacionesModel() {
		this(LocalDate.now());
	}

	/** Con la fecha de hoy indicada, para poder probar sin depender del dia en que se ejecuta */
	public VacacionesModel(LocalDate hoy) {
		this.hoy = hoy;
	}

	/** Empleados no deportivos, ordenados por apellido y nombre */
	public List<EmpleadoEntity> getEmpleadosNoDeportivos() {
		return db.executeQueryPojo(EmpleadoEntity.class,
				"select id, nombre, apellido, dni, telefono, fechaNacimiento, tipo, posicion, salarioAnual"
						+ " from empleado where tipo = ? order by apellido, nombre",
				TipoEmpleado.NO_DEPORTIVO.name());
	}

	/** Periodos del empleado, ordenados por fecha de inicio */
	public List<VacacionesEntity> getVacaciones(int empleadoId) {
		return db.executeQueryPojo(VacacionesEntity.class,
				"select id, empleadoId, fechaInicio, fechaFin from vacaciones where empleadoId = ?"
						+ " order by fechaInicio",
				empleadoId);
	}

	/** Dias de vacaciones del empleado que caen en el año (incluye los ya disfrutados) */
	public int diasUsados(int empleadoId, int anio) {
		int dias = 0;
		for (VacacionesEntity v : getVacaciones(empleadoId))
			dias += diasEnAnio(LocalDate.parse(v.getFechaInicio()), LocalDate.parse(v.getFechaFin()), anio);
		return dias;
	}

	/** Dias de vacaciones que le quedan al empleado en el año */
	public int diasRestantes(int empleadoId, int anio) {
		return DIAS_ANUALES - diasUsados(empleadoId, anio);
	}

	/** Si el empleado esta de vacaciones en la fecha */
	public boolean estaDeVacaciones(int empleadoId, LocalDate fecha) {
		return contiene(getVacaciones(empleadoId), fecha);
	}

	/** Dias (1 = lunes ... 7 = domingo) de la semana del lunes indicado en los que el empleado esta de vacaciones */
	public Set<Integer> diasDeVacaciones(int empleadoId, LocalDate lunes) {
		List<VacacionesEntity> vacaciones = getVacaciones(empleadoId);
		Set<Integer> dias = new HashSet<>();
		for (int d = 0; d < 7; d++)
			if (contiene(vacaciones, lunes.plusDays(d)))
				dias.add(d + 1);
		return dias;
	}

	/** Si alguno de los periodos incluye la fecha */
	public static boolean contiene(List<VacacionesEntity> vacaciones, LocalDate fecha) {
		for (VacacionesEntity v : vacaciones)
			if (!fecha.isBefore(LocalDate.parse(v.getFechaInicio())) && !fecha.isAfter(LocalDate.parse(v.getFechaFin())))
				return true;
		return false;
	}

	/** Dias naturales de un periodo, ambos extremos incluidos */
	public static int dias(LocalDate inicio, LocalDate fin) {
		return (int) ChronoUnit.DAYS.between(inicio, fin) + 1;
	}

	/** Dias del periodo que caen en el año indicado */
	public static int diasEnAnio(LocalDate inicio, LocalDate fin, int anio) {
		LocalDate desde = inicio.isBefore(LocalDate.of(anio, 1, 1)) ? LocalDate.of(anio, 1, 1) : inicio;
		LocalDate hasta = fin.isAfter(LocalDate.of(anio, 12, 31)) ? LocalDate.of(anio, 12, 31) : fin;
		return desde.isAfter(hasta) ? 0 : dias(desde, hasta);
	}

	/**
	 * Registra el periodo de vacaciones tras comprobar las reglas de negocio. Si no se cumple alguna lanza una
	 * excepcion y no se guarda nada.
	 */
	public void registrar(VacacionesEntity vacaciones) {
		validateCondition(esNoDeportivo(vacaciones.getEmpleadoId()), "Solo los empleados no deportivos tienen vacaciones");
		validateCondition(vacaciones.getFechaInicio() != null && !vacaciones.getFechaInicio().isEmpty(),
				"Hay que indicar la fecha de inicio");
		validateCondition(vacaciones.getFechaFin() != null && !vacaciones.getFechaFin().isEmpty(),
				"Hay que indicar la fecha de fin");
		LocalDate inicio = LocalDate.parse(vacaciones.getFechaInicio());
		LocalDate fin = LocalDate.parse(vacaciones.getFechaFin());
		validateCondition(!fin.isBefore(inicio), "La fecha de fin no puede ser anterior a la de inicio");
		validateCondition(!inicio.isBefore(hoy),
				"Las vacaciones no pueden empezar antes de hoy (" + hoy.format(FECHA) + ")");

		int empleadoId = vacaciones.getEmpleadoId();
		for (VacacionesEntity v : getVacaciones(empleadoId)) {
			LocalDate vi = LocalDate.parse(v.getFechaInicio());
			LocalDate vf = LocalDate.parse(v.getFechaFin());
			validateCondition(fin.isBefore(vi) || inicio.isAfter(vf), "Se solapa con tus vacaciones del "
					+ vi.format(FECHA) + " al " + vf.format(FECHA));
		}
		for (int anio = inicio.getYear(); anio <= fin.getYear(); anio++) {
			int pides = diasEnAnio(inicio, fin, anio);
			int quedan = diasRestantes(empleadoId, anio);
			validateCondition(pides <= quedan, "Pides " + pides + " " + (pides == 1 ? "día" : "días") + " y solo te quedan "
					+ Math.max(quedan, 0) + " de los " + DIAS_ANUALES + " de " + anio);
		}
		comprobarQueNoChoca(empleadoId, inicio, fin);

		db.executeUpdate("insert into vacaciones(empleadoId, fechaInicio, fechaFin) values (?, ?, ?)", empleadoId,
				vacaciones.getFechaInicio(), vacaciones.getFechaFin());
	}

	/** Las vacaciones no pueden tapar una labor ni un horario de dia especifico ya programados */
	private void comprobarQueNoChoca(int empleadoId, LocalDate inicio, LocalDate fin) {
		List<Object[]> labores = db.executeQueryArray("select fecha, descripcion, horaInicio from labor_jardineria"
				+ " where empleadoId = ? and fecha between ? and ? order by fecha, horaInicio", empleadoId,
				inicio.toString(), fin.toString());
		List<Object[]> especificos = db.executeQueryArray("select fecha from horario_especifico"
				+ " where empleadoId = ? and fecha between ? and ? order by fecha", empleadoId, inicio.toString(),
				fin.toString());
		LocalDate fechaLabor = labores.isEmpty() ? null : LocalDate.parse((String) labores.get(0)[0]);
		LocalDate fechaEspecifico = especificos.isEmpty() ? null : LocalDate.parse((String) especificos.get(0)[0]);
		if (fechaLabor != null && (fechaEspecifico == null || !fechaEspecifico.isBefore(fechaLabor))) {
			int minutos = ((Number) labores.get(0)[2]).intValue();
			throw new ApplicationException("El " + fechaLabor.format(FECHA) + " tienes una labor programada ("
					+ labores.get(0)[1] + ", " + String.format("%02d:%02d", minutos / 60, minutos % 60)
					+ "). Pide al gerente que la cambie");
		}
		if (fechaEspecifico != null)
			throw new ApplicationException("El " + fechaEspecifico.format(FECHA)
					+ " tienes un horario de día específico. Pide al gerente que lo quite");
	}

	private boolean esNoDeportivo(int empleadoId) {
		List<EmpleadoEntity> empleados = db.executeQueryPojo(EmpleadoEntity.class,
				"select id, tipo from empleado where id = ?", empleadoId);
		validateCondition(!empleados.isEmpty(), "No existe el empleado seleccionado");
		return TipoEmpleado.NO_DEPORTIVO.name().equals(empleados.get(0).getTipo());
	}

	private void validateCondition(boolean condition, String message) {
		if (!condition)
			throw new ApplicationException(message);
	}
}
