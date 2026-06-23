package br.com.beatconnect.security;

import br.com.beatconnect.model.Role;
import br.com.beatconnect.model.User;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

public record AppUserPrincipal(UUID id, String displayName, String username, String email,
                               String password, Role role, boolean enabled) implements UserDetails {
    public static AppUserPrincipal from(User user) {
        return new AppUserPrincipal(user.getId(), user.getName(), user.getUsername(), user.getEmail(),
                user.getPasswordHash(), user.getRole(), user.isEnabled());
    }

    @Override public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + role.name()));
    }
    @Override public String getPassword() { return password; }
    @Override public String getUsername() { return username; }
    @Override public boolean isEnabled() { return enabled; }
    public UUID getId() { return id; }
    public String getDisplayName() { return displayName; }
    public Role getRole() { return role; }
}
