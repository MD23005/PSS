package com.pss.backend.database.service;

import com.pss.backend.database.entity.Vendedor;
import com.pss.backend.database.repository.VendedorRepository;
import java.security.SecureRandom;
import java.util.List;
import java.util.Optional;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class VendedorService {

    private final VendedorRepository vendedorRepository;
    private final PasswordEncoder passwordEncoder;
    private static final String ALIAS_CHARS =
            "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
    private static final SecureRandom RANDOM = new SecureRandom();

    public VendedorService(VendedorRepository vendedorRepository, PasswordEncoder passwordEncoder) {
        this.vendedorRepository = vendedorRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public Vendedor sincronizarVendedor(Vendedor datosEntrada) {
        if (datosEntrada == null || datosEntrada.getEmail() == null || datosEntrada.getEmail().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El correo electrónico del vendedor es obligatorio");
        }

        String emailNormalizado = datosEntrada.getEmail().trim().toLowerCase();
        Optional<Vendedor> existentePorEmail = vendedorRepository.findByEmail(emailNormalizado);
        Optional<Vendedor> existentePorDui = (datosEntrada.getDui() != null && !datosEntrada.getDui().isBlank())
                ? vendedorRepository.findByDui(datosEntrada.getDui().trim())
                : Optional.empty();

        Vendedor vendedor = existentePorEmail.orElseGet(() -> existentePorDui.orElseGet(Vendedor::new));

        // Generar el alias solamente si es un registro nuevo o un vendedor antiguo sin alias.
        // Nunca se toma el alias enviado por el cliente.
        if (vendedor.getAliasPublico() == null || vendedor.getAliasPublico().isBlank()) {
            vendedor.setAliasPublico(generarAliasPublico());
        }

        vendedor.setNombres(datosEntrada.getNombres());
        vendedor.setApellidos(datosEntrada.getApellidos());
        vendedor.setDui(datosEntrada.getDui());
        vendedor.setTelefono(datosEntrada.getTelefono());
        vendedor.setEmail(emailNormalizado);

        if (datosEntrada.getPassword() != null && !datosEntrada.getPassword().isBlank()) {
            String passRaw = datosEntrada.getPassword();
            if (!esHashBCrypt(passRaw)) {
                vendedor.setPassword(passwordEncoder.encode(passRaw));
            } else {
                vendedor.setPassword(passRaw);
            }
        }

        vendedor.setDepartamento(datosEntrada.getDepartamento());
        vendedor.setImagenDuiUri(datosEntrada.getImagenDuiUri());
        vendedor.setSincronizado(true);
        vendedor.setUltimoIntentoSync(System.currentTimeMillis());

        return vendedorRepository.save(vendedor);
    }

    public Vendedor login(String email, String password) {
        if (email == null || password == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenciales inválidas");
        }

        Vendedor vendedor = vendedorRepository.findByEmail(email.trim().toLowerCase())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenciales inválidas"));

        if (vendedor.getPassword() == null || !passwordEncoder.matches(password, vendedor.getPassword())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenciales inválidas");
        }

        return vendedor;
    }

    private String generarAliasPublico() {
        // Formato: user + 10 caracteres alfanuméricos aleatorios.
        for (int intento = 0; intento < 10; intento++) {
            StringBuilder alias = new StringBuilder("user");
            for (int i = 0; i < 10; i++) {
                alias.append(ALIAS_CHARS.charAt(RANDOM.nextInt(ALIAS_CHARS.length())));
            }

            String candidato = alias.toString();
            if (!vendedorRepository.existsByAliasPublico(candidato)) {
                return candidato;
            }
        }

        throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "No fue posible generar un alias público único. Intente nuevamente");
    }

    private boolean esHashBCrypt(String valor) {
        return valor.startsWith("$2a$") || valor.startsWith("$2b$") || valor.startsWith("$2y$");
    }

    public List<Vendedor> listarTodos() {
        return vendedorRepository.findAllByOrderByIdDesc();
    }

    public Vendedor buscarPorId(Long id) {
        return vendedorRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Vendedor no encontrado"));
    }

    public Vendedor buscarPorEmail(String email) {
        return vendedorRepository.findByEmail(email.trim().toLowerCase())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Vendedor no encontrado"));
    }

    @Transactional
    public void eliminar(Long id) {
        if (!vendedorRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Vendedor no encontrado");
        }
        vendedorRepository.deleteById(id);
    }
}