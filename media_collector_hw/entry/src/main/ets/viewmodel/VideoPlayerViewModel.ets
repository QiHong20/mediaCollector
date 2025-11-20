import { display, window } from '@kit.ArkUI';
import { LogConstants } from '../common/LogConstants';
import { logDebug, logError, logInfo } from '../utils/LogUtils';
import { WindowUtils } from '../utils/WindowUtils';
import { DownloadFileMapper } from '../db/mapper/DownloadFileMapper';
import { getHost, HttpCancel } from '../utils/HttpUtil';
import { PlayerParam, PlayListItem } from '../view/video/VideoPlayerPage';
import { ClickUtil } from '@pura/harmony-utils';
import { MovieFileService } from '../service/MovieFileService';
import { MovieFileLastPlayInfoResponseVO, MovieFileShowVO, MovieFileSubtitleVO } from '../model/MovieData';
import { MovieService } from '../service/MovieService';
import { TvService } from '../service/TvService';
import { BaseDatasource } from '../utils/BaseDatasource';
import { DialogController } from '../utils/DialogUtils';
import { UserEntityService } from '../service/UserEntityService';
import { TvEpisodeService } from '../service/TvEpisodeService';
import { TvSeasonService } from '../service/TvSeasonService';
import { TvLastPlayInfoResponseVO } from '../model/TvData';
import { fileIo as fs } from '@kit.CoreFileKit';
import { SubtitleShower } from '../utils/SubtitleShower';
import _ from '@wolfx/lodash';
import { AvPlayerController } from '../controller/AvPlayerController';
import { PlayerBaseController, PlayerEvent, VideoData } from '../controller/PlayerBaseController';
import { FfmpegPlayerController } from '../controller/FfmpegPlayerController';
import { AVCastPickerState } from '@ohos.multimedia.avCastPickerParam';
import { common } from '@kit.AbilityKit';
import { avSession } from '@kit.AVSessionKit';
import VideoSessionController, { OutputDeviceChangeData, SessionEvent } from '../controller/VideoSessionController';
import { ResourceService } from '../service/ResourceService';
import { VideoCastController } from '../controller/VideoCastController';

/**
 * 播放页面视图模型
 */
@Observed
export class VideoPlayerViewModel {
  nextDialogController?: DialogController;
  nextInterval: number = -1;
  // this.xComponentHeight = ""
  nextRestSeconds: number = 5
  /**
   * 进度条 百分比
   */
  progress: number = 0;
  title: string = ''
  /**
   * 海报图片
   */
  posterUrl: string = '';
  willSeekProgress: number = 0
  playListInitIndex: number = 0
  versionListInitIndex: number = 0
  willSeekTime: number = 0
  willPreviewTime: number = 0
  isSeek: boolean = false;
  showControl: boolean = false;
  isDebug: boolean = false;
  //毫秒
  currentTime: number = 0;
  /**
   * 影片视频对象
   */
  movieFileId: number = 0;
  movieId: number = 0;
  subtitleId?: number;
  /**
   * 是否在播放
   */
  playing: boolean = false;
  xComponentWidth: number | string = "100%";
  xComponentHeight: number | string = "100%";
  // xComponentWidth: number=614.4
  // xComponentHeight: number =345.6
  screenWidth: number = 0;
  screenHeight: number = 0;
  videoWidth: number = 10;
  videoHeight: number = 10;
  //毫秒
  duration: number = 0;
  libraryId?: number
  url?: string;
  httpCancel: HttpCancel = new HttpCancel()
  // videoController?: VideoController
  videoControllerPlaying: boolean = false;
  playListOrigin?: Array<PlayListItem>
  playList: BaseDatasource<PlayListItem> = new BaseDatasource();
  subtitleList: BaseDatasource<MovieFileSubtitleVO> = new BaseDatasource();
  //1 表示video 2 表示ffmpeg 3 avPlayer
  videoEngineType = -1;
  //下一部状态 0 隐藏 1 可见 2 禁用
  nextBtnStatus: number = 0;
  //上一部状态 0 隐藏 1 可见 2 禁用
  preBtnStatus: number = 0;
  //版本文件数量
  versionMovieFileLength: number = 0;
  nextVideo?: PlayListItem;
  lock: boolean = false;
  onComplete: () => void = () => {
  };
  movieFileOrigin: Array<MovieFileShowVO> = []
  //文件-版本
  versionMovieFileList: BaseDatasource<MovieFileShowVO> = new BaseDatasource();
  subtitleShower: SubtitleShower = new SubtitleShower();
  subtitleDialogController?: DialogController;
  subtitleLine: string = "";
  videoPlayerXComponentController: XComponentController = new XComponentController();
  videoPlayerSurfaceId: string = '';
  playerController?: PlayerBaseController;
  lastPlayerController?: PlayerBaseController;
  isShowAVPlayerController: boolean = false;
  avPlayerControllerTimeID: number = 0;
  // 监听播放器状态
  listenPlayerStateHandle: (status: PlayerEvent, extra?: Object) => void = (status: PlayerEvent, extra?: Object) => {
    logInfo(LogConstants.player,
      ` videoPlayerVideoModel default player event handle ${JSON.stringify(status)} extra: ${JSON.stringify(extra)}`)
  };
  listenSessionEvent = async (sessionEvent: SessionEvent, extra?: object | number) => {
    logInfo(LogConstants.player, `sessionEvent ${JSON.stringify(sessionEvent)} data: ${JSON.stringify(extra)}`);
    this.handleSessionEvent(sessionEvent, extra)
  }

