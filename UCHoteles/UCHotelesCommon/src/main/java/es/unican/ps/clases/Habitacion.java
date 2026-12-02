package es.unican.ps.clases;

import java.io.Serializable;
import java.util.Objects;

import es.unican.ps.enums.TipoHabitacion;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * Clase que almacena los detalles de una habitacion de un hotel
 * @author aaron
 */
@Entity
@Table(name = "habitaciones")
public class Habitacion implements Serializable {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long id;
	
	@ManyToOne
	@JoinColumn(name = "hotel_fk")
	private Hotel hotel;
	
	private int disp;
	private TipoHabitacion tipo;
	private double precNoch;
	
	/**
	 * Constructor sin parametros para bbdd jpa
	 */
	public Habitacion() {
	}
	
	/**
	 * Constructor con parametros
	 * @param id id en bbdd
	 * @param hotel hotel a la que esta asignada
	 * @param disponibles cuantas hay dispnibles
	 * @param tipo tipo de habitacion del enum
	 * @param precioPorNoche precio por noche
	 */
	public Habitacion(long id, Hotel hotel, int disponibles, TipoHabitacion tipo, double precioPorNoche) {
		super();
		this.id = id;
		this.hotel = hotel;
		this.disp = disponibles;
		this.tipo = tipo;
		this.precNoch = precioPorNoche;
	}

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public Hotel getHotel() {
		return hotel;
	}

	public void setHotel(Hotel hotel) {
		this.hotel = hotel;
	}

	public int getDisponibles() {
		return disp;
	}

	public void setDisponibles(int disponibles) {
		this.disp = disponibles;
	}

	public TipoHabitacion getTipo() {
		return tipo;
	}

	public void setTipo(TipoHabitacion tipo) {
		this.tipo = tipo;
	}

	public double getPrecioPorNoche() {
		return precNoch;
	}

	public void setPrecioPorNoche(double precioPorNoche) {
		this.precNoch = precioPorNoche;
	}

	@Override
	public String toString() {
		return "Habitacion [id=" + id + ", hotel=" + hotel + ", disponibles=" + disp + ", tipo=" + tipo
				+ ", precioPorNoche=" + precNoch + "]";
	}

	@Override
	public int hashCode() {
		return Objects.hash(Integer.valueOf(disp), hotel, Long.valueOf(id), Double.valueOf(precNoch),
				tipo);
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		Habitacion other = (Habitacion) obj;
		return disp == other.disp && Objects.equals(hotel, other.hotel) && id == other.id
				&& Double.doubleToLongBits(precNoch) == Double.doubleToLongBits(other.precNoch)
				&& tipo == other.tipo;
	}

	
	
}
