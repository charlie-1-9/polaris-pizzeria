package com.epiis.app.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import com.epiis.app.dataaccess.ClienteRepository;
import com.epiis.app.entity.Cliente;
import com.epiis.app.service.EmailService;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@RestController
@RequestMapping("api/auth")
public class AuthController {

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private EmailService emailService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // Almacena OTPs: email -> {code, timestamp, dni}
    private final ConcurrentHashMap<String, OTPData> otpStore = new ConcurrentHashMap<>();

    // Simula consulta RENIEC - DNIs de prueba
    private static final Map<String, Map<String, String>> RENIEC_DB = new HashMap<>();
    static {
        addReniec("00000001", "RENE", "BARDALES", "AHUANARI");
        addReniec("70707070", "LEANDRO DANIEL", "FERNANDES", "SOLIS");
        addReniec("12345678", "JUAN", "PEREZ", "GARCIA");
        addReniec("11111111", "MARIA", "LOPEZ", "TORRES");
        addReniec("99999999", "CARLOS", "RAMIREZ", "SILVA");
    }

    private static void addReniec(String dni, String nombres, String ap, String am) {
        Map<String, String> data = new HashMap<>();
        data.put("nombres", nombres);
        data.put("apellido_paterno", ap);
        data.put("apellido_materno", am);
        data.put("dni", dni);
        RENIEC_DB.put(dni, data);
    }

    // Paso 1: Verificar DNI en RENIEC
    @PostMapping("/registro-dni")
    public ResponseEntity<Map<String, Object>> registroDni(@RequestBody Map<String, String> body) {
        String dni = body.get("dni");
        Map<String, String> datos = RENIEC_DB.get(dni);

        Map<String, Object> resp = new HashMap<>();
        if (datos != null) {
            resp.put("success", true);
            resp.put("datos", datos);
        } else {
            resp.put("success", false);
            resp.put("error", "DNI no encontrado en RENIEC");
        }
        return ResponseEntity.ok(resp);
    }

    // Paso 2: Enviar codigo OTP al email (REAL via Gmail SMTP)
    @PostMapping("/enviar-codigo-email")
    public ResponseEntity<Map<String, Object>> enviarCodigoEmail(@RequestBody Map<String, String> body) {
        String email = body.get("email");
        String dni = body.get("dni");

        String code = String.format("%06d", new Random().nextInt(999999));
        otpStore.put(email, new OTPData(code, System.currentTimeMillis(), dni));

        Map<String, Object> resp = new HashMap<>();
        try {
            emailService.sendOtpCode(email, code);
            resp.put("success", true);
            resp.put("mensaje", "Codigo enviado al email " + email);
            resp.put("codigo", code); // fallback en caso SMTP falle
        } catch (Exception e) {
            resp.put("success", true);
            resp.put("mensaje", "Codigo generado (email no disponible: " + e.getMessage() + ")");
            resp.put("codigo", code);
        }
        return ResponseEntity.ok(resp);
    }

    // Paso 3: Confirmar OTP y crear cuenta
    @PostMapping("/confirmar-otp")
    public ResponseEntity<Map<String, Object>> confirmarOtp(@RequestBody Map<String, String> body) {
        String email = body.get("email");
        String codigo = body.get("codigo");
        String password = body.get("password");
        String dni = body.get("dni");

        Map<String, Object> resp = new HashMap<>();

        OTPData otpData = otpStore.get(email);
        if (otpData == null) {
            resp.put("success", false);
            resp.put("error", "No se encontro codigo para este email");
            return ResponseEntity.ok(resp);
        }

        if (System.currentTimeMillis() - otpData.timestamp > 300_000) {
            otpStore.remove(email);
            resp.put("success", false);
            resp.put("error", "El codigo ha expirado");
            return ResponseEntity.ok(resp);
        }

        if (!otpData.code.equals(codigo)) {
            resp.put("success", false);
            resp.put("error", "Codigo incorrecto");
            return ResponseEntity.ok(resp);
        }

        if (clienteRepository.existsByDni(dni)) {
            otpStore.remove(email);
            resp.put("success", false);
            resp.put("error", "Ya existe una cuenta con este DNI");
            return ResponseEntity.ok(resp);
        }

        // Obtener datos RENIEC
        Map<String, String> reniec = RENIEC_DB.get(dni);
        if (reniec == null) {
            resp.put("success", false);
            resp.put("error", "DNI no valido");
            return ResponseEntity.ok(resp);
        }

        Cliente cliente = new Cliente();
        cliente.setIdCliente(UUID.randomUUID().toString());
        cliente.setDni(dni);
        cliente.setNombres(reniec.get("nombres"));
        cliente.setApellidoPaterno(reniec.get("apellido_paterno"));
        cliente.setApellidoMaterno(reniec.get("apellido_materno"));
        cliente.setEmail(email);
        cliente.setPassword(passwordEncoder.encode(password));
        clienteRepository.save(cliente);

        otpStore.remove(email);

        resp.put("success", true);
        resp.put("idCliente", cliente.getIdCliente());
        resp.put("nombres", cliente.getNombres());
        resp.put("mensaje", "Cuenta creada exitosamente");
        return ResponseEntity.ok(resp);
    }

    // Login cliente
    @PostMapping("/login-cliente")
    public ResponseEntity<Map<String, Object>> loginCliente(@RequestBody Map<String, String> body) {
        String dni = body.get("dni");
        String password = body.get("password");

        Map<String, Object> resp = new HashMap<>();
        Optional<Cliente> opt = clienteRepository.findByDni(dni);

        if (opt.isEmpty() || !passwordEncoder.matches(password, opt.get().getPassword())) {
            resp.put("success", false);
            resp.put("error", "Cliente no encontrado");
            return ResponseEntity.ok(resp);
        }

        Cliente c = opt.get();
        resp.put("success", true);
        resp.put("dni", c.getDni());
        resp.put("nombres", c.getNombres());
        resp.put("idCliente", c.getIdCliente());
        resp.put("mensaje", "Login exitoso");
        return ResponseEntity.ok(resp);
    }

    private static class OTPData {
        String code;
        long timestamp;
        String dni;

        OTPData(String code, long timestamp, String dni) {
            this.code = code;
            this.timestamp = timestamp;
            this.dni = dni;
        }
    }
}
