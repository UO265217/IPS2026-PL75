package giis.ips.login;

import lombok.Getter;

/**
 * Sesion abierta en la aplicacion (HU 37116): el rol de quien ha entrado, su nombre de
 * usuario y el empleado al que pertenece
 */
@Getter
public class Sesion {

    private final Rol rol;
    private final String nombreUsuario;
    private final int empleadoId;

    public Sesion(Rol rol, String nombreUsuario, int empleadoId) {
        this.rol = rol;
        this.nombreUsuario = nombreUsuario;
        this.empleadoId = empleadoId;
    }
}
