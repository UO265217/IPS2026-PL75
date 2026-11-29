package giis.ips.login;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.WindowConstants;

import lombok.Getter;
import net.miginfocom.swing.MigLayout;

/**
 * Pantalla de inicio de sesion (HU 37116): usuario y contrasena
 */
@Getter
public class LoginView {

	private JFrame frame;

	private JTextField txtUsuario;
	private JPasswordField txtContrasena;
	private JButton btnEntrar;

	public LoginView() {
		initialize();
	}

	private void initialize() {
		frame = new JFrame();
		frame.setTitle("Iniciar sesión");
		frame.setName("Login");
		frame.setBounds(0, 0, 340, 180);
		frame.setLocationRelativeTo(null);
		frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
		frame.getContentPane().setLayout(new MigLayout("", "[right][grow]", ""));

		frame.getContentPane().add(new JLabel("Usuario:"));
		txtUsuario = new JTextField(15);
		txtUsuario.setName("txtUsuario");
		frame.getContentPane().add(txtUsuario, "growx, wrap");

		frame.getContentPane().add(new JLabel("Contraseña:"));
		txtContrasena = new JPasswordField(15);
		txtContrasena.setName("txtContrasena");
		frame.getContentPane().add(txtContrasena, "growx, wrap");

		btnEntrar = new JButton("Entrar");
		btnEntrar.setName("btnEntrar");
		frame.getContentPane().add(btnEntrar, "span 2, right, gaptop 15");
		frame.getRootPane().setDefaultButton(btnEntrar); // Enter inicia sesion
	}
}
