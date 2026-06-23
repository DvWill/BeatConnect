package br.com.beatconnect;

import br.com.beatconnect.model.Beat;
import br.com.beatconnect.model.LicenseType;
import br.com.beatconnect.model.Role;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class BeatCrudIntegrationTest extends AbstractIntegrationTest {
    @Test
    void shouldCreateEditAndDeleteOwnBeat() throws Exception {
        var producer = createUser("crudbeat", Role.PRODUTOR);
        when(storage.uploadCover(any())).thenReturn("https://storage.test/cover.webp");
        when(storage.uploadAudio(any())).thenReturn("https://storage.test/audio.mp3");

        mvc.perform(multipart("/producer/beats")
                        .file(new MockMultipartFile("cover", "cover.webp", "image/webp", new byte[]{1}))
                        .file(new MockMultipartFile("audio", "audio.mp3", "audio/mpeg", new byte[]{1, 2}))
                        .param("title", "Pulso Inicial")
                        .param("description", "Beat criado no teste de integração.")
                        .param("genre", "Trap")
                        .param("bpm", "140")
                        .param("price", "59.90")
                        .param("licenseType", "WAV")
                        .with(csrf()).with(user(principal(producer))))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/producer"));

        Beat beat = beats.findAll().getFirst();
        assertThat(beat.getProducer().getId()).isEqualTo(producer.getId());

        mvc.perform(post("/producer/beats/{id}", beat.getId())
                        .param("title", "Pulso Editado")
                        .param("description", beat.getDescription())
                        .param("genre", beat.getGenre())
                        .param("bpm", "142")
                        .param("price", "69.90")
                        .param("licenseType", "PREMIUM")
                        .with(csrf()).with(user(principal(producer))))
                .andExpect(status().is3xxRedirection());
        assertThat(beats.findById(beat.getId()).orElseThrow().getTitle()).isEqualTo("Pulso Editado");

        mvc.perform(post("/producer/beats/{id}/delete", beat.getId())
                        .with(csrf()).with(user(principal(producer))))
                .andExpect(status().is3xxRedirection());
        assertThat(beats.existsById(beat.getId())).isFalse();
    }

    @Test
    void shouldRejectEditingAnotherProducersBeat() throws Exception {
        var owner = createUser("owner", Role.PRODUTOR);
        var intruder = createUser("intruder", Role.PRODUTOR);
        Beat beat = beat("Beat do dono", owner);

        mvc.perform(post("/producer/beats/{id}", beat.getId())
                        .param("title", "Tentativa")
                        .param("description", beat.getDescription())
                        .param("genre", beat.getGenre()).param("bpm", "120")
                        .param("price", "40.00").param("licenseType", "MP3")
                        .with(csrf()).with(user(principal(intruder))))
                .andExpect(status().isForbidden());
        assertThat(beats.findById(beat.getId()).orElseThrow().getTitle()).isEqualTo("Beat do dono");
    }

    @Test
    void shouldSearchByTitleProducerGenreBpmPriceAndLicense() throws Exception {
        var producer = createUser("searchmaker", Role.PRODUTOR);
        beat("Aurora Roxa", producer);

        mvc.perform(get("/feed")
                        .param("title", "Aurora")
                        .param("producer", "searchmaker")
                        .param("genre", "Trap")
                        .param("bpmMin", "115").param("bpmMax", "125")
                        .param("priceMin", "30").param("priceMax", "50")
                        .param("licenseType", "MP3"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Aurora Roxa")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("1 beats encontrados")));
    }

    private Beat beat(String title, br.com.beatconnect.model.User producer) {
        Beat beat = new Beat(); beat.setTitle(title); beat.setDescription("Descrição válida do beat.");
        beat.setGenre("Trap"); beat.setBpm(120); beat.setPrice(new BigDecimal("40.00"));
        beat.setLicenseType(LicenseType.MP3); beat.setCoverUrl("https://test/cover");
        beat.setAudioUrl("https://test/audio"); beat.setProducer(producer);
        return beats.saveAndFlush(beat);
    }
}
