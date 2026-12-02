package es.unican.ps.clases;

import java.io.Serializable;
import java.util.Objects;

import es.unican.ps.enums.TipoTarjeta;
import jakarta.persistence.Embeddable;

/**
 * Clase que almacena los datos de pago de un cliente para una reserva
 * @author aaron
 */
@Embeddable
public class DatosPago implements Serializable {
	private String numTarj;
	private String cvc;
	private int mesCad;
	private int anhoCad;
	private TipoTarjeta tipo;
	
	public DatosPago( ) {
		
	}
	
	/**
	 * Constructor de la clase
	 * @param numTarjeta numero de la tarjeta en formato texto
	 * @param cvc cvc en formato texto
	 * @param mesCaducidad mes como numero
	 * @param anhoCaducidad año como numero
	 * @param tipo tipo de tarjeta como en el Enum
	 */
	public DatosPago(String numTarjeta, String cvc, int mesCaducidad, int anhoCaducidad, TipoTarjeta tipo) {
		super();
		this.numTarj = numTarjeta;
		this.cvc = cvc;
		this.mesCad = mesCaducidad;
		this.anhoCad = anhoCaducidad;
		this.tipo = tipo;
	}

	public String getNumTarjeta() {
		return numTarj;
	}

	public void setNumTarjeta(String numTarjeta) {
		this.numTarj = numTarjeta;
	}

	public String getCvc() {
		return cvc;
	}

	public void setCvc(String cvc) {
		this.cvc = cvc;
	}

	public int getMesCaducidad() {
		return mesCad;
	}

	public void setMesCaducidad(int mesCaducidad) {
		this.mesCad = mesCaducidad;
	}

	public int getAnhoCaducidad() {
		return anhoCad;
	}

	public void setAnhoCaducidad(int anhoCaducidad) {
		this.anhoCad = anhoCaducidad;
	}

	public TipoTarjeta getTipo() {
		return tipo;
	}

	public void setTipo(TipoTarjeta tipo) {
		this.tipo = tipo;
	}

	@Override
	public String toString() {
		return "DatosPago [numTarjeta=" + numTarj + ", cvc=" + cvc + ", mesCaducidad=" + mesCad
				+ ", anhoCaducidad=" + anhoCad + ", tipo=" + tipo + "]";
	}

	@Override
	public int hashCode() {
		return Objects.hash(Integer.valueOf(anhoCad), cvc, Integer.valueOf(mesCad), numTarj, tipo);
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		DatosPago other = (DatosPago) obj;
		return anhoCad == other.anhoCad && Objects.equals(cvc, other.cvc)
				&& mesCad == other.mesCad && Objects.equals(numTarj, other.numTarj)
				&& tipo == other.tipo;
	}
	
}
