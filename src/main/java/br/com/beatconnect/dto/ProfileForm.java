package br.com.beatconnect.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.springframework.web.multipart.MultipartFile;

public class ProfileForm {
    @NotBlank @Size(max = 100)
    private String name;

    @NotBlank
    @Pattern(regexp = "^[a-zA-Z0-9._-]{3,40}$", message = "Nome de usuário inválido.")
    private String username;

    @NotBlank @Email @Size(max = 160)
    private String email;

    @Size(max = 500, message = "A bio deve ter até 500 caracteres.")
    private String bio;

    @Size(max = 400, message = "Informe no máximo 400 caracteres.")
    private String musicalStyles;

    private MultipartFile profileImage;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getBio() { return bio; }
    public void setBio(String bio) { this.bio = bio; }
    public String getMusicalStyles() { return musicalStyles; }
    public void setMusicalStyles(String musicalStyles) { this.musicalStyles = musicalStyles; }
    public MultipartFile getProfileImage() { return profileImage; }
    public void setProfileImage(MultipartFile profileImage) { this.profileImage = profileImage; }
}
