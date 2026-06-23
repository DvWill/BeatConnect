package br.com.beatconnect.repository;

import br.com.beatconnect.model.ContactMessage;
import br.com.beatconnect.model.ContactStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ContactMessageRepository extends JpaRepository<ContactMessage, UUID> {
    Page<ContactMessage> findByNameContainingIgnoreCaseOrEmailContainingIgnoreCaseOrSubjectContainingIgnoreCase(
            String name, String email, String subject, Pageable pageable);
    long countByStatus(ContactStatus status);
}
