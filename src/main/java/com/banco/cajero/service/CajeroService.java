package com.banco.cajero.service;

import com.banco.cajero.entity.Cajero;
import com.banco.cajero.entity.Cliente;
import com.banco.cajero.entity.Transaccion;
import com.banco.cajero.repository.CajeroRepository;
import com.banco.cajero.repository.ClienteRepository;
import com.banco.cajero.repository.TransaccionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

@Service
public class CajeroService {

    @Autowired
    private CajeroRepository cajeroRepository;

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private TransaccionRepository transaccionRepository;

    public Map<String, Object> obtenerDisponibilidadCajero() {
        Cajero cajero = cajeroRepository.findAll().get(0);
        Map<String, Object> disponibilidad = new LinkedHashMap<>();

        disponibilidad.put("billetes10k", cajero.getBilletes10k());
        disponibilidad.put("billetes20k", cajero.getBilletes20k());
        disponibilidad.put("billetes50k", cajero.getBilletes50k());
        disponibilidad.put("billetes100k", cajero.getBilletes100k());
        disponibilidad.put("total", cajero.getTotalDisponible());

        // Determinar qué falta
        StringBuilder faltantes = new StringBuilder();
        if (cajero.getBilletes10k() == 0)
            faltantes.append("10.000, ");
        if (cajero.getBilletes20k() == 0)
            faltantes.append("20.000, ");
        if (cajero.getBilletes50k() == 0)
            faltantes.append("50.000, ");
        if (cajero.getBilletes100k() == 0)
            faltantes.append("100.000, ");

        if (faltantes.length() > 0) {
            String f = faltantes.toString();
            disponibilidad.put("mensaje",
                    "Falta disponibilidad de los siguientes valores de billetes: " + f.substring(0, f.length() - 2));
            disponibilidad.put("todosDisponibles", false);
        } else {
            disponibilidad.put("mensaje", "Hay disponibilidad de todos los billetes.");
            disponibilidad.put("todosDisponibles", true);
        }

        return disponibilidad;
    }

    @Transactional
    public RetiroResult retirar(String numeroDocumento, double monto) {
        if (monto <= 0 || monto % 10000 != 0) {
            return new RetiroResult(false, "El monto debe ser múltiplo de 10.000.");
        }

        Cliente cliente = clienteRepository.findById(numeroDocumento).orElse(null);
        if (cliente == null)
            return new RetiroResult(false, "Cliente no encontrado.");

        if (cliente.getSaldo() < monto) {
            return new RetiroResult(false, "Saldo insuficiente para el retiro.");
        }

        Cajero cajero = cajeroRepository.findAll().get(0);
        if (cajero.getTotalDisponible() < monto) {
            return new RetiroResult(false, "El cajero no tiene dinero suficiente para esta operación.");
        }

        // Lógica para descontar billetes (algoritmo avaro)
        int m = (int) monto;
        int req100 = Math.min(m / 100000, cajero.getBilletes100k());
        m -= req100 * 100000;

        int req50 = Math.min(m / 50000, cajero.getBilletes50k());
        m -= req50 * 50000;

        int req20 = Math.min(m / 20000, cajero.getBilletes20k());
        m -= req20 * 20000;

        int req10 = Math.min(m / 10000, cajero.getBilletes10k());
        m -= req10 * 10000;

        if (m > 0) {
            return new RetiroResult(false, "El cajero no tiene la combinación de billetes exacta para este monto.");
        }

        // Si se puede retirar, actualizar
        cajero.setBilletes100k(cajero.getBilletes100k() - req100);
        cajero.setBilletes50k(cajero.getBilletes50k() - req50);
        cajero.setBilletes20k(cajero.getBilletes20k() - req20);
        cajero.setBilletes10k(cajero.getBilletes10k() - req10);
        cajeroRepository.save(cajero);

        cliente.retirar(monto);
        clienteRepository.save(cliente);

        Transaccion t = new Transaccion(numeroDocumento, "RETIRO", monto);
        transaccionRepository.save(t);

        return new RetiroResult(true, "Retiro exitoso. Billetes entregados: 100k: " + req100 + ", 50k: " + req50
                + ", 20k: " + req20 + ", 10k: " + req10);
    }

    @Transactional
    public OperationResult transferir(String docOrigen, String docDestino, double monto) {
        if (monto <= 0)
            return new OperationResult(false, "Monto inválido.");

        if (docOrigen.equals(docDestino)) {
            return new OperationResult(false, "No puedes transferir a ti mismo.");
        }

        Cliente origen = clienteRepository.findById(docOrigen).orElse(null);
        Cliente destino = clienteRepository.findById(docDestino).orElse(null);

        if (origen == null)
            return new OperationResult(false, "Cuenta origen no encontrada.");
        if (destino == null)
            return new OperationResult(false, "Cuenta destino no encontrada.");

        if (origen.getSaldo() < monto) {
            return new OperationResult(false, "Saldo insuficiente para transferir.");
        }

        origen.retirar(monto);
        destino.consignar(monto);

        clienteRepository.save(origen);
        clienteRepository.save(destino);

        transaccionRepository.save(new Transaccion(docOrigen, "TRANSFERENCIA_ENVIO", monto));
        transaccionRepository.save(new Transaccion(docDestino, "TRANSFERENCIA_RECIBO", monto));

        return new OperationResult(true,
                "Transferencia de " + monto + " al usuario " + destino.getNombre() + " existosa.");
    }

    public static class RetiroResult {
        public boolean exito;
        public String mensaje;

        public RetiroResult(boolean exito, String mensaje) {
            this.exito = exito;
            this.mensaje = mensaje;
        }
    }

    public static class OperationResult {
        public boolean exito;
        public String mensaje;

        public OperationResult(boolean exito, String mensaje) {
            this.exito = exito;
            this.mensaje = mensaje;
        }
    }
}
