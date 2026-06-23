package br.com.beatconnect;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class AuthIntegrationTest extends AbstractIntegrationTest {
    @Test
    void shouldRegisterProducerWithHashedPassword() throws Exception {
        mvc.perform(post("/cadastro").with(csrf())
                        .param("name", "Nina Beats")
                        .param("username", "ninabeats")
                        .param("email", "NINA@example.com")
                        .param("password", "Segura123")
                        .param("confirmPassword", "Segura123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));

        var saved = users.findByEmailIgnoreCase("nina@example.com").orElseThrow();
        assertThat(saved.getRole().name()).isEqualTo("PRODUTOR");
        assertThat(saved.getPasswordHash()).isNotEqualTo("Segura123");
        assertThat(new BCryptPasswordEncoder().matches("Segura123", saved.getPasswordHash())).isTrue();
    }

    @Test
    void shouldLoginWithEmailAndRejectWrongPassword() throws Exception {
        createUser("loginproducer", br.com.beatconnect.model.Role.PRODUTOR);

        mvc.perform(formLogin("/login").userParameter("login")
                        .user("loginproducer@example.com").password("Senha1234"))
                .andExpect(authenticated().withUsername("loginproducer"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/feed"));

        mvc.perform(formLogin("/login").userParameter("login")
                        .user("loginproducer").password("errada"))
                .andExpect(unauthenticated())
                .andExpect(redirectedUrl("/login?error"));
    }

    @Test
    void shouldRedirectAnonymousFromProducerArea() throws Exception {
        mvc.perform(get("/producer"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }
}
