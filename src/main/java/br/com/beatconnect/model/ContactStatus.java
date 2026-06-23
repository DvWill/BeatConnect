package br.com.beatconnect.model;

public enum ContactStatus {
    NOVA("Nova"),
    EM_ANDAMENTO("Em andamento"),
    RESPONDIDA("Respondida"),
    ARQUIVADA("Arquivada");

    private final String label;

    ContactStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
