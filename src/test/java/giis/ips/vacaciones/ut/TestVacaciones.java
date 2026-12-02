package giis.ips.vacaciones.ut;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import giis.ips.util.ApplicationException;
import giis.ips.util.Database;
import giis.ips.vacaciones.VacacionesEntity;
import giis.ips.vacaciones.VacacionesModel;

/**
 * Pruebas de la HU 37118 (vacaciones de los empleados no deportivos): parten de los datos de ejemplo, donde Pedro
 * lleva 14 dias de 2026 (del 3 al 9 de agosto y del 21 al 27 de diciembre). Hoy es el 01/12/2026.
 */
class TestVacaciones {
	private static final LocalDate HOY = LocalDate.of(2026, 12, 1);

	private Database db = new Database();
	private VacacionesModel model;

	@BeforeEach
	void setUp() {
		db.createDatabase(false);
		db.loadDatabase();
		model = new VacacionesModel(HOY);
	}

	private int idDe(String dni) {
		return (Integer) db.executeQueryArray("select id from empleado where dni = ?", dni).get(0)[0];
	}

	private int pedro() {
		return idDe("88888888Y");
	}

	private int marcos() {
		return idDe("23456789D");
	}

	private VacacionesEntity periodo(int empleadoId, String inicio, String fin) {
		VacacionesEntity v = new VacacionesEntity();
		v.setEmpleadoId(empleadoId);
		v.setFechaInicio(inicio);
		v.setFechaFin(fin);
		return v;
	}

	private String error(VacacionesEntity v) {
		return assertThrows(ApplicationException.class, () -> model.registrar(v)).getMessage();
	}

	private int getVacaciones(int empleadoId) {
		return model.getVacaciones(empleadoId).size();
	}

	@Test
	void losDatosDeEjemploDejanAPedroConOchoDiasLibres() {
		assertEquals(2, getVacaciones(pedro()));
		assertEquals(14, model.diasUsados(pedro(), 2026));
		assertEquals(8, model.diasRestantes(pedro(), 2026));
		assertEquals(22, model.diasRestantes(marcos(), 2026));
	}

	@Test
	void registrarUnPeriodoValidoLoGuardaYDescuentaLosDias() {
		model.registrar(periodo(marcos(), "2026-12-07", "2026-12-11"));
		assertEquals(1, getVacaciones(marcos()));
		assertEquals(5, model.diasUsados(marcos(), 2026));
		assertEquals(17, model.diasRestantes(marcos(), 2026));
	}

	@Test
	void ambasFechasEstanIncluidas() {
		model.registrar(periodo(marcos(), "2026-12-07", "2026-12-07"));
		assertEquals(1, model.diasUsados(marcos(), 2026));
	}

	@Test
	void puedeEmpezarHoy() {
		model.registrar(periodo(marcos(), "2026-12-01", "2026-12-02"));
		assertEquals(1, getVacaciones(marcos()));
	}

	@Test
	void noPuedeEmpezarAntesDeHoy() {
		assertEquals("Las vacaciones no pueden empezar antes de hoy (01/12/2026)",
				error(periodo(marcos(), "2026-11-30", "2026-12-04")));
		assertEquals(0, getVacaciones(marcos()));
	}

	@Test
	void lasFechasSonObligatorias() {
		assertEquals("Hay que indicar la fecha de inicio", error(periodo(marcos(), "", "2026-12-04")));
		assertEquals("Hay que indicar la fecha de fin", error(periodo(marcos(), "2026-12-04", "")));
	}

	@Test
	void elFinNoPuedeSerAnteriorAlInicio() {
		assertEquals("La fecha de fin no puede ser anterior a la de inicio",
				error(periodo(marcos(), "2026-12-10", "2026-12-09")));
	}

	@Test
	void noPuedeSolaparseConOtrasVacacionesDelMismoEmpleado() {
		assertEquals("Se solapa con tus vacaciones del 21/12/2026 al 27/12/2026",
				error(periodo(pedro(), "2026-12-27", "2026-12-28")));
		assertEquals("Se solapa con tus vacaciones del 21/12/2026 al 27/12/2026",
				error(periodo(pedro(), "2026-12-15", "2026-12-21")));
		assertEquals("Se solapa con tus vacaciones del 21/12/2026 al 27/12/2026",
				error(periodo(pedro(), "2026-12-22", "2026-12-23"))); // dentro de otro
		assertEquals(2, getVacaciones(pedro()));
	}

	@Test
	void pegadasNoSeSolapan() {
		model.registrar(periodo(pedro(), "2026-12-28", "2026-12-28"));
		assertEquals(3, getVacaciones(pedro()));
	}

	@Test
	void elSolapeSoloSeMiraConLasVacacionesDelMismoEmpleado() {
		model.registrar(periodo(marcos(), "2026-12-21", "2026-12-27")); // las mismas fechas que Pedro
		assertEquals(1, getVacaciones(marcos()));
	}

	@Test
	void noSePuedePasarDeVeintidosDiasAlAnio() {
		assertEquals("Pides 14 días y solo te quedan 8 de los 22 de 2026",
				error(periodo(pedro(), "2026-12-07", "2026-12-20")));
		assertEquals(14, model.diasUsados(pedro(), 2026));
	}

