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
import request from '@ohos.request';
import { DownloadFileMapper } from '../db/mapper/DownloadFileMapper';
import { logInfo } from '../utils/LogUtils';
import { DownloadFile } from '../db/entity/DownloadFile';
import { LogConstants } from '../common/LogConstants';
import { FileUtils } from '../utils/FileUtils';
import { ResourceService } from '../service/ResourceService';
import { ToastUtil } from '@pura/harmony-utils';
import { fileIo as fs, fileUri } from '@kit.CoreFileKit';


@Observed
export class TvEpisodeDetailViewModel extends BaseDetailViewModel {
  type: string = 'tvEpisode';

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
    }, { httpCancel: this.httpCancel })
  }

  protected initViewed(): number {
    return this.data.viewed
  }

  async play() {
    let param: PlayerParam = {
      title: this.data.title,
      movieFileId: this.data.videoFileId,
      posterUrl:ResourceService.getInstance()
        .getTvEpisodePosterUrl({
          id: this.data.id,
          width: 320,
          version:this.data.posterVersion
        }),
      playList: this.data.episodes.map(v => {
        let lastInfo: PlayListItem = {
          title: `第${v.number}话 ${v.title}`,
          movieFileId: v.videoFileId,
          posterUrl:ResourceService.getInstance()
            .getTvEpisodePosterUrl({
              id: v.id,
              width: 320,
              version:v.posterVersion
            }),
        }
        return lastInfo;
      })
    }
    HMRouterMgr.push({
      pageUrl: PageConstant.VideoPlayerPage,
      param
    })
  }

  async getDownloadFiles(): Promise<DownloadFile[]> {
    let downloadFiles: DownloadFile[] = await DownloadFileMapper.getInstance().selectByTvEpisodeId(this.data.id)
    logInfo(LogConstants.download,
      `check download tvEpisodeId is ${this.data.id},downloadFiles is ${JSON.stringify(downloadFiles)}`)
    return downloadFiles;
  }

  async downloadFileHandle(folder: string) {
    if (this.fileDownloadStatus !== -1) {
      return;
    }
    this.fileDownloadStatus = 1;

    let videoList = this.data.movieFiles.filter(v => v.type === 0);
    if (videoList.length === 0) {
      ToastUtil.showShort("暂未收录该资源")
      logInfo(LogConstants.download, "暂未收录该资源")
      return;
    }
    let url = ResourceService.getInstance().getTvEpisodeDownloadUrl({ id: videoList[0].id })
    let videoFile = videoList[0]
    let fileName =
      `${this.data.title}${FileUtils.getSuffixName(videoFile.filePath)}`
    // 创建下载任务            添加监听，回写数据库，刷新通知进度
    let completeSavePath: string =
      `${folder}/${this.data.tvInfo.title}/第${this.data.tvSeasonInfo.number}季/${fileName}`;
    const parentFile1 = new fileUri.FileUri(`${folder}/${this.data.tvInfo.title}`).path;
    if(!fs.accessSync(parentFile1,fs.AccessModeType.EXIST)){
    logInfo(LogConstants.download, `创建父级文件夹:${parentFile1}`)
    fs.mkdirSync(parentFile1)
    }
    const parentFile2 = new fileUri.FileUri(`${folder}/${this.data.tvInfo.title}/第${this.data.tvSeasonInfo.number}季`).path;
    if(!fs.accessSync(parentFile2,fs.AccessModeType.EXIST)){
      logInfo(LogConstants.download, `创建父级文件夹:${parentFile2}`)
      fs.mkdirSync(parentFile2)
    }

    let task: request.agent.Task | null = await ResourceService.getInstance().download(
      this.context?.getHostContext()!,
      {
        url,
        // savePath: folder+'/xxx.mp4',
        completeSavePath,
        title: this.data.title,
        description: this.data.title,
        fileName,
      }
    )
    if (!task) {
      //TODO 报错
      return;
    }
    this.setDownloadListener( task)
    // 入库
    let downloadFile: DownloadFile = new DownloadFile()
    downloadFile.taskId = task.tid
    downloadFile.fileName = fileName
    downloadFile.filePath = completeSavePath
    downloadFile.tvEpisodeId = this.data.id
    downloadFile.tvId = this.data.tvInfo.id
    downloadFile.tvSeasonId = this.data.tvSeasonInfo.id
    downloadFile.movieFileId = videoFile.id
    downloadFile.libraryId = this.data.libraryId
    // downloadFile.type=this.movieDetailViewModel.movieInfoData.
    downloadFile.downloadTime = new Date().getTime()
    await DownloadFileMapper.getInstance().save(downloadFile)

    // 启动下载
    task.start()
  }
}