package giis.ips.vacaciones.ut;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import giis.ips.alertas.AlertaCobertura;
import giis.ips.alertas.AlertasCoberturaModel;
import giis.ips.empleados.HorarioEntity;
import giis.ips.empleados.HorarioEspecificoEntity;
import giis.ips.empleados.HorarioModel;
import giis.ips.jardineria.JardineriaModel;
import giis.ips.jardineria.LaborJardineriaEntity;
import giis.ips.util.ApplicationException;
import giis.ips.util.Database;

/**
 * Efecto de las vacaciones (HU 37118) en el horario semanal, en los horarios de dia especifico, en las labores de
 * jardineria y en las alertas de cobertura. Pedro esta de vacaciones del 21 al 27 de diciembre de 2026 (lunes a
 * domingo) y del 3 al 9 de agosto; su horario periodico es de lunes a sabado de 7:00 a 13:00.
 */
class TestVacacionesEnOtrasHU {
	private static final LocalDate LUNES_VACACIONES = LocalDate.of(2026, 12, 21);
	private static final LocalDate LUNES_SIN_VACACIONES = LocalDate.of(2026, 12, 14);

	private Database db = new Database();
	private HorarioModel horarios;

	@BeforeEach
	void setUp() {
		db.createDatabase(false);
		db.loadDatabase();
		horarios = new HorarioModel();
	}

	private int idDe(String dni) {
		return (Integer) db.executeQueryArray("select id from empleado where dni = ?", dni).get(0)[0];
	}

	private int pedro() {
		return idDe("88888888Y");
	}

	@Test
	void elHorarioSemanalNoTieneTurnosEnLosDiasDeVacaciones() {
		assertTrue(horarios.getHorarioSemana(pedro(), LUNES_VACACIONES).isEmpty());
		assertEquals(Set.of(1, 2, 3, 4, 5, 6, 7), horarios.getDiasDeVacaciones(pedro(), LUNES_VACACIONES));
	}

	@Test
	void unaSemanaSinVacacionesConservaSuHorarioPeriodico() {
		assertEquals(6, horarios.getHorarioSemana(pedro(), LUNES_SIN_VACACIONES).size());
		assertTrue(horarios.getDiasDeVacaciones(pedro(), LUNES_SIN_VACACIONES).isEmpty());
	}

	@Test
	void soloLosDiasDeVacacionesPierdenSusTurnos() {
		int marcos = idDe("23456789D"); // lunes a viernes de 12:00 a 20:00
		db.executeUpdate("insert into vacaciones(empleadoId, fechaInicio, fechaFin) values (?, '2026-12-16', '2026-12-17')",
				marcos); // miercoles y jueves
		List<HorarioEntity> semana = horarios.getHorarioSemana(marcos, LUNES_SIN_VACACIONES);
		assertEquals(3, semana.size());
		assertFalse(semana.stream().anyMatch(h -> h.getDiaSemana() == 3 || h.getDiaSemana() == 4));
		assertEquals(Set.of(3, 4), horarios.getDiasDeVacaciones(marcos, LUNES_SIN_VACACIONES));
	}

	@Test
	void lasVacacionesNoBorranElHorarioPeriodico() {
		assertEquals(6, horarios.getHorarios(pedro()).size());
	}

	@Test
	void unDiaDeVacacionesNoCuentaParaLas40HorasDeLaSemana() {
		int marcos = idDe("23456789D"); // 40 h exactas: no cabe nada mas esa semana
		HorarioEspecificoEntity sabado = new HorarioEspecificoEntity();
		sabado.setEmpleadoId(marcos);
		sabado.setFecha("2026-12-19");
		sabado.setHoraInicio(600);
		sabado.setHoraFin(660);
		assertThrows(ApplicationException.class, () -> horarios.anyadirTurnoEspecifico(sabado));
		db.executeUpdate("insert into vacaciones(empleadoId, fechaInicio, fechaFin) values (?, '2026-12-14', '2026-12-14')",
				marcos); // el lunes de esa semana de vacaciones libera 8 h
		horarios.anyadirTurnoEspecifico(sabado);
	}

	@Test
	void noSePuedeAnyadirUnHorarioEspecificoEnUnDiaDeVacaciones() {
		HorarioEspecificoEntity turno = new HorarioEspecificoEntity();
		turno.setEmpleadoId(pedro());
		turno.setFecha("2026-12-23");
		turno.setHoraInicio(420);
		turno.setHoraFin(480);
		ApplicationException ex = assertThrows(ApplicationException.class, () -> horarios.anyadirTurnoEspecifico(turno));
		assertEquals("El empleado está de vacaciones ese día: no se le puede añadir un horario específico",
				ex.getMessage());
	}

	@Test
	void noSePuedeProgramarUnaLaborAUnJardineroDeVacaciones() {
		int instalacion = (Integer) db.executeQueryArray("select min(id) from instalacion").get(0)[0];
		LaborJardineriaEntity labor = new LaborJardineriaEntity();
		labor.setInstalacionId(instalacion);
		labor.setEmpleadoId(pedro());
		labor.setDescripcion("Cesped");
		labor.setFecha("2026-12-23");
		labor.setHoraInicio(420);
		labor.setHoraFin(480);
		JardineriaModel jardineria = new JardineriaModel(LocalDate.of(2026, 12, 1));
		ApplicationException ex = assertThrows(ApplicationException.class, () -> jardineria.programar(labor));
		assertEquals("Pedro Sanz está de vacaciones ese día: no se le puede programar una labor", ex.getMessage());
		labor.setFecha("2026-12-14"); // una semana antes si se puede
		jardineria.programar(labor);
	}

	@Test
	void unEmpleadoDeTiendaDeVacacionesNoCuentaEnLasAlertas() {
		// Lucia es la unica de la tienda y trabaja los jueves de 10:00 a 14:00 (jueves 17/12/2026): alerta de 1 empleado
		AlertasCoberturaModel alertas = new AlertasCoberturaModel();
		LocalDate hoy = LocalDate.of(2026, 12, 16); // el primer dia futuro es el jueves 17
		AlertaCobertura sinVacaciones = alertas.getAlertas(hoy, 1).get(0);
		assertEquals(1, sinVacaciones.getEmpleados());
		db.executeUpdate("insert into vacaciones(empleadoId, fechaInicio, fechaFin) values (?, '2026-12-17', '2026-12-17')",
				idDe("77777777B"));
		assertEquals(0, alertas.getAlertas(hoy, 1).get(0).getEmpleados());
	}
}
