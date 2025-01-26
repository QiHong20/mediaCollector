package com.qihong.controller;

import com.qihong.annotations.ModifyData;
import com.qihong.model.entity.CartoonPage;
import com.qihong.model.vo.Result;
import com.qihong.service.*;
import com.qihong.utils.UuidUtils;
import com.qihong.websocket.WebsocketService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/cartoon/page/operate")
@Slf4j
public class CartoonPageOperateController extends BaseController {

    @Autowired
    private ICartoonService cartoonService;

    @Autowired
    private AsyncHandleService asyncHandleService;

    @Autowired
    private ICartoonPageService cartoonPageService;

    @Autowired
    private IUserFavoriteService userFavoriteService;

    @Autowired
    private WebsocketService websocketService;

    @Autowired
    private JmttCartoonScraperService jmttCartoonScraperService;


    @Autowired
    private NHentaiCartoonScraperService nHentaiCartoonScraperService;

    /**
     * 刷新
     */
    @PostMapping("refresh/{id}")
    @ModifyData
    public Result<Void> refreshPage(@PathVariable Integer id) throws InterruptedException {

        CartoonPage cartoonPage = cartoonPageService.getById(id);
        cartoonPage.setUuid(UuidUtils.getStringUuid());

        cartoonPageService.updateById(cartoonPage);
        return success();
    }






}
