package com.qihong.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.qihong.model.entity.CartoonPage;
import com.qihong.model.entity.MoviePreview;
import com.qihong.model.entity.UserFavorite;
import com.qihong.model.enums.MoviePreviewRoleEnum;
import com.qihong.model.enums.UserFavoriteTypeEnum;
import com.qihong.model.vo.PageResultVO;
import com.qihong.model.vo.Result;
import com.qihong.model.vo.UserFavoriteListRequestVO;
import com.qihong.model.vo.UserFavoriteVO;
import com.qihong.service.*;
import com.qihong.utils.BeanUtils;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/user/favorite")
@Slf4j
public class UserFavoriteController extends BaseController {

    @Autowired
    private ICartoonService cartoonService;


    @Autowired
    private ILibraryService libraryService;

    @Autowired
    private IUserEntityService userEntityService;

    @Autowired
    private IUserFavoriteService userFavoriteService;

    @Autowired
    private IMoviePreviewService moviePreviewService;

    @Autowired
    private ICartoonPageService cartoonPageService;

    @Data
    public static class UserFavoriteListResponseVO {
        private Integer id;

        private Integer movieFileId;


        /**
         * 角色  part：部分预览 preview：整体预览（片中取十份）
         *
         * @see MoviePreviewRoleEnum#getType()
         */
        private Integer role;

        /**
         * 开始时间
         */
        private Double startTime;


        /**
         * 持续时间
         */
        private Double duration;
        /**
         * 宽度
         */
        private Integer width;
        /**
         * 高度
         */
        private Integer height;

        /**
         * 电影id
         */
        private Integer movieId;


        /**
         * 漫画id
         */
        private Integer cartoonId;

        private String uuid;

        /**
         * 文件名
         */
        private String fileName;

        @JsonProperty
        public String getTitle() {
            return fileName;
        }

        /**
         * 排序，从小到大
         */
        private Integer sort;

        /**
         * 文件全路径
         */
        private String filePath;

        private Integer isFavorite;

        public static UserFavoriteListResponseVO from(UserFavorite userFavorite) {
            UserFavoriteListResponseVO copy = BeanUtils.copy(userFavorite, UserFavoriteListResponseVO.class);
            copy.setId(userFavorite.getEntityId());
            copy.setIsFavorite(1);
            return copy;
        }
    }


    /**
     * 列表
     */
    @PostMapping("list")
    public Result<PageResultVO<UserFavoriteListResponseVO>> list(@RequestBody @Validated UserFavoriteListRequestVO pageRequestVO) {
        Page<UserFavorite> page = new Page<>(pageRequestVO.getPage(), pageRequestVO.getPageSize());
        UserFavoriteVO userFavoriteVO = BeanUtils.copy(pageRequestVO, UserFavoriteVO.class);
        userFavoriteVO.setUserId(this.getUserId());
        page = userFavoriteService.selectPage(page, userFavoriteVO);
        List<UserFavoriteListResponseVO> collect = page.getRecords().stream()
//                .peek(v -> this.setExtendProperty(v, pageRequestVO))
                .map(UserFavoriteListResponseVO::from)
                .collect(Collectors.toList());
        return Result.success(new PageResultVO<>(collect, page.getTotal()));

    }

    /**
     * 收藏
     */
    @PostMapping("add/{type}/{id}")
    public Result<Void> favorite(@PathVariable String type, @PathVariable Integer id) {

        switch (type) {
            case "cartoonPage" -> {
                UserFavorite userFavorite = userFavoriteService.getByTypeAndUserIdAndEntityId(UserFavoriteTypeEnum.CARTOON_PAGE, this.getUserId(), id);

                if (userFavorite != null) {
                    return success();
                }

                CartoonPage cartoonPage = cartoonPageService.getById(id);
                userFavoriteService.newCartoonPage(cartoonPage, this.getUserId());

            }
            case "moviePreview" -> {
                UserFavorite userFavorite = userFavoriteService.getByTypeAndUserIdAndEntityId(UserFavoriteTypeEnum.PREVIEW, this.getUserId(), id);

                if (userFavorite != null) {
                    return success();
                }

                MoviePreview moviePreview = moviePreviewService.getById(id);
                userFavoriteService.newMoviePreview(moviePreview, this.getUserId());
            }
        }


        return success();
    }

    /**
     * 取消收藏
     */
    @PostMapping("cancel/{type}/{id}")
    public Result<Void> cancelFavorite(@PathVariable String type, @PathVariable Integer id) {
        switch (type) {
            case "cartoonPage" -> {
                UserFavorite userFavorite = userFavoriteService.getByTypeAndUserIdAndEntityId(UserFavoriteTypeEnum.CARTOON_PAGE, this.getUserId(), id);

                if (userFavorite == null) {
                    return success();
                }
                userFavoriteService.removeById(userFavorite);
            }
            case "moviePreview" -> {
                UserFavorite userFavorite = userFavoriteService.getByTypeAndUserIdAndEntityId(UserFavoriteTypeEnum.PREVIEW, this.getUserId(), id);
                if (userFavorite == null) {
                    return success();
                }
                userFavoriteService.removeById(userFavorite);
            }
        }

        return success();
    }

}
