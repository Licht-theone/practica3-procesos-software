package es.unican.ps.clases;

import java.io.Serializable;
import java.util.Objects;

import jakarta.persistence.Embeddable;

/**
 * Clase que almacena los datos de un cliente para la reserva de un hotel
 * @author aaron
 */
@Embeddable
public class DatosCliente implements Serializable {
	private String dni;
	private String nombre;
	private String primerAp;
	private String segunAp;
	private String email;
	
	public DatosCliente() {
		
	}
	
	/**
	 * Constructor de la clase
	 * @param dni dni del cliente 
	 * @param nombre nombre del cliente 
	 * @param primerApellido primer apellido del cliente 
	 * @param segundoApellido segundo apellido del cliente 
	 * @param email email del cliente 
	 */
	public DatosCliente(String dni, String nombre, String primerApellido, String segundoApellido, String email) {
		super();
		this.dni = dni;
		this.nombre = nombre;
		this.primerAp = primerApellido;
		this.segunAp = segundoApellido;
		this.email = email;
	}
	
	public String getDni() {
		return dni;
	}

	public void setDni(String dni) {
		this.dni = dni;
	}

	public String getNombre() {
		return nombre;
	}
	
	public void setNombre(String nombre) {
		this.nombre = nombre;
	}

	public String getPrimerApellido() {
		return primerAp;
	}

	public void setPrimerApellido(String primerApellido) {
		this.primerAp = primerApellido;
	}

	public String getSegundoApellido() {
		return segunAp;
	}

	public void setSegundoApellido(String segundoApellido) {
		this.segunAp = segundoApellido;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	@Override
	public String toString() {
		return "DatosCliente [dni=" + dni + ", nombre=" + nombre + ", primerApellido=" + primerAp
				+ ", segundoApellido=" + segunAp + ", email=" + email + "]";
	}

	@Override
	public int hashCode() {
		return Objects.hash(dni, email, nombre, primerAp, segunAp);
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		DatosCliente other = (DatosCliente) obj;
		return Objects.equals(dni, other.dni) && Objects.equals(email, other.email)
				&& Objects.equals(nombre, other.nombre) && Objects.equals(primerAp, other.primerAp)
				&& Objects.equals(segunAp, other.segunAp);
	}
	
}
