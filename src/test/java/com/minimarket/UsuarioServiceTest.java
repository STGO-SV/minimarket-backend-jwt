package com.minimarket;

import com.minimarket.entity.Usuario;
import com.minimarket.exception.OperacionInvalidaException;
import com.minimarket.exception.RecursoNoEncontradoException;
import com.minimarket.repository.UsuarioRepository;
import com.minimarket.service.impl.UsuarioServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {
    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UsuarioServiceImpl usuarioService;

    @Test
    void creaUsuarioValido() {
        Usuario usuario = usuario(null, "cliente", "clave");
        when(usuarioRepository.findByUsername("cliente")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("clave")).thenReturn("hash");
        when(usuarioRepository.save(usuario)).thenReturn(usuario);

        Usuario resultado = usuarioService.save(usuario);

        assertSame(usuario, resultado);
        verify(usuarioRepository).save(usuario);
    }

    @Test
    void codificaContrasenaNueva() {
        Usuario usuario = usuario(null, "cliente", "clave");
        when(usuarioRepository.findByUsername("cliente")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("clave")).thenReturn("hash");
        ArgumentCaptor<Usuario> captor = ArgumentCaptor.forClass(Usuario.class);

        usuarioService.save(usuario);

        verify(usuarioRepository).save(captor.capture());
        assertEquals("hash", captor.getValue().getPassword());
    }

    @Test
    void noCodificaDosVecesHashBCrypt() {
        String hash = "$2a$10$7EqJtq98hPqEX7fNZaFWoOhiZKc.zO7Yz91tOl8WkF9bA6G7e1B8G";
        Usuario usuario = usuario(null, "cliente", hash);
        when(usuarioRepository.findByUsername("cliente")).thenReturn(Optional.empty());

        usuarioService.save(usuario);

        verify(passwordEncoder, never()).encode(hash);
        verify(usuarioRepository).save(usuario);
    }

    @Test
    void rechazaUsernameVacio() {
        Usuario usuario = usuario(null, " ", "clave");

        assertThrows(OperacionInvalidaException.class, () -> usuarioService.save(usuario));
        verify(usuarioRepository, never()).save(usuario);
    }

    @Test
    void rechazaContrasenaVaciaAlCrear() {
        Usuario usuario = usuario(null, "cliente", " ");

        assertThrows(OperacionInvalidaException.class, () -> usuarioService.save(usuario));
        verify(usuarioRepository, never()).save(usuario);
    }

    @Test
    void rechazaUsernameDuplicado() {
        Usuario usuario = usuario(null, "cliente", "clave");
        when(usuarioRepository.findByUsername("cliente")).thenReturn(Optional.of(usuario(1L, "cliente", "hash")));

        assertThrows(OperacionInvalidaException.class, () -> usuarioService.save(usuario));
        verify(usuarioRepository, never()).save(usuario);
    }

    @Test
    void actualizaConservandoHashExistente() {
        Usuario existente = usuario(1L, "cliente", "hash-existente");
        Usuario actualizacion = usuario(1L, "cliente", null);
        when(usuarioRepository.existsById(1L)).thenReturn(true);
        when(usuarioRepository.findByUsername("cliente")).thenReturn(Optional.of(existente));
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(existente));

        usuarioService.save(actualizacion);

        assertEquals("hash-existente", actualizacion.getPassword());
        verify(usuarioRepository).save(actualizacion);
    }

    @Test
    void actualizaCodificandoContrasenaNueva() {
        Usuario existente = usuario(1L, "cliente", "hash-existente");
        Usuario actualizacion = usuario(1L, "cliente", "nueva");
        when(usuarioRepository.existsById(1L)).thenReturn(true);
        when(usuarioRepository.findByUsername("cliente")).thenReturn(Optional.of(existente));
        when(passwordEncoder.encode("nueva")).thenReturn("hash-nuevo");

        usuarioService.save(actualizacion);

        assertEquals("hash-nuevo", actualizacion.getPassword());
    }

    @Test
    void buscarUsuarioInexistenteLanzaExcepcion() {
        when(usuarioRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RecursoNoEncontradoException.class, () -> usuarioService.findById(99L));
    }

    @Test
    void eliminarUsuarioInexistenteLanzaExcepcion() {
        when(usuarioRepository.existsById(99L)).thenReturn(false);

        assertThrows(RecursoNoEncontradoException.class, () -> usuarioService.deleteById(99L));
        verify(usuarioRepository, never()).deleteById(99L);
    }

    private Usuario usuario(Long id, String username, String password) {
        Usuario usuario = new Usuario();
        usuario.setId(id);
        usuario.setUsername(username);
        usuario.setPassword(password);
        return usuario;
    }
}
