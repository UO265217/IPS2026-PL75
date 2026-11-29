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
 * en dos desplegables y ve las acciones de esa sesion, la mas reciente primero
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
		frame.getContentPane().setLayout(new MigLayout("insets 10", "[right][grow, fill]", "[][][][grow, fill][]"));

		cbUsuario = new JComboBox<>();
		cbUsuario.setName("cbUsuario");
		JLabel lblUsuario = new JLabel("Usuario:");
		lblUsuario.setLabelFor(cbUsuario);
		frame.getContentPane().add(lblUsuario);
		frame.getContentPane().add(cbUsuario, "w 250!, left, wrap");

		cbSesion = new JComboBox<>();
		cbSesion.setName("cbSesion");
		JLabel lblSesion = new JLabel("Sesión:");
		lblSesion.setLabelFor(cbSesion);
		frame.getContentPane().add(lblSesion);
		frame.getContentPane().add(cbSesion, "w 250!, left, wrap");

		lblRuta = new JLabel(" ");
		lblRuta.setName("lblRuta");
		frame.getContentPane().add(lblRuta, "skip 1, wrap");

		tabLineas = new JTable();
		tabLineas.setName("tabLineas");
		frame.getContentPane().add(new JScrollPane(tabLineas), "span 2, grow, wrap");

		lblEstado = new JLabel(" ");
		lblEstado.setName("lblEstado");
		frame.getContentPane().add(lblEstado, "span 2, split 2, growx");

		btnCerrar = new JButton("Cerrar");
		btnCerrar.setName("btnCerrar");
		frame.getContentPane().add(btnCerrar, "right");
	}
}
