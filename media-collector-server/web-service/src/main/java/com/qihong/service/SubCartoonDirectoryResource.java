package com.qihong.service;

import com.qihong.model.entity.Cartoon;
import com.qihong.model.entity.CartoonPage;
import com.qihong.model.entity.Library;
import com.qihong.model.enums.CartoonFileTypeEnum;
import com.qihong.model.enums.CartoonTypeEnum;
import com.qihong.utils.SpringContextUtils;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * 子漫画
 */
@Data
public class SubCartoonDirectoryResource extends ThirdFileResource {

    private Library library;

    private String cartoonName;
    private String parentCartoonName;

    public static SubCartoonDirectoryResource directory(String path, String parentCartoonName, String cartoonName, Library library) {
        SubCartoonDirectoryResource tvDirectoryResource = new SubCartoonDirectoryResource();
        tvDirectoryResource.setIsDirectory(true);
        tvDirectoryResource.setFilePath(StringUtils.trim(path));

        tvDirectoryResource.setLibrary(library);
        tvDirectoryResource.setCartoonName(cartoonName);
        tvDirectoryResource.setParentCartoonName(parentCartoonName);
        return tvDirectoryResource;
    }

    @Override
    public List<? extends ThirdFileResource> getChildList() {
        ICartoonService cartoonService = SpringContextUtils.getBean(ICartoonService.class);
        ICartoonPageService cartoonPageService = SpringContextUtils.getBean(ICartoonPageService.class);

        Cartoon parentCartoon= cartoonService.getByLibraryIdAndTitle(library.getId(), parentCartoonName);
        if (parentCartoon == null) {
            return new ArrayList<>();
        }

        Cartoon subCartoon = cartoonService.getByParentIdAndEpisodeName(parentCartoon.getId(), cartoonName);

        List<CartoonPage> cartoonPageList = cartoonPageService.selectByCartoonId(subCartoon.getId());
        return cartoonPageList.stream().map(v -> CartoonPageResource.from(v)).toList();

    }
}
