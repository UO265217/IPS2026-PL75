package giis.ips.login.ut;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import giis.ips.empleados.Posicion;
import giis.ips.login.Rol;

/**
 * Pruebas de los roles de la HU 37116: cada posicion de empleado es un rol
 */
class TestRol {

	@Test
	void cadaPosicionTieneSuRol() {
		for (Posicion p : Posicion.values())
			assertEquals(p, Rol.deEmpleado(p.name()).getPosicion());
	}

	@Test
	void todoRolEsDeUnaPosicion() {
		for (Rol r : Rol.values())
			assertTrue(r.getPosicion() != null, r.name());
	}

	@Test
	void posicionDesconocidaNoTieneRol() {
		assertEquals(null, Rol.deEmpleado("INEXISTENTE"));
		assertEquals(null, Rol.deEmpleado(null));
	}
}
