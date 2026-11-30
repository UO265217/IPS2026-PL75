package giis.ips.alertas;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

import javax.swing.table.DefaultTableModel;

import giis.ips.log.RegistroAcciones;
import giis.ips.util.SwingUtil;

/**
 * Controlador del aviso de alertas de cobertura (HU 37119): si hay alertas de dias futuros las muestra
 * y si no, no muestra nada.
 */
public class AlertasCoberturaController {
	private static final String[] COLUMNAS = { "Fecha", "Franja", "Empleados en tienda" };
	private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("EEE dd/MM/yyyy",
			new Locale("es", "ES"));

	private AlertasCoberturaModel model;
	private AlertasCoberturaView view;

	public AlertasCoberturaController(AlertasCoberturaModel m, AlertasCoberturaView v) {
		this.model = m;
		this.view = v;
	}

	/** Muestra el aviso si hay alertas desde hoy; devuelve si lo ha mostrado */
	public boolean mostrarSiHayAlertas(LocalDate hoy) {
		List<AlertaCobertura> alertas = model.getAlertas(hoy);
		if (alertas.isEmpty())
			return false;
		cargarAlertas(alertas);
		view.getBtnAceptar().addActionListener(e -> view.getDialog().dispose());
		RegistroAcciones.registrar("Ver alertas de cobertura", alertas.size() + " franjas");
		view.getDialog().setVisible(true); // el dialogo es modal: sigue aqui hasta que se cierra
		return true;
	}

	/** Rellena el texto y la tabla con las alertas */
	public void cargarAlertas(List<AlertaCobertura> alertas) {
		view.getLblMensaje().setText("<html>Hay <b>" + alertas.size() + (alertas.size() == 1 ? " franja" : " franjas")
				+ "</b> de días futuros con menos de " + AlertasCoberturaModel.MIN_EMPLEADOS
				+ " empleados de la tienda a la vez.<br>Conviene reorganizar los horarios.</html>");
		DefaultTableModel tm = new DefaultTableModel(COLUMNAS, 0) {
			private static final long serialVersionUID = 1L;

			@Override
			public boolean isCellEditable(int fila, int columna) {
				return false;
			}
		};
		for (AlertaCobertura a : alertas)
			tm.addRow(new Object[] { formatearFecha(a.getFecha()), a.getFranja().getEtiqueta(), a.getEmpleados() });
		view.getTabAlertas().setModel(tm);
		SwingUtil.autoAdjustColumns(view.getTabAlertas());
	}

	/** Fecha con el dia de la semana, por ejemplo "Lun 30/11/2026" */
	public static String formatearFecha(LocalDate fecha) {
		String texto = fecha.format(FECHA).replace(".", "");
		return Character.toUpperCase(texto.charAt(0)) + texto.substring(1);
	}
}
