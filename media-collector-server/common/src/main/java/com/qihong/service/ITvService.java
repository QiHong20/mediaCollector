package com.qihong.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.qihong.model.entity.Library;
import com.qihong.model.entity.MovieFile;
import com.qihong.model.entity.Tv;
import com.qihong.model.vo.TvUpdateRequestVO;
import com.qihong.model.vo.TvVO;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.util.List;

/**
 *
 */
public interface ITvService extends IService<Tv>, IComputeSimilarityService {
    @Transactional
    void markNeedAnalysisSimilarity(Integer tvId);

    /**
     * 新的电视剧
     */
    Tv newTv(Integer libraryId, File videoFile);

    MovieFile newTvFile(Integer libraryId, File file);

    void analysisMovieFile(Integer movieFileId);

    Tv getByFilePath(String absolutePath);

    String generateNfoText(Integer tvId);

    void removeOne(Integer tvId, Boolean clearMovieFile);

    void edit(TvUpdateRequestVO tvUpdateRequestVO);

    List<Tv> selectTvList(TvVO tvVO);

    Page<Tv> selectTvPage(Page<Tv> page, TvVO tvVO);

    void fileOrganize(Integer tvId);

    /**
     * 重新生成nfo文件
     */
    void reGenerateNfoFile(Integer tvId);

    Tv getAllById(Integer tvId);

    Tv getAllById(Integer tvId, Boolean useCache);


    void computeSimilarity(Integer libraryId);

    @Transactional
    void computeSimilarity(Library library, Tv compareATv);

    List<Tv> selectByLibraryId(Integer id);

    void collectTvFile(Integer tvId);

    ResponseEntity<byte[]> getPosterResponse(Integer tvId, Integer width, Double quality);

    ResponseEntity<byte[]> getBackgroundResponse(Integer tvId, Integer width, Double quality);

    @Transactional
    void clearCache(Integer movieId);

    void refreshRate(Integer tvId);

    List<String> getMpaaList(Integer libraryId);

    List<String> getYearList(Integer libraryId);

    List<String> getYearsList(Integer libraryId);

    void updateOneAndClearCache(Tv tv);

    Tv getByLibraryIdAndTitle(Integer libraryId, String title);
}
