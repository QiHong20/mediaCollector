package com.qihong.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.qihong.model.entity.CartoonPage;
import com.qihong.model.entity.MoviePreview;
import com.qihong.model.entity.UserFavorite;
import com.qihong.model.enums.UserFavoriteTypeEnum;
import com.qihong.model.vo.UserFavoriteVO;

import java.util.List;

/**
 *
 */
public interface IUserFavoriteService extends IService<UserFavorite> {

    UserFavorite getByTypeAndUserIdAndEntityId(UserFavoriteTypeEnum typeEnum, Integer userId, Integer entityId);

    UserFavorite newCartoonPage(CartoonPage cartoonPage, Integer userId);

    List<UserFavorite> selectByUserIdAndLibraryIdAndType(Integer userId, Integer libraryId, UserFavoriteTypeEnum cartoonPage);

    void removeByTypeAndEntityId(UserFavoriteTypeEnum userFavoriteTypeEnum, Integer entityId);

    void newMoviePreview(MoviePreview moviePreview, Integer userId);

    Page<UserFavorite> selectPage(Page<UserFavorite> page, UserFavoriteVO userFavoriteVO);
}
