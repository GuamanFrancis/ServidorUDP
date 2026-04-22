public class Test {
    public static void main(String[] args) {
        serverUDP.limpiarDatos();

        verificarContiene(
                serverUDP.procesarMensaje("Juan Perez,1750093971,juan@gmail.com,SI,0994281137"),
                "OK:",
                "Registro directo"
        );

        verificarContiene(
                serverUDP.procesarMensaje("CARGAR 1750093971;1.00"),
                "Saldo actual: $1.00",
                "Carga de saldo"
        );

        verificarContiene(
                serverUDP.procesarMensaje("PAGAR 1750093971"),
                "OK: pasaje pagado",
                "Pago de pasaje"
        );

        verificarContiene(
                serverUDP.procesarMensaje("CONSULTAR 1750093971"),
                "cedula=1750093971",
                "Consulta de usuario"
        );

        verificarContiene(
                serverUDP.procesarMensaje("REGISTRAR 12345678901;Ana;ana@gmail.com;0991112222;NO"),
                "ERROR: La cedula debe tener exactamente 10 digitos.",
                "Validacion de cedula"
        );

        verificarContiene(
                serverUDP.procesarMensaje("REGISTRAR 1234567890;Ana123;ana@gmail.com;0991112222;NO"),
                "ERROR: El nombre solo debe tener letras y espacios",
                "Validacion de nombre"
        );

        verificarContiene(
                serverUDP.procesarMensaje("REGISTRAR 1234567890;Ana;anagmail.com;0991112222;NO"),
                "ERROR: El correo no tiene un formato valido.",
                "Validacion de correo"
        );

        verificarContiene(
                serverUDP.procesarMensaje("REGISTRAR 1234567890;Ana;ana@gmail.com;123;NO"),
                "ERROR: El telefono debe tener 10 digitos y empezar con 09.",
                "Validacion de telefono"
        );

        System.out.println("Pruebas finalizadas correctamente.");
    }

    private static void verificarContiene(String respuesta, String esperado, String prueba) {
        if (!respuesta.contains(esperado)) {
            throw new IllegalStateException(prueba + " fallo. Respuesta: " + respuesta);
        }
        System.out.println(prueba + ": OK");
    }
}
