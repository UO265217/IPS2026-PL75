package giis.ips.alertas.ut;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import giis.ips.alertas.AlertaCobertura;
import giis.ips.alertas.AlertasCoberturaModel;
import giis.ips.alertas.FranjaTienda;
import giis.ips.util.ApplicationException;
import giis.ips.util.Database;

/**
 * Pruebas de la HU 37119 (alertas de cobertura de la tienda). Parten de una base de datos vacia y cada prueba
 * crea los empleados y horarios que necesita. Hoy es el lunes 02/11/2026, asi que el primer dia futuro es el martes 03.
 */
class TestAlertasCobertura {
	private static final LocalDate HOY = LocalDate.of(2026, 11, 2);
	private static final int MARTES = 2;
	private static final int H10 = 10 * 60, H14 = 14 * 60, H17 = 17 * 60, H20 = 20 * 60;

	private Database db = new Database();
	private AlertasCoberturaModel model;
	private int siguienteDni = 10000000;

	@BeforeEach
	void setUp() {
		db.createDatabase(false);
		model = new AlertasCoberturaModel();
	}

	private int empleado(String tipo, String posicion) {
		db.executeUpdate("insert into empleado(nombre, apellido, dni, telefono, fechaNacimiento, tipo, posicion,"
				+ " salarioAnual) values ('N', 'A', ?, '600000000', '1990-01-01', ?, ?, 20000)",
				(siguienteDni++) + "A", tipo, posicion);
		return (Integer) db.executeQueryArray("select max(id) from empleado").get(0)[0];
	}

	private int dependiente() {
		return empleado("NO_DEPORTIVO", "EMPLEADO_TIENDA");
	}

	private void turno(int empleadoId, int dia, int inicio, int fin) {
		db.executeUpdate("insert into horario(empleadoId, diaSemana, horaInicio, horaFin) values (?, ?, ?, ?)",
				empleadoId, dia, inicio, fin);
	}

	private void turnoEspecifico(int empleadoId, String fecha, int inicio, int fin) {
		db.executeUpdate("insert into horario_especifico(empleadoId, fecha, horaInicio, horaFin) values (?, ?, ?, ?)",
				empleadoId, fecha, inicio, fin);
	}

	/** Alertas de un solo dia (el siguiente a hoy) resumidas como "franja:empleados" */
	private String primerDia() {
		StringBuilder sb = new StringBuilder();
		for (AlertaCobertura a : model.getAlertas(HOY, 1))
			sb.append(a.getFranja().getEtiqueta()).append(":").append(a.getEmpleados()).append(" ");
		return sb.toString().trim();
	}

	@Test
	void dosEmpleadosEnLasDosFranjasNoGeneranAlerta() {
		int a = dependiente(), b = dependiente();
		for (int e : new int[] { a, b }) {
			turno(e, MARTES, H10, H14);
			turno(e, MARTES, H17, H20);
		}
		assertEquals("", primerDia());
	}

	@Test
	void conUnSoloEmpleadoHayAlertaEnLasDosFranjas() {
		int a = dependiente();
		turno(a, MARTES, H10, H14);
		turno(a, MARTES, H17, H20);
		assertEquals("10:00-14:00:1 17:00-20:00:1", primerDia());
	}

	@Test
	void sinNingunEmpleadoDeTiendaLaAlertaIndicaCero() {
		empleado("NO_DEPORTIVO", "JARDINERIA"); // no es de la tienda
		assertEquals("10:00-14:00:0 17:00-20:00:0", primerDia());
	}

	@Test
	void cuentanElEncargadoYElEmpleadoDeTienda() {
		int encargado = empleado("NO_DEPORTIVO", "ENCARGADO_TIENDA"), dependiente = dependiente();
		turno(encargado, MARTES, H10, H14);
		turno(dependiente, MARTES, H10, H14);
		assertEquals("17:00-20:00:0", primerDia());
	}

	@Test
	void otrosEmpleadosNoContanAunqueTrabajenEnEsaFranja() {
		int a = dependiente(), jardinero = empleado("NO_DEPORTIVO", "JARDINERIA");
		turno(a, MARTES, H10, H14);
		turno(jardinero, MARTES, H10, H14);
		assertEquals("10:00-14:00:1 17:00-20:00:0", primerDia());
	}