  async init(playerParam: PlayerParam) {
    logInfo(LogConstants.player, `init param is ${JSON.stringify(playerParam)}`)
    // 重置
    await this.initDefaultConfig()
    await this.releasePlayer()

    this.title = playerParam.title ?? ""
    this.posterUrl = playerParam.posterUrl
    this.playListOrigin = playerParam.playList
    if (playerParam.playList) {
      this.playList.setData(playerParam.playList)
    }

    // WindowUtils.startCustomWindowBrightness()
    // 初始化视频信息
    await this.initVideoInfo(playerParam)
    // 设置横屏
    this.setOrientation(window.Orientation.AUTO_ROTATION_LANDSCAPE)
    // 刷新按钮状态 是否显示上一集下一集
    this.refreshBtnStatus()
    // 检测获取视频文件地址
    this.checkVideoFileUrl()
    // 初始化播放器尺寸
    this.initPlayerSize()

    //选择播放器引擎，然后引擎初始化后会会执行 initVideoPlayer 方法
    this.videoEngineType = 3
    logInfo(LogConstants.player, `初始化完成 video url is ${this.url} time is ${this.currentTime}`)

  }

  /**
   * 初始化播放器
   * @param videoEngineType 1 video 2 ffmpeg 3 avPlayer
   * @param extra
   */
  async initVideoPlayer(extra?: object) {


    if (this.videoEngineType === 1) {
      // this.videoController = new VideoController()
    } else if (this.videoEngineType === 2) {
      this._initFfmpegDelayPlay(extra! as object);
    } else if (this.videoEngineType === 3) {
      this._initAvPlayer();
    }
  }


  avCastStateChange(state: AVCastPickerState) {
    if (state === AVCastPickerState.STATE_APPEARING) {
      this.isShowAVPlayerController = true;
      clearTimeout(this.avPlayerControllerTimeID);
    } else {
      this.avPlayerControllerTimeID = setTimeout(() => {
        this.isShowAVPlayerController = false;
      }, 2000)
    }
  }


  /**
   * 初始化ffmpeg播放器
   */
  private async initDefaultConfig() {

    // await this.release()
    this.playListInitIndex = 0;
    this.versionListInitIndex = 0;
    this.versionMovieFileLength = 0;
    this.subtitleId = undefined
    this.playListOrigin = undefined
    this.nextBtnStatus = 0;
    this.preBtnStatus = 0;
    this.duration = 0;
    this.isSeek = false;
    this.willSeekProgress = 0;

    this.willSeekTime = 0;
    this.willPreviewTime = 0;
    this.currentTime = 0;
    this.videoWidth = 0;
    this.videoHeight = 0;
    this.playList.setData([])
    // 隐藏状态栏
    WindowUtils.hideStatus()
  }

  async checkVideoFileUrl() {
    // 判断地址，已经下载则使用本地资源
    let downloadFile = await DownloadFileMapper.getInstance().getByMovieFileId(this.movieFileId)
    logInfo(LogConstants.player, `检测文件是否已下载 downloadFile:${JSON.stringify(downloadFile)}`)

    if (downloadFile != null && downloadFile.status === 2) {


      try {
        // let file = fs.openSync(WindowUtils.context.cacheDir+"/"+downloadFile.filePath, fs.OpenMode.READ_ONLY);
        // let file = fs.openSync(WindowUtils.context.filesDir+"/"+downloadFile.fileName, fs.OpenMode.READ_ONLY);
        let file = fs.openSync(downloadFile.filePath, fs.OpenMode.READ_ONLY);
        let res = fs.statSync(file.fd);
        logInfo(LogConstants.player, `res:${JSON.stringify(res)}`)
        fs.closeSync(file.fd)
        this.url = file.path
        logInfo(LogConstants.player, `已下载，播放本地文件:${this.url}`)
      } catch (e) {
        logError(LogConstants.player, `error is ${JSON.stringify(e)}`)
        this.url = `${getHost()}/movie/stream/play/${this.movieFileId}.mkv?token=${AppStorage.get("token") as string}`
      }
    } else {
      this.url = `${getHost()}/movie/stream/play/${this.movieFileId}.mkv?token=${AppStorage.get("token") as string}`
    }

  }

