package es.unican.ps.cliente;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import es.unican.ps.clases.DatosCliente;
import es.unican.ps.clases.DatosPago;
import es.unican.ps.clases.Habitacion;
import es.unican.ps.clases.Hotel;
import es.unican.ps.clases.Reserva;
import es.unican.ps.clases.ReservaTipoHabitacion;
import es.unican.ps.enums.Categoria;
import es.unican.ps.enums.TipoHabitacion;
import es.unican.ps.enums.TipoTarjeta;
import es.unican.ps.interfaces.IGestionReservasUsuario;
import es.unican.ps.interfaces.IHotelDAO;
import es.unican.ps.interfaces.IReservaDAO;
import jakarta.ejb.embeddable.EJBContainer;

public class GestionReservasUsuarioIT {

	private static final String JNDI_RESERVA_DAO =
	        "java:global/ejb-app/UCHotelesDAO-0_0_1-SNAPSHOT/ReservaDAO!es.unican.ps.interfaces.IReservaDAO";
	private static final String JNDI_HOTEL_DAO =
	        "java:global/ejb-app/UCHotelesDAO-0_0_1-SNAPSHOT/HotelDAO!es.unican.ps.interfaces.IHotelDAO";
	private static final String JNDI_GESTION_RESERVAS =
	        "java:global/ejb-app/UCHotelesBusiness-0_0_1-SNAPSHOT/GestionReservasUsuario!es.unican.ps.interfaces.IGestionReservasUsuario";

    private static EJBContainer ec;
    private static IReservaDAO reservaDAO;
    private static IHotelDAO hotelDAO;

    private IGestionReservasUsuario sut;
    private List<Long> reservasCreadas;
    private List<Long> hotelesCreados;
    private List<BloqueoPrueba> bloqueosCreados;

    private static class BloqueoPrueba {
        long idHotel;
        TipoHabitacion tipo;
        int cantidad;

        BloqueoPrueba(long idHotel, TipoHabitacion tipo, int cantidad) {
            this.idHotel = idHotel;
            this.tipo = tipo;
            this.cantidad = cantidad;
        }
    }

    @BeforeAll
    public static void initContainer() throws Exception {
        Map<String, Object> properties = new HashMap<>();
        properties.put("org.glassfish.ejb.embedded.glassfish.installation.root", System.getenv("GLASSFISH_HOME"));

        ec = EJBContainer.createEJBContainer(properties);
        reservaDAO = (IReservaDAO) ec.getContext().lookup(JNDI_RESERVA_DAO);
        hotelDAO = (IHotelDAO) ec.getContext().lookup(JNDI_HOTEL_DAO);
    }

    @BeforeEach
    public void setUp() throws Exception {
        // Nueva instancia del @Stateful para aislar cada prueba
        sut = (IGestionReservasUsuario) ec.getContext().lookup(JNDI_GESTION_RESERVAS);
        reservasCreadas = new ArrayList<>();
        hotelesCreados = new ArrayList<>();
        bloqueosCreados = new ArrayList<>();
    }

    @AfterEach
    public void tearDown() {
        // Liberacion de bloqueos temporales creados durante el test
        for (BloqueoPrueba b : bloqueosCreados) {
            sut.liberarHabitaciones(b.idHotel, b.tipo, b.cantidad);
        }
        bloqueosCreados.clear();

        // Limpieza de los datos creados en la BBDD durante el test (primero reservas, luego hoteles)
        for (Long id : reservasCreadas) {
            reservaDAO.borrarReserva(id);
        }
        reservasCreadas.clear();

        for (Long id : hotelesCreados) {
            hotelDAO.borrarHotel(id);
        }
        hotelesCreados.clear();
    }

    @AfterAll
    public static void closeContainer() throws Exception {
        if (ec != null) {
            ec.close();
        }
    }

