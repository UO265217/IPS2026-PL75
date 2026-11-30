package giis.ips.alertas.ut;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import giis.ips.alertas.AlertasCoberturaController;
import giis.ips.alertas.FranjaTienda;

/** Texto que ve el gerente en el aviso de la HU 37119 */
class TestAlertasCoberturaFecha {

	@Test
	void fechaConDiaDeLaSemanaEnEspanol() {
		assertEquals("Lun 30/11/2026", AlertasCoberturaController.formatearFecha(LocalDate.of(2026, 11, 30)));
		assertEquals("Mié 02/12/2026", AlertasCoberturaController.formatearFecha(LocalDate.of(2026, 12, 2)));
		assertEquals("Sáb 05/12/2026", AlertasCoberturaController.formatearFecha(LocalDate.of(2026, 12, 5)));
	}

	@Test
	void etiquetasDeLasFranjas() {
		assertEquals("10:00-14:00", FranjaTienda.MANANA.getEtiqueta());
		assertEquals("17:00-20:00", FranjaTienda.TARDE.getEtiqueta());
	}
}