	@Test
	void conExactamenteLosDiasQueQuedanSeRegistra() {
		model.registrar(periodo(pedro(), "2026-12-10", "2026-12-17")); // 8 dias
		assertEquals(0, model.diasRestantes(pedro(), 2026));
		assertEquals("Pides 1 día y solo te quedan 0 de los 22 de 2026",
				error(periodo(pedro(), "2026-12-28", "2026-12-28")));
	}

	@Test
	void unPeriodoQueCruzaDeAnioSeReparteEntreLosDos() {
		model.registrar(periodo(pedro(), "2026-12-28", "2027-01-03")); // 4 dias de 2026 y 3 de 2027
		assertEquals(18, model.diasUsados(pedro(), 2026));
		assertEquals(3, model.diasUsados(pedro(), 2027));
	}

	@Test
	void alCruzarDeAnioSeCompruebaCadaAnioPorSeparado() {
		model.registrar(periodo(marcos(), "2027-01-04", "2027-01-25")); // los 22 dias de 2027
		assertEquals("Pides 2 días y solo te quedan 0 de los 22 de 2027",
				error(periodo(marcos(), "2026-12-30", "2027-01-02")));
		assertEquals(1, getVacaciones(marcos()));
	}

	@Test
	void diasEnAnioDeUnPeriodo() {
		LocalDate ini = LocalDate.of(2026, 12, 28), fin = LocalDate.of(2027, 1, 3);
		assertEquals(4, VacacionesModel.diasEnAnio(ini, fin, 2026));
		assertEquals(3, VacacionesModel.diasEnAnio(ini, fin, 2027));
		assertEquals(0, VacacionesModel.diasEnAnio(ini, fin, 2028));
		assertEquals(7, VacacionesModel.dias(ini, fin));
	}

	@Test
	void soloLosNoDeportivosTienenVacaciones() {
		assertEquals("Solo los empleados no deportivos tienen vacaciones",
				error(periodo(idDe("22222222J"), "2026-12-07", "2026-12-11"))); // Luis, jugador
	}

	@Test
	void elEmpleadoDebeExistir() {
		assertEquals("No existe el empleado seleccionado", error(periodo(9999, "2026-12-07", "2026-12-11")));
	}

	@Test
	void elGerenteTambienPuedePonerseVacaciones() {
		model.registrar(periodo(idDe("11111111H"), "2026-12-07", "2026-12-11"));
		assertEquals(1, getVacaciones(idDe("11111111H")));
	}

	@Test
	void noSePuedeRegistrarSiHayUnaLaborProgramada() {
		db.executeUpdate("insert into instalacion(nombre) values ('Pista X')");
		int inst = (Integer) db.executeQueryArray("select max(id) from instalacion").get(0)[0];
		db.executeUpdate("insert into labor_jardineria(instalacionId, empleadoId, descripcion, fecha, horaInicio,"
				+ " horaFin) values (?, ?, 'Cesped', '2026-12-09', 420, 480)", inst, marcos());
		assertEquals("El 09/12/2026 tienes una labor programada (Cesped, 07:00). Pide al gerente que la cambie",
				error(periodo(marcos(), "2026-12-07", "2026-12-11")));
		assertEquals(0, getVacaciones(marcos()));
		model.registrar(periodo(marcos(), "2026-12-10", "2026-12-11")); // sin la labor, bien
	}

	@Test
	void noSePuedeRegistrarSiHayUnHorarioDeDiaEspecifico() {
		db.executeUpdate("insert into horario_especifico(empleadoId, fecha, horaInicio, horaFin)"
				+ " values (?, '2026-12-09', 420, 480)", marcos());
		assertEquals("El 09/12/2026 tienes un horario de día específico. Pide al gerente que lo quite",
				error(periodo(marcos(), "2026-12-07", "2026-12-11")));
	}

	@Test
	void estaDeVacacionesEnLosDiasDelPeriodoIncluidosLosExtremos() {
		assertFalse(model.estaDeVacaciones(pedro(), LocalDate.of(2026, 12, 20)));
		assertTrue(model.estaDeVacaciones(pedro(), LocalDate.of(2026, 12, 21)));
		assertTrue(model.estaDeVacaciones(pedro(), LocalDate.of(2026, 12, 27)));
		assertFalse(model.estaDeVacaciones(pedro(), LocalDate.of(2026, 12, 28)));
		assertFalse(model.estaDeVacaciones(marcos(), LocalDate.of(2026, 12, 21)));
	}

	@Test
	void diasDeVacacionesDeUnaSemana() {
		assertEquals(java.util.Set.of(1, 2, 3, 4, 5, 6, 7),
				model.diasDeVacaciones(pedro(), LocalDate.of(2026, 12, 21)));
		assertEquals(java.util.Set.of(1, 2, 3, 4, 5, 6, 7),
				model.diasDeVacaciones(pedro(), LocalDate.of(2026, 8, 3)));
		model.registrar(periodo(marcos(), "2026-12-09", "2026-12-11")); // miercoles a viernes
		assertEquals(java.util.Set.of(3, 4, 5), model.diasDeVacaciones(marcos(), LocalDate.of(2026, 12, 7)));
		assertTrue(model.diasDeVacaciones(pedro(), LocalDate.of(2026, 12, 14)).isEmpty());
	}

	@Test
	void eliminarUnEmpleadoBorraSusVacaciones() {
		int id = pedro();
		new giis.ips.empleados.GestionEmpleadosModel().eliminarEmpleado(id);
		assertEquals(0, getVacaciones(id));
	}
}
