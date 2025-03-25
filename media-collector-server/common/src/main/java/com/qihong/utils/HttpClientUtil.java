package com.qihong.utils;

import com.fasterxml.jackson.core.type.TypeReference;
import com.qihong.exception.ServiceException;
import com.qihong.model.constant.SystemKey;
import com.qihong.model.constant.SystemKeyEnum;
import com.qihong.model.vo.ConfigVo;
import com.qihong.service.IConfigService;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import okhttp3.Authenticator;
import okhttp3.*;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.NotNull;
import org.springframework.util.CollectionUtils;

import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSocketFactory;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;
import java.io.IOException;
import java.io.InputStream;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.security.cert.X509Certificate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Slf4j
public class HttpClientUtil {

    static {
        System.setProperty("https.protocols", "TLSv1,TLSv1.1,TLSv1.2,SSLv3");
//        System.setProperty("https.protocols", "TLSv1.3,TLSv1.2");
    }

    @Slf4j
    public static class RetryInterceptor implements Interceptor {

        public int maxRetry;//最大重试次数

        public RetryInterceptor(int maxRetry) {
            this.maxRetry = maxRetry;
        }

        @NotNull
        @Override
        public Response intercept(Chain chain) throws IOException {
            Request request = chain.request();
//            log.info("retryNum={}" , retryNum);
            Response response = null;
            int retryNum = 0;
            while (retryNum < maxRetry) {
                try {
                    response = chain.proceed(request);
                    if (response.isSuccessful()) {
                        return response;
                    } else {
                        try {
                            response.close();
                        } catch (Exception e) {
                            log.error("error is ", e);
                        }
                    }
                } catch (Exception e) {
                    log.error("error is", e);
                    if (retryNum == maxRetry) {
                        throw e;
                    }
                }
                retryNum++;
                log.warn("retryNum={}", retryNum);
            }
            return response;

        }
    }

    private static OkHttpClient proxyOkHttpClient;

    private static final OkHttpClient normalOkHttpClient = getOkHttpClientBuilder().build();

    private static final ThreadLocal<Boolean> needProxy = new ThreadLocal<>();

    public static void notNeedProxy() {
        needProxy.set(false);
    }

    public static void needProxy(Boolean needProxyFlag) {
        needProxy.set(needProxyFlag);
    }

    public static OkHttpClient getOkHttpClient() {
        if (needProxy.get() == null || needProxy.get()) {
            log.info("代理请求");
            return getProxyOkHttpClient();
        }
        needProxy.set(true);
        log.info("非代理");
        return normalOkHttpClient;

    }

    public static OkHttpClient getProxyOkHttpClient() {
        if (proxyOkHttpClient == null) {
            synchronized (HttpClientUtil.class) {
//                Proxy proxy = getProxy();
                ProxySelector proxySelect = getProxySelect();
                Authenticator proxyAuthenticator = getAuthenticator();
                if (proxyOkHttpClient == null) {
                    OkHttpClient.Builder builder = getOkHttpClientBuilder();
                    if (proxySelect != null) {
//                        builder.proxy(proxy);
                        builder.proxySelector(proxySelect);
                        if (proxyAuthenticator != null) {
                            builder.proxyAuthenticator(proxyAuthenticator);
                        }
                    }
                    proxyOkHttpClient = builder.build();
                }
            }
        }
        return proxyOkHttpClient;
    }

    private static OkHttpClient.Builder getOkHttpClientBuilder() {
        return new OkHttpClient
                .Builder()
                .dns(s -> {
                    log.info("查找dns:{}", s);
                    List<InetAddress> lookup = Dns.SYSTEM.lookup(s);

                    log.info("系统dns res:{}", JsonUtils.toJson(lookup));
                    return lookup;
                })
                //完整的调用时间，包括解析DNS、连接、写入请求体、服务器处理以及读取响应体。十分钟
//                        .callTimeout(5, TimeUnit.SECONDS)
                .connectTimeout(10, TimeUnit.SECONDS)
                .writeTimeout(5, TimeUnit.SECONDS)
                .readTimeout(10, TimeUnit.SECONDS)
//                .connectTimeout(5, TimeUnit.SECONDS)
                //两个数据包之间的等待时间
//                .readTimeout(5, TimeUnit.SECONDS)
                .retryOnConnectionFailure(true)
                .addInterceptor(new RetryInterceptor(3))
//                .sslSocketFactory(getSSLSocketFactory())
                .sslSocketFactory(getSSLSocketFactory(), new X509TrustManager() {
                    @Override
                    public void checkClientTrusted(X509Certificate[] x509Certificates, String s) {

                    }

                    @Override
                    public void checkServerTrusted(X509Certificate[] x509Certificates, String s) {

                    }

                    @Override
                    public X509Certificate[] getAcceptedIssuers() {
                        return new X509Certificate[0];
                    }
                })
//                .followRedirects(false)
//                .followSslRedirects(false)
                .hostnameVerifier((s, sslSession) -> true);
    }

