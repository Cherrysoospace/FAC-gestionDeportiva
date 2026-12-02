package com.fac.backend.dto.userrole;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Lista blanca de roles que un usuario puede asignarse a sí mismo. Cualquier
 * otro valor (p. ej. ADMIN) se rechaza al deserializar la solicitud.
 */
@Getter
@RequiredArgsConstructor
public enum SelfAssignableRole {
    AFICIONADO("AFICIONADO"),
    JUGADOR("JUGADOR");

    /** Nombre del rol en la tabla roles. */
    private final String roleName;
}
