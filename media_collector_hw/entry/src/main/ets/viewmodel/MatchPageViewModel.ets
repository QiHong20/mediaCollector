import { HMRouterMgr } from '@hadss/hmrouter';
import _ from '@wolfx/lodash';
import { MatchListResponseVO, ScraperListResponseVO } from '../model/MatchPageData';
import { MovieService } from '../service/MovieService';
import { TvService } from '../service/TvService';
import { BaseDatasource } from '../utils/BaseDatasource';
import { HttpCancel } from '../utils/HttpUtil';
import { MatchPageParam } from '../view/match/MatchPage';


@Observed
export class MatchPageViewModel {
  entityId: number = 0;
  searchList: BaseDatasource<MatchListResponseVO> = new BaseDatasource();
  /**
   * 类型 1 电影  3 电视剧
   */
  type: number = 0;
  title: string = ''
  year: string = ''
  scraperList: Array<SelectOption> = []
  scraperIndex: number = -1;
  scraperName: string = ''
  oriScraperList: Array<ScraperListResponseVO> = []
  loading: boolean = false;
  scraperType: number = 0;
  page: number = 1;
  private httpCancel: HttpCancel = new HttpCancel()

  async init(matchPageParam: MatchPageParam) {
    this.entityId = matchPageParam.entityId
    this.type = matchPageParam.type
    this.title = matchPageParam.title

    //TODO 初始化来源
    switch (this.type) {
      case 1:
        this.oriScraperList = await MovieService.getInstance().matchScraperList({ httpCancel: this.httpCancel })
        break;
      case 3:
        this.oriScraperList = await TvService.getInstance().matchScraperList({ httpCancel: this.httpCancel })
        break;
    }

    this.scraperList = this.oriScraperList.map(v => {
      let data: SelectOption = { value: v.name }
      return data;
    })

    if (matchPageParam.scraperType) {
      this.scraperType = matchPageParam.scraperType
    } else {
      this.scraperType = this.oriScraperList[0].type
    }
    let index = this.oriScraperList.findIndex(v => {
      v.type === this.scraperType
    })

    if (index >= 0) {
      this.scraperName = this.oriScraperList[index].name
      this.scraperIndex = index
    }

    if (matchPageParam.list) {
      this.searchList.setData(matchPageParam.list)
    }
  }

  destroy() {
    this.httpCancel.cancel()
  }

  selectScraper(index: number) {
    this.scraperType = this.oriScraperList[index].type;
    this.scraperName = this.oriScraperList[index].name
    this.scraperIndex = index
  }

  async bind(item: MatchListResponseVO) {
    switch (this.type) {
      case 1:
        MovieService.getInstance().matchBind({
          id: this.entityId,
          scraperType: this.scraperType,
          matchId: item.matchId,
          attach: JSON.stringify(item)
        }, { httpCancel: this.httpCancel })
        break;
      case 3:
        TvService.getInstance().matchBind({
          id: this.entityId,
          scraperType: this.scraperType,
          matchId: item.matchId,
          attach: JSON.stringify(item)
        }, { httpCancel: this.httpCancel })
        break;
    }

    HMRouterMgr.pop({param:true})
  }

  async search() {
    this.loading = true;
    try {
      switch (this.type) {
        case 1:
          this.searchList.setData((await MovieService.getInstance()
            .matchList({
              title: this.title,
              scraperType: this.scraperType,
              page: this.page,
              date: this.year
            }, { httpCancel: this.httpCancel })).data.map(v => {
            return _.assign(new MatchListResponseVO(), v);
          }))
          break;
        case 3:
          this.searchList.setData((await TvService.getInstance()
            .matchList({
              title: this.title,
              scraperType: this.scraperType,
              page: this.page,
              date: this.year
            }, { httpCancel: this.httpCancel })).data.map(v => {
            return _.assign(new MatchListResponseVO(), v);
          }))
          break;
      }
    } finally {
      this.loading = false;
    }


  }
}