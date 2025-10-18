package com.syonai.common.utils;

import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import lombok.extern.slf4j.Slf4j;
import org.bouncycastle.crypto.engines.SM2Engine;
import org.bouncycastle.crypto.params.ECPrivateKeyParameters;
import org.bouncycastle.crypto.params.ECPublicKeyParameters;
import org.bouncycastle.crypto.signers.SM2Signer;
import org.bouncycastle.jcajce.provider.asymmetric.ec.BCECPrivateKey;
import org.bouncycastle.jcajce.provider.asymmetric.ec.BCECPublicKey;
import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.bouncycastle.jce.spec.ECParameterSpec;
import org.bouncycastle.jce.spec.ECPrivateKeySpec;
import org.bouncycastle.jce.spec.ECPublicKeySpec;
import org.bouncycastle.util.encoders.Hex;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

/**
 * SM2/SM4加密工具类
 * 
 * @author syoNai
 * @since 2024-01-01
 */
@Slf4j
public class CryptoUtils {

    private static final String SM2 = "SM2";
    private static final String SM4 = "SM4";
    private static final String ALGORITHM_SM4_ECB_PKCS7PADDING = "SM4/ECB/PKCS7Padding";
    
    // SM2公钥，实际项目中应该从配置文件读取
    private static final String SM2_PUBLIC_KEY = "04E8C0D0F4D6F2E8B9C5A6D3F7B9E2C1A4D7F0B3C6E9A2D5F8B1C4E7A0D3F6B9";
    // SM2私钥，实际项目中应该从配置文件读取
    private static final String SM2_PRIVATE_KEY = "59276E27D506861A16680F3AD9C02DCCEF3CC1FA3CDDB4C139304A8DC756C421";
    // SM4密钥，实际项目中应该从配置文件读取
    private static final String SM4_KEY = "1234567890abcdef";

    static {
        // 添加BouncyCastle提供者
        Security.addProvider(new BouncyCastleProvider());
    }

    /**
     * SM2加密
     *
     * @param data 待加密数据
     * @return 加密后的数据
     */
    public static String sm2Encrypt(String data) {
        try {
            if (StrUtil.isBlank(data)) {
                return null;
            }
            
            byte[] publicKeyBytes = Hex.decode(SM2_PUBLIC_KEY);
            X509EncodedKeySpec keySpec = new X509EncodedKeySpec(publicKeyBytes);
            KeyFactory keyFactory = KeyFactory.getInstance(SM2, BouncyCastleProvider.PROVIDER_NAME);
            PublicKey publicKey = keyFactory.generatePublic(keySpec);
            
            Cipher cipher = Cipher.getInstance(SM2, BouncyCastleProvider.PROVIDER_NAME);
            cipher.init(Cipher.ENCRYPT_MODE, publicKey);
            
            byte[] encrypted = cipher.doFinal(data.getBytes(StandardCharsets.UTF_8));
            return Hex.toHexString(encrypted);
        } catch (Exception e) {
            log.error("SM2加密失败", e);
            return null;
        }
    }

    /**
     * SM2解密
     *
     * @param encryptedData 加密数据
     * @return 解密后的数据
     */
    public static String sm2Decrypt(String encryptedData) {
        try {
            if (StrUtil.isBlank(encryptedData)) {
                return null;
            }
            
            byte[] privateKeyBytes = Hex.decode(SM2_PRIVATE_KEY);
            PKCS8EncodedKeySpec keySpec = new PKCS8EncodedKeySpec(privateKeyBytes);
            KeyFactory keyFactory = KeyFactory.getInstance(SM2, BouncyCastleProvider.PROVIDER_NAME);
            PrivateKey privateKey = keyFactory.generatePrivate(keySpec);
            
            Cipher cipher = Cipher.getInstance(SM2, BouncyCastleProvider.PROVIDER_NAME);
            cipher.init(Cipher.DECRYPT_MODE, privateKey);
            
            byte[] decrypted = cipher.doFinal(Hex.decode(encryptedData));
            return new String(decrypted, StandardCharsets.UTF_8);
        } catch (Exception e) {
            log.error("SM2解密失败", e);
            return null;
        }
    }

    /**
     * SM4加密
     *
     * @param data 待加密数据
     * @return 加密后的数据
     */
    public static String sm4Encrypt(String data) {
        try {
            if (StrUtil.isBlank(data)) {
                return null;
            }
            
            KeyGenerator kg = KeyGenerator.getInstance(SM4, BouncyCastleProvider.PROVIDER_NAME);
            kg.init(128, new SecureRandom(SM4_KEY.getBytes(StandardCharsets.UTF_8)));
            SecretKey secretKey = kg.generateKey();
            
            Cipher cipher = Cipher.getInstance(ALGORITHM_SM4_ECB_PKCS7PADDING, BouncyCastleProvider.PROVIDER_NAME);
            cipher.init(Cipher.ENCRYPT_MODE, secretKey);
            
            byte[] encrypted = cipher.doFinal(data.getBytes(StandardCharsets.UTF_8));
            return Hex.toHexString(encrypted);
        } catch (Exception e) {
            log.error("SM4加密失败", e);
            return null;
        }
    }

    /**
     * SM4解密
     *
     * @param encryptedData 加密数据
     * @return 解密后的数据
     */
    public static String sm4Decrypt(String encryptedData) {
        try {
            if (StrUtil.isBlank(encryptedData)) {
                return null;
            }
            
            KeyGenerator kg = KeyGenerator.getInstance(SM4, BouncyCastleProvider.PROVIDER_NAME);
            kg.init(128, new SecureRandom(SM4_KEY.getBytes(StandardCharsets.UTF_8)));
            SecretKey secretKey = kg.generateKey();
            
            Cipher cipher = Cipher.getInstance(ALGORITHM_SM4_ECB_PKCS7PADDING, BouncyCastleProvider.PROVIDER_NAME);
            cipher.init(Cipher.DECRYPT_MODE, secretKey);
            
            byte[] decrypted = cipher.doFinal(Hex.decode(encryptedData));
            return new String(decrypted, StandardCharsets.UTF_8);
        } catch (Exception e) {
            log.error("SM4解密失败", e);
            return null;
        }
    }

    /**
     * 生成随机盐值
     *
     * @param length 盐值长度
     * @return 随机盐值
     */
    public static String generateSalt(int length) {
        return RandomUtil.randomString(length);
    }

    /**
     * 密码加密（使用SM2）
     *
     * @param password 原始密码
     * @param salt 盐值
     * @return 加密后的密码
     */
    public static String encryptPassword(String password, String salt) {
        if (StrUtil.isBlank(password) || StrUtil.isBlank(salt)) {
            return null;
        }
        // 将密码和盐值组合后加密
        return sm2Encrypt(password + "{" + salt + "}");
    }

    /**
     * 验证密码
     *
     * @param password 原始密码
     * @param salt 盐值
     * @param encryptedPassword 加密后的密码
     * @return 验证结果
     */
    public static boolean verifyPassword(String password, String salt, String encryptedPassword) {
        if (StrUtil.isBlank(password) || StrUtil.isBlank(salt) || StrUtil.isBlank(encryptedPassword)) {
            return false;
        }
        String encrypted = encryptPassword(password, salt);
        return encrypted != null && encrypted.equals(encryptedPassword);
    }
}