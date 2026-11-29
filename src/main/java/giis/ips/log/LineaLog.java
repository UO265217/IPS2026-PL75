package giis.ips.log;

import lombok.Getter;

/**
 * Una linea del log (HU 37117): una accion de un usuario en un momento. fechaHora es "aaaa-MM-dd HH:mm:ss"
 */
@Getter
public class LineaLog {

	private final String fechaHora;
	private final String usuario;
	private final String rol;
	private final String accion;
	private final String detalle;

	public LineaLog(String fechaHora, String usuario, String rol, String accion, String detalle) {
		this.fechaHora = fechaHora;
		this.usuario = usuario;
		this.rol = rol;
		this.accion = accion;
		this.detalle = detalle;
	}

	/** Solo la hora (HH:mm:ss), para mostrarla dentro de una sesion */
	public String getHora() {
		return fechaHora.length() >= 19 ? fechaHora.substring(11) : fechaHora;
	}
}
