package giis.ips.alertas;

import java.awt.Frame;

import javax.swing.Box;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.UIManager;
import javax.swing.WindowConstants;

import lombok.Getter;
import net.miginfocom.swing.MigLayout;

/**
 * Aviso que ve el gerente al iniciar sesion con las franjas de la tienda con menos de 2 empleados (HU 37119):
 * un texto con el numero de franjas y una tabla con fecha, franja y empleados de la tienda
 */
@Getter
public class AlertasCoberturaView {

	private JDialog dialog;

	private JLabel lblMensaje;
	private JTable tabAlertas;
	private JButton btnAceptar;

	public AlertasCoberturaView(Frame propietario) {
		initialize(propietario);
	}

	private void initialize(Frame propietario) {
		dialog = new JDialog(propietario, "Alertas de cobertura", true);
		dialog.setName("AlertasCobertura");
		dialog.setBounds(0, 0, 560, 380);
		dialog.setLocationRelativeTo(propietario);
		dialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
		dialog.getContentPane().setLayout(new MigLayout("insets 12", "[][grow, fill]", "[][grow, fill][]"));

		dialog.getContentPane().add(new JLabel(UIManager.getIcon("OptionPane.warningIcon")), "aligny top");
		lblMensaje = new JLabel(" ");
		lblMensaje.setName("lblMensaje");
		dialog.getContentPane().add(lblMensaje, "wrap");

		tabAlertas = new JTable();
		tabAlertas.setName("tabAlertas");
		dialog.getContentPane().add(new JScrollPane(tabAlertas), "span 2, grow, wrap");

		dialog.getContentPane().add(Box.createGlue(), "split 2, growx");
		btnAceptar = new JButton("Aceptar");
		btnAceptar.setName("btnAceptar");
		dialog.getContentPane().add(btnAceptar, "right");
		dialog.getRootPane().setDefaultButton(btnAceptar);
	}
}
