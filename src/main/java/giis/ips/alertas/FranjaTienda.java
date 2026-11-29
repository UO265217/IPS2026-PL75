package giis.ips.alertas;

/**
 * Franjas del dia en las que la tienda debe tener personal suficiente (HU 37119).
 * Las horas son minutos desde las 00:00.
 */
public enum FranjaTienda {
	MANANA(10 * 60, 14 * 60),
	TARDE(17 * 60, 20 * 60);

	private final int inicio;
	private final int fin;

	FranjaTienda(int inicio, int fin) {
		this.inicio = inicio;
		this.fin = fin;
	}

	public int getInicio() {
		return inicio;
	}

	public int getFin() {
		return fin;
	}

	/** Franja como se muestra al gerente, por ejemplo "10:00-14:00" */
	public String getEtiqueta() {
		return hora(inicio) + "-" + hora(fin);
	}

	private static String hora(int minutos) {
		return String.format("%02d:%02d", minutos / 60, minutos % 60);
	}
}
