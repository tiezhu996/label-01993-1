package com.toolbox.service;

import com.toolbox.common.BusinessException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;
import java.util.Base64;

@Slf4j
@Service
public class CryptoToolService {

    /**
     * AES encryption/decryption using CBC mode with PKCS5Padding.
     * IV is derived from the key via SHA-256 to ensure deterministic results for the same key.
     */
    public String aesProcess(String text, String key, String action) {
        log.info("AES process: action={}", action);
        try {
            byte[] keyBytes = deriveKey(key, 16);
            byte[] ivBytes = deriveIv(key, 16);
            SecretKeySpec secretKey = new SecretKeySpec(keyBytes, "AES");
            IvParameterSpec iv = new IvParameterSpec(ivBytes);
            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");

            if ("ENCRYPT".equalsIgnoreCase(action)) {
                cipher.init(Cipher.ENCRYPT_MODE, secretKey, iv);
                byte[] encrypted = cipher.doFinal(text.getBytes(StandardCharsets.UTF_8));
                return Base64.getEncoder().encodeToString(encrypted);
            } else if ("DECRYPT".equalsIgnoreCase(action)) {
                cipher.init(Cipher.DECRYPT_MODE, secretKey, iv);
                byte[] decoded = Base64.getDecoder().decode(text);
                byte[] decrypted = cipher.doFinal(decoded);
                return new String(decrypted, StandardCharsets.UTF_8);
            }
            throw new BusinessException("不支持的操作类型：" + action);
        } catch (BusinessException e) {
            throw e;
        } catch (IllegalArgumentException e) {
            log.warn("AES {} invalid input: {}", action, e.getMessage());
            throw new BusinessException("AES 操作失败：无效的 Base64 输入");
        } catch (Exception e) {
            log.error("AES {} error: {}", action, e.getMessage(), e);
            throw new BusinessException("AES 操作失败：输入内容或密钥无效");
        }
    }

    /**
     * DES encryption/decryption using CBC mode with PKCS5Padding.
     * IV is derived from the key via SHA-256 to ensure deterministic results for the same key.
     */
    public String desProcess(String text, String key, String action) {
        log.info("DES process: action={}", action);
        try {
            byte[] keyBytes = deriveKey(key, 8);
            byte[] ivBytes = deriveIv(key, 8);
            SecretKeySpec secretKey = new SecretKeySpec(keyBytes, "DES");
            IvParameterSpec iv = new IvParameterSpec(ivBytes);
            Cipher cipher = Cipher.getInstance("DES/CBC/PKCS5Padding");

            if ("ENCRYPT".equalsIgnoreCase(action)) {
                cipher.init(Cipher.ENCRYPT_MODE, secretKey, iv);
                byte[] encrypted = cipher.doFinal(text.getBytes(StandardCharsets.UTF_8));
                return Base64.getEncoder().encodeToString(encrypted);
            } else if ("DECRYPT".equalsIgnoreCase(action)) {
                cipher.init(Cipher.DECRYPT_MODE, secretKey, iv);
                byte[] decoded = Base64.getDecoder().decode(text);
                byte[] decrypted = cipher.doFinal(decoded);
                return new String(decrypted, StandardCharsets.UTF_8);
            }
            throw new BusinessException("不支持的操作类型：" + action);
        } catch (BusinessException e) {
            throw e;
        } catch (IllegalArgumentException e) {
            log.warn("DES {} invalid input: {}", action, e.getMessage());
            throw new BusinessException("DES 操作失败：无效的 Base64 输入");
        } catch (Exception e) {
            log.error("DES {} error: {}", action, e.getMessage(), e);
            throw new BusinessException("DES 操作失败：输入内容或密钥无效");
        }
    }

    public String md5(String text) {
        log.info("MD5 digest, input length={}", text.length());
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] digest = md.digest(text.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            log.error("MD5 algorithm not available: ", e);
            throw new BusinessException("MD5 摘要失败：算法不可用");
        }
    }

    /**
     * Derive a fixed-length key from user input using SHA-256 hash.
     * This ensures consistent key strength regardless of user input length.
     */
    private byte[] deriveKey(String key, int length) {
        try {
            MessageDigest sha = MessageDigest.getInstance("SHA-256");
            byte[] hash = sha.digest(key.getBytes(StandardCharsets.UTF_8));
            return Arrays.copyOf(hash, length);
        } catch (NoSuchAlgorithmException e) {
            // SHA-256 is guaranteed to be available in all JDK implementations
            throw new RuntimeException("SHA-256 not available", e);
        }
    }

    /**
     * Derive an IV from the key using SHA-256 hash (second half of the hash).
     * This provides a deterministic IV for the same key, enabling decrypt with only the key.
     */
    private byte[] deriveIv(String key, int length) {
        try {
            MessageDigest sha = MessageDigest.getInstance("SHA-256");
            byte[] hash = sha.digest(("iv_" + key).getBytes(StandardCharsets.UTF_8));
            return Arrays.copyOf(hash, length);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 not available", e);
        }
    }
}
