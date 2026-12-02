package giis.ips.login;

import java.util.EnumSet;
import java.util.Set;

import giis.ips.empleados.TipoEmpleado;
import giis.ips.util.ApplicationException;

/**
 * Que puede hacer cada rol (HU 37116). El gerente accede a todo, incluido reservar instalaciones para los usuarios
 * externos; cada empleado accede a las funcionalidades de su posicion (el entrenador a los entrenamientos,
 * jardineria a sus labores), a ver su propio horario y, los no deportivos, a registrar sus vacaciones; solo el
 * gerente consulta las vacaciones de todos
 */
public final class Permisos {

	private Permisos() {
	}

	/** Funcionalidades a las que tiene acceso un rol */
	public static Set<Funcionalidad> deRol(Rol rol) {
		switch (rol) {
		case GERENTE:
			return EnumSet.allOf(Funcionalidad.class);
		case ENTRENADOR:
			return EnumSet.of(Funcionalidad.MI_HORARIO_SEMANAL, Funcionalidad.ASIGNAR_ENTRENAMIENTO);
		case JARDINERIA:
			return EnumSet.of(Funcionalidad.MI_HORARIO_SEMANAL, Funcionalidad.MIS_VACACIONES,
					Funcionalidad.PROGRAMAR_JARDINERIA);
		default: // el resto de no deportivos registran sus vacaciones (HU 37118); los jugadores no
			EnumSet<Funcionalidad> permitidas = EnumSet.of(Funcionalidad.MI_HORARIO_SEMANAL);
			if (rol.getPosicion().getTipo() == TipoEmpleado.NO_DEPORTIVO)
				permitidas.add(Funcionalidad.MIS_VACACIONES);
			return permitidas;
		}
	}

	public static boolean puedeAcceder(Rol rol, Funcionalidad funcionalidad) {
		return deRol(rol).contains(funcionalidad);
	}

	/** Comprobacion previa a ejecutar una funcionalidad: si el rol no tiene acceso lanza un aviso y no se hace nada */
	public static void exigir(Rol rol, Funcionalidad funcionalidad) {
		if (!puedeAcceder(rol, funcionalidad))
			throw new ApplicationException("No tienes permiso para acceder a \"" + funcionalidad.getNombre() + "\"");
	}
}
