package org.example.service;

import org.example.model.BlockType;
import org.example.model.UserRestriction;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserRestrictionService {

    List<UserRestriction> findAllActive();

    Optional<UserRestriction> findActiveByUserId(UUID userId);

    boolean hasActiveRestriction(UUID userId);

    UserRestriction createRestriction(UUID userId, BlockType blockType);

    boolean updateBlockType(UUID restrictionId, BlockType newBlockType);

    boolean softDelete(UUID restrictionId);
}
