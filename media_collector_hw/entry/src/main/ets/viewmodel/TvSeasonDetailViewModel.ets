import { HMRouterMgr } from '@hadss/hmrouter';
import _ from '@wolfx/lodash';
import { PageConstant } from '../constant/PageConstant';
import { ActorListResponseVO } from '../model/ActorData';
import { TvEpisodeSimpleInfoResponseVO, TvSeasonInfoResponseVO } from '../model/TvData';
import { ResourceService } from '../service/ResourceService';
import { TvSeasonService } from '../service/TvSeasonService';
import { UserEntityService } from '../service/UserEntityService';
import { BaseDatasource } from '../utils/BaseDatasource';
import { PlayerParam, PlayListItem } from '../view/video/VideoPlayerPage';
import { BaseDetailViewModel } from './base/BaseDetailViewModel';


@Observed
export class TvSeasonDetailViewModel extends BaseDetailViewModel {

  type: string = 'tvSeason';

  protected downloadFileHandle(): void {
    throw new Error('Method not implemented.');
  }

  getId(): number {
    return this.tvSeasonId
  }

  tvSeasonId: number = 0;
  data: TvSeasonInfoResponseVO = new TvSeasonInfoResponseVO()
  actorList: BaseDatasource<ActorListResponseVO> = new BaseDatasource();
  userRate: number = 0
  actorAmount: number = 0
  episodesAmount: number = 0
  episodesData?: BaseDatasource<TvEpisodeSimpleInfoResponseVO> = new BaseDatasource()

  async initHandle() {
    this.loading = true;
    try {
      this.data =

        await TvSeasonService.getInstance()
          .info(this.tvSeasonId, { needInfo: true, needActor: true }, { httpCancel: this.httpCancel })

      this.actorList.setData(this.data.actorShowList.map(v => {
        return _.assign(new ActorListResponseVO(), v);
      }))
      this.actorAmount = this.data.actorShowList.length
      this.userRate = this.data.userRate
      this.episodesAmount = this.data.episodes.length
      this.episodesData?.setData(this.data.episodes.map(v => {
        return _.assign(new TvEpisodeSimpleInfoResponseVO(), v);
      }))
    } finally {
      this.loading = false
    }
  }

  protected initViewed(): number {
    return this.data.viewed
  }

  async rate(value: number) {
    await UserEntityService.getInstance().rate({
      entityId: this.tvSeasonId,
      libraryId: this.data.libraryId,
      type: 4,
      rate: value
    },{httpCancel:this.httpCancel})
  }
  async play() {

    // let lastInfo = await TvSeasonService.getInstance()
    //   .lastPlayInfo(this.tvSeasonId,
    //     { httpCancel: this.httpCancel })
    let param: PlayerParam = {
      tvSeasonId: this.tvSeasonId,
      title: this.data.title,
      posterUrl:ResourceService.getInstance()
        .getTvSeasonPosterUrl({
          id: this.data.id,
          width: 320,
          version:this.data.posterVersion
        }),
      playList: this.data.episodes.map(v => {
        let playListItem: PlayListItem = {
          title: `第${v.number}话 ${v.title}`,
          movieFileId: v.videoFileId,
          posterUrl:ResourceService.getInstance()
            .getTvSeasonPosterUrl({
              id: v.id,
              width: 320,
              version:v.posterVersion
            }),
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