  async initVideoInfo(playerParam: PlayerParam) {
    let lastPlayInfo: MovieFileLastPlayInfoResponseVO;
    if (playerParam.movieFileId) {
      this.movieFileId = playerParam.movieFileId
      //获取信息
      lastPlayInfo =
        await MovieFileService.getInstance().lastPlayInfo(this.movieFileId, { httpCancel: this.httpCancel })
    } else if (playerParam.movieId) {
      lastPlayInfo =
        await MovieService.getInstance().lastPlayInfo(playerParam.movieId, { httpCancel: this.httpCancel })
      this.movieFileId = lastPlayInfo.movieFileId
      this.movieId = playerParam.movieId
    } else if (playerParam.tvId) {
      lastPlayInfo =
        await TvService.getInstance().lastPlayInfo(playerParam.tvId, { httpCancel: this.httpCancel })
      this.movieFileId = lastPlayInfo.movieFileId
      if (!this.playListOrigin) {
        this.playListOrigin = (lastPlayInfo as TvLastPlayInfoResponseVO).episodes.map(v => {
          let playListItem: PlayListItem = {
            title: `第${v.number}话 ${v.title}`,
            movieFileId: v.videoFileId,
            posterUrl: ResourceService.getInstance()
              .getTvEpisodePosterUrl({
                id: v.id,
                width: 320,
                version: v.posterVersion
              }),
          }
          return playListItem;
        })
        if (this.playListOrigin && this.playListOrigin.length > 0) {
          this.playList.setData(this.playListOrigin)
        }
      }
    } else if (playerParam.tvSeasonId) {
      lastPlayInfo =
        await TvSeasonService.getInstance().lastPlayInfo(playerParam.tvSeasonId, { httpCancel: this.httpCancel })
      this.movieFileId = lastPlayInfo.movieFileId
      if (!this.playListOrigin) {
        this.playListOrigin = (lastPlayInfo as TvLastPlayInfoResponseVO).episodes.map(v => {
          let playListItem: PlayListItem = {
            title: `第${v.number}话 ${v.title}`,
            movieFileId: v.videoFileId,
            posterUrl: ResourceService.getInstance()
              .getTvSeasonPosterUrl({
                id: v.id,
                width: 320,
                version: v.posterVersion
              }),
          }
          return playListItem;
        })
        if (this.playListOrigin && this.playListOrigin.length > 0) {
          this.playList.setData(this.playListOrigin)
        }
      }
    } else if (playerParam.tvEpisodeId) {
      lastPlayInfo =
        await TvEpisodeService.getInstance().lastPlayInfo(playerParam.tvEpisodeId, { httpCancel: this.httpCancel })
      this.movieFileId = lastPlayInfo.movieFileId
      if (!this.playListOrigin) {
        this.playListOrigin = (lastPlayInfo as TvLastPlayInfoResponseVO).episodes.map(v => {
          let playListItem: PlayListItem = {
            title: `第${v.number}话 ${v.title}`,
            movieFileId: v.videoFileId,
            posterUrl: ResourceService.getInstance()
              .getTvEpisodePosterUrl({
                id: v.id,
                width: 320,
                version: v.posterVersion
              }),
          }
          return playListItem;
        })
        if (this.playListOrigin && this.playListOrigin.length > 0) {
          this.playList.setData(this.playListOrigin)
        }
      }
    } else {
      logError(LogConstants.player, `异常情况`)
      return;
    }
    //获取影片文件关联的影片信息
    this.getMovieFileInfo();

    if (playerParam.time) {
      this.currentTime = playerParam.time * 1000
      this.progress = (playerParam.time * 1000 / (lastPlayInfo.duration * 1000)) * 100
    } else {
      logInfo(LogConstants.player, `lastPlayInfo:${JSON.stringify(lastPlayInfo)}`)
      if (lastPlayInfo.time) {
        this.currentTime = lastPlayInfo.time * 1000
        this.progress = (lastPlayInfo.time * 1000 / (lastPlayInfo.duration * 1000)) * 100
      }
    }


    this.duration = lastPlayInfo.duration * 1000
    this.willSeekProgress = this.progress
    this.videoWidth = lastPlayInfo.width
    this.videoHeight = lastPlayInfo.height
  }


