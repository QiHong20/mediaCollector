import { HMRouterMgr } from '@hadss/hmrouter';
import _ from '@wolfx/lodash';
import { LogConstants } from '../common/LogConstants';
import { PageConstant } from '../constant/PageConstant';
import { BaseEntityData } from '../model/BaseData';
import { CartoonListResponseVO } from '../model/CartoonData';
import { CollectionListResponseVO } from '../model/CollectionData';
import { MovieListResponseVO } from '../model/MovieData';
import { TvListResponseVO } from '../model/TvData';
import { CartoonService } from '../service/CartoonService';
import { CollectionService } from '../service/CollectionService';
import { MovieService } from '../service/MovieService';
import { ResourceService } from '../service/ResourceService';
import { TvService } from '../service/TvService';
import { UserEntityService } from '../service/UserEntityService';
import { BaseDatasource } from '../utils/BaseDatasource';
import { HttpCancel } from '../utils/HttpUtil';
import { logInfo } from '../utils/LogUtils';
import { CartoonListItem, CartoonViewVO } from '../view/cartoonViewer/CartoonViewerPage';
import { PlayerParam, PlayListItem } from '../view/video/VideoPlayerPage';
import { ListPageViewModel } from './base/ListPageViewModel';


@Observed
export class CollectionDetailViewModel extends ListPageViewModel {
  libraryType: number = 0;
  entityType: string = 'collection';
  datasource: BaseDatasource<BaseEntityData> = new BaseDatasource();
  collectionId: number = 0;
  data: CollectionListResponseVO = new CollectionListResponseVO()
  httpCancel: HttpCancel = new HttpCancel();
  userRate: number = 0

  async init() {
    this.loading = true;
    logInfo(LogConstants.component, `init collection detail`)
    //获取集合详情
    this.data =
      await CollectionService.getInstance()
        .info(this.collectionId, { httpCancel: this.httpCancel })
    this.libraryType = this.data.libraryType
    if (this.libraryType === 1) {
      this.entityType = "movie"
    } else if (this.libraryType === 2) {
      this.entityType = "cartoon"
    } else if (this.libraryType === 3) {
      this.entityType = "tv"
    }
    this.libraryId = this.data.libraryId
    this.userRate = this.data.userRate
    await this.initQueryMeta()
    await this.initData();
    animateTo({
      duration: 300,
      curve: Curve.EaseOut,
      playMode: PlayMode.Normal,
    }, () => {
      this.loading = false;
    })
  }


  async rate(value: number) {
    await UserEntityService.getInstance().rate({
      entityId: this.collectionId,
      libraryId: this.data.libraryId,
      type: 8,
      rate: value
    },{httpCancel:this.httpCancel})
  }

  async initDataHandle(): Promise<void> {
    if (this.libraryType === 1) {
      this.datasource.setData((await MovieService.getInstance().list({
        libraryId: this.libraryId,
        page: 1,
        pageSize: 99999999,
        orderType: this.selectSortOption.itemId,
        collectionId: this.collectionId,
        asc: this.selectSortOption.asc,
        queryProperty1: this.selectedProperty1.property,
        queryProperty2List: this.selectedProperty2,
        keyword: this.keyword
      },{httpCancel:this.httpCancel})).data.map(v => {
        return _.assign(new MovieListResponseVO(), v);
      }))
      this.total = this.datasource.totalCount()
    }

 else   if (this.libraryType === 2) {
      this.datasource.setData((await CartoonService.getInstance().list({
        libraryId: this.libraryId,
        page: 1,
        collectionId: this.collectionId,
        pageSize: 99999999,
        orderType: this.selectSortOption.itemId,
        asc: this.selectSortOption.asc,
        queryProperty1: this.selectedProperty1.property,

        keyword: this.keyword
      },{httpCancel:this.httpCancel})).data.map(v => {
        return _.assign(new CartoonListResponseVO(), v);
      }))
      this.total = this.datasource.totalCount()
    }
   else if (this.libraryType === 3) {
      this.datasource.setData((await TvService.getInstance().list({
        libraryId: this.libraryId,
        page: 1,
        collectionId: this.collectionId,
        pageSize: 99999999,
        orderType: this.selectSortOption.itemId,
        asc: this.selectSortOption.asc,
        queryProperty1: this.selectedProperty1.property,

        keyword: this.keyword
      },{httpCancel:this.httpCancel})).data.map(v => {
        return _.assign(new TvListResponseVO(), v);
      }))
      this.total = this.datasource.totalCount()
    }
  }

  play() {
    if (this.libraryType === 1) {
      this.entityType = "movie"
      let param: PlayerParam = {
        movieFileId: (this.datasource.data[0] as MovieListResponseVO).videoFileId,
        title: (this.datasource.data[0] as MovieListResponseVO).title,
        posterUrl:ResourceService.getInstance()
          .getMoviePosterUrl({
            id: (this.datasource.data[0] as MovieListResponseVO).id,
            width: 320,
            version:(this.datasource.data[0] as MovieListResponseVO).posterVersion
          }),
        playList: this.datasource.data.map(v => {
          let playItem: PlayListItem = {
            title: (v as MovieListResponseVO).title,
            movieFileId: (v as MovieListResponseVO).videoFileId,
            posterUrl:ResourceService.getInstance()
              .getMoviePosterUrl({
                id: (v as MovieListResponseVO).id,
                width: 320,
                version:(v as MovieListResponseVO).posterVersion
              }),
          }
          return playItem;
        })
      }
      HMRouterMgr.push({
        pageUrl: PageConstant.VideoPlayerPage,
        param
      })
    } else {
      this.entityType = "cartoon"
      let param: CartoonViewVO = {
        cartoonId: (this.datasource.data[0] as CartoonListResponseVO).id,
        title: (this.datasource.data[0] as CartoonListResponseVO).title,
        playList: this.datasource.data.map(v => {
          let playItem: CartoonListItem = {
            title: (v as CartoonListResponseVO).title,
            cartoonId: (v as CartoonListResponseVO).id,
          }
          return playItem;
        })
      }
      HMRouterMgr.push({
        pageUrl: PageConstant.CartoonViewerPage,
        param
      })
    }

  }
}