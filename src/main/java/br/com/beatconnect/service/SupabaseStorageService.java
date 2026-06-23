package br.com.beatconnect.service;

import br.com.beatconnect.config.StorageProperties;
import br.com.beatconnect.exception.StorageException;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import java.io.IOException;
import java.net.URI;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@Service
@ConditionalOnProperty(name = "app.storage.enabled", havingValue = "true")
public class SupabaseStorageService implements FileStorageService {
    private static final Set<String> IMAGES = Set.of("image/jpeg", "image/png", "image/webp");
    private static final Set<String> AUDIO = Set.of("audio/mpeg", "audio/wav", "audio/x-wav", "audio/mp4", "audio/flac");

    private final S3Client s3;
    private final StorageProperties properties;

    public SupabaseStorageService(S3Client s3, StorageProperties properties) {
        this.s3 = s3;
        this.properties = properties;
    }

    @Override
    public String uploadCover(MultipartFile file) {
        return upload(file, properties.getCoversBucket(), "covers", IMAGES, properties.getMaxCoverBytes());
    }

    @Override
    public String uploadAudio(MultipartFile file) {
        return upload(file, properties.getAudioBucket(), "beats", AUDIO, properties.getMaxAudioBytes());
    }

    @Override
    public String uploadProfileImage(MultipartFile file) {
        return upload(file, properties.getCoversBucket(), "profiles", IMAGES, properties.getMaxCoverBytes());
    }

    private String upload(MultipartFile file, String bucket, String folder, Set<String> allowedTypes, long maxBytes) {
        if (file == null || file.isEmpty()) throw new StorageException("Selecione um arquivo.");
        String contentType = file.getContentType() == null ? "" : file.getContentType().toLowerCase(Locale.ROOT);
        if (!allowedTypes.contains(contentType)) throw new StorageException("Tipo de arquivo não permitido.");
        if (file.getSize() > maxBytes) throw new StorageException("O arquivo ultrapassa o tamanho permitido.");

        String extension = extensionFor(contentType);
        String key = folder + "/" + UUID.randomUUID() + extension;
        try {
            s3.putObject(PutObjectRequest.builder().bucket(bucket).key(key).contentType(contentType).build(),
                    RequestBody.fromInputStream(file.getInputStream(), file.getSize()));
        } catch (IOException | RuntimeException ex) {
            throw new StorageException("Não foi possível enviar o arquivo ao armazenamento.", ex);
        }
        return properties.getSupabaseUrl() + "/storage/v1/object/public/" + bucket + "/" + key;
    }

    @Override
    public void deleteByPublicUrl(String publicUrl) {
        if (publicUrl == null || publicUrl.isBlank()) return;
        try {
            String path = URI.create(publicUrl).getPath();
            String marker = "/storage/v1/object/public/";
            int start = path.indexOf(marker);
            if (start < 0) return;
            String bucketAndKey = path.substring(start + marker.length());
            int slash = bucketAndKey.indexOf('/');
            if (slash < 1) return;
            s3.deleteObject(DeleteObjectRequest.builder()
                    .bucket(bucketAndKey.substring(0, slash))
                    .key(bucketAndKey.substring(slash + 1)).build());
        } catch (RuntimeException ignored) {
            // Database deletion must not fail because an old object was already removed.
        }
    }

    private String extensionFor(String contentType) {
        return switch (contentType) {
            case "image/jpeg" -> ".jpg";
            case "image/png" -> ".png";
            case "image/webp" -> ".webp";
            case "audio/mpeg" -> ".mp3";
            case "audio/wav", "audio/x-wav" -> ".wav";
            case "audio/mp4" -> ".m4a";
            case "audio/flac" -> ".flac";
            default -> "";
        };
    }
}
