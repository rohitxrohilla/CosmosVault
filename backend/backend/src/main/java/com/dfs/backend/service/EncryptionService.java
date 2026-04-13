package com.dfs.backend.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.security.SecureRandom;
import java.util.Base64;

@Service
public class EncryptionService {

    @Value("${app.encryption.key}")
    private String encryptionKey;

    private static final int GCM_TAG_LENGTH = 128;
    private static final int GCM_IV_LENGTH = 12;

    private SecretKey getKey() {
        byte[] keyBytes = encryptionKey.getBytes();
        return new SecretKeySpec(keyBytes, "AES");
    }

    // Encrypt chunk bytes → returns encrypted bytes
    // The IV is prepended to the encrypted data
    public byte[] encrypt(byte[] plainBytes) throws Exception {
        byte[] iv = new byte[GCM_IV_LENGTH];
        new SecureRandom().nextBytes(iv);

        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        GCMParameterSpec spec = new GCMParameterSpec(GCM_TAG_LENGTH, iv);
        cipher.init(Cipher.ENCRYPT_MODE, getKey(), spec);

        byte[] encryptedBytes = cipher.doFinal(plainBytes);

        // Prepend IV to encrypted bytes so we can extract it on decrypt
        byte[] result = new byte[GCM_IV_LENGTH + encryptedBytes.length];
        System.arraycopy(iv, 0, result, 0, GCM_IV_LENGTH);
        System.arraycopy(encryptedBytes, 0, result,
                GCM_IV_LENGTH, encryptedBytes.length);
        return result;
    }

    // Decrypt chunk bytes → returns original plain bytes
    // Extracts IV from the first 12 bytes
    public byte[] decrypt(byte[] encryptedBytesWithIv) throws Exception {
        // Extract IV from first 12 bytes
        byte[] iv = new byte[GCM_IV_LENGTH];
        System.arraycopy(encryptedBytesWithIv, 0, iv, 0, GCM_IV_LENGTH);

        // Rest is the actual encrypted data
        byte[] encryptedBytes = new byte[
                encryptedBytesWithIv.length - GCM_IV_LENGTH];
        System.arraycopy(encryptedBytesWithIv, GCM_IV_LENGTH,
                encryptedBytes, 0, encryptedBytes.length);

        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        GCMParameterSpec spec = new GCMParameterSpec(GCM_TAG_LENGTH, iv);
        cipher.init(Cipher.DECRYPT_MODE, getKey(), spec);

        return cipher.doFinal(encryptedBytes);
    }
}