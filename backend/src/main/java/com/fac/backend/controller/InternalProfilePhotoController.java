package com.fac.backend.controller;

import com.fac.backend.dto.profile.ProfilePhotoLookupRequestDTO;
import com.fac.backend.dto.profile.UserPhotoResponseDTO;
import com.fac.backend.service.ProfilePhotoLookupService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Ruta interna para ms-sports: fotos de perfil de varios usuarios a la vez (chat, HU-GH-01).
 * Basta un token válido de cualquier usuario, como las demás rutas /api/internal.
 */
@RestController
@RequestMapping("/api/internal/profiles")
@RequiredArgsConstructor
public class InternalProfilePhotoController {

    private final ProfilePhotoLookupService profilePhotoLookupService;

    @PostMapping("/photos")
    public List<UserPhotoResponseDTO> findPhotos(
            @Valid @RequestBody ProfilePhotoLookupRequestDTO dto) {
        return profilePhotoLookupService.findPhotos(dto.getUserIds());
    }
}
