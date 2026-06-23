package br.com.beatconnect;

import br.com.beatconnect.model.Role;
import org.junit.jupiter.api.Test;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AuthorizationIntegrationTest extends AbstractIntegrationTest {
    @Test
    void shouldBlockProducerFromAdminArea() throws Exception {
        var producer = createUser("semadmin", Role.PRODUTOR);
        mvc.perform(get("/admin").with(user(principal(producer))))
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldAllowAdminAreaForAdmin() throws Exception {
        var admin = createUser("adminok", Role.ADMIN);
        mvc.perform(get("/admin").with(user(principal(admin))))
                .andExpect(status().isOk());
    }
}
