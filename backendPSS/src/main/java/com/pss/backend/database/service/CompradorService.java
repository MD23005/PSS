package com.pss.backend.database.service;

import com.pss.backend.database.entity.Comprador;
import com.pss.backend.database.repository.CompradorRepository;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.security.SecureRandom;
import java.util.List;

@Service
public class CompradorService {

    private final CompradorRepository compradorRepository;
    private final PasswordEncoder passwordEncoder;

    private static final String ALIAS_CHARS =
            "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";

    private static final SecureRandom RANDOM = new SecureRandom();

    public CompradorService(
            CompradorRepository compradorRepository,
            PasswordEncoder passwordEncoder) {

        this.compradorRepository = compradorRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // Registrar un comprador nuevo.
    @Transactional
    public Comprador registrarComprador(Comprador comprador) {

        validarDatosRegistro(comprador);

        String email = comprador.getEmail().trim().toLowerCase();
        comprador.setEmail(email);

        if (compradorRepository.findByEmail(email).isPresent()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "El correo electrónico ya está registrado");
        }

        if (comprador.getDui() != null &&
                !comprador.getDui().isBlank() &&
                compradorRepository.findByDui(
                        comprador.getDui().trim()).isPresent()) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "El DUI ya está registrado");
        }

        comprador.setDui(
                comprador.getDui() != null &&
                        !comprador.getDui().isBlank()
                        ? comprador.getDui().trim()
                        : null
        );

        comprador.setAliasPublico(generarAliasPublico());

        comprador.setPassword(
                prepararPassword(comprador.getPassword())
        );

        comprador.setSincronizado(true);
        comprador.setUltimoIntentoSync(System.currentTimeMillis());

        return compradorRepository.save(comprador);
    }

    // Sincronización inicial: no permite modificar cuentas existentes.
    // Para actualizar una cuenta se debe validar su identidad.
    @Transactional
    public Comprador sincronizarComprador(Comprador datosEntrada) {
        return registrarComprador(datosEntrada);
    }

    // Validar inicio de sesión.
    @Transactional(readOnly = true)
    public Comprador login(String email, String password) {

        if (email == null || email.isBlank() ||
                password == null || password.isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Credenciales inválidas");
        }

        Comprador comprador = compradorRepository
                .findByEmail(email.trim().toLowerCase())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Credenciales inválidas"));

        if (comprador.getPassword() == null ||
                !passwordEncoder.matches(
                        password,
                        comprador.getPassword())) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Credenciales inválidas");
        }

        return comprador;
    }

    // Validar datos obligatorios del registro.
    private void validarDatosRegistro(Comprador comprador) {

        if (comprador == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Los datos del comprador son obligatorios");
        }

        if (comprador.getEmail() == null ||
                comprador.getEmail().isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El correo electrónico es obligatorio");
        }

        if (comprador.getPassword() == null ||
                comprador.getPassword().isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La contraseña es obligatoria");
        }

        if (comprador.getNombres() == null ||
                comprador.getNombres().isBlank() ||
                comprador.getApellidos() == null ||
                comprador.getApellidos().isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Los nombres y apellidos son obligatorios");
        }
    }

    // Preparar contraseña sin aplicar BCrypt dos veces.
    private String prepararPassword(String password) {

        if (esHashBCrypt(password)) {
            return password;
        }

        return passwordEncoder.encode(password);
    }

    private boolean esHashBCrypt(String valor) {

        return valor != null &&
                (valor.startsWith("$2a$") ||
                 valor.startsWith("$2b$") ||
                 valor.startsWith("$2y$"));
    }

    // Generar alias público único.
    private String generarAliasPublico() {

        for (int intento = 0; intento < 10; intento++) {

            StringBuilder alias = new StringBuilder("user");

            for (int i = 0; i < 10; i++) {
                alias.append(
                        ALIAS_CHARS.charAt(
                                RANDOM.nextInt(ALIAS_CHARS.length())
                        )
                );
            }

            String candidato = alias.toString();

            if (compradorRepository
                    .findByAliasPublico(candidato).isEmpty()) {

                return candidato;
            }
        }

        throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "No fue posible generar un alias público único");
    }

    // Obtener todos los compradores.
    @Transactional(readOnly = true)
    public List<Comprador> obtenerTodos() {
        return compradorRepository.findAll();
    }

    // Buscar comprador por ID.
    @Transactional(readOnly = true)
    public Comprador obtenerPorId(Long id) {

        return compradorRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Comprador no encontrado"));
    }

    // Buscar comprador por correo.
    @Transactional(readOnly = true)
    public Comprador obtenerPorEmail(String email) {

        if (email == null || email.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El correo electrónico es obligatorio");
        }

        return compradorRepository
                .findByEmail(email.trim().toLowerCase())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Comprador no encontrado"));
    }

    // Actualizar datos de un comprador.
    @Transactional
    public Comprador actualizarComprador(
            Long id,
            Comprador datosActualizados) {

        if (datosActualizados == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Los datos de actualización son obligatorios");
        }

        Comprador comprador = obtenerPorId(id);

        if (datosActualizados.getEmail() != null &&
                !datosActualizados.getEmail().isBlank() &&
                !datosActualizados.getEmail().trim().equalsIgnoreCase(
                        comprador.getEmail())) {

            String nuevoEmail =
                    datosActualizados.getEmail().trim().toLowerCase();

            if (compradorRepository.findByEmail(nuevoEmail).isPresent()) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "El correo electrónico ya está registrado");
            }

            comprador.setEmail(nuevoEmail);
        }

        if (datosActualizados.getAliasPublico() != null &&
                !datosActualizados.getAliasPublico().isBlank() &&
                !datosActualizados.getAliasPublico().equals(
                        comprador.getAliasPublico())) {

            if (compradorRepository.findByAliasPublico(
                    datosActualizados.getAliasPublico()).isPresent()) {

                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "El alias público ya está registrado");
            }

            comprador.setAliasPublico(
                    datosActualizados.getAliasPublico());
        }

        if (datosActualizados.getNombres() != null) {
            comprador.setNombres(datosActualizados.getNombres());
        }

        if (datosActualizados.getApellidos() != null) {
            comprador.setApellidos(datosActualizados.getApellidos());
        }

        if (datosActualizados.getTelefono() != null) {
            comprador.setTelefono(datosActualizados.getTelefono());
        }

        if (datosActualizados.getDepartamento() != null) {
            comprador.setDepartamento(datosActualizados.getDepartamento());
        }

        if (datosActualizados.getImagenDuiUri() != null) {
            comprador.setImagenDuiUri(datosActualizados.getImagenDuiUri());
        }

        return compradorRepository.save(comprador);
    }
}

