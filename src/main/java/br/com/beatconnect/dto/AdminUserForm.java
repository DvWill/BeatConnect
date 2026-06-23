package br.com.beatconnect.dto;

import br.com.beatconnect.model.Role;
import jakarta.validation.constraints.*;

public class AdminUserForm {
    @NotBlank @Size(max = 100)
    private String name;
    @NotBlank @Pattern(regexp = "^[a-zA-Z0-9._-]{3,40}$")
    private String username;
    @NotBlank @Email @Size(max = 160)
    private String email;
    @Size(max = 72)
    private String password;
    @NotNull
    private Role role;
    private boolean enabled = true;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }
    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
}
