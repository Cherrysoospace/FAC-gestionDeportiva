package com.fac.backend.service;

import com.fac.backend.entity.User;
import com.fac.backend.repository.UserRepository;
import com.fac.backend.repository.UserRoleRepository;
import com.fac.backend.security.ExternalIdentity;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class OAuthAccountProvisionerIntegrationTest {

    @Autowired
    private OAuthAccountProvisioner provisioner;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserRoleRepository userRoleRepository;

    @Test
    void persistsNewOauthUserWithoutRoles() {
        String suffix = UUID.randomUUID().toString();
        String provider = "integration-provider";
        String uid = "uid-" + suffix;
        String email = "oauth-" + suffix + "@example.com";

        User created = provisioner.resolve(new ExternalIdentity(
                provider,
                uid,
                email,
                null,
                null
        ));

        assertNotNull(created.getId());

        User saved = userRepository.findById(created.getId()).orElseThrow();

        assertEquals(provider, saved.getAuthProvider());
        assertEquals(uid, saved.getExternalId());
        assertNull(saved.getPassword());
        assertTrue(saved.isEnabled());
        assertEquals(
                email.substring(0, email.indexOf('@')),
                saved.getName()
        );

        assertTrue(userRoleRepository.findAllByUserId(saved.getId()).isEmpty());
    }
}
