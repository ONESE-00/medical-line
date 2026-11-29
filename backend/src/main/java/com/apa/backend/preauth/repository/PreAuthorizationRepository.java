package com.apa.backend.preauth.repository;

import com.apa.backend.preauth.entity.PreAuthorization;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.UUID;

public interface PreAuthorizationRepository
        extends JpaRepository<PreAuthorization, UUID>, JpaSpecificationExecutor<PreAuthorization> {

    /** Used to generate the next per-year sequence number for preAuthRef. */
    long countByPreAuthRefStartingWith(String prefix);
}
