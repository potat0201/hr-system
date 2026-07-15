package com.ledangkhoa.HrSystem.modules.auth.repository;

import com.ledangkhoa.HrSystem.common.exception.AppException;
import com.ledangkhoa.HrSystem.common.exception.ErrorCode;
import com.ledangkhoa.HrSystem.common.repository.BaseRepository;
import com.ledangkhoa.HrSystem.modules.auth.entity.RefreshToken;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;

@Repository

public class RefreshTokenDao extends BaseRepository<RefreshToken> {

    private final RedisTemplate<String, String> saveRevokedUser;
    private final Logger logger;

    public RefreshTokenDao(NamedParameterJdbcTemplate jdbcTemplate, RedisTemplate<String, String> saveRevokedUser, Logger logger) {
        super(jdbcTemplate, RefreshToken.ROW_MAPPER, "refresh_token", "id");
        this.saveRevokedUser = saveRevokedUser;
        this.logger = logger;
    }

    public RefreshToken save(RefreshToken refreshToken) {
        String sql = "INSERT INTO refresh_token " +
                "(id, user_id, token_hash, expiry_date, revoked, created_at, device_info) " +
                "VALUES (:id, :userId, :tokenHash, :expiryTime, :revoked, :createAt, :deviceInfo)";

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("id", refreshToken.getId())
                .addValue("userId", refreshToken.getUserId())
                .addValue("tokenHash", refreshToken.getTokenHash())
                .addValue("expiryTime", refreshToken.getExpiryTime())
                .addValue("revoked", refreshToken.isRevoked())
                .addValue("createAt", refreshToken.getCreatedAt())
                .addValue("deviceInfo", refreshToken.getDeviceInfo());

        jdbcTemplate.update(sql, params);

        return refreshToken;
    }

    public RefreshToken getValidToken (String tokenHash, String deviceInfo) {
        StringBuilder msg = new StringBuilder();
        msg.append("|RefreshTokenDao|getValidToken|tokenHash=").append(tokenHash).append("|deviceInfo=").append(deviceInfo);
        logger.info(msg.toString());

        String sql = "SELECT * " +
                "FROM refresh_token " +
                "WHERE token_hash = :tokenHash " +
                "AND revoked = false " +
                "AND expiry_date > NOW(6)";

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("tokenHash", tokenHash);

        logger.info(msg.append("|sql=").append(sql).toString());

        RefreshToken validRefreshToken;

        try {
            validRefreshToken = jdbcTemplate.queryForObject(sql, params, RefreshToken.ROW_MAPPER);
        } catch (Exception e) {
            validRefreshToken = null;
        }

        logger.info(msg.append("|validToken=").append(validRefreshToken).toString());

        if (validRefreshToken == null) {
            throw new AppException(ErrorCode.INVALID_REFRESH_TOKEN);
        } else {
            if (!deviceInfo.equals(validRefreshToken.getDeviceInfo())) {
                revokeByUserId(validRefreshToken.getUserId());

                logger.info(msg.append("|revokedAll=true").toString());

                saveRevokedUser.opsForValue().set("revoked_user:" + validRefreshToken.getUserId(), validRefreshToken.getUserId()
                        , Duration.ofMinutes(2));

                logger.info(msg.append("|saveRevokeUser=true").toString());

                throw new AppException(ErrorCode.INVALID_REFRESH_TOKEN);
            }
        }

        return validRefreshToken;
    }

    public boolean revokeRefreshToken(String tokenHash) {
        String sql = "UPDATE refresh_token " +
                "SET revoked = true " +
                "WHERE token_hash = :tokenHash";

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("tokenHash", tokenHash);

        int res = jdbcTemplate.update(sql, params);

        return res != 0;
    }

//    @Transactional
//    public void revokeAllRefreshToken(String tokenHash) {
//        StringBuilder msg = new StringBuilder();
//        msg.append("|RefreshTokenDao|revokeAllRefreshToken|tokenHash=").append(tokenHash);
//
//        logger.info(msg.toString());
//
//        String findUserSql = "SELECT user_id FROM refresh_token WHERE token_hash = :tokenHash";
//
//        String userId = jdbcTemplate.queryForObject(
//                findUserSql,
//                new MapSqlParameterSource("tokenHash", tokenHash),
//                String.class
//        );
//
//        logger.info(msg.append("|userId=").append(userId).toString());
//
//        String revokeSql = "UPDATE refresh_token SET revoked = TRUE WHERE user_id = :userId";
//
//        int updatedRows = jdbcTemplate.update(
//                revokeSql,
//                new MapSqlParameterSource("userId", userId)
//        );
//
//        logger.info(msg.append("|revokeSql=").append(revokeSql).append("|updatedRows=").append(updatedRows).toString());
//    }

    public RefreshToken findByRefreshToken(String tokenHash) {
        String sql = "SELECT * FROM refresh_token " +
                "WHERE token_hash = :tokenHash ";

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("tokenHash", tokenHash);

        return jdbcTemplate.queryForObject(sql, params, RefreshToken.ROW_MAPPER);
    }

    public void revokeByUserId(String userId) {
        StringBuilder msg = new StringBuilder();
        msg.append("|RefreshTokenDao|revokeByUserId|userId=").append(userId);

        logger.info(msg.toString());

        String sql = "UPDATE refresh_token " +
                "SET revoked = true " +
                "WHERE user_id = :userId";

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("userId", userId);

        int rowUpdated = jdbcTemplate.update(sql, params);

        logger.info(msg.append(msg.append("|rowUpdated=").append(rowUpdated)).toString());
    }
}
