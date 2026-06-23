package br.com.beatconnect.dto;

import br.com.beatconnect.model.ServiceCategory;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public class ServiceForm {
    @NotBlank(message = "Informe o título do serviço.")
    @Size(max = 120)
    private String title;

    @NotBlank(message = "Descreva o que está incluído.")
    @Size(max = 1000)
    private String description;

    @NotNull(message = "Informe o valor inicial.")
    @DecimalMin(value = "0.00")
    @Digits(integer = 8, fraction = 2)
    private java.math.BigDecimal price;

    @NotNull(message = "Escolha uma categoria.")
    private ServiceCategory category;

    private boolean active = true;

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
    public ServiceCategory getCategory() { return category; }
    public void setCategory(ServiceCategory category) { this.category = category; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
