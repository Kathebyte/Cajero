package com.banco.cajero.controller;

import com.banco.cajero.repository.ClienteRepository;
import com.banco.cajero.service.AuthService;
import com.banco.cajero.service.CajeroService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class CajeroController {

    @Autowired
    private CajeroService cajeroService;

    @Autowired
    private AuthService authService;

    @Autowired
    private ClienteRepository clienteRepository;

    @GetMapping("/cajero/status")
    public ResponseEntity<?> getCajeroStatus() {
        return ResponseEntity.ok(cajeroService.obtenerDisponibilidadCajero());
    }

    @PostMapping("/auth/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> credenciales) {
        String doc = credenciales.get("documento");
        String pin = credenciales.get("pin");
        AuthService.AuthResult result = authService.autenticar(doc, pin);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/cliente/{doc}/saldo")
    public ResponseEntity<?> consultarSaldo(@PathVariable String doc) {
        return clienteRepository.findById(doc)
                .map(c -> ResponseEntity.ok(Map.of("exito", true, "saldo", c.getSaldo(), "nombre", c.getNombre())))
                .orElse(ResponseEntity.badRequest().body(Map.of("exito", false, "mensaje", "Cliente no encontrado")));
    }

    @PostMapping("/cliente/{doc}/retirar")
    public ResponseEntity<?> retirar(@PathVariable String doc, @RequestBody Map<String, Double> payload) {
        Double monto = payload.get("monto");
        CajeroService.RetiroResult result = cajeroService.retirar(doc, monto);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/cliente/{doc}/transferir")
    public ResponseEntity<?> transferir(@PathVariable String doc, @RequestBody Map<String, Object> payload) {
        String docDestino = payload.get("docDestino").toString();
        Double monto = Double.valueOf(payload.get("monto").toString());
        CajeroService.OperationResult result = cajeroService.transferir(doc, docDestino, monto);
        return ResponseEntity.ok(result);
    }
}
