package br.com.beatconnect;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class BeatConnectApplication {
    public static void main(String[] args) {
        SpringApplication.run(BeatConnectApplication.class, args);
    }
}
