package com.pss.backend.database.service;

import com.pss.backend.database.entity.Usuario;
import com.pss.backend.database.repository.UsuarioRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public Usuario sincronizarUsuario(Usuario datosEntrada) {
        if (datosEntrada == null || datosEntrada.getEmail() == null || datosEntrada.getEmail().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El correo electrónico es obligatorio");
        }

        String emailNormalizado = datosEntrada.getEmail().trim().toLowerCase();
        Optional<Usuario> existentePorEmail = usuarioRepository.findByEmail(emailNormalizado);
        Optional<Usuario> existentePorDui = (datosEntrada.getDui() != null && !datosEntrada.getDui().isBlank())
                ? usuarioRepository.findByDui(datosEntrada.getDui().trim())
                : Optional.empty();

        Usuario usuario = existentePorEmail.orElseGet(() -> existentePorDui.orElseGet(Usuario::new));

        usuario.setNombres(datosEntrada.getNombres());
        usuario.setApellidos(datosEntrada.getApellidos());
        usuario.setDui(datosEntrada.getDui());
        usuario.setTelefono(datosEntrada.getTelefono());
        usuario.setEmail(emailNormalizado);

        if (datosEntrada.getPassword() != null && !datosEntrada.getPassword().isBlank()) {
            String passRaw = datosEntrada.getPassword();
            if (!esHashBCrypt(passRaw)) {
                usuario.setPassword(passwordEncoder.encode(passRaw));
            } else {
                usuario.setPassword(passRaw);
            }
        }

        usuario.setDepartamento(datosEntrada.getDepartamento());
        usuario.setRol(datosEntrada.getRol());
        usuario.setImagenDuiUri(datosEntrada.getImagenDuiUri());
        usuario.setSincronizado(true);
        usuario.setUltimoIntentoSync(System.currentTimeMillis());

        return usuarioRepository.save(usuario);
    }

    public Usuario login(String email, String password) {
        if (email == null || password == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenciales inválidas");
        }

        Usuario usuario = usuarioRepository.findByEmail(email.trim().toLowerCase())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenciales inválidas"));

        if (usuario.getPassword() == null || !passwordEncoder.matches(password, usuario.getPassword())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenciales inválidas");
        }

        return usuario;
    }

    private boolean esHashBCrypt(String valor) {
        return valor.startsWith("$2a$") || valor.startsWith("$2b$") || valor.startsWith("$2y$");
    }

    public List<Usuario> listarTodos() {
        return usuarioRepository.findAllByOrderByIdDesc();
    }

    public Usuario buscarPorId(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
    }

    public Usuario buscarPorEmail(String email) {
        return usuarioRepository.findByEmail(email.trim().toLowerCase())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
    }

    @Transactional
    public void eliminar(Long id) {
        if (!usuarioRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado");
        }
        usuarioRepository.deleteById(id);
    }
}