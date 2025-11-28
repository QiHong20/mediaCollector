package com.qihong.service;

import com.qihong.model.entity.Library;
import com.qihong.model.entity.MovieFile;
import com.qihong.utils.SpringContextUtils;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;

import java.io.InputStream;

@Data
@Slf4j
public class CartoonPageResource extends ThirdFileResource {

    private Library library;

    private String movieName;

    private MovieFile cartoonPage;

    public static CartoonPageResource from(MovieFile cartoonPage) {

        CartoonPageResource thirdFileResource = new CartoonPageResource();
//        if (cartoonPage.getFileSize() != null) {
//            thirdFileResource.setFileSize(cartoonPage.getFileSize());
//        } else {
//            IResourceService resourceService = SpringContextUtils.getBean(IResourceService.class);
//            thirdFileResource.setFileSize(resourceService.getFileSize(cartoonPage.getUuid()));
//        }
        thirdFileResource.setFileName(cartoonPage.getFileName());
        if (cartoonPage.getFileSize() != null) {
            thirdFileResource.setFileSize(cartoonPage.getFileSize());
        }
        thirdFileResource.cartoonPage = cartoonPage;
//        thirdFileResource.filePath = StringUtils.join(pathArr, "/") + "/" + thirdFileResource.getFileName();
        thirdFileResource.setFilePath(thirdFileResource.getFileName());


        return thirdFileResource;

    }


    @Override
    public InputStream getInputStream() {
        IResourceService resourceService = SpringContextUtils.getBean(IResourceService.class);
        return resourceService.getResourceInputStream(cartoonPage.getUuid());
    }


}
