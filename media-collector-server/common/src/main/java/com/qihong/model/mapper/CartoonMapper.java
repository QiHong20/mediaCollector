package com.qihong.model.mapper;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.qihong.model.entity.Cartoon;
import com.qihong.model.vo.CartoonVO;
import com.qihong.model.vo.LibraryBaiduUploadCondition;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface CartoonMapper extends BaseMapper<Cartoon> {
    Page<Cartoon> selectCartoonList(Page<Cartoon> page, @Param("ew") QueryWrapper<Cartoon> wrapper, @Param("param") CartoonVO cartoonVO);

    List<Cartoon> selectCartoonList(@Param("ew") QueryWrapper<Cartoon> wrapper, @Param("param") CartoonVO cartoonVO);

    @Select("SELECT library_id,sum(IF( need_upload_bd = 0, file_size, 0 )) AS uploaded_size,sum( file_size ) AS total_size,count(IF( need_upload_bd = 0, 1, NULL )) AS uploaded_amount,count( 1 ) AS total_amount FROM cartoon where file_type=2 and file_path is not null GROUP BY library_id\n")
    List<LibraryBaiduUploadCondition> getLibraryBaiduUploadCondition();
}
