package com.banco.cajero.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

@Entity
@Getter
@Setter
public class Transaccion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String numeroDocumentoCliente;

    private String tipo; // RETIRO, TRANSFERENCIA_ENVIO, TRANSFERENCIA_RECIBO, CONSIGNACION

    private double monto;

    private LocalDateTime fecha;

    public Transaccion() {
    }

    public Transaccion(String numeroDocumentoCliente, String tipo, double monto) {
        this.numeroDocumentoCliente = numeroDocumentoCliente;
        this.tipo = tipo;
        this.monto = monto;
        this.fecha = LocalDateTime.now();
    }
}
