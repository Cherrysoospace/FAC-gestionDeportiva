package com.fac.backend.dto.profile;

/**
 * Foto de perfil de un usuario, tal como está guardada: relativa (/api/profile/photos/...)
 * si es un archivo subido o absoluta si viene de Google o Discord.
 */
public record UserPhotoResponseDTO(Long userId, String photoUrl) {
}
