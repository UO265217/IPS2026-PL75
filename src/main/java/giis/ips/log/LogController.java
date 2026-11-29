package giis.ips.log;

import java.util.ArrayList;
import java.util.List;

import javax.swing.DefaultComboBoxModel;
import javax.swing.table.DefaultTableModel;

import giis.ips.util.SwingUtil;

/**
 * Controlador de la consulta del log (HU 37117): al elegir un usuario carga sus sesiones y al elegir una sesion
 * lee su fichero y muestra las acciones. No hay boton de recargar: volver a elegir la sesion vuelve a leerla
 */
public class LogController {
	private static final String[] COLUMNAS = { "Hora", "Acción", "Detalle" };

	private LogModel model;
	private LogView view;
	private List<SesionLog> sesiones = new ArrayList<>();
	private boolean cargando; // true mientras se rellenan los desplegables, para no leer ficheros de mas

	public LogController(LogModel m, LogView v) {
		this.model = m;
		this.view = v;
		this.initView();
	}

	public void initController() {
		view.getCbUsuario().addActionListener(e -> SwingUtil.exceptionWrapper(() -> cargarSesiones()));
		view.getCbSesion().addActionListener(e -> SwingUtil.exceptionWrapper(() -> mostrarLineas()));
		view.getBtnCerrar().addActionListener(e -> view.getFrame().dispose());
	}

	public void initView() {
		DefaultComboBoxModel<String> usuarios = new DefaultComboBoxModel<>();
		for (String u : model.usuarios())
			usuarios.addElement(u);
		view.getCbUsuario().setModel(usuarios);
		cargarSesiones();
		view.getFrame().setVisible(true);
	}

	/** Sesiones del usuario elegido, la mas reciente primero, y muestra la primera */
	public void cargarSesiones() {
		if (cargando)
			return;
		cargando = true;
		try {
			DefaultComboBoxModel<String> cb = new DefaultComboBoxModel<>();
			String usuario = usuarioElegido();
			sesiones = usuario == null ? new ArrayList<>() : model.sesiones(usuario);
			for (SesionLog s : sesiones)
				cb.addElement(textoSesion(s));
			view.getCbSesion().setModel(cb);
		} finally {
			cargando = false;
		}
		mostrarLineas();
	}

	/** Acciones de la sesion elegida, la mas reciente primero, y las anota como consulta del gerente */
	public void mostrarLineas() {
		if (cargando)
			return;
		String usuario = usuarioElegido();
		int i = view.getCbSesion().getSelectedIndex();
		if (usuario == null || i < 0) {
			view.getTabLineas().setModel(new DefaultTableModel(COLUMNAS, 0));
			view.getLblRuta().setText(" ");
			view.getLblEstado().setText("Todavía no hay acciones registradas");
			return;
		}
		SesionLog sesion = sesiones.get(i);
		List<LineaLog> lineas = model.lineas(usuario, sesion.getNombre());
		DefaultTableModel tabla = new DefaultTableModel(COLUMNAS, 0) {
			private static final long serialVersionUID = 1L;

			@Override
			public boolean isCellEditable(int row, int column) {
				return false;
			}
		};
		for (LineaLog l : lineas)
			tabla.addRow(new Object[] { l.getHora(), l.getAccion(), l.getDetalle() });
		view.getTabLineas().setModel(tabla);
		SwingUtil.autoAdjustColumns(view.getTabLineas());
		view.getLblRuta().setText(RegistroAcciones.CARPETA + "/" + usuario + "/" + sesion.getNombre() + ".log");
		view.getLblEstado().setText(lineas.size() + " acciones · sesión del " + sesion.getNombre().substring(0, 10)
				+ (sesion.isEnCurso() ? " (en curso)" : ""));
		RegistroAcciones.registrar("Consultar log", usuario + " · sesión " + textoSesion(sesion));
	}

	private String usuarioElegido() {
		return (String) view.getCbUsuario().getSelectedItem();
	}

	/** "2026-11-27 09:30:12" a partir de "2026-11-27_09-30-12", con "(en curso)" si no se ha cerrado */
	static String textoSesion(SesionLog s) {
		String n = s.getNombre();
		String texto = n.length() == 19 ? n.substring(0, 10) + " " + n.substring(11).replace('-', ':') : n;
		return s.isEnCurso() ? texto + " (en curso)" : texto;
	}
}
