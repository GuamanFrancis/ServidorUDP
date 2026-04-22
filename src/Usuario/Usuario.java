package Usuario;

import java.util.regex.Pattern;

public class Usuario {
    private static final Pattern CORREO_VALIDO = Pattern.compile("^[\\w.-]+@[\\w.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern NOMBRE_VALIDO = Pattern.compile("^[A-Za-zÁÉÍÓÚáéíóúÑñ ]{2,60}$");
    private static final Pattern CEDULA_VALIDA = Pattern.compile("^\\d{10}$");
    private static final Pattern TELEFONO_VALIDO = Pattern.compile("^09\\d{8}$");

    private final String cedula;
    private String nombre;
    private String correo;
    private String telefono;
    private boolean preferencial;

    public Usuario(String cedula, String nombre, String correo, String telefono, boolean preferencial) {
        this.cedula = validarCedula(cedula);
        this.nombre = validarNombre(nombre);
        this.correo = validarCorreo(correo);
        this.telefono = validarTelefono(telefono);
        this.preferencial = preferencial;
    }

    public String getCedula() {
        return cedula;
    }

    public String getNombre() {
        return nombre;
    }

    public String getCorreo() {
        return correo;
    }

    public String getTelefono() {
        return telefono;
    }

    public boolean isPreferencial() {
        return preferencial;
    }

    public void setNombre(String nombre) {
        this.nombre = validarNombre(nombre);
    }

    public void setCorreo(String correo) {
        this.correo = validarCorreo(correo);
    }

    public void setTelefono(String telefono) {
        this.telefono = validarTelefono(telefono);
    }

    public void setPreferencial(boolean preferencial) {
        this.preferencial = preferencial;
    }

    private static String validarTexto(String valor, String campo) {
        if (valor == null || valor.trim().isEmpty()) {
            throw new IllegalArgumentException("El campo " + campo + " es obligatorio.");
        }
        return valor.trim();
    }

    private static String validarCorreo(String correo) {
        String correoLimpio = validarTexto(correo, "correo");
        if (!CORREO_VALIDO.matcher(correoLimpio).matches()) {
            throw new IllegalArgumentException("El correo no tiene un formato valido.");
        }
        return correoLimpio;
    }

    private static String validarCedula(String cedula) {
        String cedulaLimpia = validarTexto(cedula, "cedula");
        if (!CEDULA_VALIDA.matcher(cedulaLimpia).matches()) {
            throw new IllegalArgumentException("La cedula debe tener exactamente 10 digitos.");
        }
        return cedulaLimpia;
    }

    private static String validarNombre(String nombre) {
        String nombreLimpio = validarTexto(nombre, "nombre").replaceAll("\\s+", " ");
        if (!NOMBRE_VALIDO.matcher(nombreLimpio).matches()) {
            throw new IllegalArgumentException("El nombre solo debe tener letras y espacios, entre 2 y 60 caracteres.");
        }
        return nombreLimpio;
    }

    private static String validarTelefono(String telefono) {
        String telefonoLimpio = validarTexto(telefono, "telefono");
        if (!TELEFONO_VALIDO.matcher(telefonoLimpio).matches()) {
            throw new IllegalArgumentException("El telefono debe tener 10 digitos y empezar con 09.");
        }
        return telefonoLimpio;
    }

    @Override
    public String toString() {
        return "cedula=" + cedula
                + ", nombre=" + nombre
                + ", correo=" + correo
                + ", telefono=" + telefono
                + ", preferencial=" + preferencial;
    }
}
