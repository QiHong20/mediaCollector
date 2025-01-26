package com.qihong.service;

import com.aliyuncs.AcsResponse;
import com.aliyuncs.DefaultAcsClient;
import com.aliyuncs.IAcsClient;
import com.aliyuncs.alidns.model.v20150109.*;
import com.aliyuncs.profile.DefaultProfile;
import com.google.gson.Gson;
import com.qihong.model.vo.ConfigVo;
import com.qihong.model.vo.DdnsConfigVO;
import com.qihong.model.vo.Ipv6ResponseVO;
import com.qihong.utils.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import oshi.hardware.NetworkIF;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
public class DnsService {

    @Autowired
    private IConfigService configService;


    public void sync() {

        ConfigVo ddnsSyncConfig = configService.getValue("system_ddns", "config");
        if (ddnsSyncConfig == null) {
            return;
        }
        DdnsConfigVO parse = JsonUtils.parse(ddnsSyncConfig.getValue(), DdnsConfigVO.class);
        if (parse.getDisabled()) {
            return;
        }
        log.info("正在检查域名ddns");
        if (!parse.getIsIpv6()) {
            throw new RuntimeException("暂未实现");
        }
        switch (parse.getServiceType()) {
            case 1:
                this.syncIpv6Domain();
                break;
            default:
                throw new RuntimeException("暂未实现");
        }
    }


    public DdnsConfigVO getConfig() {
        ConfigVo ddnsSyncConfig = configService.getValue("system_ddns", "config");
        if (ddnsSyncConfig == null) {
            return null;
        }
        return JsonUtils.parse(ddnsSyncConfig.getValue(), DdnsConfigVO.class);
    }

    private void syncIpv6Domain() {
        List<NetworkIF> networkInfoList = SystemUtils.getNetworkInfoList();
        List<NetworkIF> ipv6List = networkInfoList.stream().filter(v -> {
            String[] iPv6addr = v.getIPv6addr();
            if (ArrayUtils.isEmpty(iPv6addr)) {
                return false;
            }
            return Arrays.stream(iPv6addr).anyMatch(vv -> !StringUtils.startsWith(vv, "fe80"));

        }).toList();
        log.info("{}", JsonUtils.toJson(ipv6List));

        if (CollectionUtils.isEmpty(ipv6List)) {
            log.info("未找到ipv6地址");
            return;
        }
        List<String> ips = new ArrayList<>();

        for (NetworkIF networkIF : ipv6List) {
            for (String ip : networkIF.getIPv6addr()) {
                if (StringUtils.startsWith(ip, "fe80")) {
                    continue;
                }
                ips.add(ip);
            }
        }
        String ip;
        if (CollectionUtils.size(ips) == 1) {
            ip = ips.get(0);
        } else {
            ip = getIpv6();
        }
        if (StringUtils.isEmpty(ip) || StringUtils.contains(ip, ".")) {
            return;
        }
        log.info("当前ipv6:{}", ip);
        DescribeDomainRecordsResponse acsResponse = getDomainList(null);
        log.info("解析列表;{}", JsonUtils.toJson(acsResponse));
        for (DescribeDomainRecordsResponse.Record domainRecord : acsResponse.getDomainRecords()) {
            if (!StringUtils.equalsIgnoreCase(domainRecord.getType(), "AAAA")) {
                continue;
            }
            if (!StringUtils.equalsIgnoreCase(domainRecord.getValue(), ip)) {

                UpdateDomainRecordRequest updateRequest = new UpdateDomainRecordRequest();
                updateRequest.setValue(ip);
                updateRequest.setType(domainRecord.getType());
                updateRequest.setRR(domainRecord.getRR());
                updateRequest.setRecordId(domainRecord.getRecordId());
                try {
                    UpdateDomainRecordResponse response = getClient().getAcsResponse(updateRequest);
                } catch (Exception e) {
                    log.error("error is", e);
                }
            }

        }
        System.out.println(new Gson().toJson(acsResponse));

    }

    private IAcsClient getClient() {
        DdnsConfigVO config = getConfig();
        DefaultProfile profile = DefaultProfile.getProfile("cn-hangzhou", config.getAppKey(), config.getAppSecret());
        return new DefaultAcsClient(profile);
    }

    public DescribeDomainRecordsResponse getDomainList(String valueKey) {
        DdnsConfigVO config = getConfig();
        IAcsClient client = getClient();
        DescribeDomainRecordsRequest request = new DescribeDomainRecordsRequest();
        request.setDomainName(config.getDomain());
        if (StringUtils.isNotEmpty(valueKey)) {
            request.setValueKeyWord(valueKey);
        }
        request.setPageSize(200L);
        try {
            return client.getAcsResponse(request);
        } catch (Exception e) {
            log.error("error  is ", e);
            throw new RuntimeException(e);
        }
    }

    private static String getIpv6() {
        HttpClientUtil.notNeedProxy();
//        Ipv6ResponseVO ipv6ResponseVO = HttpClientUtil.get("https://ipv6.jsonip.com", Ipv6ResponseVO.class);
//        return ipv6ResponseVO.getIp();


//        String s = HttpClientUtil.get("http://checkipv6.dyndns.com/");
//        log.info(s);
//
//        Pattern compile = Pattern.compile("<body>Current IP Address: (.+?)</body>");
//        Matcher matcher = compile.matcher(s);
//        if (matcher.find()) {
//            return StringUtils.trim(matcher.group(1));
//        }

        Ipv6ResponseVO ipv6ResponseVO = HttpClientUtil.get("https://api6.ipify.org?format=json", Ipv6ResponseVO.class);
        return ipv6ResponseVO.getIp();
    }

