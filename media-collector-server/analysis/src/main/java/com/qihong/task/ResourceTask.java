package com.qihong.task;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.qihong.model.entity.Resource;
import com.qihong.service.IResourceService;
import com.qihong.utils.FileUtils;
import com.qihong.utils.ImageUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.binary.Base64;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@ConditionalOnProperty(value = "run.analysis", havingValue = "true")
@Component
@Slf4j
public class ResourceTask {

    @Autowired
    private IResourceService resourceService;


    @Scheduled(cron = "0/30 * * * * ?")
    public void convertWebp() {
        while (true) {

            Resource resource = resourceService.getOne(new QueryWrapper<Resource>()
                    .eq("suffix", ".jpg")
                    .eq("type", 1)
//                    .eq("id", 8243)
                    .last("limit 1"));
            if (resource == null) {
                break;
            }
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

                log.info("优化一个资源 id:{} ,原大小:{},先大小:{}", resource.getId(), FileUtils.toPrettyFileSize(oldFileSize), FileUtils.toPrettyFileSize(resource.getFileSize()));
            } catch (Exception e) {
                log.error("错误：{}", resource.getId(), e);
                throw e;
            }
        }


    }
}
