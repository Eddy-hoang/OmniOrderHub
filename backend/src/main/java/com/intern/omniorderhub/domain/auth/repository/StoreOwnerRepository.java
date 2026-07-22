package com.intern.omniorderhub.repository;

import com.intern.omniorderhub.entity.StoreOwner;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface StoreOwnerRepository extends JpaRepository<StoreOwner, UUID> {
    Optional<StoreOwner> findByUsername(String username);
    boolean existsByUsername(String username);
}
