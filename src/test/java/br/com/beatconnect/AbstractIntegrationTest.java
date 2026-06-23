package br.com.beatconnect;

import br.com.beatconnect.model.Role;
import br.com.beatconnect.model.User;
import br.com.beatconnect.repository.*;
import br.com.beatconnect.security.AppUserPrincipal;
import br.com.beatconnect.service.FileStorageService;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
abstract class AbstractIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired UserRepository users;
    @Autowired BeatRepository beats;
    @Autowired ServiceOfferRepository offers;
    @Autowired BeatLikeRepository likes;
    @Autowired CommentRepository comments;
    @Autowired ContactMessageRepository contacts;
    @Autowired PasswordEncoder passwordEncoder;

    @MockitoBean FileStorageService storage;

    @BeforeEach
    void cleanDatabase() {
        contacts.deleteAll();
        comments.deleteAll();
        likes.deleteAll();
        offers.deleteAll();
        beats.deleteAll();
        users.deleteAll();
    }

    User createUser(String username, Role role) {
        User user = new User();
        user.setName("Produtor " + username);
        user.setUsername(username);
        user.setEmail(username + "@example.com");
        user.setPasswordHash(passwordEncoder.encode("Senha1234"));
        user.setRole(role);
        return users.saveAndFlush(user);
    }

    AppUserPrincipal principal(User user) { return AppUserPrincipal.from(user); }
}
