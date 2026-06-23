package br.com.beatconnect.dto;

import br.com.beatconnect.model.LicenseType;

import java.math.BigDecimal;

public class BeatFilter {
    private String title;
    private String producer;
    private String genre;
    private Integer bpmMin;
    private Integer bpmMax;
    private BigDecimal priceMin;
    private BigDecimal priceMax;
    private LicenseType licenseType;

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getProducer() { return producer; }
    public void setProducer(String producer) { this.producer = producer; }
    public String getGenre() { return genre; }
    public void setGenre(String genre) { this.genre = genre; }
    public Integer getBpmMin() { return bpmMin; }
    public void setBpmMin(Integer bpmMin) { this.bpmMin = bpmMin; }
    public Integer getBpmMax() { return bpmMax; }
    public void setBpmMax(Integer bpmMax) { this.bpmMax = bpmMax; }
    public BigDecimal getPriceMin() { return priceMin; }
    public void setPriceMin(BigDecimal priceMin) { this.priceMin = priceMin; }
    public BigDecimal getPriceMax() { return priceMax; }
    public void setPriceMax(BigDecimal priceMax) { this.priceMax = priceMax; }
    public LicenseType getLicenseType() { return licenseType; }
    public void setLicenseType(LicenseType licenseType) { this.licenseType = licenseType; }
}
