package com.wordlearning.WordCCB.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import jakarta.servlet.http.HttpServletRequest;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * JWT工具类，用于生成和验证管理员和用户令牌
 */
@Component
public class JwtUtil {

    // 管理员JWT密钥
    @Value("${jwt.admin.secret}")
    private String adminSecret;
    
    // 管理员JWT过期时间（24小时）
    @Value("${jwt.admin.expiration:86400000}")
    private long adminExpiration;
    
    // 用户JWT密钥
    @Value("${jwt.user.secret}")
    private String userSecret;
    
    // 用户JWT过期时间（24小时）
    @Value("${jwt.user.expiration:86400000}")
    private long userExpiration;
    
    // 请求头中的令牌名称
    @Value("${jwt.header:Authorization}")
    private String header;
    
    /**
     * 从请求头获取token
     */
    public String getTokenFromRequest(HttpServletRequest request, String type) {
        String token = request.getHeader(header);
        if (token != null && token.startsWith("Bearer ")) {
            return token.substring(7);
        }
        return null;
    }
    
    /**
     * 生成token
     */
    public String generateToken(String username, String userId, String type) {
        Date now = new Date();
        Date expiration;
        String secret;
        
        if ("admin".equals(type)) {
            expiration = new Date(now.getTime() + adminExpiration);
            secret = adminSecret;
        } else if ("user".equals(type)) {
            expiration = new Date(now.getTime() + userExpiration);
            secret = userSecret;
        } else {
            throw new IllegalArgumentException("Invalid token type");
        }
        
        return Jwts.builder()
                .setSubject(username)
                .claim("userId", userId)
                .claim("type", type)
                .setIssuedAt(now)
                .setExpiration(expiration)
                .signWith(SignatureAlgorithm.HS512, Keys.hmacShaKeyFor(secret.getBytes(java.nio.charset.StandardCharsets.UTF_8)))
                .compact();
    }
    
    /**
     * 为管理员生成token
     */
    public String generateAdminToken(String username, String userId) {
        return generateToken(username, userId, "admin");
    }
    
    /**
     * 为用户生成token
     */
    public String generateUserToken(String username, String userId) {
        return generateToken(username, userId, "user");
    }
    
    /**
     * 验证token是否有效
     */
    public boolean validateToken(String token, String type) {
        try {
            Claims claims = getClaimsFromToken(token, type);
            if (claims == null) {
                return false;
            }
            // 验证token类型是否匹配
            String tokenType = claims.get("type", String.class);
            return type.equals(tokenType) && !isTokenExpired(claims);
        } catch (Exception e) {
            return false;
        }
    }
    
    /**
     * 从token中获取Claims
     */
    private Claims getClaimsFromToken(String token, String type) {
        try {
            String secret;
            if ("admin".equals(type)) {
                secret = adminSecret;
            } else if ("user".equals(type)) {
                secret = userSecret;
            } else {
                return null;
            }
            
            // 直接使用密钥字符串的字节数组，不再尝试base64解码
            return Jwts.parserBuilder()
                    .setSigningKey(Keys.hmacShaKeyFor(secret.getBytes(java.nio.charset.StandardCharsets.UTF_8)))
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
        } catch (Exception e) {
            return null;
        }
    }
    
    /**
     * 检查token是否过期
     */
    private boolean isTokenExpired(Claims claims) {
        return claims.getExpiration().before(new Date());
    }
    
    /**
     * 从token中获取用户名
     */
    public String getUsernameFromToken(String token, String type) {
        Claims claims = getClaimsFromToken(token, type);
        if (claims != null) {
            return claims.getSubject();
        }
        return null;
    }
    
    /**
     * 从token中获取用户ID
     */
    public String getUserIdFromToken(String token, String type) {
        Claims claims = getClaimsFromToken(token, type);
        if (claims != null) {
            return claims.get("userId", String.class);
        }
        return null;
    }
    
    /**
     * 获取token的类型
     */
    public String getTokenType(String token) {
        // 尝试解析为普通用户token
        Claims userClaims = getClaimsFromToken(token, "user");
        if (userClaims != null) {
            return "user";
        }
        // 尝试解析为管理员token
        Claims adminClaims = getClaimsFromToken(token, "admin");
        if (adminClaims != null) {
            return "admin";
        }
        return null;
    }
    
    /**
     * 从请求中获取用户ID
     */
    public String getUserIdFromRequest(HttpServletRequest request, String type) {
        String token = getTokenFromRequest(request, type);
        if (token == null) {
            return null;
        }
        return getUserIdFromToken(token, type);
    }
}
