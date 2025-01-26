package com.qihong.controller;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.qihong.annotations.ModifyData;
import com.qihong.model.entity.Cartoon;
import com.qihong.model.entity.CartoonPage;
import com.qihong.model.entity.UserFavorite;
import com.qihong.model.enums.UserFavoriteTypeEnum;
import com.qihong.model.vo.*;
import com.qihong.service.ICartoonPageService;
import com.qihong.service.ICartoonService;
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
    private ICartoonPageService cartoonPageService;

    @Autowired
    private IUserFavoriteService userFavoriteService;


    /**
     * 信息
     */
    @GetMapping("info/{id}")
    public Result<CartoonPageShowVO> bytePoster(@PathVariable Integer id) {
        CartoonPage cartoonPage = cartoonPageService.getById(id);
        return success(CartoonPageShowVO.from(cartoonPage));
    }


    @PostMapping("updateFileName")
    @ModifyData
    public Result<Void> updateFileName(@RequestBody @Validated UpdateCartoonPageFileNameRequestVO updateCartoonPageFileNameRequestVO) {
        LambdaUpdateWrapper<CartoonPage> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.set(CartoonPage::getFileName, updateCartoonPageFileNameRequestVO.getFileName());
        updateWrapper.eq(CartoonPage::getId, updateCartoonPageFileNameRequestVO.getId());
        cartoonPageService.update(updateWrapper);

        return success();
    }

    /**
     * 更新图片宽高
     */
    @PostMapping("updateWH")
    @ModifyData
    public Result<Void> updateWH(@RequestBody @Validated UpdateCartoonPageWidthHeightRequestVO updateCartoonPageFileNameRequestVO) {
        LambdaUpdateWrapper<CartoonPage> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.set(CartoonPage::getWidth, updateCartoonPageFileNameRequestVO.getWidth());
        updateWrapper.set(CartoonPage::getHeight, updateCartoonPageFileNameRequestVO.getHeight());
        updateWrapper.eq(CartoonPage::getId, updateCartoonPageFileNameRequestVO.getId());
        cartoonPageService.update(updateWrapper);
        return success();
    }

    @PostMapping("download/{id}")
    @ModifyData
    public Result<Void> download(@PathVariable Integer id) {
        cartoonPageService.download(id);
        return success();
    }

    /**
     * 设置为封面
     */
    @PostMapping("cover/{id}")
    @ModifyData
    public Result<Void> covert(@PathVariable Integer id) {
        CartoonPage cartoonPage = cartoonPageService.getById(id);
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
        CartoonPageVO cartoonPageVO = new CartoonPageVO();
        List<Integer> idList = userFavoriteList.stream().map(UserFavorite::getEntityId).toList();
        cartoonPageVO.setIdList(idList);
        cartoonPageVO.setLibraryId(favoritePageRequestVO.getLibraryId());

        List<CartoonPage> cartoonPageList = CollectionUtils.isEmpty(idList) ? new ArrayList<>() : cartoonPageService.selectList(cartoonPageVO);
        Map<Integer, Cartoon> map = new HashMap<>();

        List<CartoonPageShowVO> collect = cartoonPageList.stream()
                .peek(v -> v.setCartoon(map.computeIfAbsent(v.getCartoonId(), cartoonId -> cartoonService.getById(cartoonId))))
                .map(CartoonPageShowVO::from)
                .peek(v -> v.setIsFavorite(1))
                .toList();
        return success(new PageResultVO<>(collect));
    }


}
