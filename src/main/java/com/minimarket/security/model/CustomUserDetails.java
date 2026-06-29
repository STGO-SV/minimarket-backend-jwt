package com.minimarket.security.model;

import com.minimarket.entity.Usuario;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

public class CustomUserDetails implements UserDetails {

    private static final Set<String> VALID_AUTHORITIES = Set.of(
            "ROLE_CLIENTE",
            "ROLE_CAJERO",
            "ROLE_ADMINISTRADOR"
    );

    private final Usuario usuario;

    public CustomUserDetails(Usuario usuario) {
        this.usuario = usuario;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        if (usuario.getRoles() == null) {
            return Set.of();
        }
        return usuario.getRoles().stream()
                .map(rol -> normalizeAuthority(rol.getNombre()))
                .filter(VALID_AUTHORITIES::contains)
                .map(SimpleGrantedAuthority::new)
                .collect(Collectors.toList());
    }

    private String normalizeAuthority(String roleName) {
        if (roleName == null || roleName.isBlank()) {
            return "";
        }

        String normalized = roleName.trim().toUpperCase(Locale.ROOT);
        if (VALID_AUTHORITIES.contains(normalized)) {
            return normalized;
        }

        return switch (normalized) {
            case "CLIENTE", "USER", "ROLE_USER" -> "ROLE_CLIENTE";
            case "CAJERO" -> "ROLE_CAJERO";
            case "ADMIN", "ADMINISTRADOR" -> "ROLE_ADMINISTRADOR";
            default -> normalized.startsWith("ROLE_") ? normalized : "ROLE_" + normalized;
        };
    }

    @Override
    public String getPassword() {
        return usuario.getPassword();
    }

    @Override
    public String getUsername() {
        return usuario.getUsername();
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}
