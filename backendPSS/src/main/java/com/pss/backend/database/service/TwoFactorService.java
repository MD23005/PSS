package com.pss.backend.database.service;

import com.pss.backend.database.entity.Codigo2FA;
import com.pss.backend.database.repository.Codigo2faRepository;
import com.pss.backend.database.repository.VendedorRepository;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class TwoFactorService {

    private static final int MINUTOS_EXPIRACION = 5;
    private static final int MAX_INTENTOS = 5;

    private final Codigo2faRepository codigo2faRepository;
    private final VendedorRepository usuarioRepository;
    private final JavaMailSender mailSender;
    private final SecureRandom secureRandom = new SecureRandom();

    public TwoFactorService(
            Codigo2faRepository codigo2faRepository,
            VendedorRepository usuarioRepository,
            JavaMailSender mailSender) {
        this.codigo2faRepository = codigo2faRepository;
        this.usuarioRepository = usuarioRepository;
        this.mailSender = mailSender;
    }

    @Transactional
    public void enviarCodigo(String emailRaw) {
        if (emailRaw == null || emailRaw.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El correo es obligatorio");
        }

        String email = emailRaw.trim().toLowerCase();

        if (!usuarioRepository.existsByEmail(email)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Vendedor no registrado en el sistema");
        }

        // Invalidar códigos previos sin usar para evitar códigos viejos activos
        List<Codigo2FA> pendientes = codigo2faRepository.findAllByEmailAndUsadoFalse(email);
        for (Codigo2FA previo : pendientes) {
            previo.setUsado(true);
        }
        codigo2faRepository.saveAll(pendientes);

        String codigo = String.format("%04d", secureRandom.nextInt(10000));

        Codigo2FA nuevoCodigo = new Codigo2FA();
        nuevoCodigo.setEmail(email);
        nuevoCodigo.setCodigo(codigo);
        nuevoCodigo.setExpiraEn(LocalDateTime.now().plusMinutes(MINUTOS_EXPIRACION));
        nuevoCodigo.setUsado(false);
        nuevoCodigo.setIntentosFallidos(0);
        codigo2faRepository.save(nuevoCodigo);

        SimpleMailMessage mensaje = new SimpleMailMessage();
        mensaje.setTo(email);
        mensaje.setSubject("Código de verificación 2FA");
        mensaje.setText(
                "Tu código de verificación de 4 dígitos es: " + codigo + "\n"
                        + "Este código expira en " + MINUTOS_EXPIRACION + " minutos."
        );
        mailSender.send(mensaje);
    }

    @Transactional
    public boolean verificarCodigo(String emailRaw, String codigoIngresado) {
        if (emailRaw == null || codigoIngresado == null || emailRaw.isBlank() || codigoIngresado.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Correo y código son obligatorios");
        }

        String email = emailRaw.trim().toLowerCase();
        String codigo = codigoIngresado.trim();

        Codigo2FA registro = codigo2faRepository.findTopByEmailAndUsadoFalseOrderByIdDesc(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "No hay un código 2FA activo"));

        if (LocalDateTime.now().isAfter(registro.getExpiraEn())) {
            registro.setUsado(true);
            codigo2faRepository.save(registro);
            throw new ResponseStatusException(HttpStatus.GONE, "El código 2FA ha expirado");
        }

        if (registro.getIntentosFallidos() >= MAX_INTENTOS) {
            registro.setUsado(true);
            codigo2faRepository.save(registro);
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "Límite de intentos excedido");
        }

        if (!registro.getCodigo().equals(codigo)) {
            registro.setIntentosFallidos(registro.getIntentosFallidos() + 1);
            if (registro.getIntentosFallidos() >= MAX_INTENTOS) {
                registro.setUsado(true);
            }
            codigo2faRepository.save(registro);
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Código 2FA incorrecto");
        }

        registro.setUsado(true);
        codigo2faRepository.save(registro);
        return true;
    }
}
