package com.qihong.utils;

import lombok.extern.slf4j.Slf4j;
import org.apache.tomcat.util.buf.HexUtils;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.DESKeySpec;
import javax.crypto.spec.IvParameterSpec;
import java.io.File;
import java.io.RandomAccessFile;
import java.io.UnsupportedEncodingException;
import java.security.Key;

/**
 * 加密工具类
 *
 * @see http://www.java2s.com/Code/Java/Security/BasicsymmetricencryptionexamplewithCTRusingDES.htm
 */
@Slf4j
public class EncryptionUtils {

    // 算法名称
    public static final String KEY_ALGORITHM = "DES";
    // 算法名称/加密模式/填充方式
    // DES共有四种工作模式-->>ECB：电子密码本模式、CBC：加密分组链接模式、CFB：加密反馈模式、OFB：输出反馈模式
//    public static final String CIPHER_ALGORITHM = "DES/ECB/PKCS5Padding";
    public static final String CIPHER_ALGORITHM = "DES/CTR/NoPadding";

    private static byte[] ivBytes = new byte[]{0x00, 0x01, 0x02, 0x03, 0x00, 0x00, 0x00, 0x01};
    private static IvParameterSpec ivSpec = new IvParameterSpec(ivBytes);
//    public static final String CIPHER_ALGORITHM = "DES/ECB/NoPadding";
//    public static final String CIPHER_ALGORITHM = "DES/ECB/ZerosPadding";


    /**
     * 生成密钥key对象
     *
     * @param keyStr 密钥字符串
     * @return 密钥对象
     */
    private static SecretKey keyGenerator(String keyStr) throws Exception {
        byte input[] = keyStr.getBytes();
        DESKeySpec desKey = new DESKeySpec(input);
        // 创建一个密匙工厂，然后用它把DESKeySpec转换成
        SecretKeyFactory keyFactory = SecretKeyFactory.getInstance("DES");
        return keyFactory.generateSecret(desKey);

    }

