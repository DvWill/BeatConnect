package br.com.beatconnect.service;

import br.com.beatconnect.exception.StorageException;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
@ConditionalOnProperty(name = "app.storage.enabled", havingValue = "false", matchIfMissing = true)
public class DisabledStorageService implements FileStorageService {
    private StorageException disabled() {
        return new StorageException("Uploads estão desativados. Configure as variáveis do Supabase Storage.");
    }
    public String uploadCover(MultipartFile file) { throw disabled(); }
    public String uploadAudio(MultipartFile file) { throw disabled(); }
    public String uploadProfileImage(MultipartFile file) { throw disabled(); }
    public void deleteByPublicUrl(String publicUrl) { }
}
