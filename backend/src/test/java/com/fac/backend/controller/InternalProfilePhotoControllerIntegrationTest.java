package com.fac.backend.controller;

import com.fac.backend.entity.Profile;
import com.fac.backend.entity.User;
import com.fac.backend.repository.ProfileRepository;
import com.fac.backend.repository.UserRepository;
import com.fac.backend.service.JwtService;
import com.fac.backend.service.SessionService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class InternalProfilePhotoControllerIntegrationTest {

    private static final String URL = "/api/internal/profiles/photos";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProfileRepository profileRepository;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private SessionService sessionService;

    @Test
    void requiresAuthentication() throws Exception {
        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"userIds\": [1]}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void anyAuthenticatedUserGetsOnlyThePhotosThatExist() throws Exception {
        User requester = findOrCreateUser("fotos-solicitante@uc.edu.co");
        User withPhoto = findOrCreateUser("fotos-con-foto@uc.edu.co");
        User withoutPhoto = findOrCreateUser("fotos-sin-foto@uc.edu.co");
        saveProfile(withPhoto, "/api/profile/photos/con-foto.png");
        saveProfile(withoutPhoto, null);

        mockMvc.perform(post(URL)
                        .header("Authorization", "Bearer " + tokenFor(requester))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"userIds\": [" + withPhoto.getId() + ", " + withoutPhoto.getId()
                                + ", " + withPhoto.getId() + "]}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].userId").value(withPhoto.getId()))
                .andExpect(jsonPath("$[0].photoUrl").value("/api/profile/photos/con-foto.png"));
    }

    @Test
    void rejectsInvalidLists() throws Exception {
        String token = tokenFor(findOrCreateUser("fotos-validacion@uc.edu.co"));

        mockMvc.perform(post(URL)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"userIds\": []}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.userIds").value("Debe indicar al menos un usuario"));

        mockMvc.perform(post(URL)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(post(URL)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"userIds\": [0, -3]}"))
                .andExpect(status().isBadRequest());

        String tooMany = java.util.stream.LongStream.rangeClosed(1, 101)
                .mapToObj(Long::toString)
                .collect(java.util.stream.Collectors.joining(","));
        mockMvc.perform(post(URL)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"userIds\": [" + tooMany + "]}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.userIds").value("No se pueden consultar más de 100 usuarios a la vez"));
    }

    private User findOrCreateUser(String email) {
        return userRepository.findByEmail(email).orElseGet(() -> {
            User created = new User();
            created.setName("Usuario Fotos");
            created.setEmail(email);
            created.setPassword("not-used");
            created.setEnabled(true);
            return userRepository.save(created);
        });
    }

    private void saveProfile(User user, String photoUrl) {
        Profile profile = profileRepository.findByUserId(user.getId()).orElseGet(() -> {
            Profile created = new Profile();
            created.setUser(user);
            return created;
        });
        profile.setPhotoUrl(photoUrl);
        profileRepository.save(profile);
    }

    private String tokenFor(User user) {
        JwtService.IssuedToken issued = jwtService.generateToken(user);
        sessionService.registerAuthenticatedSession(user, issued.jti(), issued.expiresAt());
        return issued.response().accessToken();
    }
}