  /**
   * 初始化avCast session
   */
  async initAvSession() {
    //  初始化
    await VideoSessionController.init(WindowUtils.getUiContext()
      .getHostContext() as common.UIAbilityContext);
    // 配置session
    logInfo(LogConstants.player, "videoPlayerViewModel configSession")
    //配置会话 元数据 顶部的视频播放进度（当前播放的进度
    let videoData: VideoData = {
      videoId: this.movieFileId,
      videoSrc: this.url!,
      posterUrl: this.posterUrl,
      title: this.title!,
      duration: this.duration,
      currentTime: this.currentTime,
    }
    await VideoSessionController.setAVMetadata(videoData, this.playListOrigin ? this.playListOrigin.map(item => {
      let videoDataItem: VideoData = {
        videoId: item.movieId ? item.movieId : item.movieFileId ? item.movieFileId : item.tvId!,
        videoSrc: "",
        title: item.title!,
        duration: 0,
        posterUrl: item.posterUrl,
        currentTime: 0
      }
      return videoDataItem;
    }) : undefined);

    if (this.playListOrigin) {
      let index =
        this.playListOrigin.findIndex(item => item.movieId === this.movieId || item.movieFileId === this.movieFileId)

      if (index > 0) {
        VideoSessionController.enablePrevious()
      } else {
        VideoSessionController.disablePrevious()
      }

      if (index < this.playListOrigin.length - 1) {
        VideoSessionController.enableNext()
      } else {
        VideoSessionController.disableNext()
      }

    }


    //配置会话播放状态
    await VideoSessionController.initAvSessionPlayState(this.currentTime, this.duration);
    // [Start ArticleCitationsSetExtras]
    try {
      await VideoSessionController.videoSession?.setExtras({
        'requireAbilityList': ['url-cast']
      })
    } catch (error) {
      logError(LogConstants.player, `videoPlayerViewModel setExtras error ${JSON.stringify(error)}`)
    }
    //添加监听
    VideoSessionController.listenSessionEvent(this.listenSessionEvent)
    await VideoSessionController.setAvSessionState(avSession.PlaybackState.PLAYBACK_STATE_PREPARE)
    //TODO this.playerController.onSpeedChange(async (newSpeed: number) => {
    //   VideoSessionController?.setAvSessionSpeed(newSpeed);
    // });

  }


  // //TODO 文件-花絮
  // //TODO 文件-额外的
  // async initPlayer() {
  //   try {
  //     logInfo(LogConstants.player,
  //       `videoPlayerViewModel initPlayer isCasting is ${VideoSessionController.isCasting} ,videoEngineType is ${this.videoEngineType}`)
  //
  //     await this.playerController?.release()
  //     if (VideoSessionController.isCasting) {
  //
  //       let avCastController = await VideoSessionController.videoSession!.getAVCastController();
  //
  //       let videoCastController = new VideoCastController(avCastController);
  //       VideoSessionController.videoCastController = videoCastController
  //       await this.playerController?.release()
  //       this.playerController = videoCastController
  //       logInfo(LogConstants.player, `videoPlayerViewModel listenPlayerEvent is ${this.listenPlayerStateHandle}`)
  //       this.playerController.listenPlayerEvent(this.listenPlayerStateHandle!)
  //       this.playerController.initPlayer({
  //         videoId: this.movieFileId,
  //         videoSrc: this.url!,
  //         title: this.title!,
  //         // description: this.title!,
  //         // head: $r("app.media.play"),
  //         // index: 0,
  //         currentTime: this.currentTime,
  //         duration: this.duration,
  //       })
  //     } else {
  //       //初始化avPlayer或者ffmpegPlayer
  //       await this.initVideoPlayer()
  //     }
  //   } catch (e) {
  //     logError(LogConstants.player, `initPlayer error ${e}`)
  //   }
  // }

  async _initFfmpegDelayPlay(context: object) {
    this.playerController = new FfmpegPlayerController()
    this.playerController?.listenPlayerEvent(this.listenPlayerStateHandle!)
    await this.playerController?.initPlayer({
      videoId: this.movieFileId,
      videoSrc: this.url!,
      extra: context,
      title: this.title!,
      duration: this.duration,
      currentTime: this.currentTime
    })


  }

  async _initAvPlayer() {

    try {
      this.playerController = new AvPlayerController()
      this.playerController.listenPlayerEvent(this.listenPlayerStateHandle!)
      this.videoPlayerSurfaceId =
        this.videoPlayerXComponentController.getXComponentSurfaceId();
      logInfo(LogConstants.player, "XComponent SurfaceId: " + this.videoPlayerSurfaceId)
      await this.playerController.initPlayer({
        videoId: this.movieFileId,
        surfaceId: this.videoPlayerSurfaceId,
        videoSrc: this.url!,
        title: this.title!,
        duration: this.duration,
        currentTime: this.currentTime
      })
    } catch (e) {
      logError(LogConstants.player, `initVideoPlayer error ${e}`)
    }
  }

  stopNextCountDown() {
    clearInterval(this.nextInterval)
  }

  toggleLock() {
    this.lock = !this.lock
  }

  startCompleteCountDown() {
    this.nextRestSeconds = 5
    this.nextInterval = setInterval(() => {
      this.nextRestSeconds = this.nextRestSeconds - 1
      if (this.nextRestSeconds <= 0) {
        this.stopNextCountDown()
        this.playNext()
        this.nextDialogController?.close()
      }

    }, 1000)
  }

