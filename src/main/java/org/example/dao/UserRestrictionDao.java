package org.example.dao;

import org.example.model.UserRestriction;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserRestrictionDao {

    List<UserRestriction> findAllActive();

    Optional<UserRestriction> findById(UUID id);

    Optional<UserRestriction> findActiveByUserId(UUID userId);

    void save(UserRestriction restriction);

    boolean updateBlockType(UUID restrictionId, String blockType);

    boolean softDelete(UUID restrictionId);

    void deactivateAllByUserId(UUID userId);
}
