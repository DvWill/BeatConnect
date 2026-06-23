package br.com.beatconnect;

import br.com.beatconnect.model.*;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class LikeIntegrationTest extends AbstractIntegrationTest {
    @Test
    void shouldKeepOnlyOneLikePerUserAndBeat() throws Exception {
        User producer = createUser("beatowner", Role.PRODUTOR);
        User listener = createUser("listener", Role.PRODUTOR);
        Beat beat = new Beat(); beat.setTitle("Único Like"); beat.setDescription("Teste de curtida única.");
        beat.setGenre("Soul"); beat.setBpm(90); beat.setPrice(new BigDecimal("30.00"));
        beat.setLicenseType(LicenseType.MP3); beat.setCoverUrl("https://test/cover");
        beat.setAudioUrl("https://test/audio"); beat.setProducer(producer); beats.saveAndFlush(beat);

        mvc.perform(post("/beats/{id}/like", beat.getId()).with(csrf()).with(user(principal(listener))))
                .andExpect(status().is3xxRedirection());
        mvc.perform(post("/beats/{id}/like", beat.getId()).with(csrf()).with(user(principal(listener))))
                .andExpect(status().is3xxRedirection());

        assertThat(likes.countByBeatId(beat.getId())).isEqualTo(1);
    }
}
