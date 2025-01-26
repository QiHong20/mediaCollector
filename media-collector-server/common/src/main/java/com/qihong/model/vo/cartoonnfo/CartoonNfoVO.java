package com.qihong.model.vo.cartoonnfo;

import com.qihong.model.entity.Cartoon;
import com.qihong.model.entity.CartoonAuthor;
import com.qihong.model.entity.CartoonTag;
import com.qihong.utils.BeanUtils;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

@Data
public class CartoonNfoVO {

    /**
     * 漫画名
     */
    private String title;

    private String desc;

    /**
     * 章节名
     */
    private String episodeName;

    /**
     * 第几集
     */
    private Integer episode;
    /**
     * 1 普通漫画 2 父级漫画（虚拟） 3 子漫画
     */
    private Integer type;

    /**
     * 禁漫天堂id
     */
    private Integer jmttId;

    private Integer nhentaiId;

    private String parentTitle;

    private String parentDesc;


    private List<String> tagList;

    private List<String> authorList;


    public static CartoonNfoVO from(Cartoon cartoon, Cartoon parent) {
        CartoonNfoVO cartoonNfoVO = BeanUtils.copy(cartoon, CartoonNfoVO.class);

        cartoonNfoVO.setTagList(cartoon.getTagList().stream().map(CartoonTag::getTag).filter(StringUtils::isNotEmpty).collect(Collectors.toList()));
        cartoonNfoVO.setAuthorList(cartoon.getAuthorList().stream().map(CartoonAuthor::getName).filter(StringUtils::isNotEmpty).collect(Collectors.toList()));

        if (parent != null) {
            cartoonNfoVO.setParentTitle(parent.getTitle());
            cartoonNfoVO.setParentDesc(parent.getDesc());
        }

        return cartoonNfoVO;
    }

}
