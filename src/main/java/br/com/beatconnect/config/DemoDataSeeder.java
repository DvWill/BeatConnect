package br.com.beatconnect.config;

import br.com.beatconnect.model.*;
import br.com.beatconnect.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;

@Component
@ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true")
public class DemoDataSeeder implements ApplicationRunner {
    private static final Logger log = LoggerFactory.getLogger(DemoDataSeeder.class);
    private final UserRepository users;
    private final BeatRepository beats;
    private final ServiceOfferRepository services;
    private final BeatLikeRepository likes;
    private final CommentRepository comments;
    private final PasswordEncoder passwords;
    private final String adminPassword;
    private final String producerPassword;

    public DemoDataSeeder(UserRepository users, BeatRepository beats, ServiceOfferRepository services,
                          BeatLikeRepository likes, CommentRepository comments, PasswordEncoder passwords,
                          @Value("${app.seed.admin-password:}") String adminPassword,
                          @Value("${app.seed.producer-password:}") String producerPassword) {
        this.users = users;
        this.beats = beats;
        this.services = services;
        this.likes = likes;
        this.comments = comments;
        this.passwords = passwords;
        this.adminPassword = adminPassword;
        this.producerPassword = producerPassword;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (users.existsByEmailIgnoreCase("admin@beatconnect.demo")) {
            log.info("Seed ignorado: os dados de demonstração já existem.");
            return;
        }
        validatePasswords();

        User admin = user("Admin BeatConnect", "admin", "admin@beatconnect.demo", Role.ADMIN,
                "Curadoria e cuidado da comunidade.", Set.of("Curadoria"), adminPassword);
        User lua = user("Lua Norte", "luanorte", "lua@beatconnect.demo", Role.PRODUTOR,
                "Texturas noturnas entre o R&B e o trap brasileiro.", Set.of("R&B", "Trap", "Soul"), producerPassword);
        User caio = user("Caio Vértice", "caiov", "caio@beatconnect.demo", Role.PRODUTOR,
                "Graves orgânicos, samples e bateria sem pressa.", Set.of("Boom bap", "Lo-fi", "Jazz hop"), producerPassword);
        User maya = user("Maya Flux", "mayaflux", "maya@beatconnect.demo", Role.PRODUTOR,
                "Música eletrônica para imagens que ainda não existem.", Set.of("House", "Ambient", "Trilha"), producerPassword);
        users.saveAll(List.of(admin, lua, caio, maya));

        List<Beat> catalog = List.of(
                beat("Frequência Urbana", "Sintetizadores densos e bateria recortada para versos de presença.", "Trap", 142, "79.90", LicenseType.PREMIUM, lua, 1),
                beat("Depois das Três", "R&B lento com Rhodes, baixo redondo e espaço para melodias íntimas.", "R&B", 78, "64.90", LicenseType.WAV, lua, 2),
                beat("Luz de Mercúrio", "Clima cinematográfico, 808 profundo e refrão aberto.", "Trap soul", 136, "89.90", LicenseType.PREMIUM, lua, 3),
                beat("Concreto Molhado", "Boom bap áspero com recortes de piano e bateria humana.", "Boom bap", 92, "54.90", LicenseType.MP3, caio, 4),
                beat("Fita 07", "Lo-fi quente para letras contemplativas e sessões ao vivo.", "Lo-fi", 84, "49.90", LicenseType.WAV, caio, 5),
                beat("Margem do Rio", "Violão processado, baixo acústico e swing brasileiro.", "Jazz hop", 96, "72.00", LicenseType.PREMIUM, caio, 6),
                beat("Neon Transit", "House melódico com progressão luminosa e groove de pista.", "House", 124, "99.90", LicenseType.PREMIUM, maya, 7),
                beat("Órbita Baixa", "Ambient eletrônico com pulsos modulares para trilha e conteúdo visual.", "Ambient", 70, "120.00", LicenseType.EXCLUSIVA, maya, 8),
                beat("Corpo Elétrico", "Breakbeat tenso, camadas metálicas e bassline em movimento.", "Breakbeat", 132, "84.90", LicenseType.WAV, maya, 9),
                beat("Último Quadro", "Tema cinematográfico crescente para curta, game ou campanha.", "Trilha", 88, "180.00", LicenseType.EXCLUSIVA, maya, 10)
        );
        beats.saveAll(catalog);

        services.saveAll(List.of(
                offer("Beat exclusivo sob medida", "Produção construída a partir da sua referência, tom e direção artística.", "450.00", ServiceCategory.BEAT_PERSONALIZADO, lua),
                offer("Mixagem vocal e instrumental", "Equilíbrio, espaço e identidade para até 30 canais com duas revisões.", "280.00", ServiceCategory.MIXAGEM, lua),
                offer("Masterização para streaming", "Entrega otimizada para plataformas, com versão instrumental e clean quando necessário.", "140.00", ServiceCategory.MASTERIZACAO, caio),
                offer("Trilha para audiovisual", "Composição original sincronizada à narrativa de vídeo, podcast, game ou curta.", "600.00", ServiceCategory.TRILHA, maya),
                offer("Consultoria de licenciamento", "Orientação para escolher e documentar a licença adequada ao seu lançamento.", "120.00", ServiceCategory.LICENCIAMENTO, caio)
        ));

        like(lua, catalog.get(3)); like(lua, catalog.get(6)); like(lua, catalog.get(7));
        like(caio, catalog.get(0)); like(caio, catalog.get(1)); like(caio, catalog.get(6));
        like(maya, catalog.get(0)); like(maya, catalog.get(3));
        comment(caio, catalog.get(0), "A virada antes do refrão ficou enorme. Muito espaço para voz.");
        comment(maya, catalog.get(0), "Textura linda nos synths. Salvei para ouvir de novo.");
        comment(lua, catalog.get(6), "Esse baixo em sistema grande deve funcionar demais.");
        comment(admin, catalog.get(3), "Escolha da curadoria desta semana.");
        log.info("Seed de demonstração concluído: 4 usuários, 10 beats e 5 serviços.");
    }

