package giis.ips.log.ut;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import giis.ips.log.LineaLog;
import giis.ips.log.LogModel;
import giis.ips.log.RegistroSesion;
import giis.ips.log.SesionLog;
import giis.ips.login.Rol;
import giis.ips.login.Sesion;
import giis.ips.util.ApplicationException;

/**
 * Pruebas de la consulta del log por el gerente (HU 37117): usuarios, sesiones (la mas reciente primero) y
 * lineas de una sesion (la mas reciente primero)
 */
class TestLogModel {

	@TempDir
	Path carpeta;

	private LogModel model;
	private final LocalDateTime t = LocalDateTime.of(2026, 11, 27, 9, 30, 12);

	@BeforeEach
	void preparar() {
		model = new LogModel(carpeta);
		Sesion marta = new Sesion(Rol.ENTRENADOR, "marta", 2);
		RegistroSesion s1 = new RegistroSesion(carpeta, marta, t);
		s1.registrar(t, "Inicio de sesión", "cuenta marta");
		s1.registrar(t.plusMinutes(15), "Asignar entrenamiento", "Pista 2");
		s1.registrar(t.plusMinutes(22), "Cierre de sesión", "");
		RegistroSesion s2 = new RegistroSesion(carpeta, marta, t.plusDays(2));
		s2.registrar(t.plusDays(2), "Inicio de sesión", "cuenta marta");
		Sesion ana = new Sesion(Rol.GERENTE, "ana", 3);
		new RegistroSesion(carpeta, ana, t).registrar(t, "Inicio de sesión", "cuenta ana");
	}

	@Test
	void sinCarpetaDeLogsNoHayNada() {
		LogModel vacio = new LogModel(carpeta.resolve("no-existe"));
		assertTrue(vacio.usuarios().isEmpty());
		assertTrue(vacio.sesiones("ana").isEmpty());
	}

	@Test
	void losUsuariosSalenOrdenados() {
		assertEquals(List.of("ana", "marta"), model.usuarios());
	}

	@Test
	void lasSesionesSalenDeLaMasRecienteALaMasAntigua() {
		List<SesionLog> sesiones = model.sesiones("marta");
		assertEquals(List.of("2026-11-29_09-30-12", "2026-11-27_09-30-12"),
				sesiones.stream().map(SesionLog::getNombre).collect(java.util.stream.Collectors.toList()));
	}

	@Test
	void unaSesionSinCierreEstaEnCurso() {
		List<SesionLog> sesiones = model.sesiones("marta");
		assertTrue(sesiones.get(0).isEnCurso());
		assertFalse(sesiones.get(1).isEnCurso());
	}

	@Test
	void lasLineasSalenDeLaMasRecienteALaMasAntigua() {
		List<LineaLog> lineas = model.lineas("marta", "2026-11-27_09-30-12");
		assertEquals(3, lineas.size());
		assertEquals("Cierre de sesión", lineas.get(0).getAccion());
		assertEquals("Asignar entrenamiento", lineas.get(1).getAccion());
		assertEquals("Inicio de sesión", lineas.get(2).getAccion());
	}

	@Test
	void unaLineaSeDescomponeEnSusCampos() {
		LineaLog l = model.lineas("marta", "2026-11-27_09-30-12").get(1);
		assertEquals("2026-11-27 09:45:12", l.getFechaHora());
		assertEquals("09:45:12", l.getHora());
		assertEquals("marta", l.getUsuario());
		assertEquals("Entrenador", l.getRol());
		assertEquals("Pista 2", l.getDetalle());
	}

	@Test
	void unaSesionQueNoExisteDaAviso() {
		ApplicationException ex = assertThrows(ApplicationException.class, () -> model.lineas("marta", "1999-01-01_00-00-00"));
		assertEquals("No existe esa sesión del log", ex.getMessage());
	}

	@Test
	void noSePuedeSalirDeLaCarpetaDeLogs() {
		assertThrows(ApplicationException.class, () -> model.lineas("../marta", "2026-11-27_09-30-12"));
		assertThrows(ApplicationException.class, () -> model.lineas("marta", "../../pom"));
		assertThrows(ApplicationException.class, () -> model.sesiones(".."));
	}
}