	@Test
	void unTurnoQueNoCubreLaFranjaEnteraNoCuenta() {
		int a = dependiente(), b = dependiente();
		turno(a, MARTES, H10, H14);
		turno(b, MARTES, H10, H14 - 1); // acaba un minuto antes
		assertEquals("10:00-14:00:1 17:00-20:00:0", primerDia());
	}

	@Test
	void unTurnoMasLargoQueLaFranjaSiCuenta() {
		int a = dependiente(), b = dependiente();
		turno(a, MARTES, 9 * 60, 15 * 60);
		turno(b, MARTES, H10, H14);
		assertEquals("17:00-20:00:0", primerDia());
	}

	@Test
	void unaFranjaPartidaEnDosTurnosNoCuenta() {
		int a = dependiente(), b = dependiente();
		turno(a, MARTES, H10, 12 * 60);
		turno(a, MARTES, 12 * 60, H14);
		turno(b, MARTES, H10, H14);
		assertEquals("10:00-14:00:1 17:00-20:00:0", primerDia());
	}

	@Test
	void elHorarioDeDiaEspecificoSustituyeAlPeriodico() {
		int a = dependiente(), b = dependiente();
		for (int e : new int[] { a, b }) {
			turno(e, MARTES, H10, H14);
			turno(e, MARTES, H17, H20);
		}
		turnoEspecifico(b, "2026-11-03", H17, H20); // ese martes b solo trabaja por la tarde
		assertEquals("10:00-14:00:1", primerDia());
	}

	@Test
	void elDiaEspecificoPuedeAnyadirTrabajoQueElPeriodicoNoTenia() {
		int a = dependiente(), b = dependiente();
		turno(a, MARTES, H10, H14);
		turnoEspecifico(b, "2026-11-03", H10, H14);
		assertEquals("17:00-20:00:0", primerDia());
	}

	@Test
	void soloSeMiranLosDiasFuturos() {
		dependiente(); // sin horario: todos los dias hay alerta
		List<AlertaCobertura> alertas = model.getAlertas(HOY, 3);
		assertEquals(6, alertas.size());
		assertEquals(LocalDate.of(2026, 11, 3), alertas.get(0).getFecha()); // no incluye hoy
		assertEquals(LocalDate.of(2026, 11, 5), alertas.get(5).getFecha());
	}

	@Test
	void lasAlertasSalenOrdenadasPorFechaYFranja() {
		dependiente();
		List<AlertaCobertura> alertas = model.getAlertas(HOY, 2);
		assertEquals(FranjaTienda.MANANA, alertas.get(0).getFranja());
		assertEquals(FranjaTienda.TARDE, alertas.get(1).getFranja());
		assertEquals(LocalDate.of(2026, 11, 4), alertas.get(2).getFecha());
	}

	@Test
	void cadaDiaUsaSuPropioDiaDeLaSemana() {
		int a = dependiente(), b = dependiente();
		for (int e : new int[] { a, b })
			turno(e, 3, H10, H14); // solo los miercoles por la manana
		List<AlertaCobertura> alertas = model.getAlertas(HOY, 2); // martes y miercoles
		assertEquals(3, alertas.size()); // martes: dos franjas; miercoles: solo la tarde
		assertEquals(LocalDate.of(2026, 11, 4), alertas.get(2).getFecha());
		assertEquals(FranjaTienda.TARDE, alertas.get(2).getFranja());
	}

	@Test
	void sinAlertasLaListaVacia() {
		int a = dependiente(), b = dependiente();
		for (int dia = 1; dia <= 7; dia++)
			for (int e : new int[] { a, b }) {
				turno(e, dia, H10, H14);
				turno(e, dia, H17, H20);
			}
		assertTrue(model.getAlertas(HOY).isEmpty());
	}

	@Test
	void porDefectoSeRevisanLosProximosCatorceDias() {
		dependiente();
		assertEquals(14 * 2, model.getAlertas(HOY).size());
	}

	@Test
	void hayQueRevisarAlMenosUnDia() {
		assertThrows(ApplicationException.class, () -> model.getAlertas(HOY, 0));
	}

	@Test
	void conLosDatosDeEjemploHayAlertasPorqueSoloHayUnEmpleadoDeTienda() {
		db.loadDatabase();
		assertEquals(14 * 2, model.getAlertas(HOY).size()); // con uno solo ninguna franja llega a 2
	}
}