    private User user(String name, String username, String email, Role role, String bio, Set<String> styles, String password) {
        User user = new User(); user.setName(name); user.setUsername(username); user.setEmail(email);
        user.setRole(role); user.setBio(bio); user.setMusicalStyles(new LinkedHashSet<>(styles));
        user.setPasswordHash(passwords.encode(password)); return user;
    }

    private Beat beat(String title, String description, String genre, int bpm, String price,
                      LicenseType license, User producer, int image) {
        Beat beat = new Beat(); beat.setTitle(title); beat.setDescription(description); beat.setGenre(genre);
        beat.setBpm(bpm); beat.setPrice(new BigDecimal(price)); beat.setLicenseType(license); beat.setProducer(producer);
        beat.setCoverUrl("https://images.unsplash.com/photo-" + coverId(image) + "?auto=format&fit=crop&w=900&q=80");
        beat.setAudioUrl("https://www.soundhelix.com/examples/mp3/SoundHelix-Song-" + ((image - 1) % 8 + 1) + ".mp3");
        return beat;
    }

    private String coverId(int value) {
        String[] ids = {"1516280440614-37939bbacd81", "1493225457124-a3eb161ffa5f", "1506157786151-b8491531f063",
                "1471478331149-c72f17e33c73", "1524368535928-5b5e00ddc76b", "1485579149621-3123dd979885",
                "1511379938547-c1f69419868d", "1507838153414-b4b713384a76", "1535223289827-42f1e9919769", "1511671782779-c97d3d27a1d4"};
        return ids[value - 1];
    }

    private ServiceOffer offer(String title, String description, String price, ServiceCategory category, User producer) {
        ServiceOffer offer = new ServiceOffer(); offer.setTitle(title); offer.setDescription(description);
        offer.setPrice(new BigDecimal(price)); offer.setCategory(category); offer.setProducer(producer); return offer;
    }

    private void like(User user, Beat beat) { BeatLike like = new BeatLike(); like.setUser(user); like.setBeat(beat); likes.save(like); }
    private void comment(User user, Beat beat, String content) { Comment comment = new Comment(); comment.setUser(user); comment.setBeat(beat); comment.setContent(content); comments.save(comment); }

    private void validatePasswords() {
        if (adminPassword.length() < 12 || producerPassword.length() < 12) {
            throw new IllegalStateException("Com o seed ativo, defina SEED_ADMIN_PASSWORD e SEED_PRODUCER_PASSWORD com 12 ou mais caracteres.");
        }
    }
}
