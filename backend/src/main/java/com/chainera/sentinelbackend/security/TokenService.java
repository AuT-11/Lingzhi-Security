package com.chainera.sentinelbackend.security;

import com.chainera.sentinelbackend.common.BusinessException;
import com.chainera.sentinelbackend.config.SecurityProperties;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.HexFormat;

@Service
public class TokenService {

    private static final String ALGORITHM = "HmacSHA256";
    private final SecurityProperties securityProperties;
    private final SecretKeySpec signingKey;

    public TokenService(SecurityProperties securityProperties) {
        this.securityProperties = securityProperties;
        byte[] key;
        if (StringUtils.hasText(securityProperties.tokenSecret())) {
            key = securityProperties.tokenSecret().getBytes(StandardCharsets.UTF_8);
            if (key.length < 32) {
                throw new IllegalArgumentException("SENTINEL_TOKEN_SECRET 至少需要 32 字节");
            }
        } else {
            key = new byte[32];
            new SecureRandom().nextBytes(key);
        }
        signingKey = new SecretKeySpec(key, ALGORITHM);
    }

    public String generateToken(long userId) {
        long expiresAt = Instant.now()
            .plus(securityProperties.tokenExpireHours(), ChronoUnit.HOURS)
            .getEpochSecond();
        String payload = userId + ":" + expiresAt;
        String signature = sign(payload);
        return Base64.getUrlEncoder()
            .withoutPadding()
            .encodeToString((payload + ":" + signature).getBytes(StandardCharsets.UTF_8));
    }

    public long parseUserId(String token) {
        if (!StringUtils.hasText(token)) {
            throw new BusinessException(401, "未登录或 token 缺失");
        }
        try {
            String decoded = new String(Base64.getUrlDecoder().decode(token), StandardCharsets.UTF_8);
            String[] parts = decoded.split(":");
            if (parts.length != 3) {
                throw new BusinessException(401, "token 无效");
            }
            long userId = Long.parseLong(parts[0]);
            long expiresAt = Long.parseLong(parts[1]);
            String signature = parts[2];
            if (!MessageDigest.isEqual(sign(parts[0] + ":" + parts[1]).getBytes(StandardCharsets.US_ASCII),
                signature.getBytes(StandardCharsets.UTF_8))) {
                throw new BusinessException(401, "token 校验失败");
            }
            if (Instant.now().getEpochSecond() >= expiresAt) {
                throw new BusinessException(401, "登录已过期");
            }
            return userId;
        } catch (IllegalArgumentException ex) {
            throw new BusinessException(401, "token 无效");
        }
    }

    private String sign(String payload) {
        try {
            Mac mac = Mac.getInstance(ALGORITHM);
            mac.init(signingKey);
            return HexFormat.of().formatHex(mac.doFinal(payload.getBytes(StandardCharsets.UTF_8)));
        } catch (GeneralSecurityException ex) {
            throw new IllegalStateException("HMAC-SHA256 不可用", ex);
        }
    }
}