    /**
     * 加密
     *
     * @param data      数据
     * @param secretKey 密钥
     */
    public static byte[] encrypt(byte[] data, String secretKey) {

        try {
            Key deskey = keyGenerator(secretKey);
            // 实例化Cipher对象，它用于完成实际的加密操作
            Cipher cipher = Cipher.getInstance(CIPHER_ALGORITHM);
            // 初始化Cipher对象，设置为加密模式
            cipher.init(Cipher.ENCRYPT_MODE, deskey, ivSpec);
            return cipher.doFinal(data);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 解密
     *
     * @param data      数据
     * @param secretKey 密钥
     */
    public static byte[] decrypt(byte[] data, String secretKey) {
        try {
            Key deskey = keyGenerator(secretKey);
            Cipher cipher = Cipher.getInstance(CIPHER_ALGORITHM);
            // 初始化Cipher对象，设置为解密模式
            cipher.init(Cipher.DECRYPT_MODE, deskey, ivSpec);
            return cipher.doFinal(data);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }


    /**
     * 解密
     *
     * @param secretKey 密钥
     */
    public static Cipher decryptCipher(String secretKey) {
        try {
            Key deskey = keyGenerator(secretKey);
            Cipher cipher = Cipher.getInstance(CIPHER_ALGORITHM);
            // 初始化Cipher对象，设置为解密模式
            cipher.init(Cipher.DECRYPT_MODE, deskey, ivSpec);
            return cipher;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 加密文件
     *
     * @param src       文件
     * @param dest      目标文件
     * @param secretKey 密钥
     */
    public static void encryptFile(File src, File dest, String secretKey) {
        _encryptOrDecrypt(true, src, dest, secretKey);
    }

    private static void _encryptOrDecrypt(Boolean isEncrypt, File src, File dest, String secretKey) {
        try (RandomAccessFile randomAccessFileRead = new RandomAccessFile(src, "r");
             RandomAccessFile randomAccessFileWrite = new RandomAccessFile(dest, "rw");) {

            long pos = 0;
            //4MB
            byte[] data = new byte[1024 * 1024 * 4];
            long length = randomAccessFileRead.length();
            randomAccessFileWrite.setLength(length);
            int count = 1;
            while (true) {


                randomAccessFileRead.seek(pos);
                randomAccessFileWrite.seek(pos);
                int read = randomAccessFileRead.read(data);
                if (read <= 0) {
                    break;
                }
                byte[] readByte;
                if (read < 1024 * 1024 * 4) {
                    readByte = new byte[read];
                    System.arraycopy(data, 0, readByte, 0, read);
                } else {
                    readByte = data;
                }

                System.arraycopy(data, 0, readByte, 0, read);
                byte[] destData = isEncrypt ? encrypt(readByte, secretKey) : decrypt(readByte, secretKey);
//                byte[] encrypt = data;
                randomAccessFileWrite.write(destData);
                pos += 1024 * 1024 * 4;
                log.info("第{}块", count++);

            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 解密文件
     *
     * @param src       文件
     * @param dest      目标文件
     * @param secretKey 密钥
     */
    public static void decrypt(File src, File dest, String secretKey) {
        _encryptOrDecrypt(false, src, dest, secretKey);
    }

    public static void main(String[] args) throws UnsupportedEncodingException {

        Cipher cipher = decryptCipher("123456789");
        byte[] encrypt = encrypt(new byte[]{0x1, 0x2, 0x3, 0x4, 0x5, 0x6, 0x7, 0x8, 0x9, 0x10, 0x11, 0x12, 0x13,}, "123456789");
        log.info("加密后为：{}", HexUtils.toHexString(encrypt));
        try {
            byte[] decrypt = cipher.doFinal(encrypt);
            log.info("解密后为：{}", HexUtils.toHexString(decrypt));
        } catch (Exception e) {
        }
        for (int i = 0; i < encrypt.length; i++) {
            try {
//                byte[] decrypt = cipher.doFinal(Arrays.copyOf(encrypt, i));
                byte[] decrypt = cipher.update(new byte[]{encrypt[i]});
                log.info("{}个字节，解密后为：{}", i, HexUtils.toHexString(decrypt));
            } catch (Exception e) {
            }
        }


//        for (int i = 0; i <encrypt.length; i++) {
//            try {
////                byte[] decrypt = cipher.doFinal(Arrays.copyOf(encrypt, i));
//                if (i == encrypt.length - 1) {
//                    byte[] bytes = cipher.doFinal(new byte[]{encrypt[i]});
//                    log.info("{}个字节，解密后为：{}",i, HexUtils.toHexString(bytes));
//                }else{
//                    byte[] decrypt = cipher.update(new byte[]{encrypt[i]});
//                    log.info("{}个字节，解密后为：{}",i, HexUtils.toHexString(decrypt));
//                }
//            } catch (Exception e) {
//            }
//        }
        try {
            byte[] decrypt = cipher.doFinal(encrypt);
            log.info("解密后为：{}", HexUtils.toHexString(decrypt));
        } catch (Exception e) {
        }


//        byte[] encrypt = encrypt(new byte[]{0x1,0x2,0x3,0x4,0x5,0x6,0x7,0x8,0x9,0x10,0x11,0x12,0x13,}, "123456789");
//        log.info("加密后为：{}", HexUtils.toHexString(encrypt));
//        try {
//            byte[] decrypt = decrypt(encrypt, "123456789");
//            log.info("解密后为：{}", HexUtils.toHexString(decrypt));
//        } catch (Exception e) {
//        }
//
//        for (int i = 1; i <=encrypt.length; i++) {
//            try {
//                byte[] decrypt = decrypt(Arrays.copyOf(encrypt, i), "123456789");
//                log.info("{}个字节，解密后为：{}",i, HexUtils.toHexString(decrypt));
//            } catch (Exception e) {
//            }
//        }



//        File file = new File("F:\\temp\\西西里的美丽传说.2000.720p.DTS.mkv");
//        File file2 = new File("F:\\temp\\西西里的美丽传说.2000.720p.DTS2.mkv");
//        encryptFile(file, file2, "12345678");
//
//
//        File file3 = new File("F:\\temp\\西西里的美丽传说.2000.720p.DTS2.mkv");
//        File file4 = new File("F:\\temp\\西西里的美丽传说.2000.720p.DTS3.mkv");
//        decrypt(file3, file4, "12345678");
//
//
//        byte[] bytes = "123456798101234".getBytes(StandardCharsets.UTF_8);
//        log.info("加密前长度为:{}",bytes.length);
//
//
//        byte[] encrypt = encrypt(bytes, "12345678");
//
//        log.info("加密后长度为:{}", encrypt.length);
//
//        byte[] decrypt = decrypt(encrypt, "12345678");
//
//        log.info("{}", new String(decrypt));
//
//
//        String text = "123456789";
//
//        byte[] bytes = text.getBytes(StandardCharsets.UTF_8);
//        log.info("加密钱bytes:{}", bytes);
//        byte[] encrypt = encrypt(bytes, "123456789123456");
//        log.info("加密后长度为:{},data:{}", encrypt.length, encrypt);
//        byte[] bytes1 = new byte[bytes.length - 1];
//        System.arraycopy(bytes, 1, bytes1, 0, bytes.length - 1);
//        log.info("解密前bytes:{}", bytes1);
//        byte[] decrypt = decrypt(bytes1, "123456789123456))");
//        log.info("解密后bytes:{}", decrypt);


    }
}
