import { HMRouterMgr } from '@hadss/hmrouter';
import _ from '@wolfx/lodash';
import { PageConstant } from '../constant/PageConstant';
import { ActorListResponseVO } from '../model/ActorData';
import { TvInfoResponseVO, TvListResponseVO } from '../model/TvData';
import { ResourceService } from '../service/ResourceService';
import { TvService } from '../service/TvService';
import { UserEntityService } from '../service/UserEntityService';
import { BaseDatasource } from '../utils/BaseDatasource';
import { PlayerParam, PlayListItem } from '../view/video/VideoPlayerPage';
import { BaseDetailViewModel } from './base/BaseDetailViewModel';

export interface CollectionEntityDataItem {
  name: string;
  entityList: BaseDatasource<TvListResponseVO>;
}

export interface SameActorTvData {
  name: string;
  actorId: number;
  entityList: BaseDatasource<TvListResponseVO>;
}

@Observed
export class TvDetailViewModel extends BaseDetailViewModel {


  type: string = 'tv';
  tvId: number = 0;
  data: TvInfoResponseVO = new TvInfoResponseVO()
  actorList: BaseDatasource<ActorListResponseVO> = new BaseDatasource();
  collectionEntityDataList: Array<CollectionEntityDataItem> = []
  sameActorTvData?: SameActorTvData
  relationTvData?: BaseDatasource<TvListResponseVO>
  sameNameTvData?: BaseDatasource<TvListResponseVO>
  userRate: number = 0
  actorAmount: number = 0

  getId(): number {
    return this.tvId
  }

  async initHandle() {
    this.loading=true
    this.data =

      await TvService.getInstance()
        .info(this.tvId, {
          needInfo: true,
          needActor: true,
          needPreview: true,
          needRelation: true
        }, { httpCancel: this.httpCancel })

    this.actorList.setData(this.data.actorShowList.map(v => {
      return _.assign(new ActorListResponseVO(), v);
    }))
    this.actorAmount = this.data.actorShowList.length


    if (this.data.relationList.length > 0) {
      this.relationTvData = new BaseDatasource()
      this.relationTvData.setData(this.data.relationList.map(v => {
        return _.assign(new TvListResponseVO(), v);
      }))
    }
    if (this.data.sameNameList.length > 0) {
      this.sameNameTvData = new BaseDatasource()
      this.sameNameTvData.setData(this.data.sameNameList.map(v => {
        return _.assign(new TvListResponseVO(), v);
      }))
    }
    this.userRate = this.data.userRate

    this.loading = false;
  }

  protected downloadFileHandle(): void {
    throw new Error('Method not implemented.');
  }

  protected initViewed(): number {
    return this.data.viewed
  }

  async rate(value: number) {
    await UserEntityService.getInstance().rate({
      entityId: this.tvId,
      libraryId: this.data.libraryId,
      type: 3,
      rate: value
    },{httpCancel:this.httpCancel})
  }
  async play() {
    let lastInfo = await TvService.getInstance()
      .lastPlayInfo(this.tvId,
        { httpCancel: this.httpCancel })

    let param:PlayerParam={
      title: this.data.title,
      movieFileId: lastInfo.movieFileId,
      posterUrl:ResourceService.getInstance()
        .getTvPosterUrl({
          id: this.data.id,
          width: 320,
          version:this.data.posterVersion
        }),
      playList: lastInfo.episodes.map(v => {
        let playListItem: PlayListItem = {
          title: `第${v.number}话 ${v.title}`,
          movieFileId: v.videoFileId,
          posterUrl: ResourceService.getInstance()
            .getTvEpisodePosterUrl({
              id: v.id,
              width: 320,
              version:this.data.posterVersion
            })
        }
        return playListItem;
      })
    }
    HMRouterMgr.push({
      pageUrl: PageConstant.VideoPlayerPage,
      param
    })
  }
}