    public static void updateOkHttpClient() {
//        if (proxyOkHttpClient == null) {
//            return;
//        }
        synchronized (HttpClientUtil.class) {
//            Proxy proxy = getProxy();
            ProxySelector proxySelector = getProxySelect();
            Authenticator proxyAuthenticator = getAuthenticator();
//            if (proxyOkHttpClient != null) {
            OkHttpClient.Builder builder = getOkHttpClientBuilder();
            if (proxySelector != null) {
//                    builder.proxy(proxy);
                builder.proxySelector(proxySelector);
                if (proxyAuthenticator != null) {
                    builder.proxyAuthenticator(proxyAuthenticator);
                }
            }
            proxyOkHttpClient = builder.build();
//            }
        }
    }

    public static SSLSocketFactory getSSLSocketFactory() {
        //创建一个trustmanager，只信任我们创建的keystore
        try {
            SSLContext sslContext = SSLContext.getInstance("SSL");
            sslContext.init(null, getTrustManager(), new SecureRandom());
            return sslContext.getSocketFactory();
        } catch (Exception e) {
            throw new ServiceException(e);
        }
    }

    private static TrustManager[] getTrustManager() {
        return new TrustManager[]{
                new X509TrustManager() {
                    @Override
                    public void checkClientTrusted(X509Certificate[] chain, String authType) {
                    }

                    @Override
                    public void checkServerTrusted(X509Certificate[] chain, String authType) {
                    }

                    @Override
                    public X509Certificate[] getAcceptedIssuers() {
                        return new X509Certificate[]{};
                    }
                }
        };
    }

    public static String get(String url) {
        return get(url, new HashMap<>());
    }

    public static String get(String url, Map<String, String> header) {
        OkHttpClient client = getOkHttpClient();
        Request.Builder build = new Request.Builder()
                .cacheControl(new CacheControl.Builder()
                        .maxAge(30, TimeUnit.SECONDS)
                        .build())
                .url(url)
                .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/104.0.0.0 Safari/537.36")
                .header("accept", "text/html,application/xhtml+xml,application/xml;q=0.9,image/avif,image/webp,image/apng,*/*;q=0.8,application/signed-exchange;v=b3;q=0.9");

        if (header != null) {
            for (String headerKey : header.keySet()) {
                build.header(headerKey, header.get(headerKey));
            }
        }
        Request request = build.build();
        Call call = client.newCall(request);
        Response response = execute(call);
        try {
            return getResponseString(response);
        } catch (Exception e) {
            log.error("request error ，code: {},msg:{},url:{},", response.code(), response.message(), url);
            log.error("request error {},", JsonUtils.toJson(response));
            throw new ServiceException(e);
        }
    }


    public static <T> T postJson(String url, Object json, Map<String, String> header, Class<T> clazz) {
        String post = postJson(url, json, header);
        return JsonUtils.parse(post, clazz);
    }

    public static <T> T postForm(String url, Object json, Map<String, String> header, Class<T> clazz) {
        String post = postForm(url, json, header);
        return JsonUtils.parse(post, clazz);
    }

    public static <T> T post(String url, RequestBody requestBody, Map<String, String> header, Class<T> clazz) {
        String post = post(url, requestBody, header);
        return JsonUtils.parse(post, clazz);
    }

