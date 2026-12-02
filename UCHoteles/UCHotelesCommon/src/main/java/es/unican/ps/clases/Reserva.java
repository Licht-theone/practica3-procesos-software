package es.unican.ps.clases;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

/**
 * Clase que almacena los detalles de una reserva
 * @author aaron
 */
@Entity
@Table(name = "reservas")
public class Reserva implements Serializable {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long id;
	
	private LocalDate entrada;
	private LocalDate salida;
	
	@OneToMany(mappedBy = "reserva", cascade = CascadeType.ALL, orphanRemoval = true)
	private List<ReservaTipoHabitacion> lineasReserva = new ArrayList<ReservaTipoHabitacion>();
	
	@Embedded
	private DatosCliente cliente;
	
	@Embedded
	private DatosPago pago;
	
	@ManyToOne
	@JoinColumn(name = "hotel_fk")
	private Hotel hotel;
	
	/**
	 * Constructor vacio para bbdd jpa
	 */
	public Reserva() {
	}
	
	/**
	 * Constructor de la clase
	 * @param id id en bbdd
	 * @param fechaEntrada fecha de entrada
	 * @param fechaSalida fecha de salida
	 * @param lineasReserva que tipos de habitacion se han reservado y cuantos de cada
	 * @param cliente datos del cliente
	 * @param datosPago datos del pagos
	 * @param hotel el hotel de la reserva
	 */
	public Reserva(long id, LocalDate fechaEntrada, LocalDate fechaSalida, List<ReservaTipoHabitacion> lineasReserva,
			DatosCliente cliente, DatosPago datosPago, Hotel hotel) {
		super();
		this.id = id;
		this.entrada = fechaEntrada;
		this.salida = fechaSalida;
		this.lineasReserva = lineasReserva;
		this.cliente = cliente;
		this.pago = datosPago;
		this.hotel = hotel;
	}


	public Hotel getHotel() {
		return hotel;
	}

	public void setHotel(Hotel hotel) {
		this.hotel = hotel;
	}

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public LocalDate getFechaEntrada() {
		return entrada;
	}

	public void setFechaEntrada(LocalDate fechaEntrada) {
		this.entrada = fechaEntrada;
	}

	public LocalDate getFechaSalida() {
		return salida;
	}

	public void setFechaSalida(LocalDate fechaSalida) {
		this.salida = fechaSalida;
	}
	
	public List<ReservaTipoHabitacion> getLineasReserva() {
		return lineasReserva;
	}

	public void setLineasReserva(List<ReservaTipoHabitacion> lineasReserva) {
		this.lineasReserva = lineasReserva;
	}
	
	public DatosCliente getCliente() {
		return cliente;
	}

	public void setCliente(DatosCliente cliente) {
		this.cliente = cliente;
	}

	public DatosPago getDatosPago() {
		return pago;
	}

	public void setDatosPago(DatosPago datosPago) {
		this.pago = datosPago;
	}

	public void addLineaReserva(ReservaTipoHabitacion r) {
		if (lineasReserva != null) {
			lineasReserva.add(r);
			r.setReserva(this);
		}
	}

	/**
	 * Metodo que calcula el importe total de la reserva en base a noches, precio por noche de la habitacion
	 * y el tipo de la habitacion
	 * @return el precio total de la reserva
	 */
	public double getImporte() {
		return calcularImporte();
	}
	
	private double calcularImporte() {
		double total = 0;
		long noches = ChronoUnit.DAYS.between(entrada, salida);
		for (ReservaTipoHabitacion res: lineasReserva) {
			total += res.getNumHabitaciones() * (noches * res.getHabitacion().getPrecioPorNoche());
		}
		return total;
	}

	@Override
	public String toString() {
		return "Reserva [id=" + id + ", fechaEntrada=" + entrada + ", fechaSalida=" + salida
				+ ", cliente=" + cliente + ", datosPago=" + pago + ", hotel="
				+ hotel + "]";
	}

	@Override
	public int hashCode() {
		return Objects.hash(cliente, pago, entrada, salida, hotel, Long.valueOf(id));
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		Reserva other = (Reserva) obj;
		return Objects.equals(cliente, other.cliente) && Objects.equals(pago, other.pago)
				&& Objects.equals(entrada, other.entrada) && Objects.equals(salida, other.salida)
				&& Objects.equals(hotel, other.hotel) && id == other.id;
	}

}
