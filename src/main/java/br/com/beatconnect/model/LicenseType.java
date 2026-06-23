package br.com.beatconnect.model;

public enum LicenseType {
    MP3("Licença MP3"),
    WAV("Licença WAV"),
    PREMIUM("Premium"),
    EXCLUSIVA("Exclusiva");

    private final String label;

    LicenseType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
