package com.fac.backend.dto.profile;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

/**
 * Entrada de POST /api/internal/profiles/photos: ids de los usuarios cuya foto se necesita.
 */
@Getter
@Setter
public class ProfilePhotoLookupRequestDTO {

    @NotEmpty(message = "Debe indicar al menos un usuario")
    @Size(max = 100, message = "No se pueden consultar más de 100 usuarios a la vez")
    private List<
            @NotNull(message = "El id del usuario es obligatorio")
            @Positive(message = "Cada id de usuario debe ser un número positivo")
            Long> userIds;
}
