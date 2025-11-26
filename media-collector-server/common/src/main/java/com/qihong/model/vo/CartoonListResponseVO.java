package com.qihong.model.vo;

import com.qihong.model.entity.Cartoon;
import com.qihong.model.entity.Collections;
import com.qihong.model.enums.LibraryTypeEnum;
import com.qihong.utils.BeanUtils;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;

import java.util.Date;

@Data
@Slf4j
public class CartoonListResponseVO extends EntityListResponseVO {
    private Integer id;

    /**
     * 标题
     */
    private String title;

    /**
     * 类别
     */
    private Integer type;

    private Integer pageAmount;
    private Integer childAmount;
    private Object extendProperty;
    private String extendPropertyType;

//    /**
//     * 是否已经匹配过 1 匹配过 0 未匹配
//     */
//    private Integer matched;


    private Integer libraryType = LibraryTypeEnum.CARTOON.getType();

    private String coverUrl;


    /**
     * 库id
     */
    private Integer libraryId;

    /**
     * 类型 本地，网络
     */
    private Integer source;
    /**
     * 是否已下载
     */
    private Integer downloaded;

    /**
     * 章节名
     */
    private String episodeName;

    /**
     * 第几集
     */
    private Integer episode;

    private Integer viewCount;


    private Double userRate;

    private Integer viewed;

//    private Double rate;

    /**
     * 上一次观看事件
     */
    private Date lastViewTime;

    private Double viewedPercent;

    private String name;

    /**
     * 影片数量
     */
    private Long movieAmount;

    /**
     * 是否是合集
     */
    private Boolean isCollections = false;
    /**
     * 封面版本
     */
    private Integer coverVersion;

    @Override
    public Integer getLibraryType() {
        return LibraryTypeEnum.CARTOON.getType();
    }

    public static CartoonListResponseVO from(Collections collections) {
        CartoonListResponseVO copy = BeanUtils.copy(collections, CartoonListResponseVO.class);
        copy.setIsCollections(true);
        copy.setTitle(collections.getName());
        return copy;
    }

    public static CartoonListResponseVO from(Cartoon cartoon) {
        CartoonListResponseVO copy = BeanUtils.copy(cartoon, CartoonListResponseVO.class);

//        if (cartoon.getCoverUuid() == null) {
//            if (Objects.equals(cartoon.getType(), CartoonTypeEnum.NORMAL.getType())) {
//                ICartoonPageService cartoonPageService = SpringContextUtils.getBean(ICartoonPageService.class);
//                CartoonPage cartoonPage = cartoonPageService.getCover(cartoon.getId());
//
//                copy.setCoverUrl(CartoonFileUrlUtils.getPageUrl(cartoonPage.getUuid(), 2));
//                AsyncHandleService asyncHandleService = SpringContextUtils.getBean(AsyncHandleService.class);
//                // 系统猜测封面
//                asyncHandleService.guessAndSetCartoonCover(cartoon.getId());
//            } else {
//                //合并主漫画则使用
//                ICartoonService cartoonService = SpringContextUtils.getBean(ICartoonService.class);
//                List<Cartoon> cartoonList = cartoonService.selectByParentId(cartoon.getId());
//                if (CollectionUtils.isEmpty(cartoonList)) {
//                    log.error("子漫画为空{}", cartoon.getId());
//                }
//                ICartoonPageService cartoonPageService = SpringContextUtils.getBean(ICartoonPageService.class);
//                CartoonPage cartoonPage = cartoonPageService.getOne(new QueryWrapper<CartoonPage>()
//                        .eq("cartoon_id", cartoonList.get(0).getId())
//                        .orderByDesc("is_cover", "sort")
//                        .last("limit 1")
//                );
//                copy.setCoverUrl(CartoonFileUrlUtils.getPageUrl(cartoonPage.getUuid(), 2));
//            }
//
//
//        } else {
//            copy.setCoverUrl(CartoonFileUrlUtils.getPageUrl(cartoon.getCoverUuid(), 2));
//        }
        return copy;

    }
}
