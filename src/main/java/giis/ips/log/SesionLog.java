package giis.ips.log;

import lombok.Getter;

/**
 * Una sesion de un usuario en el log (HU 37117): su nombre es el del fichero sin extension (aaaa-MM-dd_HH-mm-ss)
 * y esta en curso mientras no tenga la linea de cierre de sesion
 */
@Getter
public class SesionLog {

	private final String nombre;
	private final boolean enCurso;

	public SesionLog(String nombre, boolean enCurso) {
		this.nombre = nombre;
		this.enCurso = enCurso;
	}
}
