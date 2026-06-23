package br.com.beatconnect.model;

public enum ServiceCategory {
    BEAT_PERSONALIZADO("Beat personalizado"),
    MIXAGEM("Mixagem"),
    MASTERIZACAO("Masterização"),
    TRILHA("Criação de trilha"),
    LICENCIAMENTO("Licenciamento musical"),
    OUTRO("Outro");

    private final String label;

    ServiceCategory(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
