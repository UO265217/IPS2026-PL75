package giis.ips.log;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;

import giis.ips.login.Sesion;

/**
 * Punto unico para anotar acciones en el log de la sesion abierta (HU 37117). Al iniciar sesion se crea el
 * fichero de esa sesion; las pantallas llaman a {@link #registrar} cuando una accion ha salido bien.
 * Si no hay sesion abierta (por ejemplo en las pruebas de los controladores) no hace nada
 */
public final class RegistroAcciones {

	public static final String CARPETA = "logs";
	public static final String INICIO = "Inicio de sesión";
	public static final String CIERRE = "Cierre de sesión";

	private static RegistroSesion actual;

	private RegistroAcciones() {
	}

	/** Abre el log de una sesion nueva en logs/ y anota el inicio */
	public static synchronized void iniciar(Sesion sesion) {
		iniciar(sesion, Paths.get(CARPETA));
	}

	public static synchronized void iniciar(Sesion sesion, Path carpetaLogs) {
		cerrar();
		LocalDateTime ahora = LocalDateTime.now();
		actual = new RegistroSesion(carpetaLogs, sesion, ahora);
		actual.registrar(ahora, INICIO, "cuenta " + sesion.getNombreUsuario());
	}

	/** Anota una accion en la sesion abierta */
	public static synchronized void registrar(String accion, String detalle) {
		if (actual != null)
			actual.registrar(LocalDateTime.now(), accion, detalle);
	}

	/** Anota el cierre y deja de registrar; cerrar dos veces no duplica la linea */
	public static synchronized void cerrar() {
		if (actual == null)
			return;
		RegistroSesion s = actual;
		actual = null;
		s.registrar(LocalDateTime.now(), CIERRE, "");
	}
}
