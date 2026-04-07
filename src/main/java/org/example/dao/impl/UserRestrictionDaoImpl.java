package org.example.dao.impl;

import lombok.RequiredArgsConstructor;
import org.example.dao.UserRestrictionDao;
import org.example.model.BlockType;
import org.example.model.UserRestriction;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RequiredArgsConstructor
public class UserRestrictionDaoImpl implements UserRestrictionDao {

    private final JdbcTemplate jdbc;

    private static final String SQL_FIND_ALL_ACTIVE =
            "SELECT * FROM user_restrictions WHERE is_active = true";

    private static final String SQL_FIND_BY_ID =
            "SELECT * FROM user_restrictions WHERE id = ?::uuid";

    private static final String SQL_FIND_ACTIVE_BY_USER =
            "SELECT * FROM user_restrictions WHERE user_id = ?::uuid AND is_active = true LIMIT 1";

    private static final String SQL_INSERT =
            "INSERT INTO user_restrictions (id, user_id, block_type, is_active) VALUES (?::uuid, ?::uuid, ?, ?)";

    private static final String SQL_UPDATE_TYPE =
            "UPDATE user_restrictions SET block_type = ? WHERE id = ?::uuid AND is_active = true";

    private static final String SQL_SOFT_DELETE =
            "UPDATE user_restrictions SET is_active = false WHERE id = ?::uuid";

    private static final String SQL_DEACTIVATE_BY_USER =
            "UPDATE user_restrictions SET is_active = false WHERE user_id = ?::uuid AND is_active = true";

    @Override
    public List<UserRestriction> findAllActive() {
        return jdbc.query(SQL_FIND_ALL_ACTIVE, new RestrictionRowMapper());
    }

    @Override
    public Optional<UserRestriction> findById(UUID id) {
        try {
            UserRestriction r = jdbc.queryForObject(SQL_FIND_BY_ID,
                    new RestrictionRowMapper(), id.toString());
            return Optional.ofNullable(r);
        } catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }

    @Override
    public Optional<UserRestriction> findActiveByUserId(UUID userId) {
        try {
            UserRestriction r = jdbc.queryForObject(SQL_FIND_ACTIVE_BY_USER,
                    new RestrictionRowMapper(), userId.toString());
            return Optional.ofNullable(r);
        } catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }

    @Override
    public void save(UserRestriction r) {
        jdbc.update(SQL_INSERT,
                r.getId().toString(),
                r.getUserId().toString(),
                r.getBlockType().name(),
                r.isActive());
    }

    @Override
    public boolean updateBlockType(UUID restrictionId, String blockType) {
        int rows = jdbc.update(SQL_UPDATE_TYPE, blockType, restrictionId.toString());
        return rows > 0;
    }

    @Override
    public boolean softDelete(UUID restrictionId) {
        int rows = jdbc.update(SQL_SOFT_DELETE, restrictionId.toString());
        return rows > 0;
    }

    @Override
    public void deactivateAllByUserId(UUID userId) {
        jdbc.update(SQL_DEACTIVATE_BY_USER, userId.toString());
    }

    private static final class RestrictionRowMapper implements RowMapper<UserRestriction> {
        @Override
        public UserRestriction mapRow(ResultSet rs, int rowNum) throws SQLException {
            return UserRestriction.builder()
                    .id(UUID.fromString(rs.getString("id")))
                    .userId(UUID.fromString(rs.getString("user_id")))
                    .blockType(BlockType.valueOf(rs.getString("block_type")))
                    .active(rs.getBoolean("is_active"))
                    .build();
        }
    }
}
