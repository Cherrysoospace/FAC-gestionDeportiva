package com.fac.backend.service;

import com.fac.backend.dto.userrole.SelfAssignableRole;
import com.fac.backend.entity.Role;
import com.fac.backend.entity.User;
import com.fac.backend.entity.UserRole;
import com.fac.backend.exception.ApplicationException;
import com.fac.backend.exception.ErrorCase;
import com.fac.backend.mapper.UserRoleMapper;
import com.fac.backend.repository.RoleRepository;
import com.fac.backend.repository.UserRepository;
import com.fac.backend.repository.UserRoleRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserRoleServiceSelfAssignTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private UserRoleRepository userRoleRepository;

    @Mock
    private UserRoleMapper userRoleMapper;

    @InjectMocks
    private UserRoleService userRoleService;

    @Test
    void assignsPlayerRoleToTheUser() {
        User user = new User();
        Role role = new Role();
        role.setId(7L);
        role.setName("JUGADOR");
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(roleRepository.findByNameIgnoreCase("JUGADOR")).thenReturn(Optional.of(role));
        when(userRoleRepository.existsByUserIdAndRoleId(1L, 7L)).thenReturn(false);

        userRoleService.assignSelfAssignableRole(1L, SelfAssignableRole.JUGADOR);

        ArgumentCaptor<UserRole> captor = ArgumentCaptor.forClass(UserRole.class);
        verify(userRoleRepository).save(captor.capture());
        assertSame(user, captor.getValue().getUser());
        assertSame(role, captor.getValue().getRole());
    }

    @Test
    void rejectsWith409WhenUserAlreadyHasTheRole() {
        Role role = new Role();
        role.setId(7L);
        when(userRepository.findById(1L)).thenReturn(Optional.of(new User()));
        when(roleRepository.findByNameIgnoreCase("JUGADOR")).thenReturn(Optional.of(role));
        when(userRoleRepository.existsByUserIdAndRoleId(1L, 7L)).thenReturn(true);

        ApplicationException exception = assertThrows(
                ApplicationException.class,
                () -> userRoleService.assignSelfAssignableRole(1L, SelfAssignableRole.JUGADOR)
        );

        assertEquals(ErrorCase.ALREADY_EXISTS, exception.getErrorCase());
        assertEquals("Ya tienes el rol JUGADOR", exception.getMessage());
        verify(userRoleRepository, never()).save(any(UserRole.class));
    }

    @Test
    void failsClearlyWhenTheRoleIsNotSeeded() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(new User()));
        when(roleRepository.findByNameIgnoreCase("JUGADOR")).thenReturn(Optional.empty());

        ApplicationException exception = assertThrows(
                ApplicationException.class,
                () -> userRoleService.assignSelfAssignableRole(1L, SelfAssignableRole.JUGADOR)
        );

        assertEquals(ErrorCase.NOT_FOUND, exception.getErrorCase());
        assertEquals("El rol JUGADOR no está configurado en la plataforma", exception.getMessage());
        verify(userRoleRepository, never()).save(any(UserRole.class));
    }
}
