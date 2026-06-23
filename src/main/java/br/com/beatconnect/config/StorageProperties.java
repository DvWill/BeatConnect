package br.com.beatconnect.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.storage")
public class StorageProperties {
    private boolean enabled;
    private String supabaseUrl;
    private String endpoint;
    private String region;
    private String accessKey;
    private String secretKey;
    private String coversBucket;
    private String audioBucket;
    private long maxCoverBytes;
    private long maxAudioBytes;

    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
    public String getSupabaseUrl() { return supabaseUrl; }
    public void setSupabaseUrl(String supabaseUrl) { this.supabaseUrl = supabaseUrl; }
    public String getEndpoint() { return endpoint; }
    public void setEndpoint(String endpoint) { this.endpoint = endpoint; }
    public String getRegion() { return region; }
    public void setRegion(String region) { this.region = region; }
    public String getAccessKey() { return accessKey; }
    public void setAccessKey(String accessKey) { this.accessKey = accessKey; }
    public String getSecretKey() { return secretKey; }
    public void setSecretKey(String secretKey) { this.secretKey = secretKey; }
    public String getCoversBucket() { return coversBucket; }
    public void setCoversBucket(String coversBucket) { this.coversBucket = coversBucket; }
    public String getAudioBucket() { return audioBucket; }
    public void setAudioBucket(String audioBucket) { this.audioBucket = audioBucket; }
    public long getMaxCoverBytes() { return maxCoverBytes; }
    public void setMaxCoverBytes(long maxCoverBytes) { this.maxCoverBytes = maxCoverBytes; }
    public long getMaxAudioBytes() { return maxAudioBytes; }
    public void setMaxAudioBytes(long maxAudioBytes) { this.maxAudioBytes = maxAudioBytes; }
}
