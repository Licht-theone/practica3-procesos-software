package es.unican.ps.cliente;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import es.unican.ps.clases.Habitacion;
import es.unican.ps.clases.Hotel;
import es.unican.ps.clases.Reserva;
import es.unican.ps.clases.ReservaTipoHabitacion;
import es.unican.ps.enums.TipoHabitacion;
import es.unican.ps.interfaces.IHotelDAO;
import es.unican.ps.interfaces.IReservaDAO;
import es.unican.ps.utils.GestorBloqueos;

@ExtendWith(MockitoExtension.class)
public class GestionReservasUsuarioTest {

	@Mock
	private IReservaDAO reservaDAOMock;

	@Mock
	private IHotelDAO hotelDAOMock;

	@Mock
	private GestorBloqueos gestorMock;

	@InjectMocks
	private GestionReservasUsuario sut;

	@Test
	public void testConsultarDisponibilidad_PUNEG01() {
		long idHotel = 1L;
		LocalDate entrada = LocalDate.of(2026, 7, 10);
		LocalDate salida = LocalDate.of(2026, 7, 15);

		Hotel hotel = new Hotel();
		hotel.setId(idHotel);
		hotel.setNombre("Bahia");
		Habitacion doble = new Habitacion(1L, hotel, 5, TipoHabitacion.DOBLE, 100.0);
		Habitacion suite = new Habitacion(2L, hotel, 2, TipoHabitacion.SUITE, 250.0);
		hotel.addHabitacion(doble);
		hotel.addHabitacion(suite);

		when(hotelDAOMock.verHotelId(idHotel)).thenReturn(hotel);
		when(reservaDAOMock.listarReservasHotel("Bahia")).thenReturn(new ArrayList<>());
		when(gestorMock.consultarHabitacionesBloqueadas(doble)).thenReturn(0);
		when(gestorMock.consultarHabitacionesBloqueadas(suite)).thenReturn(0);

		List<Habitacion> resultado = sut.consultarDisponibilidad(idHotel, entrada, salida);

		assertNotNull(resultado, "La lista de habitaciones disponibles no deberia ser null");
		assertEquals(2, resultado.size());
		assertEquals(TipoHabitacion.DOBLE, resultado.get(0).getTipo());
		assertEquals(5, resultado.get(0).getDisponibles());
		assertEquals(100.0, resultado.get(0).getPrecioPorNoche());
		assertEquals(TipoHabitacion.SUITE, resultado.get(1).getTipo());
		assertEquals(2, resultado.get(1).getDisponibles());
		assertEquals(250.0, resultado.get(1).getPrecioPorNoche());
	}

	@Test
	public void testConsultarDisponibilidad_PUNEG02() {
		long idHotel = 1L;
		LocalDate entrada = LocalDate.of(2026, 7, 10);
		LocalDate salida = LocalDate.of(2026, 7, 15);

		Hotel hotel = new Hotel();
		hotel.setId(idHotel);
		hotel.setNombre("Bahia");
		Habitacion doble = new Habitacion(1L, hotel, 5, TipoHabitacion.DOBLE, 100.0);
		hotel.addHabitacion(doble);

		Reserva reservaSolapada = new Reserva();
		reservaSolapada.setFechaEntrada(LocalDate.of(2026, 7, 12));
		reservaSolapada.setFechaSalida(LocalDate.of(2026, 7, 16));
		reservaSolapada.addLineaReserva(new ReservaTipoHabitacion(1L, reservaSolapada, 2, doble));

		when(hotelDAOMock.verHotelId(idHotel)).thenReturn(hotel);
		when(reservaDAOMock.listarReservasHotel("Bahia")).thenReturn(List.of(reservaSolapada));
		when(gestorMock.consultarHabitacionesBloqueadas(doble)).thenReturn(1);

		List<Habitacion> resultado = sut.consultarDisponibilidad(idHotel, entrada, salida);

		assertEquals(1, resultado.size());
		assertEquals(TipoHabitacion.DOBLE, resultado.get(0).getTipo());
		assertEquals(2, resultado.get(0).getDisponibles(), "Deberian quedar 2 habitaciones disponibles (5 - 2 - 1)");
	}

