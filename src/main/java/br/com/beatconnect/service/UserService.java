package br.com.beatconnect.service;

import br.com.beatconnect.dto.AdminUserForm;
import br.com.beatconnect.dto.ProfileForm;
import br.com.beatconnect.dto.RegisterForm;
import br.com.beatconnect.exception.DuplicateResourceException;
import br.com.beatconnect.exception.ForbiddenOperationException;
import br.com.beatconnect.exception.ResourceNotFoundException;
import br.com.beatconnect.model.Role;
import br.com.beatconnect.model.User;
import br.com.beatconnect.repository.UserRepository;
import br.com.beatconnect.repository.BeatRepository;
import br.com.beatconnect.util.TextSanitizer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class UserService {
    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final FileStorageService storage;
    private final BeatRepository beats;

    public UserService(UserRepository users, PasswordEncoder passwordEncoder, FileStorageService storage,
                       BeatRepository beats) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.storage = storage;
        this.beats = beats;
    }

    @Transactional
    public User register(RegisterForm form) {
        String email = TextSanitizer.lower(form.getEmail());
        String username = TextSanitizer.lower(form.getUsername());
        checkUnique(email, username, null);

        User user = new User();
        user.setName(TextSanitizer.clean(form.getName()));
        user.setUsername(username);
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(form.getPassword()));
        user.setRole(Role.PRODUTOR);
        return users.save(user);
    }

    @Transactional(readOnly = true)
    public User get(UUID id) {
        return users.findWithStylesById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Produtor não encontrado."));
    }

    @Transactional(readOnly = true)
    public User getByUsername(String username) {
        return users.findByUsernameIgnoreCase(username)
                .orElseThrow(() -> new ResourceNotFoundException("Produtor não encontrado."));
    }

    @Transactional
    public User updateProfile(UUID userId, ProfileForm form) {
        User user = get(userId);
        String email = TextSanitizer.lower(form.getEmail());
        String username = TextSanitizer.lower(form.getUsername());
        checkUnique(email, username, userId);

        String oldImage = user.getProfileImage();
        String newImage = null;
        if (form.getProfileImage() != null && !form.getProfileImage().isEmpty()) {
            newImage = storage.uploadProfileImage(form.getProfileImage());
        }
        user.setName(TextSanitizer.clean(form.getName()));
        user.setUsername(username);
        user.setEmail(email);
        user.setBio(TextSanitizer.clean(form.getBio()));
        user.setMusicalStyles(parseStyles(form.getMusicalStyles()));
        if (newImage != null) user.setProfileImage(newImage);
        User saved = users.save(user);
        if (newImage != null) storage.deleteByPublicUrl(oldImage);
        return saved;
    }

    @Transactional(readOnly = true)
    public Page<User> search(String query, int page) {
        var pageable = PageRequest.of(Math.max(page, 0), 15, Sort.by(Sort.Direction.DESC, "createdAt"));
        String clean = TextSanitizer.clean(query);
        if (clean == null || clean.isBlank()) return users.findAll(pageable);
        return users.findByNameContainingIgnoreCaseOrEmailContainingIgnoreCaseOrUsernameContainingIgnoreCase(
                clean, clean, clean, pageable);
    }

    @Transactional
    public User createByAdmin(AdminUserForm form) {
        if (form.getPassword() == null || form.getPassword().length() < 8) {
            throw new IllegalArgumentException("Informe uma senha temporária com pelo menos 8 caracteres.");
        }
        checkUnique(TextSanitizer.lower(form.getEmail()), TextSanitizer.lower(form.getUsername()), null);
        User user = new User();
        applyAdminForm(user, form);
        user.setPasswordHash(passwordEncoder.encode(form.getPassword()));
        return users.save(user);
    }

    @Transactional
    public User updateByAdmin(UUID id, AdminUserForm form) {
        User user = get(id);
        checkUnique(TextSanitizer.lower(form.getEmail()), TextSanitizer.lower(form.getUsername()), id);
        applyAdminForm(user, form);
        if (form.getPassword() != null && !form.getPassword().isBlank()) {
            if (form.getPassword().length() < 8) throw new IllegalArgumentException("A senha deve ter pelo menos 8 caracteres.");
            user.setPasswordHash(passwordEncoder.encode(form.getPassword()));
        }
        return users.save(user);
    }

    @Transactional
    public void deleteByAdmin(UUID id, UUID currentAdminId) {
        if (id.equals(currentAdminId)) throw new ForbiddenOperationException("Você não pode excluir sua própria conta administrativa.");
        User user = get(id);
        if (user.getRole() == Role.ADMIN && users.countByRole(Role.ADMIN) <= 1) {
            throw new ForbiddenOperationException("A plataforma precisa manter ao menos um administrador.");
        }
        storage.deleteByPublicUrl(user.getProfileImage());
        beats.findByProducerId(id).forEach(beat -> {
            storage.deleteByPublicUrl(beat.getCoverUrl());
            storage.deleteByPublicUrl(beat.getAudioUrl());
        });
        users.delete(user);
    }

    public ProfileForm toProfileForm(User user) {
        ProfileForm form = new ProfileForm();
        form.setName(user.getName());
        form.setUsername(user.getUsername());
        form.setEmail(user.getEmail());
        form.setBio(user.getBio());
        form.setMusicalStyles(String.join(", ", user.getMusicalStyles()));
        return form;
    }

    public AdminUserForm toAdminForm(User user) {
        AdminUserForm form = new AdminUserForm();
        form.setName(user.getName());
        form.setUsername(user.getUsername());
        form.setEmail(user.getEmail());
        form.setRole(user.getRole());
        form.setEnabled(user.isEnabled());
        return form;
    }

    private void applyAdminForm(User user, AdminUserForm form) {
        user.setName(TextSanitizer.clean(form.getName()));
        user.setUsername(TextSanitizer.lower(form.getUsername()));
        user.setEmail(TextSanitizer.lower(form.getEmail()));
        user.setRole(form.getRole());
        user.setEnabled(form.isEnabled());
    }

    private void checkUnique(String email, String username, UUID ignoredId) {
        boolean emailTaken = ignoredId == null ? users.existsByEmailIgnoreCase(email)
                : users.existsByEmailIgnoreCaseAndIdNot(email, ignoredId);
        boolean usernameTaken = ignoredId == null ? users.existsByUsernameIgnoreCase(username)
                : users.existsByUsernameIgnoreCaseAndIdNot(username, ignoredId);
        if (emailTaken) throw new DuplicateResourceException("Este e-mail já está cadastrado.");
        if (usernameTaken) throw new DuplicateResourceException("Este nome de usuário já está em uso.");
    }

    private LinkedHashSet<String> parseStyles(String styles) {
        if (styles == null || styles.isBlank()) return new LinkedHashSet<>();
        return Arrays.stream(styles.split(","))
                .map(TextSanitizer::clean)
                .filter(value -> !value.isBlank())
                .limit(10)
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    @Transactional(readOnly = true)
    public List<User> featuredProducers() {
        return users.findTop6ByRoleOrderByCreatedAtDesc(Role.PRODUTOR);
    }

    @Transactional(readOnly = true)
    public List<User> allProducers() {
        return users.findAllByRoleOrderByNameAsc(Role.PRODUTOR);
    }
}
