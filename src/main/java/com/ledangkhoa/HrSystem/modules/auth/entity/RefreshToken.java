package com.ledangkhoa.HrSystem.modules.auth.entity;

import lombok.*;
import lombok.experimental.FieldDefaults;
import org.springframework.jdbc.core.RowMapper;

import java.sql.Timestamp;
import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Builder

public class RefreshToken {
    String id;
    String userId;
    String tokenHash;
    Instant expiryTime;
    boolean revoked;
    Instant createdAt;
    String deviceInfo;

    public static final RowMapper<RefreshToken> ROW_MAPPER = (rs, rowNum) -> {
        RefreshToken token = new RefreshToken();

        token.setId(rs.getString("id"));
        token.setUserId(rs.getString("user_id"));
        token.setTokenHash(rs.getString("token_hash"));

        Timestamp ts = rs.getTimestamp("expiry_date");
        if (ts != null) {
            token.setExpiryTime(ts.toInstant());
        }

        token.setRevoked(rs.getBoolean("revoked"));

        Timestamp ts2 = rs.getTimestamp("created_at");
        if (ts != null) {
            token.setCreatedAt(ts2.toInstant());
        }

        token.setDeviceInfo(rs.getString("device_info"));

        return token;
    };
}