	@Test
	public void testConsultarDisponibilidad_PUNEG03() {
		long idHotel = 1L;
		LocalDate entrada = LocalDate.of(2026, 7, 10);
		LocalDate salida = LocalDate.of(2026, 7, 15);

		Hotel hotel = new Hotel();
		hotel.setId(idHotel);
		hotel.setNombre("Bahia");
		Habitacion doble = new Habitacion(1L, hotel, 5, TipoHabitacion.DOBLE, 100.0);
		hotel.addHabitacion(doble);

		Reserva reservaAnterior = new Reserva();
		reservaAnterior.setFechaEntrada(LocalDate.of(2026, 7, 5));
		reservaAnterior.setFechaSalida(LocalDate.of(2026, 7, 10));
		reservaAnterior.addLineaReserva(new ReservaTipoHabitacion(1L, reservaAnterior, 5, doble));

		Reserva reservaPosterior = new Reserva();
		reservaPosterior.setFechaEntrada(LocalDate.of(2026, 7, 15));
		reservaPosterior.setFechaSalida(LocalDate.of(2026, 7, 20));
		reservaPosterior.addLineaReserva(new ReservaTipoHabitacion(2L, reservaPosterior, 5, doble));

		when(hotelDAOMock.verHotelId(idHotel)).thenReturn(hotel);
		when(reservaDAOMock.listarReservasHotel("Bahia")).thenReturn(List.of(reservaAnterior, reservaPosterior));
		when(gestorMock.consultarHabitacionesBloqueadas(doble)).thenReturn(0);

		List<Habitacion> resultado = sut.consultarDisponibilidad(idHotel, entrada, salida);

		assertEquals(1, resultado.size());
		assertEquals(TipoHabitacion.DOBLE, resultado.get(0).getTipo());
		assertEquals(5, resultado.get(0).getDisponibles(), "Las reservas en fechas adyacentes no deberian restar disponibilidad");
	}

	@Test
	public void testConsultarDisponibilidad_PUNEG04() {
		long idHotel = 1L;
		LocalDate entrada = LocalDate.of(2026, 7, 10);
		LocalDate salida = LocalDate.of(2026, 7, 15);

		Hotel hotel = new Hotel();
		hotel.setId(idHotel);
		hotel.setNombre("Bahia");
		Habitacion doble = new Habitacion(1L, hotel, 3, TipoHabitacion.DOBLE, 100.0);
		hotel.addHabitacion(doble);

		Reserva reservaSolapada = new Reserva();
		reservaSolapada.setFechaEntrada(LocalDate.of(2026, 7, 11));
		reservaSolapada.setFechaSalida(LocalDate.of(2026, 7, 14));
		reservaSolapada.addLineaReserva(new ReservaTipoHabitacion(1L, reservaSolapada, 2, doble));

		when(hotelDAOMock.verHotelId(idHotel)).thenReturn(hotel);
		when(reservaDAOMock.listarReservasHotel("Bahia")).thenReturn(List.of(reservaSolapada));
		when(gestorMock.consultarHabitacionesBloqueadas(doble)).thenReturn(1);

		List<Habitacion> resultado = sut.consultarDisponibilidad(idHotel, entrada, salida);

		assertNotNull(resultado);
		assertTrue(resultado.isEmpty(), "No deberia haber habitaciones disponibles cuando libres es 0");
	}

	@Test
	public void testConsultarDisponibilidad_PUNEG05() {
		long idHotelInexistente = 99L;
		LocalDate entrada = LocalDate.of(2026, 7, 10);
		LocalDate salida = LocalDate.of(2026, 7, 15);

		when(hotelDAOMock.verHotelId(idHotelInexistente)).thenReturn(null);

		List<Habitacion> resultado = sut.consultarDisponibilidad(idHotelInexistente, entrada, salida);

		assertNotNull(resultado, "La lista devuelta no deberia ser null");
		assertTrue(resultado.isEmpty(), "Deberia devolver lista vacia si el hotel no existe");
	}
}
