package br.com.beatconnect.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class CommentForm {
    @NotBlank(message = "Escreva seu comentário.")
    @Size(max = 600, message = "O comentário deve ter até 600 caracteres.")
    private String content;

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
}
