package Tarjeta;

import Usuario.Usuario;

import java.util.Locale;

public class Tarjeta {
    public static final double PASAJE_NORMAL = 0.35;
    public static final double PASAJE_PREFERENCIAL = 0.17;

    private final Usuario usuario;
    private double saldo;

    public Tarjeta(Usuario usuario) {
        if (usuario == null) {
            throw new IllegalArgumentException("La tarjeta debe tener un usuario asignado.");
        }
        this.usuario = usuario;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public double getSaldo() {
        return saldo;
    }

    public void cargarSaldo(double monto) {
        if (monto <= 0) {
            throw new IllegalArgumentException("El monto a cargar debe ser mayor que cero.");
        }
        saldo += monto;
    }

    public double pagarPasaje() {
        double tarifa = calcularTarifa();
        if (saldo < tarifa) {
            throw new IllegalStateException("Saldo insuficiente. Saldo actual: " + formatearDinero(saldo));
        }


        saldo -= tarifa;
        return tarifa;
    }

    public double calcularTarifa() {
        return usuario.isPreferencial() ? PASAJE_PREFERENCIAL : PASAJE_NORMAL;
    }

    public String resumen() {
        return usuario + ", saldo=" + formatearDinero(saldo) + ", tarifa=" + formatearDinero(calcularTarifa());
    }

    public static String formatearDinero(double valor) {
        return String.format(Locale.US, "$%.2f", valor);
    }
}
