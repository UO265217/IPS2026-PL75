package giis.ips.log;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.WindowConstants;

import lombok.Getter;
import net.miginfocom.swing.MigLayout;

/**
 * Pantalla del gerente para consultar el log de acciones (HU 37117): elige un usuario y una de sus sesiones
 * en dos desplegables (uno junto al otro) y ve las acciones de esa sesion, la mas reciente primero
 */
@Getter
public class LogView {

	private JFrame frame;

	private JComboBox<String> cbUsuario;
	private JComboBox<String> cbSesion;
	private JLabel lblRuta;
	private JTable tabLineas;
	private JLabel lblEstado;
	private JButton btnCerrar;

	public LogView() {
		initialize();
	}

	private void initialize() {
		frame = new JFrame();
		frame.setTitle("Registro de acciones");
		frame.setName("Log");
		frame.setBounds(0, 0, 820, 520);
		frame.setLocationRelativeTo(null);
		frame.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE); // No se cierra la app al cerrar
		frame.getContentPane().setLayout(new MigLayout("insets 10", "[][][][][grow, fill]", "[][][grow, fill][]"));

		// Usuario y sesion en la misma fila
		cbUsuario = new JComboBox<>();
		cbUsuario.setName("cbUsuario");
		JLabel lblUsuario = new JLabel("Usuario:");
		lblUsuario.setLabelFor(cbUsuario);
		frame.getContentPane().add(lblUsuario);
		frame.getContentPane().add(cbUsuario, "w 200!");

		cbSesion = new JComboBox<>();
		cbSesion.setName("cbSesion");
		JLabel lblSesion = new JLabel("Sesión:");
		lblSesion.setLabelFor(cbSesion);
		frame.getContentPane().add(lblSesion, "gapleft 20");
		frame.getContentPane().add(cbSesion, "w 240!, wrap");

		lblRuta = new JLabel(" ");
		lblRuta.setName("lblRuta");
		frame.getContentPane().add(lblRuta, "span 5, wrap");

		tabLineas = new JTable();
		tabLineas.setName("tabLineas");
		frame.getContentPane().add(new JScrollPane(tabLineas), "span 5, grow, wrap");

		lblEstado = new JLabel(" ");
		lblEstado.setName("lblEstado");
		frame.getContentPane().add(lblEstado, "span 4, growx");

		btnCerrar = new JButton("Cerrar");
		btnCerrar.setName("btnCerrar");
		frame.getContentPane().add(btnCerrar, "right");
	}
}
