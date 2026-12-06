package com.fac.backend.service;

import com.fac.backend.dto.profile.UserPhotoResponseDTO;
import com.fac.backend.repository.ProfileRepository;
import java.util.Collection;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Consulta de fotos de perfil por lote para otros microservicios (chat de ms-sports).
 * Solo lee: una consulta para todos los ids y devuelve únicamente los que tienen foto.
 */
@Service
@RequiredArgsConstructor
public class ProfilePhotoLookupService {

    private final ProfileRepository profileRepository;

    @Transactional(readOnly = true)
    public List<UserPhotoResponseDTO> findPhotos(Collection<Long> userIds) {
        if (userIds == null || userIds.isEmpty()) {
            return List.of();
        }
        List<Long> distinctIds = userIds.stream().distinct().toList();

        return profileRepository.findAllByUserIdIn(distinctIds).stream()
                .filter(profile -> profile.getPhotoUrl() != null && !profile.getPhotoUrl().isBlank())
                .map(profile -> new UserPhotoResponseDTO(profile.getUser().getId(), profile.getPhotoUrl()))
                .toList();
    }
}
