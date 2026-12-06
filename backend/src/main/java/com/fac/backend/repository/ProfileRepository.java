package com.fac.backend.repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import com.fac.backend.entity.Profile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProfileRepository extends JpaRepository<Profile, Long> {

    Optional<Profile> findByUserId(Long userId);

    boolean existsByUserId(Long userId);

    List<Profile> findAllByUserIdIn(Collection<Long> userIds);

}