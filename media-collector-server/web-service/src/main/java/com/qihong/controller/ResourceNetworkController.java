package com.qihong.controller;

import com.qihong.model.vo.DdnsConfigVO;
import com.qihong.model.vo.NetworkDomainRequestVO;
import com.qihong.model.vo.NetworkDomainResponseVO;
import com.qihong.model.vo.Result;
import com.qihong.service.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/resource/network")
@Slf4j
public class ResourceNetworkController extends BaseController {

    @Autowired
    private IMovieFileService movieFileService;

    @Autowired
    private IMovieService movieService;

    @Autowired
    private IActorService actorService;

    @Autowired
    private ICollectionsService collectionsService;

    @Autowired
    private ITvService tvService;

    @Autowired
    private ITvSeasonService tvSeasonService;

    @Autowired
    private ITvEpisodeService tvEpisodeService;


    @Autowired
    private IMoviePreviewService moviePreviewService;

    @Autowired
    private CommonFileCacheService commonFileCacheService;

    @Autowired
    private DnsService dnsService;

    @Value("${server.servlet.context-path:}")
    private String contextPath;

    /**
     * 获取资源加速域名
     */
    @PostMapping("domain")
    public Result<NetworkDomainResponseVO> networkDomain(@RequestBody NetworkDomainRequestVO networkDomainRequestVO) throws URISyntaxException {
        //检测是否需要返回网络资源加速
//        URI uri = new URI(SpringContextUtils.getRequest().getRequestURL().toString());
//        String host = uri.getHost();
        URI uri = new URI(networkDomainRequestVO.getHref());
        String host = uri.getHost();
        NetworkDomainResponseVO networkDomainResponseVO = new NetworkDomainResponseVO();
        DdnsConfigVO config = dnsService.getConfig();
        if (config == null || config.getLanResourceAcceleration() == null ||
                config.getDisabled()||
                !config.getLanResourceAcceleration()) {
            return success(networkDomainResponseVO);
        }

        List<String> list = dnsService.checkNetworkAcceleration(host).stream().map(v -> uri.getScheme() + "://" + v + ":" + uri.getPort() + contextPath).collect(Collectors.toList());
        networkDomainResponseVO.setDomainList(list);
        networkDomainResponseVO.setStatus(list.size() < 3 ? 2 : 1);
        return success(networkDomainResponseVO);
    }

}
