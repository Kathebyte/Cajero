package com.banco.cajero.service;

import com.banco.cajero.entity.Cajero;
import com.banco.cajero.entity.Cliente;
import com.banco.cajero.repository.CajeroRepository;
import com.banco.cajero.repository.ClienteRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class DataLoader {

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private CajeroRepository cajeroRepository;

    @PostConstruct
    public void init() {
        // Cargar 3 clientes iniciales solicitados en el ejercicio
        if (clienteRepository.count() == 0) {
            Cliente c1 = new Cliente();
            c1.setNumeroDocumento("11111111");
            c1.setNombre("Katherine Benjumea");
            c1.setPin("1234");
            c1.setSaldo(1500000.0);
            clienteRepository.save(c1);

            Cliente c2 = new Cliente();
            c2.setNumeroDocumento("222222");
            c2.setNombre("Cristian Gutierrez");
            c2.setPin("4321");
            c2.setSaldo(2500000.0);
            clienteRepository.save(c2);

            Cliente c3 = new Cliente();
            c3.setNumeroDocumento("30003000");
            c3.setNombre("Melisa Mesa");
            c3.setPin("0000");
            c3.setSaldo(200000.0);
            clienteRepository.save(c3);
        }

        // Cargar billetes en el cajero
        if (cajeroRepository.count() == 0) {
            Cajero cajero = new Cajero();
            cajero.setBilletes10k(150);
            cajero.setBilletes20k(200);
            cajero.setBilletes50k(100);
            cajero.setBilletes100k(50);

            cajeroRepository.save(cajero);
        }
    }
}
