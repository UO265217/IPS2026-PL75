package giis.ips.vacaciones;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import javax.swing.DefaultComboBoxModel;
import javax.swing.table.DefaultTableModel;

import giis.ips.empleados.EmpleadoEntity;
import giis.ips.empleados.Posicion;
import giis.ips.util.SwingUtil;

/**
 * Controlador de la consulta de vacaciones del gerente (HU 37118): elige un empleado no deportivo y ve su resumen
 * del año y sus periodos. Es de solo lectura.
 */
public class VacacionesEmpleadosController {
	private static final String[] COLUMNAS = { "Inicio", "Fin", "Días" };
	private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

	private VacacionesModel model;
	private VacacionesEmpleadosView view;
	private List<EmpleadoEntity> empleados = new ArrayList<>(); // en el mismo orden que el desplegable

	public VacacionesEmpleadosController(VacacionesModel m, VacacionesEmpleadosView v) {
		this.model = m;
		this.view = v;
		this.initView();
	}

	/** Inicializacion del controlador: anyade los manejadores de eventos */
	public void initController() {
		view.getCbEmpleado().addActionListener(e -> SwingUtil.exceptionWrapper(() -> mostrarVacaciones()));
		view.getBtnCerrar().addActionListener(e -> view.getFrame().dispose());
	}

	public void initView() {
		empleados = model.getEmpleadosNoDeportivos();
		DefaultComboBoxModel<String> nombres = new DefaultComboBoxModel<>();
		for (EmpleadoEntity e : empleados)
			nombres.addElement(e.getNombre() + " " + e.getApellido() + " · " + Posicion.valueOf(e.getPosicion()).getNombre());
		view.getCbEmpleado().setModel(nombres);
		mostrarVacaciones();
		view.getFrame().setVisible(true);
	}

	/** Resumen y periodos del empleado elegido (o todo vacio si no hay empleados) */
	public void mostrarVacaciones() {
		int indice = view.getCbEmpleado().getSelectedIndex();
		DefaultTableModel tm = new DefaultTableModel(COLUMNAS, 0);
		if (indice < 0) {
			view.getLblResumen().setText(" ");
		} else {
			int id = empleados.get(indice).getId();
			int anio = LocalDate.now().getYear();
			int usados = model.diasUsados(id, anio);
			view.getLblResumen().setText("Año " + anio + ":  usados " + usados + " de " + VacacionesModel.DIAS_ANUALES
					+ " días  ·  le quedan " + (VacacionesModel.DIAS_ANUALES - usados) + " días");
			for (VacacionesEntity v : model.getVacaciones(id)) {
				LocalDate inicio = LocalDate.parse(v.getFechaInicio());
				LocalDate fin = LocalDate.parse(v.getFechaFin());
				tm.addRow(new Object[] { inicio.format(FECHA), fin.format(FECHA), VacacionesModel.dias(inicio, fin) });
			}
		}
		view.getTabVacaciones().setModel(tm);
		SwingUtil.autoAdjustColumns(view.getTabVacaciones());
	}
}
