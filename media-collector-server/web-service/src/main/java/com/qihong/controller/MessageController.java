package com.qihong.controller;

import com.qihong.model.vo.Result;
import com.qihong.service.*;
import com.qihong.websocket.WebsocketService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/message")
@Slf4j
public class MessageController extends BaseController {

    @Autowired
    private ILibraryService libraryService;

    @Autowired
    private WebsocketService websocketService;

    @Autowired
    private AsyncHandleService asyncHandleService;

    @Autowired
    private IUserService userService;

    @Autowired
    private IMovieService movieService;

    @Autowired
    private ITvService tvService;

    @Autowired
    private ITvSeasonService tvSeasonService;

    @Autowired
    private ITvEpisodeService tvEpisodeService;

    @Autowired
    private IStudioService studioService;

    @Autowired
    private IGenreService genreService;

    @Autowired
    private IActorService actorService;

    @Autowired
    private IAuthorService authorService;

    @Autowired
    private ICartoonService cartoonService;


    @Autowired
    private ITagService tagService;

    @Autowired
    private ICollectionsService collectionService;

    @Autowired
    private IUserConfigService userConfigService;


    @PostMapping("handled/{messageId}")
    public Result<Void> sort(@PathVariable String messageId) {
        messageService.notifyMessageHandled(this.getUserId(), messageId);
        return success();
    }


}
