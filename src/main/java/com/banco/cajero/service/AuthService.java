package com.banco.cajero.service;

import com.banco.cajero.entity.Cliente;
import com.banco.cajero.repository.ClienteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AuthService {

    @Autowired
    private ClienteRepository clienteRepository;

    public AuthResult autenticar(String numeroDocumento, String pin) {
        Optional<Cliente> clienteOpt = clienteRepository.findById(numeroDocumento);

        if (clienteOpt.isEmpty()) {
            return new AuthResult(false, "Cliente no encontrado.", null);
        }

        Cliente cliente = clienteOpt.get();

        if (cliente.estaBloqueado()) {
            return new AuthResult(false, "Usuario bloqueado. Debe esperar 10 minutos.", null);
        }

        if (!cliente.getPin().equals(pin)) {
            cliente.registrarIntentoFallido();
            clienteRepository.save(cliente);
            if (cliente.estaBloqueado()) {
                return new AuthResult(false, "PIN incorrecto. Usuario bloqueado por 3 intentos fallidos.", null);
            }
            int intentosRestantes = 3 - cliente.getIntentosFallidos();
            return new AuthResult(false, "PIN incorrecto. Intentos restantes: " + intentosRestantes, null);
        }

        // Login exitoso, se reinician intentos
        cliente.reiniciarIntentos();
        clienteRepository.save(cliente);

        return new AuthResult(true, "Autenticación exitosa.", cliente);
    }

    public static class AuthResult {
        public boolean exito;
        public String mensaje;
        public Cliente cliente;

        public AuthResult(boolean exito, String mensaje, Cliente cliente) {
            this.exito = exito;
            this.mensaje = mensaje;
            this.cliente = cliente;
        }
    }
}
