import { HMRouterMgr } from '@hadss/hmrouter';
import _ from '@wolfx/lodash';
import { PageConstant } from '../constant/PageConstant';
import { ActorListResponseVO } from '../model/ActorData';
import { MoviePreviewListResponseVO } from '../model/MovieData';
import { TvEpisodeInfoResponseVO } from '../model/TvData';
import { TvEpisodeService } from '../service/TvEpisodeService';
import { UserEntityService } from '../service/UserEntityService';
import { BaseDatasource } from '../utils/BaseDatasource';
import { PlayerParam, PlayListItem } from '../view/video/VideoPlayerPage';
import { BaseDetailViewModel } from './base/BaseDetailViewModel';


@Observed
export class TvEpisodeDetailViewModel extends BaseDetailViewModel {
  type: string = 'tvEpisode';

  protected downloadFileHandle(): void {
    throw new Error('Method not implemented.');
  }

  getId(): number {
    return this.tvEpisodeId
  }

  tvEpisodeId: number = 0;
  data: TvEpisodeInfoResponseVO = new TvEpisodeInfoResponseVO()
  actorList: BaseDatasource<ActorListResponseVO> = new BaseDatasource();
  userRate: number = 0
  actorAmount: number = 0
  previewList: Array<MoviePreviewListResponseVO> = [];
  episodesAmount: number = 0

  async initHandle() {
    this.loading = true
    try {
      this.data =

        await TvEpisodeService.getInstance()
          .info(this.tvEpisodeId, { needInfo: true, needActor: true, needPreview: true },
            { httpCancel: this.httpCancel })

      this.actorList.setData(this.data.actorShowList.map(v => {
        return _.assign(new ActorListResponseVO(), v);
      }))
      this.actorAmount = this.data.actorShowList.length
      this.previewList = this.data.previewList
      this.userRate = this.data.userRate
      this.episodesAmount = this.data.episodes.length
    } finally {
      this.loading = false;
    }
  }

  async rate(value: number) {
    await UserEntityService.getInstance().rate({
      entityId: this.tvEpisodeId,
      libraryId: this.data.libraryId,
      type: 5,
      rate: value
    },{httpCancel:this.httpCancel})
  }
  protected initViewed(): number {
    return this.data.viewed
  }

  async play() {
    let param: PlayerParam = {
      title: this.data.title,
      movieFileId: this.data.videoFileId,
      playList: this.data.episodes.map(v => {
        let lastInfo: PlayListItem = {
          title: `第${v.number}话 ${v.title}`,
          movieFileId: v.videoFileId
        }
        return lastInfo;
      })
    }
    HMRouterMgr.push({
      pageUrl: PageConstant.VideoPlayerPage,
      param
    })
  }
}