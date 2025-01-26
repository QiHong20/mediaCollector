package com.qihong.model.vo;

import com.qihong.model.entity.*;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import java.io.File;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

@Data
public class CartoonMixInfoResponseVO {
    private List<Integer> cartoonIdList;

    private String newParentFilePath;
    private List<EntityCollection> collections = new ArrayList<>();


    private List<CartoonTag> tagList = new ArrayList<>();
    private List<CartoonAuthor> authorList = new ArrayList<>();


    private Integer libraryId;

    /**
     * 混合两边
     */
    public static CartoonMixInfoResponseVO from(List<Cartoon> cartoonList) {
        CartoonMixInfoResponseVO cartoonMixInfoResponseVO = new CartoonMixInfoResponseVO();

        cartoonMixInfoResponseVO.setLibraryId(cartoonList.get(0).getLibraryId());
        Collection<CartoonTag> tags = RetainItem.getRetainCollection(cartoonList.stream().map(Cartoon::getTagList).collect(Collectors.toList()));
        Collection<CartoonAuthor> authors = RetainItem.getRetainCollection(cartoonList.stream().map(Cartoon::getAuthorList).collect(Collectors.toList()));
        Collection<EntityCollection> collections = RetainItem.getRetainCollection(cartoonList.stream().map(Cartoon::getCollections).collect(Collectors.toList()));


        cartoonMixInfoResponseVO.setCollections(collections.stream().toList());
        cartoonMixInfoResponseVO.setTagList(tags.stream().toList());
        cartoonMixInfoResponseVO.setAuthorList(authors.stream().toList());


        List<String> newParentFilePathList = cartoonList.stream().map(v -> {
            if (StringUtils.isEmpty(v.getNewParentFilePath())) {
                return new File(v.getFilePath()).getParentFile().getAbsolutePath();
            }
            return v.getNewParentFilePath();

        }).distinct().toList();

        cartoonMixInfoResponseVO.setNewParentFilePath(newParentFilePathList.size() > 1 ? null : newParentFilePathList.get(0));
        return cartoonMixInfoResponseVO;
    }


}
