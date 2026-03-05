package com.intellect.parichay.repository;

import com.intellect.parichay.model.FictionalCharacter;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface FictionalCharacterRepository extends JpaRepository<FictionalCharacter, Long> {
    Optional<FictionalCharacter> findByName(String name);
    boolean existsByName(String name);
}
