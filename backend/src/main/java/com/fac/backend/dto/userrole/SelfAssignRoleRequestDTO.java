package com.fac.backend.dto.userrole;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SelfAssignRoleRequestDTO {

    @NotNull(message = "El rol es obligatorio")
    private SelfAssignableRole role;
}
