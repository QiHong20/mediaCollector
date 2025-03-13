package com.qihong.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.qihong.common.task.executor.BaseTask;
import com.qihong.model.entity.Cartoon;
import com.qihong.model.entity.Library;
import com.qihong.model.enums.CartoonTypeEnum;
import com.qihong.model.enums.DownloadedEnum;
import com.qihong.model.vo.*;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.io.InputStream;
import java.util.List;
import java.util.Map;

public interface ICartoonService extends IService<Cartoon>, IComputeSimilarityService {


    @Transactional
    void removeByFilePath(String filePath);

    ResponseEntity<byte[]> getPosterResponse(Integer cartoonId, Integer width, Double quality);

    /**
     * @param uuid    资源id
     * @param width   宽度
     * @param quality 质量
     * @param original 是否原图
     * @param isCover 是否封面
     */
    ResponseEntity<byte[]> getPageByte(String uuid, Integer width, Double quality, Boolean original, Boolean isCover);

    File getPageFile(String uuid, Integer width, Double quality, Boolean isCover);

    Cartoon getAllById(Integer cartoonId);

    Cartoon getAllById(Integer cartoonId, Boolean useCache);

    Cartoon getByFilePath(String filePath);

    void removeOne(Integer cartoonId);


    void downloadCartoon(Integer cartoonId);

    @Transactional
    void setCartoonDownloaded(Integer cartoonId, DownloadedEnum downloadedEnum);

    void setCartoonDownloaded(Integer cartoonId);



    void newCartoon(Integer libraryId, File file);

    void newCartoonPage(Integer libraryId, File file);

    /**
     * 猜测漫画封面
     */
    void guessAndSetCartoonCover(Integer cartoonId);

    Page<Cartoon> selectCartoonPage(Page<Cartoon> page, CartoonVO cartoonVO);

    List<Cartoon> selectCartoonList(CartoonVO cartoonVO);

    void setCoverId(Integer cartoonId, Integer cartoonPageId);


    @Transactional
    void merge(List<Integer> cartoonIdList, String parentTitle);

    void copyCartoonProperty(List<Cartoon> source, Cartoon dest);

    @Transactional
    void copyCartoonProperty(Cartoon source, Cartoon dest);

    List<Cartoon> selectByParentId(Integer id);


    void organize(Integer id);

    void sortEpisode(List<EpisodeSortRequestVO> episodeSortRequest);

    void uploadBd(Integer cartoonId, BaseTask.ProgressHandler progressHandler);

    void edit(CartoonUpdateRequestVO cartoonUpdateRequestVO);


    void generateNfo(Integer cartoonId);

    void computeSimilarity(Integer libraryId);


    @Transactional
    void computeSimilarity(Library library, Map<Integer, List<String>> cartoonIdToFeatureList, Cartoon compareACartoon);

    List<Cartoon> selectByLibraryId(Integer libraryId);

    @Transactional
    void updateFromNfo(Integer id, Boolean isAppend);

    Cartoon getByLibraryIdAndTitleAndType(Integer libraryId, String title, CartoonTypeEnum typeEnum);

    void updateDownloaded(Integer cartoonId);

    Cartoon getByJmttIdAndLibraryId(Integer parseInt, Integer libraryId);

    Cartoon getByNHentaiIdAndLibraryId(Integer parseInt, Integer libraryId);

    /**
     * 标记需要数据分析
     *
     * @param cartoonId
     */
    void markNeedAnalysisSimilarity(Integer cartoonId);

    void updateOneAndClearCache(Cartoon cartoon);

    void uploadBd(Integer cartoonId);

    List<LibraryBaiduUploadCondition> getLibraryBaiduUploadCondition();

    long countByParentId(Integer parentId);

    void clearCache(Integer id);

    void batchRename(List<BatchRenameRequestVO.RenameEntityVO> data);

    void batchRenamePage(List<BatchRenameRequestVO.RenameEntityVO> data);

    Cartoon getByLibraryIdAndTitle(Integer libraryId, String title);

    InputStream getPdfInputStream(Integer cartoonId);

    Cartoon getByParentIdAndTitle(Integer parentId, String title);

    Cartoon getByParentIdAndEpisodeName(Integer parentId, String episodeName);
}
