package com.qihong.model.vo.search.tvdb;

import com.qihong.model.enums.TvScraperTypeEnum;
import com.qihong.model.vo.search.base.BaseTvSearchVo;
import com.qihong.service.api.tvdb.TvDbSearchResponseVO;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * @author qihong
 */
@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class TvdbTvSearchVo implements BaseTvSearchVo {

    private TvDbSearchResponseVO.TvdbSearchResultItem.Hits hits;

    public TvdbTvSearchVo(TvDbSearchResponseVO.TvdbSearchResultItem.Hits hits) {
        this.hits = hits;
    }

    @Override
    public String getSearchId() {
        return hits.getUrl();
    }

    @Override
    public String getYear() {
        return hits.getYear();
    }

    @Override
    public String getTitle() {
        String name = hits.getName();

        if (hits.getTranslations().getZho() != null) {
            return hits.getTranslations().getZho();
        }

        return name;
    }

    @Override
    public String getPosterUrl() {
        return hits.getPoster();
    }

    @Override
    public String getOverview() {
        String overview = hits.getOverview();

        if (hits.getOverviews().getZho() != null) {
            return hits.getOverviews().getZho();
        }
        return overview;
    }

    @Override
    public String getOutline() {
        return getOverview();
    }

    @Override
    public TvScraperTypeEnum getType() {
        return TvScraperTypeEnum.TVDB;
    }
}
