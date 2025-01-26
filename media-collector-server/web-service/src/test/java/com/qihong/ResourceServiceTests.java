package com.qihong;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.qihong.model.entity.Resource;
import com.qihong.service.IResourceService;
import com.qihong.utils.FileUtils;
import com.qihong.utils.ImageUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.binary.Base64;
import org.apache.commons.collections4.CollectionUtils;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, classes = Application.class)
@Slf4j
@ActiveProfiles("qihong")
public class ResourceServiceTests {

    @Autowired
    private IResourceService resourceService;


    /**
     * 匹配漫画tag ：
     */
    @Test
    public void convertWebp() {
        while (true) {

            List<Resource> resources = resourceService.list(new QueryWrapper<Resource>()
                    .eq("suffix", ".jpg")
                    .eq("type", 1)
//                    .eq("id", 8243)
                    .orderByDesc("id")
                    .last("limit 50"));
            if (CollectionUtils.isEmpty(resources)) {
                break;
            }
            for (Resource resource : resources) {
                try {
//            log.info(JsonUtils.toJson(resource));
                    byte[] data = Base64.decodeBase64(resource.getData());
                    long oldFileSize = resource.getFileSize() == null ? data.length : resource.getFileSize();

                    resource.setSuffix(".webp");
                    byte[] webpData = ImageUtils.convertWebp(data);
                    resource.setData(Base64.encodeBase64String(webpData));

                    resource.setFileSize((long) webpData.length);
                    if (resource.getFileSize() > 0) {
                        resourceService.updateById(resource);
                    }

                    log.info("优化一个资源 id:{} ,原大小:{},现大小:{},压缩率:{}", resource.getId(),
                            FileUtils.toPrettyFileSize(oldFileSize),
                            FileUtils.toPrettyFileSize(resource.getFileSize()),
                            (1 - (double) resource.getFileSize() / oldFileSize) * 100 + "%");
                } catch (Exception e) {
                    log.error("错误：{}", resource.getId(), e);
                    throw e;
                }
            }

        }


    }


}
