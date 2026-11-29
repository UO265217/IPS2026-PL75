package giis.ips.log.ut;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import giis.ips.log.LineaLog;
import giis.ips.log.LogModel;
import giis.ips.log.RegistroAcciones;
import giis.ips.log.SesionLog;
import giis.ips.login.Rol;
import giis.ips.login.Sesion;

/**
 * Pruebas del registro de acciones de la sesion abierta (HU 37117): inicio, acciones y cierre
 */
class TestRegistroAcciones {

	@TempDir
	Path carpeta;

	@AfterEach
	void cerrar() {
		RegistroAcciones.cerrar();
	}

	@Test
	void sinSesionAbiertaNoSeEscribeNada() {
		RegistroAcciones.registrar("Alta de empleado", "x");
		assertTrue(new LogModel(carpeta).usuarios().isEmpty());
	}

	@Test
	void unaSesionVaDelInicioAlCierrePasandoPorSusAcciones() {
		RegistroAcciones.iniciar(new Sesion(Rol.GERENTE, "ana", 3), carpeta);
		RegistroAcciones.registrar("Alta de empleado", "Hugo Fernández");
		RegistroAcciones.cerrar();

		LogModel model = new LogModel(carpeta);
		List<SesionLog> sesiones = model.sesiones("ana");
		assertEquals(1, sesiones.size());
		assertFalse(sesiones.get(0).isEnCurso());
		List<LineaLog> lineas = model.lineas("ana", sesiones.get(0).getNombre());
		assertEquals(3, lineas.size());
		assertEquals("Cierre de sesión", lineas.get(0).getAccion());
		assertEquals("Alta de empleado", lineas.get(1).getAccion());
		assertEquals("cuenta ana", lineas.get(2).getDetalle());
	}

	@Test
	void cerrarDosVecesNoDuplicaElCierre() {
		RegistroAcciones.iniciar(new Sesion(Rol.GERENTE, "ana", 3), carpeta);
		RegistroAcciones.cerrar();
		RegistroAcciones.cerrar();
		LogModel model = new LogModel(carpeta);
		assertEquals(2, model.lineas("ana", model.sesiones("ana").get(0).getNombre()).size());
	}

	@Test
	void unaSesionSinCerrarEstaEnCurso() {
		RegistroAcciones.iniciar(new Sesion(Rol.ENTRENADOR, "marta", 2), carpeta);
		assertTrue(new LogModel(carpeta).sesiones("marta").get(0).isEnCurso());
	}
}
