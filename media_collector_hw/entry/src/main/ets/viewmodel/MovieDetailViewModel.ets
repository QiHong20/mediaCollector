import _ from '@wolfx/lodash';
import { LogConstants } from '../common/LogConstants';
import { DownloadFileMapper } from '../db/mapper/DownloadFileMapper';
import { ActorListResponseVO } from '../model/ActorData';
import { MovieInfoResponseVO, MovieListResponseVO, MoviePreviewListResponseVO } from '../model/MovieData';
import { MovieService } from '../service/MovieService';
import { BaseDatasource } from '../utils/BaseDatasource';
import { logError, logInfo } from '../utils/LogUtils';
import { request } from '@kit.BasicServicesKit';
import { ResourceService } from '../service/ResourceService';
import { FileUtils } from '../utils/FileUtils';
import { DownloadFile } from '../db/entity/DownloadFile';
import { BaseDetailViewModel } from './base/BaseDetailViewModel';
import { HMRouterMgr } from '@hadss/hmrouter';
import { PageConstant } from '../constant/PageConstant';
import { PlayerParam } from '../view/video/VideoPlayerPage';
import { UserEntityService } from '../service/UserEntityService';


export interface CollectionEntityDataItem {
  name: string;
  entityList: BaseDatasource<MovieListResponseVO>;
}

export interface SameActorMovieData {
  name: string;
  actorId: number;
  entityList: BaseDatasource<MovieListResponseVO>;
}

@Observed
export class MovieDetailViewModel extends BaseDetailViewModel {
  type: string = 'movie';
  movieId: number = 0;
  data: MovieInfoResponseVO = new MovieInfoResponseVO()
  actorList: BaseDatasource<ActorListResponseVO> = new BaseDatasource();
  collectionEntityDataList: Array<CollectionEntityDataItem> = []
  sameActorMovieData?: SameActorMovieData
  relationMovieData?: BaseDatasource<MovieListResponseVO>
  sameNameMovieData?: BaseDatasource<MovieListResponseVO>
  userRate: number = 0
  actorAmount: number = 0
  previewList: Array<MoviePreviewListResponseVO> = [];
  interviewList: Array<MoviePreviewListResponseVO> = [];
  otherList: Array<MoviePreviewListResponseVO> = [];
  title: string = '';

  getId(): number {
    return this.movieId
  }

  async initHandle() {
    try {
      this.loading = true;
      this.data =

        await MovieService.getInstance()
          .info(this.movieId, {
            needInfo: true,
            needActor: true,
            needPreview: true,
            needRelation: true
          }, { httpCancel: this.httpCancel })
      logInfo(LogConstants.component, `movieInfoData is ${JSON.stringify(this.data)}`)

      this.title = this.data.title
      this.actorList.setData(this.data.actorShowList.map(v => {
        return _.assign(new ActorListResponseVO(), v);
      }))
      if (this.data.previewList) {
        this.previewList = this.data.previewList
      }
      if (this.data.interviewList) {
        this.interviewList = this.data.interviewList
      }
      if (this.data.otherList) {
        this.otherList = this.data.otherList
      }
      this.actorAmount = this.data.actorShowList.length

      for (let collectionsElement of this.data.sameCollectionMovieList) {
        let temp: CollectionEntityDataItem = { name: collectionsElement.name, entityList: new BaseDatasource() }
        temp.entityList.setData(collectionsElement.movieList.map(v => {
          return _.assign(new MovieListResponseVO(), v);
        }))
        this.collectionEntityDataList.push(temp)
      }
      if (this.data.moreActorMovieList.actorName &&
        this.data.moreActorMovieList.movieList.length > 0) {
        let temp: SameActorMovieData = { name: '', actorId: 0, entityList: new BaseDatasource() }
        temp.name = this.data.moreActorMovieList.actorName
        temp.actorId = this.data.moreActorMovieList.actorId
        temp.entityList.setData(this.data.moreActorMovieList.movieList.map(v => {
          return _.assign(new MovieListResponseVO(), v);
        }))
        this.sameActorMovieData = temp;
      }

      if (this.data.relationMovieList.length > 0) {
        this.relationMovieData = new BaseDatasource()
        this.relationMovieData.setData(this.data.relationMovieList.map(v => {
          return _.assign(new MovieListResponseVO(), v);
        }))
      }


      if (this.data.sameNameMovieList.length > 0) {
        this.sameNameMovieData = new BaseDatasource()
        this.sameNameMovieData.setData(this.data.sameNameMovieList.map(v => {
          return _.assign(new MovieListResponseVO(), v);
        }))
      }
      this.userRate = this.data.userRate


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

  async getDownloadFiles(): Promise<DownloadFile[]> {
    let downloadFiles: DownloadFile[] = await DownloadFileMapper.getInstance().selectByMovieId(this.movieId)
    logInfo(LogConstants.download,
      `check download movieId is ${this.movieId},downloadFiles is ${JSON.stringify(downloadFiles)}`)
    return downloadFiles;
  }

  async rate(value: number) {
    await UserEntityService.getInstance().rate({
      entityId: this.movieId,
      libraryId: this.data.libraryId,
      rate: value
    }, { httpCancel: this.httpCancel })
  }


  async downloadFileHandle(folder: string) {
    if (this.fileDownloadStatus !== -1) {
      return;
    }
    this.fileDownloadStatus = 1;
    let url = ResourceService.getInstance().getMovieDownloadUrl({ id: this.movieId })
    let videoFile = this.data.movieFiles.filter((v) => v.type === 0)[0]
    let fileName =
      `${this.data.title}${FileUtils.getSuffixName(videoFile.filePath)}`
    // 创建下载任务            添加监听，回写数据库，刷新通知进度
    let completeSavePath: string = folder + '/' + fileName;

    let task: request.agent.Task | null = await ResourceService.getInstance().download(
      this.context?.getHostContext()!,
      {
        url,
        // savePath: folder+'/xxx.mp4',
        completeSavePath,
        title: this.data.title,
        description: this.data.title,
        fileName,
        progress: async (taskId: string, progress: request.agent.Progress) => {
          this.onProgress(taskId, progress)
        },
        complete: async (taskId: string) => {
          this.onCompleted(taskId);

        },
        pause: async (taskId: string, progress: request.agent.Progress) => {

          this.onPause(taskId, progress)
        },
      }
    )
    if (!task) {
      //TODO 报错
      return;
    }

    // 入库
    let downloadFile: DownloadFile = new DownloadFile()
    downloadFile.taskId = task.tid
    downloadFile.fileName = fileName
    downloadFile.filePath = completeSavePath
    downloadFile.movieId = this.data.id
    downloadFile.movieFileId = videoFile.id
    downloadFile.libraryId = this.data.libraryId
    // downloadFile.type=this.movieDetailViewModel.movieInfoData.
    downloadFile.downloadTime = new Date().getTime()
    await DownloadFileMapper.getInstance().save(downloadFile)

    // 启动下载
    task.start()
  }

  protected initViewed(): number {
    return this.data.viewed
  }

  async play() {
    let param: PlayerParam = {
      movieFileId: this.data.movieFiles.filter(v => v.type === 0)[0].id,
      title: this.data.title
    }
    HMRouterMgr.push({
      pageUrl: PageConstant.VideoPlayerPage,
      param
    })
  }
}