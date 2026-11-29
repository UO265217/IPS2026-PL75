package giis.ips.log;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import giis.ips.util.ApplicationException;
import giis.ips.util.UnexpectedException;

/**
 * Consulta del log por el gerente (HU 37117). Solo lee: la aplicacion nunca modifica ni borra lineas.
 * Usuarios y sesiones salen de las carpetas y ficheros de logs/; las lineas, de la mas reciente a la mas antigua
 */
public class LogModel {

	private final Path carpeta;

	public LogModel(Path carpetaLogs) {
		this.carpeta = carpetaLogs;
	}

	/** Usuarios que tienen alguna sesion, por orden alfabetico */
	public List<String> usuarios() {
		return listar(carpeta, true).stream().map(p -> p.getFileName().toString()).sorted()
				.collect(Collectors.toList());
	}

	/** Sesiones de un usuario, de la mas reciente a la mas antigua */
	public List<SesionLog> sesiones(String usuario) {
		Path dir = carpeta.resolve(nombreValido(usuario));
		List<SesionLog> sesiones = new ArrayList<>();
		for (Path p : listar(dir, false)) {
			String f = p.getFileName().toString();
			if (!f.endsWith(".log"))
				continue;
			String nombre = f.substring(0, f.length() - 4);
			List<LineaLog> lineas = leer(p);
			boolean cerrada = !lineas.isEmpty()
					&& RegistroAcciones.CIERRE.equals(lineas.get(lineas.size() - 1).getAccion());
			sesiones.add(new SesionLog(nombre, !cerrada));
		}
		sesiones.sort((a, b) -> b.getNombre().compareTo(a.getNombre()));
		return sesiones;
	}

	/** Lineas de una sesion, la mas reciente primero */
	public List<LineaLog> lineas(String usuario, String sesion) {
		Path fichero = carpeta.resolve(nombreValido(usuario)).resolve(nombreValido(sesion) + ".log");
		if (!Files.isRegularFile(fichero))
			throw new ApplicationException("No existe esa sesión del log");
		List<LineaLog> lineas = leer(fichero);
		Collections.reverse(lineas);
		return lineas;
	}

	/** Evita salir de la carpeta de logs con rutas como ../ */
	private static String nombreValido(String nombre) {
		if (nombre == null || nombre.isEmpty() || nombre.contains("/") || nombre.contains("\\")
				|| nombre.contains(".."))
			throw new ApplicationException("Nombre de usuario o sesión no válido");
		return nombre;
	}

	private static List<Path> listar(Path dir, boolean soloCarpetas) {
		if (!Files.isDirectory(dir))
			return new ArrayList<>();
		try (Stream<Path> s = Files.list(dir)) {
			return s.filter(p -> soloCarpetas ? Files.isDirectory(p) : Files.isRegularFile(p))
					.collect(Collectors.toList());
		} catch (IOException e) {
			throw new UnexpectedException(e);
		}
	}

	/** Lineas del fichero en el orden en que se escribieron */
	private static List<LineaLog> leer(Path fichero) {
		try {
			List<LineaLog> lineas = new ArrayList<>();
			for (String linea : Files.readAllLines(fichero, StandardCharsets.UTF_8)) {
				if (linea.trim().isEmpty())
					continue;
				String[] c = linea.split(java.util.regex.Pattern.quote(RegistroSesion.SEPARADOR), 5);
				lineas.add(new LineaLog(c[0], c.length > 1 ? c[1] : "", c.length > 2 ? c[2] : "",
						c.length > 3 ? c[3] : "", c.length > 4 ? c[4].trim() : ""));
			}
			return lineas;
		} catch (IOException e) {
			throw new UnexpectedException(e);
		}
	}
}
