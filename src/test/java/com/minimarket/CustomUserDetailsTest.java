package com.minimarket;

import com.minimarket.entity.Rol;
import com.minimarket.entity.Usuario;
import com.minimarket.security.model.CustomUserDetails;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.GrantedAuthority;

import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CustomUserDetailsTest {
    @Test
    void convierteAdminARoleAdministrador() {
        assertTrue(authorities("ADMIN").contains("ROLE_ADMINISTRADOR"));
    }

    @Test
    void convierteUserARoleCliente() {
        assertTrue(authorities("USER").contains("ROLE_CLIENTE"));
    }

    @Test
    void conservaRoleCajero() {
        assertTrue(authorities("ROLE_CAJERO").contains("ROLE_CAJERO"));
    }

    @Test
    void evitaDoblePrefijo() {
        Set<String> authorities = authorities("ROLE_CAJERO");

        assertEquals(1, authorities.size());
        assertTrue(authorities.contains("ROLE_CAJERO"));
    }

    @Test
    void ignoraRolesDesconocidos() {
        assertTrue(authorities("SUPERVISOR").isEmpty());
    }

    @Test
    void ignoraRolEnBlanco() {
        assertTrue(authorities(" ").isEmpty());
    }

    @Test
    void convierteClienteSinPrefijo() {
        assertTrue(authorities("CLIENTE").contains("ROLE_CLIENTE"));
    }

    @Test
    void convierteCajeroSinPrefijo() {
        assertTrue(authorities("CAJERO").contains("ROLE_CAJERO"));
    }

    @Test
    void exponeDatosBasicosDeUserDetails() {
        Usuario usuario = new Usuario();
        usuario.setUsername("cliente");
        usuario.setPassword("hash");
        usuario.setRoles(Set.of(new Rol("ROLE_CLIENTE")));

        CustomUserDetails details = new CustomUserDetails(usuario);

        assertEquals("cliente", details.getUsername());
        assertEquals("hash", details.getPassword());
        assertTrue(details.isAccountNonExpired());
        assertTrue(details.isAccountNonLocked());
        assertTrue(details.isCredentialsNonExpired());
        assertTrue(details.isEnabled());
    }

    @Test
    void retornaAuthoritiesVaciasAnteRolesNulos() {
        Usuario usuario = new Usuario();
        usuario.setUsername("sinroles");
        usuario.setPassword("clave");
        usuario.setRoles(null);

        CustomUserDetails details = new CustomUserDetails(usuario);

        assertTrue(details.getAuthorities().isEmpty());
    }

    private Set<String> authorities(String roleName) {
        Usuario usuario = new Usuario();
        usuario.setUsername("usuario");
        usuario.setPassword("clave");
        usuario.setRoles(Set.of(new Rol(roleName)));
        CustomUserDetails details = new CustomUserDetails(usuario);
        return details.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toSet());
    }
}