    private Hotel crearHotelDePrueba(String nombre, Habitacion... habitaciones) {
        Hotel hotel = new Hotel();
        hotel.setNombre(nombre);
        hotel.setLocalidad("Santander");
        hotel.setDireccion("Calle Prueba 1");
        hotel.setCategoria(Categoria.FOUR_STARS);
        for (Habitacion h : habitaciones) {
            hotel.addHabitacion(h);
        }

        Hotel insertado = hotelDAO.crearHotel(hotel);
        assertNotNull(insertado, "No se pudo insertar el hotel de prueba en BBDD");
        hotelesCreados.add(insertado.getId());
        return insertado;
    }

    private Reserva crearReservaDePrueba(Hotel hotel, Habitacion habitacion, int numHabitaciones,
            LocalDate entrada, LocalDate salida) {
        Reserva reserva = new Reserva();
        reserva.setHotel(hotel);
        reserva.setFechaEntrada(entrada);
        reserva.setFechaSalida(salida);
        reserva.setCliente(new DatosCliente("12345678A", "Juan", "Perez", "Lopez", "juan@test.com"));
        reserva.setDatosPago(new DatosPago("1111222233334444", "123", 12, 2028, TipoTarjeta.VISA));

        ReservaTipoHabitacion linea = new ReservaTipoHabitacion();
        linea.setHabitacion(habitacion);
        linea.setNumHabitaciones(numHabitaciones);
        reserva.addLineaReserva(linea);

        Reserva insertada = reservaDAO.crearReserva(reserva);
        assertNotNull(insertada, "No se pudo insertar la reserva de prueba en BBDD");
        reservasCreadas.add(insertada.getId());
        return insertada;
    }

    private void registrarBloqueoDePrueba(long idHotel, TipoHabitacion tipo, int cantidad,
            LocalDate entrada, LocalDate salida) {
        sut.consultarDisponibilidad(idHotel, entrada, salida);
        boolean bloqueado = sut.bloquearHabitaciones(idHotel, tipo, cantidad);
        assertTrue(bloqueado, "No se pudo registrar el bloqueo de prueba");
        bloqueosCreados.add(new BloqueoPrueba(idHotel, tipo, cantidad));
    }

    @Test
    public void testConsultarDisponibilidad_PI01() {
        LocalDate entrada = LocalDate.of(2026, 7, 10);
        LocalDate salida = LocalDate.of(2026, 7, 15);

        Habitacion doble = new Habitacion();
        doble.setTipo(TipoHabitacion.DOBLE);
        doble.setDisponibles(5);
        doble.setPrecioPorNoche(100.0);

        Habitacion suite = new Habitacion();
        suite.setTipo(TipoHabitacion.SUITE);
        suite.setDisponibles(2);
        suite.setPrecioPorNoche(250.0);

        Hotel hotel = crearHotelDePrueba("HotelIT_PI01", doble, suite);

        List<Habitacion> resultado = sut.consultarDisponibilidad(hotel.getId(), entrada, salida);

        assertNotNull(resultado, "La lista de habitaciones disponibles no deberia ser null");
        assertEquals(2, resultado.size());

        Habitacion resDoble = resultado.stream()
                .filter(h -> h.getTipo() == TipoHabitacion.DOBLE).findFirst().orElse(null);
        Habitacion resSuite = resultado.stream()
                .filter(h -> h.getTipo() == TipoHabitacion.SUITE).findFirst().orElse(null);

        assertNotNull(resDoble);
        assertEquals(5, resDoble.getDisponibles());
        assertEquals(100.0, resDoble.getPrecioPorNoche());

        assertNotNull(resSuite);
        assertEquals(2, resSuite.getDisponibles());
        assertEquals(250.0, resSuite.getPrecioPorNoche());
    }

