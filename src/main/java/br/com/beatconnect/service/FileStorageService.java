package br.com.beatconnect.service;

import org.springframework.web.multipart.MultipartFile;

public interface FileStorageService {
    String uploadCover(MultipartFile file);
    String uploadAudio(MultipartFile file);
    String uploadProfileImage(MultipartFile file);
    void deleteByPublicUrl(String publicUrl);
}
