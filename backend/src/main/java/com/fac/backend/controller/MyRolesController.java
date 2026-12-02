package com.fac.backend.controller;

import com.fac.backend.dto.userrole.SelfAssignRoleRequestDTO;
import com.fac.backend.dto.userrole.UserRoleResponseDTO;
import com.fac.backend.service.UserRoleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Roles del usuario autenticado. El id sale del token y solo se pueden
 * autoasignar los roles de la lista blanca SelfAssignableRole.
 */
@RestController
@RequestMapping("/api/profile/me/roles")
@RequiredArgsConstructor
public class MyRolesController {

    private final UserRoleService userRoleService;

    @GetMapping
    public List<UserRoleResponseDTO> list(@AuthenticationPrincipal Jwt jwt) {
        return userRoleService.findByUserId(userId(jwt));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public List<UserRoleResponseDTO> assign(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody SelfAssignRoleRequestDTO dto) {
        return userRoleService.assignSelfAssignableRole(userId(jwt), dto.getRole());
    }

    private Long userId(Jwt jwt) {
        return Long.valueOf(jwt.getSubject());
    }
}
