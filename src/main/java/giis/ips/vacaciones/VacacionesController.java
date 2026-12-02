package giis.ips.vacaciones;

import java.awt.Color;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

import javax.swing.table.DefaultTableModel;

import giis.ips.log.RegistroAcciones;
import giis.ips.login.Sesion;
import giis.ips.util.ApplicationException;
import giis.ips.util.SwingUtil;

/**
 * Controlador de "Mis vacaciones" (HU 37118): cada empleado registra y consulta solo las suyas, que son las del
 * empleado de su sesion. Las reglas las comprueba el modelo y aqui se muestra el resultado en la propia pantalla.
 */
public class VacacionesController {
	private static final String[] COLUMNAS = { "Inicio", "Fin", "Días" };
	private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
	private static final Color VERDE = new Color(0x1F, 0x7A, 0x46);
	private static final Color ROJO = new Color(0xB3, 0x26, 0x1E);

	private VacacionesModel model;
	private VacacionesView view;
	private Sesion sesion;

	public VacacionesController(VacacionesModel m, VacacionesView v, Sesion sesion) {
		this.model = m;
		this.view = v;
		this.sesion = sesion;
		this.initView();
	}

	/** Inicializacion del controlador: anyade los manejadores de eventos */
	public void initController() {
		view.getBtnRegistrar().addActionListener(e -> SwingUtil.exceptionWrapper(() -> registrar()));
		view.getBtnCerrar().addActionListener(e -> view.getFrame().dispose());
	}

	public void initView() {
		cargarVacaciones();
		view.getFrame().setVisible(true);
	}

	/** Muestra el resumen del año actual y la tabla con los periodos del empleado */
	public void cargarVacaciones() {
		int anio = LocalDate.now().getYear();
		int usados = model.diasUsados(sesion.getEmpleadoId(), anio);
		view.getLblResumen().setText("Año " + anio + ":  usados " + usados + " de " + VacacionesModel.DIAS_ANUALES
				+ " días  ·  te quedan " + (VacacionesModel.DIAS_ANUALES - usados) + " días");
		DefaultTableModel tm = new DefaultTableModel(COLUMNAS, 0);
		for (VacacionesEntity v : model.getVacaciones(sesion.getEmpleadoId())) {
			LocalDate inicio = LocalDate.parse(v.getFechaInicio());
			LocalDate fin = LocalDate.parse(v.getFechaFin());
			tm.addRow(new Object[] { inicio.format(FECHA), fin.format(FECHA), VacacionesModel.dias(inicio, fin) });
		}
		view.getTabVacaciones().setModel(tm);
		SwingUtil.autoAdjustColumns(view.getTabVacaciones());
	}

	/** Registra el periodo elegido y lo indica en el recuadro de mensaje (en verde si va bien y en rojo si no) */
	public void registrar() {
		VacacionesEntity vacaciones = new VacacionesEntity();
		vacaciones.setEmpleadoId(sesion.getEmpleadoId());
		vacaciones.setFechaInicio(SwingUtil.getIsoDate(view.getDcInicio()));
		vacaciones.setFechaFin(SwingUtil.getIsoDate(view.getDcFin()));
		try {
			model.registrar(vacaciones);
		} catch (ApplicationException e) {
			String motivo = e.getMessage();
			mostrarMensaje("No se ha registrado: " + Character.toLowerCase(motivo.charAt(0)) + motivo.substring(1), false);
			return;
		}
		LocalDate inicio = LocalDate.parse(vacaciones.getFechaInicio());
		LocalDate fin = LocalDate.parse(vacaciones.getFechaFin());
		int dias = VacacionesModel.dias(inicio, fin);
		RegistroAcciones.registrar("Registrar vacaciones",
				"del " + inicio.format(FECHA) + " al " + fin.format(FECHA) + " (" + dias + " días)");
		cargarVacaciones();
		mostrarMensaje("Vacaciones registradas: del " + inicio.format(FECHA) + " al " + fin.format(FECHA) + " (" + dias
				+ (dias == 1 ? " día" : " días") + ")", true);
		view.getDcInicio().setDate(null);
		view.getDcFin().setDate(null);
	}

	private void mostrarMensaje(String texto, boolean correcto) {
		view.getLblMensaje().setForeground(correcto ? VERDE : ROJO);
		view.getLblMensaje().setText(texto);
	}

	/** Lista de sus periodos, para las pruebas */
	public List<VacacionesEntity> getVacaciones() {
		return model.getVacaciones(sesion.getEmpleadoId());
	}
}