    public static String post(String url, RequestBody requestBody, Map<String, String> header) {

        OkHttpClient client = getOkHttpClient();
        Request.Builder build = new Request.Builder()
                .cacheControl(new CacheControl.Builder()
                        .build())
                .url(url)
                .post(requestBody)
                .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/104.0.0.0 Safari/537.36")
                .header("accept", "text/html,application/xhtml+xml,application/xml;q=0.9,image/avif,image/webp,image/apng,*/*;q=0.8,application/signed-exchange;v=b3;q=0.9");

        if (header != null) {
            for (String headerKey : header.keySet()) {
                build.header(headerKey, header.get(headerKey));
            }
        }
        Request request = build.build();
        Call call = client.newCall(request);
        Response response = execute(call);
        if (response.isSuccessful()) {
            return getResponseString(response);
        }
        log.error("request error ，url:{},code: {},msg:{}", url, response.code(), response.message());
        throw new ServiceException("request error");

    }

    public static String postForm(String url, Object json, Map<String, String> header) {
        FormBody.Builder builder = new FormBody.Builder();
        Map<String, String> parse = JsonUtils.parse(JsonUtils.toJson(json), new TypeReference<Map<String, String>>() {
        });

        for (String key : parse.keySet()) {
            String value = parse.get(key);
            if (StringUtils.isEmpty(value)) {
                continue;
            }
            builder.add(key, value);
        }
        FormBody body = builder.build();
        log.info("url:{},body:{}", url, JsonUtils.toJson(parse));
        OkHttpClient client = getOkHttpClient();
        Request.Builder build = new Request.Builder()
                .cacheControl(new CacheControl.Builder()
                        .build())
                .url(url)
                .post(body)
                .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/104.0.0.0 Safari/537.36")
                .header("accept", "text/html,application/xhtml+xml,application/xml;q=0.9,image/avif,image/webp,image/apng,*/*;q=0.8,application/signed-exchange;v=b3;q=0.9");

        if (header != null) {
            for (String headerKey : header.keySet()) {
                build.header(headerKey, header.get(headerKey));
            }
        }
        Request request = build.build();
        Call call = client.newCall(request);
        Response response = execute(call);
        if (response.isSuccessful()) {
            return getResponseString(response);
        }
        log.error("request error ，url:{},code: {},msg:{}", url, response.code(), response.message());
        throw new ServiceException("request error");

    }

    public static String postJson(String url, Object json, Map<String, String> header) {
        OkHttpClient client = getOkHttpClient();
        Request.Builder build = new Request.Builder()
                .cacheControl(new CacheControl.Builder()
                        .build())
                .url(url)
                .post(RequestBody.create(((json instanceof String) ? (String) json : JsonUtils.toJson(json)).getBytes(StandardCharsets.UTF_8), MediaType.parse("application/json; charset=utf-8")))
                .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/104.0.0.0 Safari/537.36")
                .header("accept", "text/html,application/xhtml+xml,application/xml;q=0.9,image/avif,image/webp,image/apng,*/*;q=0.8,application/signed-exchange;v=b3;q=0.9");

        if (header != null) {
            for (String headerKey : header.keySet()) {
                build.header(headerKey, header.get(headerKey));
            }
        }
        Request request = build.build();
        Call call = client.newCall(request);
        Response response = execute(call);
        if (response.isSuccessful()) {
            return getResponseString(response);
        }
        log.error("request error ，url:{},code: {},msg:{}", url, response.code(), response.message());
        throw new ServiceException("request error");
    }

    private static String getResponseString(Response response) {
        try {
            String string = Objects.requireNonNull(response.body()).string();
            response.close();
            return string;
        } catch (Exception e) {
            throw new ServiceException(e);
        }
    }


    private static byte[] getResponseBytes(Response response) {
        try {
            byte[] bytes = Objects.requireNonNull(response.body()).bytes();
            response.close();
            return bytes;
        } catch (Exception e) {
            throw new ServiceException(e);
        }
    }


    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ResponseMetaInfo {
        private Call call;
        /**
         * 响应
         */
        private Response response;
    }

    public static ResponseMetaInfo getResponseMetaInfo(String url) {
        OkHttpClient client = getOkHttpClient();
        Request.Builder build = new Request.Builder()
                .url(url)
                .addHeader("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/70.0.3538.102 Safari/537.36");

        Request request = build.build();
        Call call = client.newCall(request);
        Response response = execute(call);
        if (response.isSuccessful()) {
            return new ResponseMetaInfo(call, response);
        }
        log.error("request error {} url is {}", response.body(), url);
        response.close();
        throw new ServiceException("request error " + response.body());

    }

