package com.fac.backend.service;

import com.fac.backend.dto.profile.UserPhotoResponseDTO;
import com.fac.backend.entity.Profile;
import com.fac.backend.entity.User;
import com.fac.backend.repository.ProfileRepository;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProfilePhotoLookupServiceTest {

    @Mock
    private ProfileRepository profileRepository;

    private ProfilePhotoLookupService service;

    @BeforeEach
    void setUp() {
        service = new ProfilePhotoLookupService(profileRepository);
    }

    @Test
    void returnsOnlyUsersWithPhotoKeepingTheStoredUrl() {
        when(profileRepository.findAllByUserIdIn(List.of(1L, 2L, 3L))).thenReturn(List.of(
                profile(1L, "/api/profile/photos/abc.jpg"),
                profile(2L, null),
                profile(3L, "https://lh3.googleusercontent.com/a/foto")
        ));

        List<UserPhotoResponseDTO> photos = service.findPhotos(List.of(1L, 2L, 3L));

        assertEquals(List.of(
                new UserPhotoResponseDTO(1L, "/api/profile/photos/abc.jpg"),
                new UserPhotoResponseDTO(3L, "https://lh3.googleusercontent.com/a/foto")
        ), photos);
    }

    @Test
    void ignoresBlankPhotoUrls() {
        when(profileRepository.findAllByUserIdIn(List.of(4L))).thenReturn(List.of(profile(4L, "  ")));

        assertTrue(service.findPhotos(List.of(4L)).isEmpty());
    }

    @Test
    void queriesRepeatedIdsOnlyOnceInASingleQuery() {
        when(profileRepository.findAllByUserIdIn(List.of(7L, 8L))).thenReturn(List.of(
                profile(7L, "/api/profile/photos/siete.png")
        ));

        List<UserPhotoResponseDTO> photos = service.findPhotos(List.of(7L, 8L, 7L));

        assertEquals(List.of(new UserPhotoResponseDTO(7L, "/api/profile/photos/siete.png")), photos);
        verify(profileRepository).findAllByUserIdIn(List.of(7L, 8L));
    }

    @Test
    void emptyListDoesNotQueryTheDatabase() {
        assertTrue(service.findPhotos(List.of()).isEmpty());

        verify(profileRepository, never()).findAllByUserIdIn(any());
    }

    private static Profile profile(Long userId, String photoUrl) {
        User user = new User();
        user.setId(userId);
        Profile profile = new Profile();
        profile.setUser(user);
        profile.setPhotoUrl(photoUrl);
        return profile;
    }
}
