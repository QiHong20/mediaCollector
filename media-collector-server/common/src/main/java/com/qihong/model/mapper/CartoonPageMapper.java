//package com.qihong.model.mapper;
//
//import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
//import com.baomidou.mybatisplus.core.mapper.BaseMapper;
//import com.qihong.model.vo.CartoonPageVO;
//import com.qihong.model.vo.LibraryBaiduUploadCondition;
//import org.apache.ibatis.annotations.Param;
//import org.apache.ibatis.annotations.Select;
//
//import java.util.Collection;
//import java.util.List;
//
//public interface CartoonPageMapper extends BaseMapper<CartoonPage> {
//    Integer insertBatchSomeColumn(Collection<CartoonPage> list);
//
//    List<CartoonPage> selectNotAnalyseHashList(@Param("ew") QueryWrapper<CartoonPage> wrapper);
//
//    @Select("select sum(file_size) from cartoon_page where library_id = #{libraryId}")
//    long getSumFileSizeByLibraryId(@Param("libraryId") Integer id);
//
//
//    @Select("SELECT library_id,sum(IF( need_upload_bd = 0, file_size, 0 )) AS uploaded_size,sum( file_size ) AS total_size,count(IF( need_upload_bd = 0, 1, NULL )) AS uploaded_amount,count( 1 ) AS total_amount FROM cartoon_page where file_path is not null GROUP BY library_id")
//    List<LibraryBaiduUploadCondition> getLibraryBaiduUploadCondition();
//
//    List<CartoonPage> selectCartoonPageList(@Param("ew") QueryWrapper<CartoonPage> queryWrapper,@Param("param") CartoonPageVO cartoonPageVO);
//}
