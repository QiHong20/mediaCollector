package com.qihong.task;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.fasterxml.jackson.core.type.TypeReference;
import com.qihong.model.entity.CartoonPageHash;
import com.qihong.model.entity.CartoonPageSimilarity;
import com.qihong.model.entity.Library;
import com.qihong.model.enums.LibraryTypeEnum;
import com.qihong.service.ICartoonPageHashService;
import com.qihong.service.ICartoonPageSimilarityService;
import com.qihong.service.ILibraryService;
import com.qihong.utils.ImageUtils;
import com.qihong.utils.JsonUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * 计算相似度
 */
@Component
@Slf4j
@ConditionalOnProperty(value = "run.analysis", havingValue = "true")
public class CartoonPageSimilarityTask {


    @Autowired
    private ICartoonPageSimilarityService cartoonPageSimilarityService;

    @Autowired
    private ICartoonPageHashService cartoonPageHashService;

    @Autowired
    private ILibraryService libraryService;


    /**
     * 比对相似度
     * 每个图片比对id比自己小的所有图片 相同id不比对
     * 5张图片共 0+1+2+3+4 十次
     */
    @Scheduled(cron = "0/30 * 2-6 * * ?")
    public void cartoonPageSimilarity() {
        List<Library> libraryList = libraryService.selectByType(LibraryTypeEnum.CARTOON);

        for (Library library : libraryList) {
            if (!Objects.equals(library.getDataAnalyse(), 1)) {
                continue;
            }
            computeByLibrary(library.getId());
        }


    }

    private void computeByLibrary(Integer libraryId) {
        List<CartoonPageHash> cartoonPageHashList = cartoonPageHashService.list(new QueryWrapper<CartoonPageHash>()
                        .eq("analysed", 0)
                        .eq("library_id", libraryId)
//                .notExists("select id from cartoon_page_similarity where (cartoon_page_similarity.compare_a = cartoon_page_hash.id or cartoon_page_similarity.compare_b = cartoon_page_hash.id)")
                        .orderByAsc("id")
                        .last("limit 100")
        );

        for (CartoonPageHash compareA : cartoonPageHashList) {
            List<CartoonPageHash> needCompareIdList = cartoonPageHashService.list(new QueryWrapper<CartoonPageHash>()
                    .eq("library_id", compareA.getLibraryId())
                    .lt("id", compareA.getId()));
            List<CartoonPageSimilarity> list = new ArrayList<>();
            for (CartoonPageHash compareB : needCompareIdList) {
                CartoonPageSimilarity cartoonPageSimilarity = new CartoonPageSimilarity();
                cartoonPageSimilarity.setCompareA(compareA.getId());
                cartoonPageSimilarity.setCompareB(compareB.getId());
                double phSimilarity = ImageUtils.computeSimilarityByPh(compareA.getPerceptualHash(), compareB.getPerceptualHash());
                if (phSimilarity < 0.4d) {
                    continue;
                }
                List<Float> parseA = JsonUtils.parse(compareA.getHistogram(), new TypeReference<List<Float>>() {
                });
                List<Float> parseB = JsonUtils.parse(compareB.getHistogram(), new TypeReference<List<Float>>() {
                });

                double histogramSimilarity = ImageUtils.computeSimilarityByHistogram(toFloatArr(parseA), toFloatArr(parseB));
                if (histogramSimilarity < 0.3d) {
                    continue;
                }
                cartoonPageSimilarity.setSimilarity((phSimilarity + histogramSimilarity) / 2);
                cartoonPageSimilarity.setPhSimilarity(phSimilarity);
                cartoonPageSimilarity.setHistogramSimilarity(histogramSimilarity);
                list.add(cartoonPageSimilarity);
            }
            if (!CollectionUtils.isEmpty(list)) {

                cartoonPageSimilarityService.saveBatch(list);
            }
            compareA.setAnalysed(1);
            cartoonPageHashService.updateById(compareA);
        }
    }

    private float[] toFloatArr(List<Float> list) {
        float[] floats = new float[list.size()];
        int count = 0;
        for (Float aFloat : list) {
            floats[count++] = aFloat;
        }
        return floats;
    }


}
