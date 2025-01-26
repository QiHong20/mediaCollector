package com.qihong.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.qihong.model.entity.CartoonPage;
import com.qihong.model.entity.MoviePreview;
import com.qihong.model.entity.UserFavorite;
import com.qihong.model.enums.UserFavoriteTypeEnum;
import com.qihong.model.mapper.UserFavoriteMapper;
import com.qihong.model.vo.UserFavoriteVO;
import com.qihong.service.IUserFavoriteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 *
 */
@Service
public class UserFavoriteServiceImpl extends ServiceImpl<UserFavoriteMapper, UserFavorite>
        implements IUserFavoriteService {

    @Autowired
    private IUserFavoriteService userFavoriteService;

    @Override
    public UserFavorite getByTypeAndUserIdAndEntityId(UserFavoriteTypeEnum typeEnum, Integer userId, Integer entityId) {

        return userFavoriteService.getOne(new QueryWrapper<UserFavorite>()
                .eq("type", typeEnum.getType())
                .eq("user_id", userId)
                .eq("entity_id", entityId)
        );
    }

    @Override
    public List<UserFavorite> selectByUserIdAndLibraryIdAndType(Integer userId, Integer libraryId, UserFavoriteTypeEnum typeEnum) {
        return userFavoriteService.list(new QueryWrapper<UserFavorite>()
                .eq("type", typeEnum.getType())
                .eq("user_id", userId)
                .eq("library_id", libraryId)
        );
    }

    @Override
    public void removeByTypeAndEntityId(UserFavoriteTypeEnum typeEnum, Integer entityId) {
        userFavoriteService.remove(new QueryWrapper<UserFavorite>()
                .eq("type", typeEnum.getType())
                .eq("entity_id", entityId)
        );
    }

    @Override
    public void newMoviePreview(MoviePreview moviePreview, Integer userId) {
        UserFavorite userFavorite = new UserFavorite();
        userFavorite.setUserId(userId);
        userFavorite.setType(UserFavoriteTypeEnum.PREVIEW.getType());
        userFavorite.setEntityId(moviePreview.getId());
        userFavoriteService.save(userFavorite);
    }

    @Override
    public Page<UserFavorite> selectPage(Page<UserFavorite> page, UserFavoriteVO userFavoriteVO) {
        QueryWrapper<UserFavorite> wrapper = new QueryWrapper<>();
        wrapper.eq(userFavoriteVO.getUserId() != null, "`user_favorite`.user_id", userFavoriteVO.getUserId());
        wrapper.eq(userFavoriteVO.getType() != null, "`user_favorite`.type", userFavoriteVO.getType());
        switch (userFavoriteVO.getTypeEnum()) {
            case PREVIEW ->
                    wrapper.eq(userFavoriteVO.getLibraryId() != null, "`movie_file`.library_id", userFavoriteVO.getLibraryId());
            case CARTOON_PAGE ->
                    wrapper.eq(userFavoriteVO.getLibraryId() != null, "`cartoon_page`.library_id", userFavoriteVO.getLibraryId());

        }

        return this.getBaseMapper().selectUserFavoriteList(page, wrapper, userFavoriteVO);

    }

    @Override
    @Transactional
    public UserFavorite newCartoonPage(CartoonPage cartoonPage, Integer userId) {
        UserFavorite userFavorite = new UserFavorite();
        userFavorite.setUserId(userId);
        userFavorite.setType(UserFavoriteTypeEnum.CARTOON_PAGE.getType());
        userFavorite.setLibraryId(cartoonPage.getLibraryId());
        userFavorite.setEntityId(cartoonPage.getId());

        userFavoriteService.save(userFavorite);
        return userFavorite;

    }
}




