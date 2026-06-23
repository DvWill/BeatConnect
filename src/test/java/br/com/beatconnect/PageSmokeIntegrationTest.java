package br.com.beatconnect;

import br.com.beatconnect.model.*;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class PageSmokeIntegrationTest extends AbstractIntegrationTest {
    @Test
    void shouldRenderPublicProducerAndAdminPages() throws Exception {
        User producer = createUser("smokeproducer", Role.PRODUTOR);
        User admin = createUser("smokeadmin", Role.ADMIN);

        Beat beat = new Beat(); beat.setTitle("Beat de Fumaça"); beat.setDescription("Beat para validar as páginas.");
        beat.setGenre("Trap"); beat.setBpm(130); beat.setPrice(new BigDecimal("50.00"));
        beat.setLicenseType(LicenseType.WAV); beat.setCoverUrl("https://example.com/cover.jpg");
        beat.setAudioUrl("https://example.com/audio.mp3"); beat.setProducer(producer); beats.saveAndFlush(beat);

        ServiceOffer offer = new ServiceOffer(); offer.setTitle("Mixagem de teste");
        offer.setDescription("Serviço usado para validar as telas."); offer.setPrice(new BigDecimal("200.00"));
        offer.setCategory(ServiceCategory.MIXAGEM); offer.setProducer(producer); offers.saveAndFlush(offer);

        Comment comment = new Comment(); comment.setContent("Comentário de validação.");
        comment.setUser(admin); comment.setBeat(beat); comments.saveAndFlush(comment);

        ContactMessage message = new ContactMessage(); message.setName("Contato Teste");
        message.setEmail("contato@example.com"); message.setSubject("Assunto de teste");
        message.setMessage("Mensagem usada no smoke test."); contacts.saveAndFlush(message);

        String[] publicPages = {"/", "/sobre", "/feed", "/produtos", "/servicos", "/contato",
                "/login", "/cadastro", "/beats/" + beat.getId(), "/produtores/" + producer.getUsername()};
        for (String page : publicPages) mvc.perform(get(page)).andExpect(status().isOk());

        String[] producerPages = {"/producer", "/producer/profile/edit", "/producer/beats/new",
                "/producer/services", "/producer/services/new"};
        for (String page : producerPages) {
            mvc.perform(get(page).with(user(principal(producer)))).andExpect(status().isOk());
        }

        String[] adminPages = {"/admin", "/admin/users", "/admin/users/new", "/admin/beats",
                "/admin/beats/new", "/admin/services", "/admin/services/new", "/admin/messages",
                "/admin/messages/new", "/admin/messages/" + message.getId()};
        for (String page : adminPages) {
            mvc.perform(get(page).with(user(principal(admin)))).andExpect(status().isOk());
        }
    }
}
