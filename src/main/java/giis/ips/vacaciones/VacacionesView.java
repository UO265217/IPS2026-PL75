package giis.ips.vacaciones;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.WindowConstants;

import com.toedter.calendar.JDateChooser;

import lombok.Getter;
import net.miginfocom.swing.MigLayout;

/**
 * Pantalla "Mis vacaciones" (HU 37118): el empleado elige la fecha de inicio y la de fin, registra el periodo
 * y ve cuantos dias le quedan y sus periodos
 */
@Getter
public class VacacionesView {

	private JFrame frame;

	private JDateChooser dcInicio;
	private JDateChooser dcFin;
	private JButton btnRegistrar;
	private JLabel lblMensaje;
	private JLabel lblResumen;
	private JTable tabVacaciones;
	private JButton btnCerrar;

	public VacacionesView() {
		initialize();
	}

	private void initialize() {
		frame = new JFrame();
		frame.setTitle("Mis vacaciones");
		frame.setName("MisVacaciones");
		frame.setBounds(0, 0, 640, 440);
		frame.setLocationRelativeTo(null);
		frame.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE); // No se cierra la app al cerrar
		frame.getContentPane().setLayout(new MigLayout("insets 10", "[][150!][][150!][]", "[][][][grow, fill][]"));

		dcInicio = new JDateChooser();
		dcInicio.setName("dcInicio");
		JLabel lblInicio = new JLabel("Fecha de inicio:");
		lblInicio.setLabelFor(dcInicio);
		frame.getContentPane().add(lblInicio);
		frame.getContentPane().add(dcInicio);

		dcFin = new JDateChooser();
		dcFin.setName("dcFin");
		JLabel lblFin = new JLabel("Fecha de fin (incluida):");
		lblFin.setLabelFor(dcFin);
		frame.getContentPane().add(lblFin, "gapleft 20");
		frame.getContentPane().add(dcFin);

		btnRegistrar = new JButton("Registrar vacaciones");
		btnRegistrar.setName("btnRegistrar");
		frame.getContentPane().add(btnRegistrar, "gapleft 20, wrap");

		lblMensaje = new JLabel(" ");
		lblMensaje.setName("lblMensaje");
		frame.getContentPane().add(lblMensaje, "span 5, growx, wrap");

		lblResumen = new JLabel(" ");
		lblResumen.setName("lblResumen");
		frame.getContentPane().add(lblResumen, "span 5, growx, wrap");

		tabVacaciones = new JTable();
		tabVacaciones.setName("tabVacaciones");
		frame.getContentPane().add(new JScrollPane(tabVacaciones), "span 5, grow, wrap");

		btnCerrar = new JButton("Cerrar");
		btnCerrar.setName("btnCerrar");
		frame.getContentPane().add(btnCerrar, "span 5, right");
	}
}
