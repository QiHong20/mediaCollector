package com.qihong.utils;

import javax.crypto.Cipher;

public interface DataDecrypt {
    /**
     * 用于解密
     */
    byte[] decrypt(byte[] data);

    /**
     * 获取加解密器
     */
    default Cipher newDecryptCipher() {
        return null;
    }

//        default long copyStream(final InputStream inputStream, final OutputStream outputStream, int size)
//                throws IOException {
//
//            byte[] buffer = new byte[size];
//            long count;
//            int n;
//            for (count = 0L; -1 != (n = inputStream.read(buffer)); count += (long) n) {
//                outputStream.write(decrypt(buffer), 0, n);
//            }
//
//            return count;
//        }

}
