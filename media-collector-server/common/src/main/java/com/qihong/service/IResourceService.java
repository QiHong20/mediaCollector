package com.qihong.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.qihong.model.entity.Resource;
import com.qihong.model.enums.ResourceSourceTypeEnum;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.io.InputStream;

/**
 *
 */
public interface IResourceService extends IService<Resource> {

    ResponseEntity<byte[]> getVideoPreviewByteData(String uuid);

    ResponseEntity<byte[]> getVideoPreviewGifByteData(String gifUuid, Integer width, Double duration);

    ResponseEntity<byte[]> getImageByteData(String uuid, Integer width, Double quality);

    /**
     * 共享资源
     *
     * @param resourceSourceTypeEnum
     * @param uuid
     * @param movieImageData
     * @param suffixName
     * @return
     */
    @Transactional
    Resource newResource(ResourceSourceTypeEnum resourceSourceTypeEnum, String uuid, byte[] movieImageData, String suffixName);

    void newResource(ResourceSourceTypeEnum resourceSourceTypeEnum, String uuid);

    /**
     * 本地资源
     *
     * @param resourceSourceTypeEnum
     * @param uuid
     * @param file
     * @return
     */
    @Transactional
    Resource newResource(ResourceSourceTypeEnum resourceSourceTypeEnum, String uuid, File file);

    Resource getByUuid(String uuid);

    void removeByUuid(String thumbResourceUuid);

    File getTempFile(Integer libraryId, String uuid, String suffix);

    long countByUuid(String backgroundResourceUuid);

    ResponseEntity<byte[]> getVideoPreviewMp4ByteData(String gifUuid, Double duration);

    InputStream getResourceInputStream(String uuid);

    Resource getByUuidNotCache(String uuid);

    long getFileSize(String uuid);
}
