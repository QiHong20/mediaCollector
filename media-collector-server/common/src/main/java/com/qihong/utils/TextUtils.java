package com.qihong.utils;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.Inet6Address;
import java.net.InetAddress;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.zip.Deflater;
import java.util.zip.Inflater;

@Slf4j
public class TextUtils {

//    Pattern simpleChinesePattern = Pattern.compile("^[\\x{4e00}-\\x{9fa5}]+$");

    /**
     * 是否是ipv4
     */
    public static Boolean isIpv4(String text) {
        return text.matches("^(?:(?:25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)\\.){3}(?:25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)$");
    }

    /**
     * 是否ipv6
     */
    public static Boolean isIpv6(String text) {

        try {
            InetAddress byName = Inet6Address.getByName(text);
            return byName instanceof Inet6Address;
        } catch (Exception e) {
            return false;
        }
//        return text.matches("^(?:(?:(?:[A-F0-9]{1,4}:){6}|::(?:[A-F0-9]{1,4}:){5}|(?:[A-F0-9]{1,4})?::(?:[A-F0-9]{1,4}:){4}|(?:(?:[A-F0-9]{1,4}:){0,1}[A-F0-9]{1,4})?::(?:[A-F0-9]{1,4}:){3}|(?:(?:[A-F0-9]{1,4}:){0,2}[A-F0-9]{1,4})?::(?:[A-F0-9]{1,4}:){2}|(?:(?:[A-F0-9]{1,4}:){0,3}[A-F0-9]{1,4})?::(?:[A-F0-9]{1,4}:){1}|(?:(?:[A-F0-9]{1,4}:){0,4}[A-F0-9]{1,4})?::)(?:[A-F0-9]{1,4}:[A-F0-9]{1,4}|(?:(?:25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)\\.){3}(?:25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?))$");
    }

    /**
     * 是否是域名
     */
    public static Boolean isDomain(String text) {

        return text.matches("(?!:\\/\\/)(?:[a-zA-Z0-9-]{1,63}\\.)+[a-zA-Z]{2,63}");
    }

    public static Boolean isJapanese(String text) {
        text = nameHandle(text);
//            if (!text.matches(".*[\\x{4e00}-\\x{9fa5}]+.*")) {
        return text.matches("([\\x{4e00}-\\x{9fa5}]|[\\x{3040}-\\x{309F}]|[\\x{30A0}-\\x{30FF}]|[\\x{31F0}-\\x{31FF}])+");
    }

    public static Boolean isChinese(String text) {
        text = nameHandle(text);
//            if (!text.matches(".*[\\x{4e00}-\\x{9fa5}]+.*")) {
        return text.matches("[\\x{4e00}-\\x{9fa5}]+");
    }

    /**
     * 是简体中文
     */
    public static Boolean isSimpleChinese(String text) {
        try {
            text = text.replace("·", "");
            text = text.replace(" ", "");
            text = text.replace("\t", "");
//            if (!text.matches(".*[\\x{4e00}-\\x{9fa5}]+.*")) {
            if (!text.matches("[\\x{4e00}-\\x{9fa5}]+")) {
                return false;
            }

            String gb2312 = new String(text.getBytes("GB2312"), "GB2312");
            return StringUtils.equals(gb2312, text);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    //    public static void main(String[] args) {
//        System.out.println("Σερ Φίλιπ Άντονι Χόπκινς".matches("[\\x{4e00}-\\x{9fa5}]+"));
//    }
    public static String nameHandle(String alias) {
        String t = alias.replaceAll(" ", "");
        t = t.replace("·", "");
        t = t.replace(" ", "");
        t = t.replace("\t", "");
        return t;
    }


    public static boolean isPublicIpv4(String host) {
        if (host.equals("127.0.0.1")) {
            return false;
        }

        String regex = "^((?!10\\.)(?!172\\.(1[6-9]|2\\d|3[01])\\.)(?!192\\.168\\.)[0-9]{1,3}\\.([0-9]{1,3}\\.){2}[0-9]{1,3})$";
        return host.matches(regex);
    }


    public static String compressString(String input) {
        try {
            // 将字符串转换为字节数组
            byte[] inputBytes = input.getBytes(StandardCharsets.UTF_8);

            // 创建压缩器并设置压缩级别
            Deflater deflater = new Deflater();
            deflater.setLevel(Deflater.DEFAULT_COMPRESSION);

            // 设置压缩器的输入
            deflater.setInput(inputBytes);

            // 创建一个字节数组输出流来接收压缩的数据
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream(inputBytes.length);

            // 压缩数据并写入输出流
            deflater.finish();
            byte[] buffer = new byte[1024];
            while (!deflater.finished()) {
                int compressedBytes = deflater.deflate(buffer);
                outputStream.write(buffer, 0, compressedBytes);
            }

            // 关闭压缩器和输出流
            deflater.end();
            outputStream.close();

            // 将压缩后的字节数组转换为Base64编码的字符串
            byte[] compressedBytes = outputStream.toByteArray();
            return Base64.getEncoder().encodeToString(compressedBytes);
        } catch (IOException e) {
            log.error("error is ", e);
        }

        return null;
    }

    public static String decompressString(String input) {
        try {
            // 将Base64编码的字符串转换为压缩的字节数组
            byte[] compressedBytes = Base64.getDecoder().decode(input);

            // 创建解压缩器
            Inflater inflater = new Inflater();

            // 设置解压缩器的输入
            inflater.setInput(compressedBytes);

            // 创建一个字节数组输出流来接收解压缩的数据
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream(compressedBytes.length);

            // 解压缩数据并写入输出流
            byte[] buffer = new byte[1024];
            while (!inflater.finished()) {
                int decompressedBytes = inflater.inflate(buffer);
                outputStream.write(buffer, 0, decompressedBytes);
            }

            // 关闭解压缩器和输出流
            inflater.end();
            outputStream.close();

            // 将解压缩后的字节数组转换为字符串
            byte[] decompressedBytes = outputStream.toByteArray();
            return new String(decompressedBytes, StandardCharsets.UTF_8);
        } catch (Exception e) {
            log.error("base64:{}", input);
            log.error("error is ", e);
        }

        return null;
    }


}