    @Test
    public void testConsultarDisponibilidad_PI02() {
        LocalDate entrada = LocalDate.of(2026, 7, 10);
        LocalDate salida = LocalDate.of(2026, 7, 15);

        Habitacion doble = new Habitacion();
        doble.setTipo(TipoHabitacion.DOBLE);
        doble.setDisponibles(5);
        doble.setPrecioPorNoche(100.0);

        Hotel hotel = crearHotelDePrueba("HotelIT_PI02", doble);
        Habitacion doblePersistida = hotel.getHabitaciones().get(0);

        crearReservaDePrueba(hotel, doblePersistida, 2,
                LocalDate.of(2026, 7, 12), LocalDate.of(2026, 7, 16));
        registrarBloqueoDePrueba(hotel.getId(), TipoHabitacion.DOBLE, 1, entrada, salida);

        List<Habitacion> resultado = sut.consultarDisponibilidad(hotel.getId(), entrada, salida);

        assertEquals(1, resultado.size());
        assertEquals(TipoHabitacion.DOBLE, resultado.get(0).getTipo());
        assertEquals(2, resultado.get(0).getDisponibles(), "Deberian quedar 2 habitaciones disponibles (5 - 2 - 1)");
    }

    @Test
    public void testConsultarDisponibilidad_PI03() {
        LocalDate entrada = LocalDate.of(2026, 7, 10);
        LocalDate salida = LocalDate.of(2026, 7, 15);

        Habitacion doble = new Habitacion();
        doble.setTipo(TipoHabitacion.DOBLE);
        doble.setDisponibles(5);
        doble.setPrecioPorNoche(100.0);

        Hotel hotel = crearHotelDePrueba("HotelIT_PI03", doble);
        Habitacion doblePersistida = hotel.getHabitaciones().get(0);

        crearReservaDePrueba(hotel, doblePersistida, 5,
                LocalDate.of(2026, 7, 5), LocalDate.of(2026, 7, 10));
        crearReservaDePrueba(hotel, doblePersistida, 5,
                LocalDate.of(2026, 7, 15), LocalDate.of(2026, 7, 20));

        List<Habitacion> resultado = sut.consultarDisponibilidad(hotel.getId(), entrada, salida);

        assertEquals(1, resultado.size());
        assertEquals(TipoHabitacion.DOBLE, resultado.get(0).getTipo());
        assertEquals(5, resultado.get(0).getDisponibles(), "Las reservas en fechas adyacentes no deberian restar disponibilidad");
    }

    @Test
    public void testConsultarDisponibilidad_PI04() {
        LocalDate entrada = LocalDate.of(2026, 7, 10);
        LocalDate salida = LocalDate.of(2026, 7, 15);

        Habitacion doble = new Habitacion();
        doble.setTipo(TipoHabitacion.DOBLE);
        doble.setDisponibles(3);
        doble.setPrecioPorNoche(100.0);

        Hotel hotel = crearHotelDePrueba("HotelIT_PI04", doble);
        Habitacion doblePersistida = hotel.getHabitaciones().get(0);

        crearReservaDePrueba(hotel, doblePersistida, 2,
                LocalDate.of(2026, 7, 11), LocalDate.of(2026, 7, 14));
        registrarBloqueoDePrueba(hotel.getId(), TipoHabitacion.DOBLE, 1, entrada, salida);

        List<Habitacion> resultado = sut.consultarDisponibilidad(hotel.getId(), entrada, salida);

        assertNotNull(resultado);
        assertTrue(resultado.isEmpty(), "No deberia haber habitaciones disponibles cuando libres es 0");
    }

    @Test
    public void testConsultarDisponibilidad_PI05() {
        long idHotelInexistente = 99999L;
        LocalDate entrada = LocalDate.of(2026, 7, 10);
        LocalDate salida = LocalDate.of(2026, 7, 15);

        List<Habitacion> resultado = sut.consultarDisponibilidad(idHotelInexistente, entrada, salida);

        assertNotNull(resultado, "La lista devuelta no deberia ser null");
        assertTrue(resultado.isEmpty(), "Deberia devolver lista vacia si el hotel no existe");
    }
}