    private static Response execute(Call call) {
        try {
            return call.execute();
        } catch (Exception e) {
            log.error("call error url:{},header is {} ;;;error is ", call.request().url(), JsonUtils.toJson(call.request().headers().toMultimap()), e);
            throw new ServiceException(e);
        }
    }

    public static byte[] getBytes(String url) {

        return getBytes(url, null);

    }

    public static byte[] getBytes(String url, Map<String, String> header) {
        OkHttpClient client = getOkHttpClient();
        Request.Builder build = new Request.Builder()
                .url(url)
                .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/104.0.0.0 Safari/537.36")
                .header("accept", "text/html,application/xhtml+xml,application/xml;q=0.9,image/avif,image/webp,image/apng,*/*;q=0.8,application/signed-exchange;v=b3;q=0.9");
        if (header != null) {
            for (String headerKey : header.keySet()) {
                build.header(headerKey, header.get(headerKey));
            }
        }
        Request request = build.build();
        Call call = client.newCall(request);
        Response response = execute(call);
        if (response.isSuccessful()) {
            return getResponseBytes(response);
        }
        log.error("request error {} url is {}", response.body(), url);
        throw new ServiceException("request error " + response.body());
    }

    public static InputStream getInputStream(String url, Map<String, String> header) {
        return getResponse(url, header).body().byteStream();
    }

    public static Response getResponse(String url, Map<String, String> header) {
        OkHttpClient client = getOkHttpClient();
        Request.Builder build = new Request.Builder()
                .url(url)
                .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/104.0.0.0 Safari/537.36")
                .header("accept", "text/html,application/xhtml+xml,application/xml;q=0.9,image/avif,image/webp,image/apng,*/*;q=0.8,application/signed-exchange;v=b3;q=0.9");
        if (header != null) {
            for (String headerKey : header.keySet()) {
                build.header(headerKey, header.get(headerKey));
            }
        }
        Request request = build.build();
        Call call = client.newCall(request);
        Response response = execute(call);
        if (response.isSuccessful()) {
            return response;
        }
        try {
            log.error("request error {} url is {}", new String(response.body().bytes(), StandardCharsets.UTF_8), url);
        } catch (Exception e) {
            log.error("error is ", e);
        }
        throw new ServiceException("request error " + response.body());
    }

    public static <T> T get(String url, Class<T> clazz) {
        String data = get(url);
        if (clazz == String.class) {
            return (T) data;
        }
        return JsonUtils.parse(data, clazz);
    }

    public static <T> T get(String url, TypeReference<T> typeReference) {
        String data = get(url);
        return JsonUtils.parse(data, typeReference);
    }

    private static Proxy getProxy() {
        IConfigService configService = SpringContextUtils.getBean(IConfigService.class);
        ConfigVo proxyType = configService.getValue(SystemKeyEnum.SYSTEM_PROXY.section, "proxyType", "");

        if (StringUtils.isEmpty(proxyType.getValue()) || StringUtils.equals(proxyType.getValue(), "0")) {
            return null;
        }
        ConfigVo proxyHost = configService.getValue(SystemKeyEnum.SYSTEM_PROXY.section, "host", "");
        ConfigVo proxyPort = configService.getValue(SystemKeyEnum.SYSTEM_PROXY.section, "port", "");

        if (StringUtils.equals(proxyType.getValue(), "1")) {
            return new Proxy(Proxy.Type.HTTP, new InetSocketAddress(proxyHost.getValue(), Integer.parseInt(proxyPort.getValue())));
        }

        if (StringUtils.equals(proxyType.getValue(), "2")) {
            return new Proxy(Proxy.Type.SOCKS, new InetSocketAddress(proxyHost.getValue(), Integer.parseInt(proxyPort.getValue())));
        }

        throw new ServiceException("错误的代理类型");

    }

    @Data
    public static class ProxyConfigVO {

        private List<ProxyVO> proxies;

        @Data
        public static class ProxyVO {
            private String name;
            /**
             * <el-option label="无" :value="0"></el-option>
             * <el-option label="http" :value="1"></el-option>
             * <el-option label="socks" :value="2"></el-option>
             */
            private Integer proxyType;
            private String host;
            private Integer port;
            private Boolean disable;
            private String username;
            private String password;
        }
    }

