package com.qihong.service;

import com.qihong.model.entity.*;
import com.qihong.model.enums.CartoonFileTypeEnum;
import com.qihong.model.enums.CartoonTypeEnum;
import com.qihong.utils.SpringContextUtils;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Data
public class CartoonDirectoryResource extends ThirdFileResource {

    private Library library;

    private String cartoonName;

    public static CartoonDirectoryResource directory(String path, String cartoonName, Library library) {
        CartoonDirectoryResource tvDirectoryResource = new CartoonDirectoryResource();
        tvDirectoryResource.setIsDirectory(true);
        tvDirectoryResource.setFilePath(StringUtils.trim(path));

        tvDirectoryResource.setLibrary(library);
        tvDirectoryResource.setCartoonName(cartoonName);
        return tvDirectoryResource;
    }

    @Override
    public List<? extends ThirdFileResource> getChildList() {
        ICartoonService cartoonService = SpringContextUtils.getBean(ICartoonService.class);
        ICartoonPageService cartoonPageService = SpringContextUtils.getBean(ICartoonPageService.class);

        Cartoon cartoon = cartoonService.getByLibraryIdAndTitle(library.getId(), cartoonName);
        if (cartoon == null) {
            return new ArrayList<>();
        }
        // 判断是不是主漫画
        if (cartoon.getTypeEnum() == CartoonTypeEnum.EPISODE
                || cartoon.getTypeEnum() == CartoonTypeEnum.NORMAL) {
//            if (cartoon.getFileTypeEnum() == CartoonFileTypeEnum.PDF) {
//                return List.of(ThirdFileResource.from(pathArr, cartoon));
//            } else {
            //获取影片文件
            List<CartoonPage> cartoonPageList = cartoonPageService.selectByCartoonId(cartoon.getId());
            return cartoonPageList.stream().map(v -> CartoonPageResource.from(v)).toList();
//            }
        } else {
            //主漫画
            return cartoonService.selectByParentId(cartoon.getId())
                    .stream()
                    .map(v -> {
//                        if (v.getFileTypeEnum() == CartoonFileTypeEnum.PDF) {
//                            return SubCartoonDirectoryResource.directory(v.getEpisodeName(), cartoonName, v.getEpisodeName(), library);
//                        } else {
                        return SubCartoonDirectoryResource.directory(v.getEpisodeName(), cartoonName, v.getEpisodeName(), library);
//                        }
                    }).toList();
        }

    }
}
