package giis.ips.log.ut;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import giis.ips.log.RegistroSesion;
import giis.ips.login.Rol;
import giis.ips.login.Sesion;

/**
 * Pruebas de la escritura del log de una sesion (HU 37117): un fichero por usuario y sesion que solo crece
 */
class TestRegistroSesion {

	@TempDir
	Path carpeta;

	private final Sesion ana = new Sesion(Rol.GERENTE, "ana", 3);
	private final LocalDateTime inicio = LocalDateTime.of(2026, 11, 29, 10, 2, 41);

	@Test
	void elFicheroSeLlamaComoElInicioDeLaSesionYVaEnLaCarpetaDelUsuario() {
		RegistroSesion r = new RegistroSesion(carpeta, ana, inicio);
		assertEquals(carpeta.resolve("ana").resolve("2026-11-29_10-02-41.log"), r.getFichero());
	}

	@Test
	void cadaAccionEsUnaLineaConFechaUsuarioRolAccionYDetalle() throws IOException {
		RegistroSesion r = new RegistroSesion(carpeta, ana, inicio);
		r.registrar(inicio, "Inicio de sesión", "cuenta ana");
		r.registrar(inicio.plusMinutes(5), "Alta de empleado", "Hugo Fernández");
		List<String> lineas = Files.readAllLines(r.getFichero());
		assertEquals(List.of("2026-11-29 10:02:41 | ana | Gerente | Inicio de sesión | cuenta ana",
				"2026-11-29 10:07:41 | ana | Gerente | Alta de empleado | Hugo Fernández"), lineas);
	}

	@Test
	void lasLineasAnterioresNuncaSeModifican() throws IOException {
		RegistroSesion r = new RegistroSesion(carpeta, ana, inicio);
		r.registrar(inicio, "Inicio de sesión", "cuenta ana");
		String antes = Files.readString(r.getFichero());
		r.registrar(inicio.plusSeconds(1), "Cierre de sesión", "");
		assertTrue(Files.readString(r.getFichero()).startsWith(antes));
	}

	@Test
	void unaSesionNuevaDelMismoUsuarioEsOtroFichero() {
		RegistroSesion a = new RegistroSesion(carpeta, ana, inicio);
		RegistroSesion b = new RegistroSesion(carpeta, ana, inicio.plusHours(1));
		assertTrue(!a.getFichero().equals(b.getFichero()));
	}

	@Test
	void unSeparadorOUnSaltoDeLineaEnElDetalleNoRompenElFormato() throws IOException {
		RegistroSesion r = new RegistroSesion(carpeta, ana, inicio);
		r.registrar(inicio, "Reservar instalación", "Pista 1 | 18:00\nsegunda línea");
		List<String> lineas = Files.readAllLines(r.getFichero());
		assertEquals(1, lineas.size());
		assertEquals(5, lineas.get(0).split(" \\| ", -1).length);
	}

	@Test
	void unDetalleVacioSeAdmite() throws IOException {
		RegistroSesion r = new RegistroSesion(carpeta, ana, inicio);
		r.registrar(inicio, "Cierre de sesión", null);
		assertEquals("2026-11-29 10:02:41 | ana | Gerente | Cierre de sesión | ", Files.readAllLines(r.getFichero()).get(0));
	}
}