    /**
     * 获取指向这个host的临时域名
     *
     * @param host
     * @return
     */
    public List<String> getTempDomain(String host, DomainType domainType) {
        return getTempDomain(host, domainType, 3);
    }

    /**
     * 获取指向这个host的临时域名
     *
     * @param host   主机：ipv4或者 ipv6或者域名
     * @param amount
     * @return
     */
    public List<String> getTempDomain(String host, DomainType domainTyp, int amount) {


        String type;
        switch (domainTyp) {
            case ipv4 -> {
                type = "A";
            }
            case domain -> {
                type = "CNAME";
            }
            case ipv6 -> {
                type = "AAAA";
            }
            default -> {
                throw new RuntimeException("未知的类型");
            }
        }


        DescribeDomainRecordsResponse domainList = getDomainList(host);

        List<String> targetDomainList = new ArrayList<>();
        for (DescribeDomainRecordsResponse.Record domainRecord : domainList.getDomainRecords()) {
            if (!StringUtils.equalsIgnoreCase(domainRecord.getType(), type)) {
                continue;
            }
            if (!StringUtils.equalsIgnoreCase(domainRecord.getValue(), host)) {
                continue;
            }
            targetDomainList.add(domainRecord.getRR() + "." + domainRecord.getDomainName());
        }
        DdnsConfigVO config = getConfig();
        for (int i = 0; i < amount - targetDomainList.size(); i++) {


            String rR;
            switch (domainTyp) {
                case ipv4 -> {
                    rR = host.replaceAll("\\.", "-") + "-" + UuidUtils.getStringUuid();
                }
                case domain -> {
                    rR = StringUtils.substring(host, 0, StringUtils.indexOf(host, "\\."));
                    rR = StringUtils.left(rR, 40);
                    rR = rR + "-" + UuidUtils.getStringUuid();
                    rR = StringUtils.left(rR, 60);
                }
                case ipv6 -> {
                    rR = host.replaceAll("\\:", "-")
                            + "-" + UuidUtils.getStringUuid();
                    rR = StringUtils.left(rR, 60);
                }
                default -> {
                    throw new RuntimeException("未知的类型");
                }
            }
            //新建解析
            AddDomainRecordRequest setDomain = new AddDomainRecordRequest();
            setDomain.setValue(host);
            setDomain.setDomainName(config.getDomain());
            setDomain.setRR(rR);
            setDomain.setType(type);
            try {
                AcsResponse acsResponse = getClient().getAcsResponse(setDomain);
            } catch (Exception e) {
                log.error("error is ", e);
                continue;
            }
            targetDomainList.add(rR + "." + config.getDomain());
        }
        List<String> collect = targetDomainList.stream().filter(v -> CollectionUtils.isNotEmpty(getDomain2Ip(v))).collect(Collectors.toList());
        return collect;
    }

    public static List<String> getDomain2Ip(String domain) {
        try {
            InetAddress[] addresses = InetAddress.getAllByName(domain);
            List<String> ips = new ArrayList<>();
            for (InetAddress address : addresses) {
                String ip = address.getHostAddress();
                ips.add(ip);
            }
            return ips;
        } catch (UnknownHostException e) {
//            log.error("error is ", e);
            return new ArrayList<>();

        }
    }

    public static void main(String[] args) throws UnknownHostException {
//        log.info(HttpClientUtil.get("https://ipv6.jsonip.com"));
//        log.info(HttpClientUtil.get("http://checkipv6.dyndns.com/"));
//        log.info(getIpv6());

//        InetAddress byName = Inet6Address.getByName("2409:8a28:5051:b580:353d:97f4:5752:8e9");
//        InetAddress byName = Inet6Address.getByName("192.168.1.1.1");

//        System.out.println(JsonUtils.toJson(getDomain2Ip("192-168-2-95-test.nnaass.top")));
//        System.out.println(JsonUtils.toJson(getDomain2Ip("192-168-2-95-test123456.nnaass.top")));
//        System.out.println(JsonUtils.toJson(getDomain2Ip("192-168-2-95-test1234561.nnaass.top")));
//        System.out.println(JsonUtils.toJson(getDomain2Ip("media.nnaass.top")));

    }

    enum DomainType {
        domain, ipv4, ipv6,
    }

    public List<String> checkNetworkAcceleration(String host) {
        if (StringUtils.equalsIgnoreCase(host, "localhost")) {
            host = "127.0.0.1";
        }
        if (TextUtils.isIpv4(host) && !TextUtils.isPublicIpv4(host)) {
            return this.getTempDomain(host, DomainType.ipv4);
        } else if (TextUtils.isDomain(host)) {
            return this.getTempDomain(host, DomainType.domain);
        } else if (TextUtils.isIpv6(host)) {
            host = host.replaceAll("\\[", "").replaceAll("\\]", "");
            return this.getTempDomain(host, DomainType.ipv6);
        } else {
            log.warn("未知的host :{}", host);
            return new ArrayList<>();
        }


    }
}
