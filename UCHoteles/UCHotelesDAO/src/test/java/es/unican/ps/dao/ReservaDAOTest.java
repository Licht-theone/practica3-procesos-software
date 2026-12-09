package es.unican.ps.dao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import es.unican.ps.clases.Reserva;
import jakarta.persistence.EntityExistsException;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceException;

@ExtendWith(MockitoExtension.class)
public class ReservaDAOTest {

	@Mock
	private EntityManager emMock;

	@InjectMocks
	private ReservaDAO sut;

	@Test
	public void testCrearReserva_PUDAO01() {
		Reserva reserva = new Reserva();
		reserva.setFechaEntrada(LocalDate.of(2026, 7, 10));
		reserva.setFechaSalida(LocalDate.of(2026, 7, 15));

		Reserva resultado = sut.crearReserva(reserva);

		assertEquals(reserva, resultado);
		verify(emMock, times(1)).persist(reserva);
		verify(emMock, times(1)).flush();
	}

	@Test
	public void testCrearReserva_PUDAO02() {
		Reserva reservaNula = null;

		doThrow(new IllegalArgumentException("No se puede persistir un objeto null"))
			.when(emMock).persist(reservaNula);

		Reserva resultado = sut.crearReserva(reservaNula);

		assertNull(resultado);
		verify(emMock, times(1)).persist(reservaNula);
		verify(emMock, never()).flush();
	}

	@Test
	public void testCrearReserva_PUDAO03() {
		Reserva reserva = new Reserva();
		reserva.setId(1L);

		doThrow(new EntityExistsException())
			.when(emMock).persist(reserva);

		Reserva resultado = sut.crearReserva(reserva);

		assertNull(resultado);
		verify(emMock, times(1)).persist(reserva);
		verify(emMock, never()).flush();
	}

	@Test
	public void testCrearReserva_PUDAO04() {
		Reserva reserva = new Reserva();
		reserva.setFechaEntrada(LocalDate.of(2026, 7, 10));
		reserva.setFechaSalida(LocalDate.of(2026, 7, 15));

		doThrow(new PersistenceException())
			.when(emMock).persist(reserva);

		Reserva resultado = sut.crearReserva(reserva);

		assertNull(resultado);
		verify(emMock, times(1)).persist(reserva);
		verify(emMock, never()).flush();
	}
}