  async chooseSubtitle(subtitleId: number) {
    if (this.subtitleId === subtitleId) {
      this.subtitleId = undefined
      this.subtitleDialogController?.close()
      return;
    }


    this.subtitleId = subtitleId
    this.subtitleDialogController?.close()
    let subtitleContent: string =
      await MovieService.getInstance().subtitleContent(subtitleId, { httpCancel: this.httpCancel })
    logInfo(LogConstants.player, `subtitleContent is ${subtitleContent}`)
    this.subtitleShower.init(subtitleContent)
  }

  /**
   * 播放上一部
   */
  playPre() {
    if (this.preBtnStatus === 2) {
      return;
    }
    let preIndex: number = this.playListOrigin!.findIndex((v) => {
      return v.movieId === this.movieId || v.movieFileId == this.movieFileId
    }) - 1;

    this.init({
      title: this.playListOrigin![preIndex].title,
      movieFileId: this.playListOrigin![preIndex].movieFileId,
      movieId: this.playListOrigin![preIndex].movieId,
      posterUrl: this.playListOrigin![preIndex].posterUrl,
      playList: this.playListOrigin
    })


  }

  /**
   * 播放下一部
   */
  playNext() {
    if (this.nextBtnStatus === 2) {
      return;
    }
    let nextIndex: number = this.playListOrigin!.findIndex((v) => {
      return v.movieId === this.movieId || v.movieFileId == this.movieFileId
    }) + 1;

    this.init({
      title: this.playListOrigin![nextIndex].title,
      movieFileId: this.playListOrigin![nextIndex].movieFileId,
      movieId: this.playListOrigin![nextIndex].movieId,
      posterUrl: this.playListOrigin![nextIndex].posterUrl,
      playList: this.playListOrigin
    })
  }

  /**
   * 刷新按钮状态
   */
  refreshBtnStatus() {
    logInfo(LogConstants.player, `检测 nextBtn 和 preBtn 状态 影片数量：${this.playListOrigin?.length}`)

    if (!(this.playListOrigin && this.playListOrigin.length > 0)) {
      return;
    }
    let index: number = this.playListOrigin!.findIndex((v) => {
      return v.movieId === this.movieId || v.movieFileId == this.movieFileId
    })
    if (index === 0) {
      this.preBtnStatus = 2
    } else {
      this.preBtnStatus = 1
    }
    if (index === this.playListOrigin!.length - 1) {
      this.nextBtnStatus = 2
    } else {
      this.nextVideo = this.playListOrigin![index+1];
      this.nextBtnStatus = 1
    }
  }


  async getMovieFileInfo() {
    try {
      let info = await MovieFileService.getInstance().movieFileInfo(this.movieFileId, { httpCancel: this.httpCancel })
      let movieFiles: Array<MovieFileShowVO> = info.movieFiles
      this.movieFileOrigin = movieFiles ? movieFiles : [];
      this.versionMovieFileList.setData(this.movieFileOrigin.filter(v => v.type === 0));

      if (info.subtitleList) {
        this.subtitleList.setData(info.subtitleList.map(v => {
          return _.assign(new MovieFileSubtitleVO(), v);
        }))
      }
      this.versionMovieFileLength = this.versionMovieFileList.data.length
      if (!this.title) {
        this.title = info.title;
      }
      this.libraryId = info.libraryId
    } catch (e) {
      logError(LogConstants.player, `获取影片信息异常 ${JSON.stringify(e)}`)
    }
  }


  toggleOperateBox() {
    this.showControl = !this.showControl
  }

  rate(rate: number) {
    this.playerController?.speedRate(rate)


  }


  /**
   * 初始化播放器
   * @param width
   * @param height
   */
  initPlayerSize() {
    try {
      this.screenWidth = WindowUtils.getUiContext().px2vp(display.getDefaultDisplaySync().width);
      this.screenHeight = WindowUtils.getUiContext().px2vp(display.getDefaultDisplaySync().height);
    } catch (e) {
      logError(LogConstants.player, `获取屏幕尺寸异常 ${JSON.stringify(e)}`)
    }
    let wh = this.videoWidth / this.videoHeight
    //横屏
    if (this.screenWidth >= this.screenHeight) {
      //横向影片
      if (this.videoWidth / this.videoHeight > 1) {
        if ((this.screenWidth / this.screenHeight) > (this.videoWidth / this.videoHeight)) {
          // this.xComponentWidth = ""
          // this.xComponentHeight = "100%"
          this.xComponentHeight = this.screenHeight
          this.xComponentWidth = this.xComponentHeight * wh
        } else {
          // this.xComponentWidth = "100%"
          // this.xComponentHeight = ""
          this.xComponentWidth = this.screenWidth
          this.xComponentHeight = this.xComponentWidth / wh
        }
      } else {
        // this.xComponentWidth = ""
        // this.xComponentHeight = "100%"
        this.xComponentHeight = this.screenHeight
        this.xComponentWidth = this.xComponentHeight * wh
      }
    }
    //竖屏
    else {
      //横向影片
      if (this.videoWidth / this.videoHeight > 1) {
        // this.xComponentWidth = "100%"
        // this.xComponentHeight = ""
        this.xComponentWidth = this.screenWidth
        this.xComponentHeight = this.xComponentWidth / wh
      } else {
        if ((this.screenWidth / this.screenHeight) < (this.videoWidth / this.videoHeight)) {
          // this.xComponentWidth = "100%"
          // this.xComponentHeight = ""
          this.xComponentWidth = this.screenWidth
          this.xComponentHeight = this.xComponentWidth / wh
        } else {
          // this.xComponentWidth = ""
          // this.xComponentHeight = "100%"
          this.xComponentHeight = this.screenHeight
          this.xComponentWidth = this.xComponentHeight * wh
        }

      }
    }
  }

