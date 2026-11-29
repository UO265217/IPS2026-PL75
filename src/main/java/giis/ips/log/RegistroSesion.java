package giis.ips.log;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import giis.ips.login.MenuPrincipal;
import giis.ips.login.Sesion;
import giis.ips.util.UnexpectedException;

/**
 * Fichero de log de una sesion (HU 37117): logs/&lt;usuario&gt;/aaaa-MM-dd_HH-mm-ss.log. Una linea por accion con
 * fecha y hora, usuario, rol, accion y detalle separados por " | ". El fichero solo crece: cada linea se anyade
 * al final y nunca se modifica ni se borra una anterior
 */
public class RegistroSesion {

	public static final String SEPARADOR = " | ";
	static final DateTimeFormatter FICHERO = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss");
	static final DateTimeFormatter LINEA = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

	private final Path fichero;
	private final String usuario;
	private final String rol;

	public RegistroSesion(Path carpetaLogs, Sesion sesion, LocalDateTime inicio) {
		this.usuario = sesion.getNombreUsuario();
		this.rol = MenuPrincipal.nombreRol(sesion.getRol());
		this.fichero = carpetaLogs.resolve(usuario).resolve(inicio.format(FICHERO) + ".log");
	}

	public Path getFichero() {
		return fichero;
	}

	/** Anyade una linea al final del fichero, creandolo (y su carpeta) si es la primera */
	public synchronized void registrar(LocalDateTime momento, String accion, String detalle) {
		String linea = String.join(SEPARADOR, momento.format(LINEA), usuario, rol, limpiar(accion), limpiar(detalle))
				+ System.lineSeparator();
		try {
			Files.createDirectories(fichero.getParent());
			Files.write(fichero, linea.getBytes(StandardCharsets.UTF_8), StandardOpenOption.CREATE,
					StandardOpenOption.APPEND);
		} catch (IOException e) {
			throw new UnexpectedException(e);
		}
	}

	/** Una accion es una sola linea y sin el separador, para poder leerla despues */
	private static String limpiar(String texto) {
		if (texto == null)
			return "";
		return texto.replaceAll("\\s*[\\r\\n]+\\s*", " ").replace("|", "/").trim();
	}
}
