package giis.ips.entrenamientos.ut;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.stream.Collectors;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import giis.ips.entrenamientos.EntrenamientoModel;
import giis.ips.entrenamientos.EquipoEntity;
import giis.ips.login.Rol;
import giis.ips.login.Sesion;
import giis.ips.util.ApplicationException;
import giis.ips.util.Database;

/**
 * Pruebas de la regla "cada equipo tiene un entrenador y un entrenador solo asigna entrenamientos a su equipo"
 * (HU 36124 con los roles de la HU 37116)
 */
class TestEntrenadorDeEquipo {

	private Database db = new Database();
	private EntrenamientoModel model;

	@BeforeEach
	void setUp() {
		db.createDatabase(false);
		db.loadDatabase();
		model = new EntrenamientoModel();
	}

	private int idEmpleado(String nombre) {
		return (Integer) db.executeQueryArray("select id from empleado where nombre = ?", nombre).get(0)[0];
	}

	private int idEquipo(String nombre) {
		return (Integer) db.executeQueryArray("select id from equipo where nombre = ?", nombre).get(0)[0];
	}

	private Sesion marta() {
		return new Sesion(Rol.ENTRENADOR, "marta", idEmpleado("Marta"));
	}

	private Sesion gerente() {
		return new Sesion(Rol.GERENTE, "ana", idEmpleado("Ana"));
	}

	private static List<String> nombres(List<EquipoEntity> equipos) {
		return equipos.stream().map(EquipoEntity::getNombre).collect(Collectors.toList());
	}

	@Test
	void cadaEquipoDeLosDatosDeEjemploTieneSuEntrenador() {
		assertEquals(idEmpleado("Marta"),
				db.executeQueryArray("select entrenadorId from equipo where nombre = 'Primer equipo'").get(0)[0]);
		assertEquals(idEmpleado("Raúl"),
				db.executeQueryArray("select entrenadorId from equipo where nombre = 'Juvenil A'").get(0)[0]);
	}

	@Test
	void unEntrenadorNoPuedeEntrenarADosEquipos() {
		assertThrows(RuntimeException.class, () -> db.executeUpdate(
				"update equipo set entrenadorId = ? where nombre = 'Juvenil A'", idEmpleado("Marta")));
	}

	@Test
	void elEntrenadorSoloVeSuEquipo() {
		assertEquals(List.of("Primer equipo"), nombres(model.getEquipos(marta())));
	}

	@Test
	void elGerenteVeTodosLosEquipos() {
		assertEquals(List.of("Juvenil A", "Primer equipo"), nombres(model.getEquipos(gerente())));
	}

	@Test
	void unEntrenadorSinEquipoNoVeNinguno() {
		db.executeUpdate("update equipo set entrenadorId = null where nombre = 'Primer equipo'");
		assertTrue(model.getEquipos(marta()).isEmpty());
	}

	@Test
	void elEntrenadorPuedeAsignarASuEquipo() {
		model.exigirEquipoPropio(marta(), idEquipo("Primer equipo"));
	}

	@Test
	void elEntrenadorNoPuedeAsignarAOtroEquipo() {
		ApplicationException ex = assertThrows(ApplicationException.class,
				() -> model.exigirEquipoPropio(marta(), idEquipo("Juvenil A")));
		assertEquals("Solo puedes asignar entrenamientos a tu equipo", ex.getMessage());
	}

	@Test
	void elGerentePuedeAsignarACualquierEquipo() {
		model.exigirEquipoPropio(gerente(), idEquipo("Primer equipo"));
		model.exigirEquipoPropio(gerente(), idEquipo("Juvenil A"));
	}

	@Test
	void alEliminarAlEntrenadorSuEquipoSeQuedaSinEntrenador() {
		new giis.ips.empleados.GestionEmpleadosModel().eliminarEmpleado(idEmpleado("Marta"));
		assertEquals(null,
				db.executeQueryArray("select entrenadorId from equipo where nombre = 'Primer equipo'").get(0)[0]);
		assertEquals(2, db.executeQueryArray("select id from equipo").size());
	}
}
