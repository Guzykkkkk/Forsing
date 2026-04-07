package org.example.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.dao.UserRestrictionDao;
import org.example.model.BlockType;
import org.example.model.UserRestriction;
import org.example.service.UserRestrictionService;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RequiredArgsConstructor
public class UserRestrictionServiceImpl implements UserRestrictionService {

    private final UserRestrictionDao dao;

    @Override
    public List<UserRestriction> findAllActive() {
        return dao.findAllActive();
    }

    @Override
    public Optional<UserRestriction> findActiveByUserId(UUID userId) {
        return dao.findActiveByUserId(userId);
    }

    @Override
    public boolean hasActiveRestriction(UUID userId) {
        return dao.findActiveByUserId(userId).isPresent();
    }

    @Override
    public UserRestriction createRestriction(UUID userId, BlockType blockType) {
        dao.deactivateAllByUserId(userId);

        UserRestriction restriction = UserRestriction.builder()
                .id(UUID.randomUUID())
                .userId(userId)
                .blockType(blockType)
                .active(true)
                .build();

        dao.save(restriction);
        return restriction;
    }

    @Override
    public boolean updateBlockType(UUID restrictionId, BlockType newBlockType) {
        return dao.updateBlockType(restrictionId, newBlockType.name());
    }

    @Override
    public boolean softDelete(UUID restrictionId) {
        return dao.softDelete(restrictionId);
    }
}
