package com.minimarket.service.impl;

import com.minimarket.entity.Usuario;
import com.minimarket.exception.OperacionInvalidaException;
import com.minimarket.exception.RecursoNoEncontradoException;
import com.minimarket.repository.UsuarioRepository;
import com.minimarket.service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UsuarioServiceImpl implements UsuarioService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public List<Usuario> findAll() {
        return usuarioRepository.findAll();
    }

    @Override
    public Optional<Usuario> findById(Long id) {
        Optional<Usuario> usuario = usuarioRepository.findById(id);
        if (usuario.isEmpty()) {
            throw new RecursoNoEncontradoException("Usuario no encontrado con id: " + id);
        }
        return usuario;
    }

    @Override
    public Optional<Usuario> findByUsername(String username) {
        return usuarioRepository.findByUsername(username);
    }

    @Override
    public Usuario save(Usuario usuario) {
        validarUsuario(usuario);
        validarUsernameDuplicado(usuario);

        String password = usuario.getPassword();
        if ((password == null || password.isBlank()) && usuario.getId() != null) {
            Usuario existente = usuarioRepository.findById(usuario.getId())
                    .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado con id: " + usuario.getId()));
            usuario.setPassword(existente.getPassword());
        } else if (password != null && !isBCryptHash(password)) {
            usuario.setPassword(passwordEncoder.encode(password));
        }
        return usuarioRepository.save(usuario);
    }

    private boolean isBCryptHash(String password) {
        return password.matches("^\\$2[aby]\\$\\d{2}\\$.{53}$");
    }

    @Override
    public void deleteById(Long id) {
        if (!usuarioRepository.existsById(id)) {
            throw new RecursoNoEncontradoException("Usuario no encontrado con id: " + id);
        }
        usuarioRepository.deleteById(id);
    }

    private void validarUsuario(Usuario usuario) {
        if (usuario == null) {
            throw new OperacionInvalidaException("El usuario es obligatorio");
        }
        if (usuario.getUsername() == null || usuario.getUsername().isBlank()) {
            throw new OperacionInvalidaException("El username es obligatorio");
        }
        if (usuario.getId() == null && (usuario.getPassword() == null || usuario.getPassword().isBlank())) {
            throw new OperacionInvalidaException("La contraseña es obligatoria");
        }
        if (usuario.getId() != null && !usuarioRepository.existsById(usuario.getId())) {
            throw new RecursoNoEncontradoException("Usuario no encontrado con id: " + usuario.getId());
        }
    }

    private void validarUsernameDuplicado(Usuario usuario) {
        usuarioRepository.findByUsername(usuario.getUsername())
                .filter(existente -> usuario.getId() == null || !existente.getId().equals(usuario.getId()))
                .ifPresent(existente -> {
                    throw new OperacionInvalidaException("El username ya existe: " + usuario.getUsername());
                });
    }
}
