package es.unican.ps.cliente;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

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
import es.unican.ps.clases.Reserva;
import es.unican.ps.interfaces.IGestionReservasUsuario;
import es.unican.ps.interfaces.IReservaDAO;
import jakarta.ejb.embeddable.EJBContainer;

public class GestionReservasUsuarioIT {

 
	private static final String JNDI_RESERVA_DAO =
	        "java:global/ejb-app/UCHotelesDAO-0_0_1-SNAPSHOT/ReservaDAO!es.unican.ps.interfaces.IReservaDAO";
	private static final String JNDI_GESTION_RESERVAS =
	        "java:global/ejb-app/UCHotelesBusiness-0_0_1-SNAPSHOT/GestionReservasUsuario!es.unican.ps.interfaces.IGestionReservasUsuario";

    private static EJBContainer ec;
    private static IReservaDAO reservaDAO;

    private IGestionReservasUsuario sut;
    private List<Long> reservasCreadas;

    @BeforeAll
    public static void initContainer() throws Exception {
        Map<String, Object> properties = new HashMap<>();
        properties.put("org.glassfish.ejb.embedded.glassfish.installation.root", System.getenv("GLASSFISH_HOME"));

        ec = EJBContainer.createEJBContainer(properties);
        reservaDAO = (IReservaDAO) ec.getContext().lookup(JNDI_RESERVA_DAO);
    }

    @BeforeEach
    public void setUp() throws Exception {
        // Nueva instancia del @Stateful para aislar cada prueba
        sut = (IGestionReservasUsuario) ec.getContext().lookup(JNDI_GESTION_RESERVAS);
        reservasCreadas = new ArrayList<>();
    }

    @AfterEach
    public void tearDown() {
        // Limpieza de los datos creados en la BBDD durante el test
        for (Long id : reservasCreadas) {
            reservaDAO.borrarReserva(id);
        }
        reservasCreadas.clear();
    }

    @AfterAll
    public static void closeContainer() throws Exception {
        if (ec != null) {
            ec.close();
        }
    }

    // Método auxiliar para evitar repetir código de creación y registro de limpieza
    private long crearReservaDePrueba(String dni, String nombre) {
        DatosCliente datos = new DatosCliente(dni, nombre, null, null, null);
        Reserva reservaPreparada = new Reserva();
        reservaPreparada.setCliente(datos);

        Reserva insertada = reservaDAO.crearReserva(reservaPreparada);
        assertNotNull(insertada, "No se pudo insertar la reserva de prueba en BBDD");
        long id = insertada.getId();
        reservasCreadas.add(id);
        return id;
    }

    @Test
    public void testConsultarReserva_PI01() {
        String dni = "12345678A";
        long idInsertado = crearReservaDePrueba(dni, "Juan");

        Reserva resultado = sut.consultarReserva(idInsertado, dni);

        assertNotNull(resultado, "La reserva no deberia ser null");
        assertEquals(dni, resultado.getCliente().getDni());
    }

    @Test
    public void testConsultarReserva_PI02() {
        String dniCorrecto = "87654321B";
        String dniMalo = "12345678A";
        long idInsertado = crearReservaDePrueba(dniCorrecto, "Maria");

        Reserva resultado = sut.consultarReserva(idInsertado, dniMalo);

        assertNull(resultado, "Deberia ser nulo al no coincidir el dni");
    }

    @Test
    public void testConsultarReserva_PI03() {
        long idInvalido = 99999L;
        String dniCorrecto = "87654321B";

        Reserva resultado = sut.consultarReserva(idInvalido, dniCorrecto);

        assertNull(resultado, "La reserva deberia ser null por id invalido");
    }

    @Test
    public void testConsultarReserva_PI04() {
        long idInsertado = crearReservaDePrueba("11223344C", "Pedro");

        Reserva resultado = sut.consultarReserva(idInsertado, null);

        assertNull(resultado, "El dni es nulo, la reserva deberia ser nula");
    }
}