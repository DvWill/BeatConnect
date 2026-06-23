package br.com.beatconnect.service;

import br.com.beatconnect.dto.ContactForm;
import br.com.beatconnect.exception.ResourceNotFoundException;
import br.com.beatconnect.model.ContactMessage;
import br.com.beatconnect.model.ContactStatus;
import br.com.beatconnect.repository.ContactMessageRepository;
import br.com.beatconnect.util.TextSanitizer;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class ContactService {
    private final ContactMessageRepository messages;

    public ContactService(ContactMessageRepository messages) { this.messages = messages; }

    @Transactional
    public ContactMessage create(ContactForm form) {
        ContactMessage message = new ContactMessage();
        message.setName(TextSanitizer.clean(form.getName()));
        message.setEmail(TextSanitizer.lower(form.getEmail()));
        message.setSubject(TextSanitizer.clean(form.getSubject()));
        message.setMessage(TextSanitizer.clean(form.getMessage()));
        return messages.save(message);
    }

    @Transactional(readOnly = true)
    public Page<ContactMessage> search(String query, int page) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), 15, Sort.by(Sort.Direction.DESC, "createdAt"));
        if (query == null || query.isBlank()) return messages.findAll(pageable);
        String clean = TextSanitizer.clean(query);
        return messages.findByNameContainingIgnoreCaseOrEmailContainingIgnoreCaseOrSubjectContainingIgnoreCase(
                clean, clean, clean, pageable);
    }

    public ContactMessage get(UUID id) {
        return messages.findById(id).orElseThrow(() -> new ResourceNotFoundException("Mensagem não encontrada."));
    }

    @Transactional
    public void updateStatus(UUID id, ContactStatus status) {
        ContactMessage message = get(id);
        message.setStatus(status);
        messages.save(message);
    }

    @Transactional
    public void delete(UUID id) { messages.delete(get(id)); }
}
