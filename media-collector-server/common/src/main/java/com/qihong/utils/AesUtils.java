package com.qihong.utils;

import lombok.extern.slf4j.Slf4j;
import org.subethamail.smtp.util.Base64;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;

/**
 * 加密工具类
 */
@Slf4j
public class AesUtils {

    private static final String ALGORITHM = "AES";
    private static final String TRANSFORMATION = "AES/ECB/PKCS5Padding";

    /**
     * AES加密
     */
    public static byte[] encrypt(byte[] data, String key) {
        try {
            SecretKeySpec secretKey = new SecretKeySpec(key.getBytes(), ALGORITHM);
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.ENCRYPT_MODE, secretKey);
          return  cipher.doFinal(data);
        } catch (Exception e) {
            throw new RuntimeException("加密失败", e);
        }
    }

    /**
     * AES解密
     */
    public static byte[] decrypt(byte[] encryptedData, String key) {
        try {
            SecretKeySpec secretKey = new SecretKeySpec(key.getBytes(), ALGORITHM);
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.DECRYPT_MODE, secretKey);
           return  cipher.doFinal(encryptedData);
        } catch (Exception e) {
            throw new RuntimeException("解密失败", e);
        }
    }

    public static void main(String[] args) {
        byte[] decode = Base64.decode("bmSipw29Nmtm10h8Fw9dBcrJ0fUoVElfXQx0I7+azQON15mYuJ5AiiBYi8eDHpDeAwmcSiAmjI5tw/L3RGyzVc1AOiGMnqWoYLn8Luxps/qyTYp9cCxbdHHKyMgQQCSV");


        byte[] data = decrypt(decode, "1234567812345678");


        System.out.println(Base64.encodeToString(data, false));
        System.out.println(new String(data));

    }

}
