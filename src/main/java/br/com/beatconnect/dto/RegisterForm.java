package br.com.beatconnect.dto;

import jakarta.validation.constraints.*;

public class RegisterForm {
    @NotBlank(message = "Informe seu nome.")
    @Size(max = 100, message = "O nome deve ter até 100 caracteres.")
    private String name;

    @NotBlank(message = "Escolha um nome de usuário.")
    @Pattern(regexp = "^[a-zA-Z0-9._-]{3,40}$", message = "Use de 3 a 40 letras, números, ponto, hífen ou underline.")
    private String username;

    @NotBlank(message = "Informe seu e-mail.")
    @Email(message = "Informe um e-mail válido.")
    @Size(max = 160)
    private String email;

    @NotBlank(message = "Crie uma senha.")
    @Size(min = 8, max = 72, message = "A senha deve ter entre 8 e 72 caracteres.")
    @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d).+$", message = "A senha precisa conter letras e números.")
    private String password;

    @NotBlank(message = "Confirme sua senha.")
    private String confirmPassword;

    @AssertTrue(message = "As senhas não coincidem.")
    public boolean isPasswordConfirmed() {
        return password != null && password.equals(confirmPassword);
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getConfirmPassword() { return confirmPassword; }
    public void setConfirmPassword(String confirmPassword) { this.confirmPassword = confirmPassword; }
}