    private static ProxySelector getProxySelect() {

        try {
            IConfigService configService = SpringContextUtils.getBean(IConfigService.class);
            ConfigVo proxyType = configService.getValue(SystemKeyEnum.SYSTEM_PROXY.section, "config");

            if (proxyType == null || StringUtils.isEmpty(proxyType.getValue())) {
                return null;
            }

            ProxyConfigVO proxyConfigVO = JsonUtils.parse(proxyType.getValue(), ProxyConfigVO.class);

            List<ProxyConfigVO.ProxyVO> proxyVOList = proxyConfigVO.getProxies().stream().filter(v -> !v.getDisable()).filter(v -> v.proxyType != 0).collect(Collectors.toList());
            if (CollectionUtils.isEmpty(proxyVOList)) {
                return null;
            }
            final List<Proxy> proxyList = proxyVOList.stream()
                    .filter(v -> {

                        boolean reachable = checkReachable(v);


                        if (reachable) {
                            log.info("{} 的代理,连接成功", v.getHost());
                        } else {
                            log.info("{} 的代理,连接失败", v.getHost());
                        }
                        return reachable;

                    })
                    .peek(v -> log.info("proxy host:{}", v.getHost()))
                    .map(v -> new Proxy(v.getProxyType() == 1 ? Proxy.Type.HTTP : Proxy.Type.SOCKS, new InetSocketAddress(v.getHost(), v.getPort()))).toList();
            return new ProxySelector() {
                @Override
                public List<Proxy> select(URI uri) {
                    return proxyList;
                }

                @Override
                public void connectFailed(URI uri, SocketAddress sa, IOException ioe) {
                    log.error("{}代理连接失败,[{}]", uri.toString(), sa);
                }
            };
        } catch (Exception e) {
            return null;
        }


    }

    public static void main(String[] args) {
        Socket client = null;

        try {

            client = new Socket("192.168.1.16", 2092);

            System.out.println("端口已开放");

            client.close();

        } catch (Exception e) {
            log.error("error is ", e);
            System.out.println("端口未开放");

        }
    }

    private static boolean checkReachable(ProxyConfigVO.ProxyVO v) {
        try {
            log.info("正在尝试host:{} 的代理", v.getHost());
            try {
                boolean reachable = InetAddress.getByName(v.getHost()).isReachable(1000);
                if (reachable) {
                    return true;
                }
            } catch (Exception e) {
                log.error("error is ", e);
            }
            try {
//                Socket socket = new Socket(v.getHost(), v.getPort());
//                socket.close();
                Socket socket = new Socket();
                socket.connect(new InetSocketAddress(v.getHost(), v.getPort()), 2000); //设置超时3000毫秒
                socket.close();
                return true;
            } catch (Exception e) {
                log.error("error is ", e);
            }
        } catch (Exception e) {
            return false;
        }
        return false;

    }


    private static Authenticator getAuthenticator() {
        try {
            IConfigService configService = SpringContextUtils.getBean(IConfigService.class);
            ConfigVo proxyUsername = configService.getValue(SystemKey.BASE_NAME, SystemKey.Key.PROXY_USERNAME, "");
            ConfigVo proxyPassword = configService.getValue(SystemKey.BASE_NAME, SystemKey.Key.PROXY_PASSWORD, "");
            if (StringUtils.isEmpty(proxyUsername.getValue())) {
                return null;
            }
            return (route, response) -> {
                String credential = Credentials.basic(proxyUsername.getValue(), proxyPassword.getValue());
                return response.request().newBuilder()
                        .header("Proxy-Authorization", credential)
                        .build();
            };

        } catch (Exception e) {
            return null;
        }
    }


    //    public static void main(String[] args) throws Exception {
//        SSLContext context = SSLContext.getInstance("TLS");
//        context.init(null, null, null);
//
//        SSLSocketFactory factory = (SSLSocketFactory) context.getSocketFactory();
//        SSLSocket socket = (SSLSocket) factory.createSocket();
//
//        String[] protocols = socket.getSupportedProtocols();
//
//        System.out.println("Supported Protocols: " + protocols.length);
//        for (int i = 0; i < protocols.length; i++) {
//            System.out.println(" " + protocols[i]);
//        }
//
//        protocols = socket.getEnabledProtocols();
//
//        System.out.println("Enabled Protocols: " + protocols.length);
//        for (int i = 0; i < protocols.length; i++) {
//            System.out.println(" " + protocols[i]);
//        }
//
//    }

}