  async updateTime(time: number) {
    logDebug(LogConstants.player, `updateTime:${time}`)
    this.progress = (time / this.duration) * 100
    this.currentTime = time
    this.view(this.currentTime)
    VideoSessionController.setAvSessionPosition(this.currentTime)
  }


  /**
   * 观看事件
   * @param time
   */
  view(time: number) {
    //上报观看点
    ClickUtil.throttle(async () => {
      if (this.libraryId) {
        UserEntityService.getInstance().viewing({
          libraryId: this.libraryId,
          entityId: this.movieFileId,
          viewPoint: time / 1000
        }, { httpCancel: this.httpCancel })
      }
    }, 5000, true)

    // 处理字幕相关
    if (this.subtitleId) {
      this.subtitleLine = this.subtitleShower.getSubtitle(time)
    }


  }

  async stop() {
    try {
      await this.playerController?.stop()
    } catch (e) {
      logError(LogConstants.player, `stop error is ${JSON.stringify(e)}`)
    }
  }

  async reset() {
    try {
      await this.playerController?.reset()
    } catch (e) {
      logError(LogConstants.player, `stop reset is ${JSON.stringify(e)}`)
    }
  }


  async releasePlayer() {
    try {
      this.url = undefined
      if (!VideoSessionController.isCasting) {
        await this.playerController?.release()
      }
      this.playerController = undefined;
      this.videoEngineType = -1
    } catch (e) {
      logError(LogConstants.player, `release error is ${JSON.stringify(e)}`)
    }
  }

  pause() {
    try {
      this.playerController?.pause()
    } catch (e) {
      logError(LogConstants.player, `pause error is ${JSON.stringify(e)}`)
    }
  }

  togglePause() {
    if (this.playing) {
      this.pause()
    } else {
      this.start()
    }

  }

  resume() {
    this.playerController?.start()
  }

  start() {
    this.playerController?.start()
  }


  startSeek() {
    this.isSeek = true
    this.pause()
  }

  endSeek() {
    this.isSeek = false;
    this.currentTime = this.willSeekTime
    this.progress = this.willSeekProgress
    this.seekTo()
  }

  async seekTo() {
    // this.mIjkMediaPlayer.pause()
    logInfo(LogConstants.player,
      `willSeekProgress is ${this.willSeekProgress} duration is ${this.duration} this.willSeekProgress * this.duration is ${this.willSeekProgress /
        100 * this.duration}`)
    await this.playerController?.pause()
    await this.playerController?.seekTo(this.willSeekProgress / 100 * this.duration)
    await this.playerController?.start()
  }

  willSeekPercentage(percentage: number) {
    this.willSeekProgress = percentage * 100
    if (this.willSeekProgress <= 0) {
      this.willSeekProgress = 0
    }
    if (this.willSeekProgress >= 100) {
      this.willSeekProgress = 100
    }
    this.willSeekTime = this.duration * (this.willSeekProgress / 100)

    ClickUtil.debounce(async () => {
      this.willPreviewTime = this.roundTime(this.willSeekTime)
    }, 500, "previewSeconds")
    this.endSeek()

  }

  willSeek(offset: number, rate: number = 0.2) {
    this.willSeekProgress = this.progress + ((offset / this.screenWidth) * rate * 100)
    // info(LogConstants.player,`willSeekProgress=${this.willSeekProgress}|progress=${this.progress}|offset=${offset}|screenWidth=${this.screenWidth}`)
    if (this.willSeekProgress <= 0) {
      this.willSeekProgress = 0
    }
    if (this.willSeekProgress >= 100) {
      this.willSeekProgress = 100
    }

    this.willSeekTime = this.duration * (this.willSeekProgress / 100)

    ClickUtil.debounce(async () => {
      this.willPreviewTime = this.roundTime(this.willSeekTime)
    }, 500, "previewSeconds")
  }

