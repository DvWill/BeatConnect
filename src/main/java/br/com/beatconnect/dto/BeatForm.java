package br.com.beatconnect.dto;

import br.com.beatconnect.model.LicenseType;
import jakarta.validation.constraints.*;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;

public class BeatForm {
    @NotBlank(message = "Informe o título.")
    @Size(max = 120)
    private String title;

    @NotBlank(message = "Conte um pouco sobre este beat.")
    @Size(max = 1200)
    private String description;

    @NotBlank(message = "Informe o gênero musical.")
    @Size(max = 60)
    private String genre;

    @NotNull(message = "Informe o BPM.")
    @Min(value = 30, message = "O BPM mínimo é 30.")
    @Max(value = 300, message = "O BPM máximo é 300.")
    private Integer bpm;

    @NotNull(message = "Informe o preço.")
    @DecimalMin(value = "0.00", message = "O preço não pode ser negativo.")
    @Digits(integer = 8, fraction = 2)
    private BigDecimal price;

    @NotNull(message = "Escolha o tipo de licença.")
    private LicenseType licenseType;

    private MultipartFile cover;
    private MultipartFile audio;

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getGenre() { return genre; }
    public void setGenre(String genre) { this.genre = genre; }
    public Integer getBpm() { return bpm; }
    public void setBpm(Integer bpm) { this.bpm = bpm; }
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
    public LicenseType getLicenseType() { return licenseType; }
    public void setLicenseType(LicenseType licenseType) { this.licenseType = licenseType; }
    public MultipartFile getCover() { return cover; }
    public void setCover(MultipartFile cover) { this.cover = cover; }
    public MultipartFile getAudio() { return audio; }
    public void setAudio(MultipartFile audio) { this.audio = audio; }
}
