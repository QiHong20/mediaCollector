package com.qihong.model.vo;

import com.qihong.model.entity.Cartoon;
import com.qihong.model.entity.CartoonAuthor;
import com.qihong.model.entity.CartoonTag;
import com.qihong.model.entity.EntityCollection;
import com.qihong.model.enums.CartoonTypeEnum;
import com.qihong.model.enums.MovieFileTypeEnum;
import com.qihong.utils.BeanUtils;
import lombok.Data;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import java.io.File;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Data
public class CartoonInfoResponseVO {
    private Integer id;

    /**
     * 标题
     */
    private String title;
    /**
     * 章节名称
     */
    private String episodeName;

    private Integer pageAmount;
    /**
     * 类别
     * @see CartoonTypeEnum#getType()
     */
    private Integer type;

//    /**
//     * 是否已经匹配过 1 匹配过 0 未匹配
//     */
//    private Integer matched;

    private String coverUrl;

    /**
     * 禁漫天堂id
     */
    private Integer jmttId;

    private Integer nhentaiId;

    /**
     * 新的漫画父文件夹 （整理后生效）
     */
    private String newParentFilePath;

    /**
     * 封面版本
     */
    private Integer coverVersion;

    /**
     * 库id
     */
    private Integer libraryId;

    /**
     * 观看次数
     */
    private Integer viewCount;

    /**
     * 用户评价
     */
    private Double userRate;

    /**
     * 是否已观看
     */
    private Integer viewed;
    /**
     * 上次观看位置
     */
    private Integer lastViewPageId;

    private List<CartoonPageShowVO> pageList;

    private List<CartoonListResponseVO> episodeList;

    private List<CartoonTag> tagList;

    private List<CartoonAuthor> authorList;

    /**
     * 漫画文件夹全路径
     */
    private String filePath;

    /**
     * 漫画文件夹全路径
     */
    private String parentFilePath;

    /**
     * 添加时间
     */
    private Date createTime;

    /**
     * 更新时间
     */
    private Date updateTime;

    private Date lastViewTime;
    /**
     * 收藏
     */
    private List<EntityCollection> collections;


    private List<CartoonListResponseVO> relationList;

    private List<CartoonListResponseVO> sameNameList;

    private MoreAuthorCartoonList sameAuthorList;


    private Integer parentId;

    public static CartoonInfoResponseVO from(Cartoon cartoon) {
        CartoonInfoResponseVO copy = BeanUtils.copy(cartoon, CartoonInfoResponseVO.class);

        copy.setParentFilePath(new File(cartoon.getFilePath()).getParentFile().getAbsolutePath());
        if (!CollectionUtils.isEmpty(cartoon.getCartoonPageList())) {
            List<CartoonPageShowVO> pageList = cartoon.getCartoonPageList()
                    .stream()
                    .filter(cartoonPage -> cartoonPage.getMovieFileTypeEnum() != MovieFileTypeEnum.VIDEO)
                    .peek(v -> v.setCartoon(cartoon))
                    .map(CartoonPageShowVO::from)
                    .toList();

            List<CartoonPageShowVO> videoList = cartoon.getCartoonPageList()
                    .stream()
                    .filter(cartoonPage -> cartoonPage.getMovieFileTypeEnum() == MovieFileTypeEnum.VIDEO)
                    .peek(v -> v.setCartoon(cartoon))
                    .map(CartoonPageShowVO::from)
                    .collect(Collectors.toList());
            videoList.addAll(pageList);
            copy.setPageList(
                    videoList
            );
        }
        if (!CollectionUtils.isEmpty(cartoon.getEpisodeList())) {
            copy.setEpisodeList(cartoon.getEpisodeList().stream().map(CartoonListResponseVO::from).collect(Collectors.toList()));
        }
        if (StringUtils.isEmpty(cartoon.getNewParentFilePath())) {
            copy.setNewParentFilePath(new File(cartoon.getFilePath()).getParentFile().getAbsolutePath());
        }
        if (!StringUtils.isEmpty(cartoon.getLastViewPoint())) {
            copy.setLastViewPageId(Integer.parseInt(cartoon.getLastViewPoint()));
        }

//        if (cartoon.getCoverUuid() == null) {
//            if (Objects.equals(cartoon.getType(), CartoonTypeEnum.NORMAL.getType()) || Objects.equals(cartoon.getType(), CartoonTypeEnum.EPISODE.getType())) {
//                ICartoonPageService cartoonPageService = SpringContextUtils.getBean(ICartoonPageService.class);
//                CartoonPage cartoonPage = cartoonPageService.getOne(new QueryWrapper<CartoonPage>()
//                        .eq("cartoon_id", cartoon.getId())
//                        .orderByDesc("is_cover", "sort")
//                        .last("limit 1")
//                );
//                copy.setCoverUrl(CartoonFileUrlUtils.getPageUrl(cartoonPage.getUuid(), 2));
//                AsyncHandleService asyncHandleService = SpringContextUtils.getBean(AsyncHandleService.class);
//                // 系统猜测封面
//                asyncHandleService.guessAndSetCartoonCover(cartoon.getId());
//            } else {
//                //合并主漫画则使用
//                ICartoonService cartoonService = SpringContextUtils.getBean(ICartoonService.class);
//                List<Cartoon> cartoonList = cartoonService.selectByParentId(cartoon.getId());
//                ICartoonPageService cartoonPageService = SpringContextUtils.getBean(ICartoonPageService.class);
//                CartoonPage cartoonPage = cartoonPageService.getOne(new QueryWrapper<CartoonPage>()
//                        .eq("cartoon_id", cartoonList.get(0).getId())
//                        .orderByDesc("is_cover", "sort")
//                        .last("limit 1")
//                );
//                copy.setCoverUrl(CartoonFileUrlUtils.getPageUrl(cartoonPage.getUuid(), 2));
//            }
//        } else {
//            copy.setCoverUrl(CartoonFileUrlUtils.getPageUrl(cartoon.getCoverUuid(), 2));
//        }


        return copy;

    }


}
