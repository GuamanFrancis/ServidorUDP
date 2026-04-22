import Tarjeta.Tarjeta;
import Usuario.Usuario;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class serverUDP {
    private static final int PUERTO_POR_DEFECTO = 5000;
    private static final int TAMANO_BUFFER = 2048;
    private static final Map<String, Tarjeta> tarjetas = new ConcurrentHashMap<>();

    public static void main(String[] args) {
        int puerto = obtenerPuerto(args);
        iniciar(puerto);
    }

    public static void iniciar(int puerto) {
        try (DatagramSocket socket = new DatagramSocket(puerto)) {
            System.out.println("Servidor UDP iniciado en el puerto " + puerto);

            while (true) {
                DatagramPacket paqueteRecibido = recibirPaquete(socket);
                String mensaje = leerMensaje(paqueteRecibido);
                String respuesta = procesarMensaje(mensaje);

                enviarRespuesta(socket, paqueteRecibido, respuesta);
                System.out.println("Cliente "
                        + paqueteRecibido.getAddress().getHostAddress()
                        + ":" + paqueteRecibido.getPort()
                        + " -> " + mensaje
                        + " | " + respuesta);
            }
        } catch (IOException e) {
            System.err.println("No se pudo iniciar el servidor UDP: " + e.getMessage());
        }
    }

    private static DatagramPacket recibirPaquete(DatagramSocket socket) throws IOException {
        byte[] buffer = new byte[TAMANO_BUFFER];
        DatagramPacket paquete = new DatagramPacket(buffer, buffer.length);
        socket.receive(paquete);
        return paquete;
    }

    private static String leerMensaje(DatagramPacket paquete) {
        return new String(paquete.getData(), 0, paquete.getLength(), StandardCharsets.UTF_8).trim();
    }

    private static void enviarRespuesta(DatagramSocket socket, DatagramPacket solicitud, String respuesta)
            throws IOException {
        byte[] datos = respuesta.getBytes(StandardCharsets.UTF_8);
        DatagramPacket paqueteRespuesta = new DatagramPacket(
                datos,
                datos.length,
                solicitud.getAddress(),
                solicitud.getPort()
        );
        socket.send(paqueteRespuesta);
    }

    static String procesarMensaje(String mensaje) {
        if (mensaje == null || mensaje.isBlank()) {
            return "ERROR: comando vacio.";
        }

        String[] partes = mensaje.split(" ", 2);
        String comando = partes[0].trim().toUpperCase();
        String datos = partes.length > 1 ? partes[1].trim() : "";

        try {
            switch (comando) {
                case "REGISTRAR":
                    return registrar(datos);
                case "CARGAR":
                    return cargarSaldo(datos);
                case "PAGAR":
                    return pagarPasaje(datos);
                case "CONSULTAR":
                    return consultar(datos);
                case "LISTAR":
                    return listarUsuarios();
                default:
                    return registrarDirecto(mensaje);
            }
        } catch (IllegalArgumentException | IllegalStateException e) {
            return "ERROR: " + e.getMessage();
        }
    }

    private static String registrar(String datos) {
        String[] campos = separarCampos(datos, 5);
        String cedula = campos[0];
        Usuario usuario = new Usuario(
                cedula,
                campos[1],
                campos[2],
                campos[3],
                leerPreferencial(campos[4])
        );

        if (tarjetas.putIfAbsent(cedula, new Tarjeta(usuario)) != null) {
            throw new IllegalArgumentException("Ya existe un usuario con cedula " + cedula + ".");
        }

        return "OK: usuario registrado y tarjeta asignada. " + usuario;
    }

    private static String registrarDirecto(String datos) {
        String[] campos = separarCampos(datos, 5, ",");
        Usuario usuario = new Usuario(
                campos[1],
                campos[0],
                campos[2],
                campos[4],
                leerPreferencial(campos[3])
        );

        if (tarjetas.putIfAbsent(usuario.getCedula(), new Tarjeta(usuario)) != null) {
            throw new IllegalArgumentException("Ya existe un usuario con cedula " + usuario.getCedula() + ".");
        }

        return "OK: usuario registrado y tarjeta asignada. " + usuario;
    }

    private static String cargarSaldo(String datos) {
        String[] campos = separarCampos(datos, 2);
        Tarjeta tarjeta = buscarTarjeta(campos[0]);
        double monto = leerMonto(campos[1]);

        tarjeta.cargarSaldo(monto);
        return "OK: saldo cargado. Saldo actual: " + Tarjeta.formatearDinero(tarjeta.getSaldo());
    }

    private static String pagarPasaje(String cedula) {
        Tarjeta tarjeta = buscarTarjeta(cedula);
        double tarifa = tarjeta.pagarPasaje();
        return "OK: pasaje pagado por " + Tarjeta.formatearDinero(tarifa)
                + ". Saldo actual: " + Tarjeta.formatearDinero(tarjeta.getSaldo());
    }

    private static String consultar(String cedula) {
        Tarjeta tarjeta = buscarTarjeta(cedula);
        return "OK: " + tarjeta.resumen();
    }

    private static String listarUsuarios() {
        if (tarjetas.isEmpty()) {
            return "OK: no hay usuarios registrados.";
        }

        StringBuilder respuesta = new StringBuilder("OK: usuarios registrados:");
        for (Tarjeta tarjeta : tarjetas.values()) {
            respuesta.append(System.lineSeparator()).append("- ").append(tarjeta.resumen());
        }
        return respuesta.toString();
    }

    private static Tarjeta buscarTarjeta(String cedula) {
        String cedulaLimpia = validarCedula(cedula);
        Tarjeta tarjeta = tarjetas.get(cedulaLimpia);
        if (tarjeta == null) {
            throw new IllegalArgumentException("No existe un usuario con cedula " + cedulaLimpia + ".");
        }
        return tarjeta;
    }

    private static String[] separarCampos(String datos, int cantidadEsperada) {
        return separarCampos(datos, cantidadEsperada, ";");
    }

    private static String[] separarCampos(String datos, int cantidadEsperada, String separador) {
        String[] campos = datos.split(separador, -1);
        if (campos.length != cantidadEsperada) {
            throw new IllegalArgumentException("Formato invalido.");
        }

        for (int i = 0; i < campos.length; i++) {
            campos[i] = validarTexto(campos[i], "campo " + (i + 1));
        }
        return campos;
    }

    private static String validarTexto(String valor, String campo) {
        if (valor == null || valor.trim().isEmpty()) {
            throw new IllegalArgumentException("El campo " + campo + " es obligatorio.");
        }
        return valor.trim();
    }

    private static double leerMonto(String valor) {
        try {
            double monto = Double.parseDouble(valor.replace(',', '.'));
            if (!Double.isFinite(monto) || monto <= 0 || monto > 100) {
                throw new IllegalArgumentException("El monto debe ser mayor que cero y maximo 100.");
            }
            return monto;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("El monto debe ser numerico.");
        }
    }

    private static String validarCedula(String cedula) {
        String cedulaLimpia = validarTexto(cedula, "cedula");
        if (!cedulaLimpia.matches("\\d{10}")) {
            throw new IllegalArgumentException("La cedula debe tener exactamente 10 digitos.");
        }
        return cedulaLimpia;
    }

    private static boolean leerPreferencial(String valor) {
        if ("true".equalsIgnoreCase(valor) || "si".equalsIgnoreCase(valor)) {
            return true;
        }
        if ("false".equalsIgnoreCase(valor) || "no".equalsIgnoreCase(valor)) {
            return false;
        }
        throw new IllegalArgumentException("El campo preferencial debe ser true, false, si o no.");
    }

    private static int obtenerPuerto(String[] args) {
        if (args.length == 0) {
            return PUERTO_POR_DEFECTO;
        }

        try {
            int puerto = Integer.parseInt(args[0]);
            if (puerto < 1 || puerto > 65535) {
                throw new NumberFormatException();
            }
            return puerto;
        } catch (NumberFormatException e) {
            System.err.println("Puerto invalido. Se usara el puerto " + PUERTO_POR_DEFECTO + ".");
            return PUERTO_POR_DEFECTO;
        }
    }

    static void limpiarDatos() {
        tarjetas.clear();
    }
}
