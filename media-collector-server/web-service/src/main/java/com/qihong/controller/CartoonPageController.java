package com.qihong.controller;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.qihong.annotations.ModifyData;
import com.qihong.model.entity.Cartoon;
import com.qihong.model.entity.MovieFile;
import com.qihong.model.entity.UserFavorite;
import com.qihong.model.enums.UserFavoriteTypeEnum;
import com.qihong.model.vo.*;
import com.qihong.service.ICartoonService;
import com.qihong.service.IMovieFileService;
import com.qihong.service.IUserFavoriteService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/cartoonPage")
@Slf4j
public class CartoonPageController extends BaseController {

    @Autowired
    private ICartoonService cartoonService;

    @Autowired
    private IMovieFileService movieFileService;

    @Autowired
    private IUserFavoriteService userFavoriteService;


    /**
     * 信息
     */
    @GetMapping("info/{id}")
    public Result<CartoonPageShowVO> bytePoster(@PathVariable Integer id) {
        MovieFile cartoonPage = movieFileService.getById(id);
        return success(CartoonPageShowVO.from(cartoonPage));
    }


    @PostMapping("updateFileName")
    @ModifyData
    public Result<Void> updateFileName(@RequestBody @Validated UpdateCartoonPageFileNameRequestVO updateCartoonPageFileNameRequestVO) {
        LambdaUpdateWrapper<MovieFile> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.set(MovieFile::getFileName, updateCartoonPageFileNameRequestVO.getFileName());
        updateWrapper.eq(MovieFile::getId, updateCartoonPageFileNameRequestVO.getId());
        movieFileService.update(updateWrapper);

        return success();
    }

    /**
     * 更新图片宽高
     */
    @PostMapping("updateWH")
    @ModifyData
    public Result<Void> updateWH(@RequestBody @Validated UpdateCartoonPageWidthHeightRequestVO updateCartoonPageFileNameRequestVO) {
        LambdaUpdateWrapper<MovieFile> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.set(MovieFile::getWidth, updateCartoonPageFileNameRequestVO.getWidth());
        updateWrapper.set(MovieFile::getHeight, updateCartoonPageFileNameRequestVO.getHeight());
        updateWrapper.eq(MovieFile::getId, updateCartoonPageFileNameRequestVO.getId());
        movieFileService.update(updateWrapper);
        return success();
    }

//    @PostMapping("download/{id}")
//    @ModifyData
//    public Result<Void> download(@PathVariable Integer id) {
//        movieFileService.download(id);
//        return success();
//    }

    /**
     * 设置为封面
     */
    @PostMapping("cover/{id}")
    @ModifyData
    public Result<Void> covert(@PathVariable Integer id) {
        MovieFile cartoonPage = movieFileService.getById(id);
        cartoonService.setCoverId(cartoonPage.getCartoonId(), cartoonPage.getId());

        asyncHandleService.waitTimeAsyncHandle((o) -> messageService.notifyRefreshInfo("cartoon", cartoonPage.getCartoonId()), 1000);
        return success();
    }


    /**
     * 收藏列表
     */
    @PostMapping("favorite/list")
    public Result<PageResultVO<CartoonPageShowVO>> favoritePageList(@RequestBody @Validated FavoritePageRequestVO favoritePageRequestVO) {
        List<UserFavorite> userFavoriteList = userFavoriteService.selectByUserIdAndLibraryIdAndType(this.getUserId(),
                favoritePageRequestVO.getLibraryId(),
                UserFavoriteTypeEnum.CARTOON_PAGE);
        MovieFileVO cartoonPageVO = new MovieFileVO();
        List<Integer> idList = userFavoriteList.stream().map(UserFavorite::getEntityId).toList();
        cartoonPageVO.setIdList(idList);
        cartoonPageVO.setLibraryId(favoritePageRequestVO.getLibraryId());

        List<MovieFile> cartoonPageList = CollectionUtils.isEmpty(idList) ? new ArrayList<>() : movieFileService.selectList(cartoonPageVO);
        Map<Integer, Cartoon> map = new HashMap<>();

        List<CartoonPageShowVO> collect = cartoonPageList.stream()
                .peek(v -> v.setCartoon(map.computeIfAbsent(v.getCartoonId(), cartoonId -> cartoonService.getById(cartoonId))))
                .map(CartoonPageShowVO::from)
                .peek(v -> v.setIsFavorite(1))
                .toList();
        return success(new PageResultVO<>(collect));
    }


}
