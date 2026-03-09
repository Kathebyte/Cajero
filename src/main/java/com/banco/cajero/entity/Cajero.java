package com.banco.cajero.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class Cajero {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private int billetes10k;
    private int billetes20k;
    private int billetes50k;
    private int billetes100k;

    public double getTotalDisponible() {
        return (billetes10k * 10000.0) +
                (billetes20k * 20000.0) +
                (billetes50k * 50000.0) +
                (billetes100k * 100000.0);
    }
}