  private roundTime(targetTime: number): number {
    let totalTime: number = Math.round(this.duration)
    let stepPercentage: number = 0.01 * totalTime
    const totalSteps: number = Math.floor(totalTime / stepPercentage);
    const targetStep: number = Math.round((targetTime / totalTime) * totalSteps);
    const roundedTime: number = targetStep * stepPercentage;
    logInfo(LogConstants.player,
      `targetTime is ${targetTime} totalTime is ${totalTime} stepPercentage is ${stepPercentage}totalSteps is ${totalSteps}targetStep is ${targetStep}roundedTime is ${roundedTime}`)
    return roundedTime;
  }

  setOrientation(orientation: number) {
    // this.windowClass.setPreferredOrientation(orientation).then(() => {
    //   LogUtil.info('setWindowOrientation: ' + orientation + ' Succeeded.');
    // }).catch((err: BusinessError) => {
    //   LogUtil.info('setWindowOrientation: ' + orientation + ' Failed. Cause: ' + JSON.stringify(err));
    // });
  }

  /**
   * 播放器事件处理
   * @param event 事件
   */
  async handlePlayerEvent(event: PlayerEvent, extra?: Object | number) {
    switch (event) {
      case "timeUpdate":
        if (!this.isSeek) {
          let time = extra as number
          if (time !== 0) {
            this.updateTime(time)
          }
        }
        break;
      case "prepared":
        logInfo(LogConstants.player, `player prepared  will seek to ${this.currentTime}`)
        //初始化avSession
        if (VideoSessionController.isCasting) {

          //判断是否是同一个视频。不是则投播新影片
          logInfo(LogConstants.player, `恢复投播状态`)

          VideoSessionController.listenSessionEvent(this.listenSessionEvent)
          await this.playerController?.seekTo(this.currentTime);
          await this.playerController?.pause()
          this.lastPlayerController = this.playerController;
          this.playerController = VideoSessionController.videoCastController
          //监听播放状态

          this.playerController?.listenPlayerEvent(this.listenPlayerStateHandle)
          if (VideoSessionController.videoId !== this.movieFileId) {
            logInfo(LogConstants.player, `投播其他影片：${this.movieFileId} ：${this.url}}`)
            try {
              let videoData: VideoData = {
                videoId: this.movieFileId,
                videoSrc: this.url!,
                title: this.title!,
                duration: this.duration,
                posterUrl: this.posterUrl,
                currentTime: this.currentTime
              }
              //修改顶部
              await VideoSessionController.setAVMetadata(videoData)
              this.playerController?.initPlayer(videoData)

            } catch (e) {
              logError(LogConstants.player, `投播其他影片 error ${e}`)
            }
          }


        } else {
          // 初始化avSession
          await this.initAvSession();
          //播放器跳转
          await this.playerController?.seekTo(this.currentTime);
          //播放器启动
          await this.playerController?.start()
        }


        // VideoSessionController.videoSession?.setAVQueueTitle("testTitle")
        // //添加播放列表
        // VideoSessionController.videoSession?.setAVQueueItems(
        //   this.playList.data.map(v=>{
        //     let data:avSession.AVQueueItem=
        //        {
        //          itemId: v.movieId!,
        //          description:{
        //            assetId: `${v.movieId!}`,
        //            title: v.title!,
        //            subtitle: v.title!,
        //
        //          }
        //     }
        //     return data;
        //   })
        // )


        break;
      case 'playing':
        this.playing = true;
        VideoSessionController.setAvSessionState(avSession.PlaybackState.PLAYBACK_STATE_PLAY)
        break;
      case 'paused':
        this.playing = false;
        VideoSessionController.setAvSessionState(avSession.PlaybackState.PLAYBACK_STATE_PAUSE)
        break;
      case "stopped":
        this.playing = false;
        VideoSessionController.setAvSessionState(avSession.PlaybackState.PLAYBACK_STATE_STOP)
        break;
      case "released":
        this.playing = false;
        VideoSessionController.setAvSessionState(avSession.PlaybackState.PLAYBACK_STATE_RELEASED)
        break;
      case "error":
        this.playing = false;
        VideoSessionController.setAvSessionState(avSession.PlaybackState.PLAYBACK_STATE_ERROR)

        break;
    }
  }

  // /**
  //  * 处理投屏事件
  //  * @param castEvent 事件类型
  //  * @param extra 额外数据
  //  */
  // async handleCastEvent(castEvent: CastControllerEvent, extra?: number | object) {
  //   logInfo(LogConstants.player, `handleCastEvent: ${castEvent}, ${JSON.stringify(extra)}`)
  //   switch (castEvent) {
  //     case "playNext":
  //       this.playerController?.start()
  //       break;
  //     case "state":
  //       let state = extra as avSession.AVPlaybackState
  //       //TODO
  //       break;
  //     case "position":
  //       let positionState = extra as avSession.AVPlaybackState
  //       if (positionState && positionState.position) {
  //         let time = positionState.position.elapsedTime
  //
  //         this.time=time
  //         //tODO
  //       }
  //       break;
  //     case 'speed':
  //
  //       break;
  //   }
  // }

