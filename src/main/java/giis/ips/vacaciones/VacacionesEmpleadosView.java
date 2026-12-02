package giis.ips.vacaciones;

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
 * Pantalla del gerente para consultar las vacaciones de los empleados no deportivos (HU 37118), solo de lectura
 */
@Getter
public class VacacionesEmpleadosView {

	private JFrame frame;

	private JComboBox<String> cbEmpleado;
	private JLabel lblResumen;
	private JTable tabVacaciones;
	private JButton btnCerrar;

	public VacacionesEmpleadosView() {
		initialize();
	}

	private void initialize() {
		frame = new JFrame();
		frame.setTitle("Vacaciones de los empleados");
		frame.setName("VacacionesEmpleados");
		frame.setBounds(0, 0, 620, 400);
		frame.setLocationRelativeTo(null);
		frame.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE); // No se cierra la app al cerrar
		frame.getContentPane().setLayout(new MigLayout("insets 10", "[][grow, fill]", "[][][grow, fill][]"));

		cbEmpleado = new JComboBox<>();
		cbEmpleado.setName("cbEmpleado");
		JLabel lblEmpleado = new JLabel("Empleado:");
		lblEmpleado.setLabelFor(cbEmpleado);
		frame.getContentPane().add(lblEmpleado);
		frame.getContentPane().add(cbEmpleado, "wrap");

		lblResumen = new JLabel(" ");
		lblResumen.setName("lblResumen");
		frame.getContentPane().add(lblResumen, "span 2, growx, wrap");

		tabVacaciones = new JTable();
		tabVacaciones.setName("tabVacaciones");
		frame.getContentPane().add(new JScrollPane(tabVacaciones), "span 2, grow, wrap");

		btnCerrar = new JButton("Cerrar");
		btnCerrar.setName("btnCerrar");
		frame.getContentPane().add(btnCerrar, "span 2, right");
	}
}
