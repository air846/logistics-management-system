package com.lms.util;

import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;
import java.util.Base64;

/**
 * JWT密钥生成工具
 */
public class JwtKeyGenerator {
    
    public static void main(String[] args) {
        // 生成安全的密钥
        SecretKey key = Keys.secretKeyFor(SignatureAlgorithm.HS512);
        String encodedKey = Base64.getEncoder().encodeToString(key.getEncoded());
        
        System.out.println("生成的安全JWT密钥:");
        System.out.println(encodedKey);
        System.out.println("密钥长度: " + key.getEncoded().length * 8 + " bits");
        
        // 生成一个简单的长密钥
        String simpleKey = "lms-jwt-secret-key-2024-very-long-and-secure-key-for-hmac-sha-algorithm-minimum-256-bits-required-by-jwt-specification";
        System.out.println("\n简单长密钥:");
        System.out.println(simpleKey);
        System.out.println("密钥长度: " + simpleKey.getBytes().length * 8 + " bits");
    }
}
