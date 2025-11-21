import _ from '@wolfx/lodash';
import { LogConstants } from '../common/LogConstants';
import { ActorInfoResponseVO } from '../model/ActorData';
import { MovieListResponseVO } from '../model/MovieData';
import { BaseDatasource } from '../utils/BaseDatasource';
import { logError } from '../utils/LogUtils';
import { BaseDetailViewModel } from './base/BaseDetailViewModel';
import { TvListResponseVO } from '../model/TvData';
import { ActorService } from '../service/ActorService';
import { UserEntityService } from '../service/UserEntityService';
import { PlayerParam, PlayListItem } from '../view/video/VideoPlayerPage';
import { HMRouterMgr } from '@hadss/hmrouter';
import { PageConstant } from '../constant/PageConstant';
import { ResourceService } from '../service/ResourceService';


@Observed
export class ActorDetailViewModel extends BaseDetailViewModel {
  type: string = 'actor';
  data: ActorInfoResponseVO = new ActorInfoResponseVO()
  actorId: number = 0;
  movieListCount: number = 0;
  userRate: number = 0
  tvListCount: number = 0;
  selectedIndex: number = 0;
  movieList: BaseDatasource<MovieListResponseVO> = new BaseDatasource();
  tvList: BaseDatasource<TvListResponseVO> = new BaseDatasource();
  isRefreshScraper: boolean = false;
  refreshRotateAngle: number = 0;

  getId(): number {
    return this.actorId
  }

  refreshScraper(uiContext: UIContext) {
    this.isRefreshScraper = true;
    ActorService.getInstance().refresh(this.actorId, { httpCancel: this.httpCancel })
    this.refreshScraperAnimation(uiContext)
  }

  refreshScraperAnimation(uiContext: UIContext) {
    uiContext.keyframeAnimateTo({
      iterations: 1,
      // delay: 150,
      onFinish: () => {
        if (this.isRefreshScraper) {
          this.refreshScraperAnimation(uiContext)
        } else {
          this.refreshRotateAngle = 0
        }
      }
    }, [
      {
        duration: 400,
        event: () => {
          this.refreshRotateAngle += 360
        }
      }
    ]);
  }

  async initHandle() {
    this.loading = true;
    this.isRefreshScraper = false;
    try {
      let res =
        await ActorService.getInstance()
          .info(this.actorId, { httpCancel: this.httpCancel })
      this.data = _.assign(new ActorInfoResponseVO, res)
      this.movieList.setData(this.data.movieList.map(v => {
        return _.assign(new MovieListResponseVO(), v)
      }))
      this.movieListCount = this.data.movieList.length
      this.tvList.setData(this.data.tvList.map(v => {
        return _.assign(new TvListResponseVO(), v)
      }))
      this.tvListCount = this.data.tvList.length

      animateTo({
        duration: 300,
        curve: Curve.EaseOut,
        playMode: PlayMode.Normal,
      }, () => {
        this.loading = false;
      })

    } catch (e) {
      logError(LogConstants.component, `error is ${e}`)

    }


  }

  async rate(value: number) {
    await UserEntityService.getInstance().rate({
      entityId: this.data!.id,
      rate: value,
      type: 9
    }, { httpCancel: this.httpCancel })
  }

  play() {
    //生成播放信息

    let param: PlayerParam = {
      movieFileId: (this.movieList.data[0] as MovieListResponseVO).videoFileId,
      title: (this.movieList.data[0] as MovieListResponseVO).title,
      posterUrl: ResourceService.getInstance()
        .getMoviePosterUrl({
          id: (this.movieList.data[0] as MovieListResponseVO).id,
          width: 320,
          version: (this.movieList.data[0] as MovieListResponseVO).posterVersion
        }),
      playList: this.movieList.data.map(v => {
        let playItem: PlayListItem = {
          title: (v as MovieListResponseVO).title,
          movieFileId: (v as MovieListResponseVO).videoFileId,
          posterUrl: ResourceService.getInstance()
            .getMoviePosterUrl({
              id: (v as MovieListResponseVO).id,
              width: 320,
              version: (v as MovieListResponseVO).posterVersion
            }),
        }
        return playItem;
      })
    }
    HMRouterMgr.push({
      pageUrl: PageConstant.VideoPlayerPage,
      param
    })
  }


  protected downloadFileHandle(): void {
    throw new Error('Method not implemented.');
  }

  protected initViewed(): number {
    return 0;
  }
}