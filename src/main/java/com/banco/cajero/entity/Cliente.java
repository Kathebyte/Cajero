package com.banco.cajero.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

@Entity
@Getter
@Setter
public class Cliente {

    @Id
    private String numeroDocumento;

    private String nombre;

    private String pin;

    private double saldo;

    private int intentosFallidos = 0;

    private LocalDateTime tiempoBloqueo;

    public boolean estaBloqueado() {
        if (tiempoBloqueo == null) {
            return false;
        }
        if (LocalDateTime.now().isBefore(tiempoBloqueo.plusMinutes(10))) {
            return true;
        }
        // Si ya pasaron los 10 minutos, desbloquear
        this.intentosFallidos = 0;
        this.tiempoBloqueo = null;
        return false;
    }

    public void registrarIntentoFallido() {
        this.intentosFallidos++;
        if (this.intentosFallidos >= 3) {
            this.tiempoBloqueo = LocalDateTime.now();
        }
    }

    public void reiniciarIntentos() {
        this.intentosFallidos = 0;
        this.tiempoBloqueo = null;
    }

    public void consignar(double monto) {
        if (monto > 0) {
            this.saldo += monto;
        }
    }

    public void retirar(double monto) {
        if (monto > 0 && this.saldo >= monto) {
            this.saldo -= monto;
        }
    }

    public double consultarSaldo() {
        return this.saldo;
    }
}