  /**
   * 投播到远程设备
   */
  async castVideoToRemoteDevice() {
    // 创建视频会话控制
    let videoCastController = new VideoCastController(await VideoSessionController.videoSession!.getAVCastController());
    VideoSessionController.videoCastController = videoCastController
    // 释放播放器
    await this.playerController?.pause()
    this.lastPlayerController = this.playerController
    // 创建视频会话控制
    this.playerController = videoCastController
    logInfo(LogConstants.player, `videoPlayerViewModel listenPlayerEvent is ${this.listenPlayerStateHandle}`)
    this.playerController.listenPlayerEvent(this.listenPlayerStateHandle!)
    // 初始化播放器
    this.playerController.initPlayer({
      videoId: this.movieFileId,
      videoSrc: this.url!,
      title: this.title!,
      currentTime: this.currentTime,
      duration: this.duration,
    })
  }

  /**
   * 恢复会话
   */
  async resumeCastToLocalVideoPlayer() {
    logInfo(LogConstants.player, `resumeCastToLocalVideoPlayer:  this currentTime is ${this.currentTime}`)
    let currentTime = this.currentTime
    this.playerController = this.lastPlayerController;
    await this.playerController?.seekTo(currentTime)
    await this.playerController?.resume()
  }

  /**
   * 处理会话事件
   * @param sessionEvent 会话事件
   * @param extra 额外数据
   */
  async handleSessionEvent(sessionEvent: SessionEvent, extra?: number | object) {
    switch (sessionEvent) {
      case "play":
        this.playerController?.start()
        break;
      case "pause":
        this.playerController?.pause()
        break;
      case "stop":
        this.playerController?.pause()

        break;
      case "seek":
        this.playerController?.seekTo(extra as number);

        break;
      case "fastForward":
        if (extra) {
          this.playerController?.seekTo(this.playerController!.currentTime + (extra as number) * 1000);

        } else {
          this.playerController?.seekTo(this.playerController!.currentTime + 15000);
        }

        break;
      case "rewind":
        if (extra) {
          this.playerController?.seekTo(this.playerController!.currentTime - (extra as number) * 1000);

        } else {
          this.playerController?.seekTo(this.playerController!.currentTime - 15000);
        }
        break;
      case "playNext":
        // 远程设备执行了播放下一部
        //TODO
        break;
      case "playPrevious":
        // 远程设备执行了播放上一部
        //TODO
        break;
      //用户切换输出设备
      case "outputDeviceChange":
        //用户 切换了输出设备
        let outputDeviceChangeData = extra as OutputDeviceChangeData
        let device = outputDeviceChangeData.device
        let connectState = outputDeviceChangeData.state;

        logInfo(LogConstants.player, `outputDeviceChange device ${JSON.stringify(device)}`);
        logInfo(LogConstants.player, `outputDeviceChange connectState ${JSON.stringify(connectState)}`);
        // The linked device is a remote device.
        if (device.devices[0].castCategory === avSession.AVCastCategory.CATEGORY_REMOTE &&
          connectState === avSession.ConnectionState.STATE_CONNECTED) {
          // 连接成功remote设备
          // 暂停当前播放器
          await this.castVideoToRemoteDevice();

        } else if (device.devices[0].castCategory === avSession.AVCastCategory.CATEGORY_REMOTE &&
          connectState === avSession.ConnectionState.STATE_DISCONNECTED) {
          await VideoSessionController?.stopCasting();
          // 断开remote设备
          this.resumeCastToLocalVideoPlayer()
          //TODO 断开连接

        }
        // [StartExclude outputDeviceChange]
        else if (device.devices[0].castCategory === avSession.AVCastCategory.CATEGORY_LOCAL) {
          //用户选择本地播放
          //TODO
          // let videoPlayParam = new VideoPlayParam(videoType, 0, this.avplayerContinueIndex);
          // if (this.avCastController) {
          //   await this.avCastController.releaseAVCast();
          //   await VideoSessionController!.stopCasting();
          //   this.avCastController = undefined;
          // }
        }
        // [EndExclude outputDeviceChange]


        break;
    }
  }


  async destroy() {
    WindowUtils.showStatus();
    this.videoEngineType = -1;
    logInfo(LogConstants.player, `videoPlayer videw Model destroy ,isCasting is ${VideoSessionController.isCasting}`)
    if (!VideoSessionController.isCasting) {
      await this.stop();
      await this.releasePlayer();
      await VideoSessionController.releaseAvSessionListener()
    }
    this.setOrientation(window.Orientation.USER_ROTATION_PORTRAIT)
    VideoSessionController.offListenSessionEvent(this.listenSessionEvent)

  }
}



