import { IjkMediaPlayer } from '@ohos/ijkplayer';

import { display, window } from '@kit.ArkUI';
import { LogConstants } from '../common/LogConstants';
import { logError, logInfo } from '../utils/LogUtils';
import { WindowUtils } from '../utils/WindowUtils';
import { DownloadFileMapper } from '../db/mapper/DownloadFileMapper';
import { getHost, HttpCancel } from '../utils/HttpUtil';
import { PlayerParam, PlayListItem } from '../view/video/VideoPlayerPage';
import { ClickUtil } from '@pura/harmony-utils';
import { MovieFileService } from '../service/MovieFileService';
import { MovieFileLastPlayInfoResponseVO, MovieFileShowVO } from '../model/MovieData';
import { MovieService } from '../service/MovieService';
import { TvService } from '../service/TvService';
import { BaseDatasource } from '../utils/BaseDatasource';
import { DialogController } from '../utils/DialogUtils';
import { UserEntityService } from '../service/UserEntityService';
import { TvEpisodeService } from '../service/TvEpisodeService';
import { TvSeasonService } from '../service/TvSeasonService';
import { TvLastPlayInfoResponseVO } from '../model/TvData';

/**
 *ExitAppLifecycle 添加了动画。所以需要添加Observed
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
  willSeekProgress: number = 0
  playListInitIndex: number = 0
  versionListInitIndex: number = 0
  willSeekTime: number = 0
  willPreviewTime: number = 0
  isSeek: boolean = false;
  showControl: boolean = false;
  isDebug: boolean = false;
  //毫秒
  time: number = 0;
  /**
   * 影片视频对象
   */
  movieFileId: number = 0;

  isDownloadFile: boolean=false;
  movieId: number = 0;
  /**
   * 是否在播放
   */
  playing: boolean = false;
  xComponentWidth: number | string = "100%";
  xComponentHeight: number | string = "100%";
  // xComponentWidth: number=614.4
  // xComponentHeight: number =345.6
  screenWidth: number = px2vp(display.getDefaultDisplaySync().width);
  screenHeight: number = px2vp(display.getDefaultDisplaySync().height);
  videoWidth: number = 0;
  videoHeight: number = 0;
  //毫秒
  duration: number = 0;
  ffmpegContext?: Object;
  libraryId?: number
  url?: string;
  httpCancel: HttpCancel = new HttpCancel()
  /**
   * 播放器对象
   */
  private mIjkMediaPlayer?: IjkMediaPlayer;
  videoController?: VideoController
  videoControllerPlaying: boolean = false;
  playListOrigin?: Array<PlayListItem>
  playList: BaseDatasource<PlayListItem> = new BaseDatasource();
  //1 表示video 2 表示ffmpeg
  videoEngineType = 1;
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

  //TODO 文件-花絮
  //TODO 文件-额外的

  constructor(videoEngineType: number) {
    this.videoEngineType = videoEngineType
    if (videoEngineType === 1) {
      this.videoController = new VideoController()
    } else {
      this.mIjkMediaPlayer = IjkMediaPlayer.getInstance();
      // this.mIjkMediaPlayer = new IjkMediaPlayer();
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

  playPre() {
    if (this.preBtnStatus === 2) {
      return;
    }
    let index: number = this.playListOrigin!.findIndex((v) => {
      return v.movieId === this.movieId || v.movieFileId == this.movieFileId
    }) - 1;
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

    this.init({
      title: this.playListOrigin![index].title,
      movieFileId: this.playListOrigin![index].movieFileId,
      movieId: this.playListOrigin![index].movieId,
      playList: this.playListOrigin
    }, true)


  }

  playNext() {
    if (this.nextBtnStatus === 2) {
      return;
    }
    let index: number = this.playListOrigin!.findIndex((v) => {
      return v.movieId === this.movieId || v.movieFileId == this.movieFileId
    }) + 1;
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
    this.init({
      title: this.playListOrigin![index].title,
      movieFileId: this.playListOrigin![index].movieFileId,
      movieId: this.playListOrigin![index].movieId,
      playList: this.playListOrigin
    }, true)
  }

  refreshBtnStatus() {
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

  async init(playerParam: PlayerParam, needReset: boolean = false) {
    if (needReset) {
      logInfo(LogConstants.player, `needReset url is ${this.url} progress is ${this.progress}`)
      this.stop()
      this.release()
      // this.initFfmpegDelayPlay(this.ffmpegContext!)
    } else {
      this.playListInitIndex = 0;
      this.versionListInitIndex = 0;
      this.versionMovieFileLength = 0;
    }


    logInfo(LogConstants.player, `init param is ${JSON.stringify(playerParam)} needReset is ${needReset}`)
    this.title = "";
    if (playerParam.title) {
      this.title = playerParam.title
    }
    this.playListOrigin = playerParam.playList
    if (playerParam.playList) {
      this.playList.setData(playerParam.playList)
    }
    this.duration = 0;
    this.isSeek = false;
    this.willSeekProgress = 0;

    this.willSeekTime = 0;
    this.willPreviewTime = 0;
    this.time = 0;
    this.videoWidth = 0;
    this.videoHeight = 0;

    WindowUtils.hideStatus()
    WindowUtils.startCustomWindowBrightness()





    let lastPlayInfo: MovieFileLastPlayInfoResponseVO;
    if(playerParam.downloadTaskFileId){
      this.movieFileId = playerParam.downloadTaskFileId
      this.isDownloadFile=true;

      this.showDownloadFile()

      return;

    }
    else if (playerParam.movieFileId) {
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
            movieFileId: v.videoFileId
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
            movieFileId: v.videoFileId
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
            movieFileId: v.videoFileId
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
    this.getInfo();

    if (playerParam.time) {
      this.time = playerParam.time * 1000
      this.progress = (playerParam.time * 1000 / (lastPlayInfo.duration * 1000)) * 100
    } else {
      this.time = lastPlayInfo.time * 1000
      this.progress = (lastPlayInfo.time * 1000 / (lastPlayInfo.duration * 1000)) * 100
    }


    this.duration = lastPlayInfo.duration * 1000
    this.willSeekProgress = this.progress
    this.videoWidth = lastPlayInfo.width
    this.videoHeight = lastPlayInfo.height
    this.setOrientation(window.Orientation.AUTO_ROTATION_LANDSCAPE)

    this.refreshBtnStatus()

    // TODO 判断地址，已经下载则使用本地资源
    let downloadFile = await DownloadFileMapper.getInstance().getByMovieFileId(this.movieFileId)
    if (downloadFile != null && downloadFile.status === 2) {

      // try {
      //   logInfo(LogConstants.component, `正在检测是否存在：${downloadFile.filePath}`)
      //
      //   // this.url = fileUri.getUriFromPath(downloadFile.filePath);
      //   let isExist = fs.accessSync(downloadFile.filePath, fs.AccessModeType.READ, fs.AccessFlagType.LOCAL)
      //   logInfo(LogConstants.component, `isExist is ${isExist}`)
      //   let file = fs.openSync(downloadFile.filePath, fs.OpenMode.READ_WRITE);
      //
      //   this.url = fileUri.getUriFromPath(file.path)
      //   logInfo(LogConstants.component, `已下载，播放本地文件:${this.url},isExist is ${isExist}`)
      // } catch (e) {
      //   logError(LogConstants.component, `error is ${JSON.stringify(e)}`)
      // }
      this.url = `${getHost()}/movie/stream/play/${this.movieFileId}.mkv?token=${AppStorage.get("token") as string}`
    } else {
      this.url = `${getHost()}/movie/stream/play/${this.movieFileId}.mkv?token=${AppStorage.get("token") as string}`
    }

    logInfo(LogConstants.player, " video url is " + this.url)


  }
  showDownloadFile(){
    //TODO if (playerParam.time) {
    //   this.time = playerParam.time * 1000
    //   this.progress = (playerParam.time * 1000 / (lastPlayInfo.duration * 1000)) * 100
    // } else {
    //   this.time = lastPlayInfo.time * 1000
    //   this.progress = (lastPlayInfo.time * 1000 / (lastPlayInfo.duration * 1000)) * 100
    // }
    //
    //
    // this.duration = lastPlayInfo.duration * 1000
    // this.willSeekProgress = this.progress
    // this.videoWidth = lastPlayInfo.width
    // this.videoHeight = lastPlayInfo.height
    // this.setOrientation(window.Orientation.AUTO_ROTATION_LANDSCAPE)
    //
    // this.refreshBtnStatus()
    //
    //   this.url = `${getHost()}/downloadTaskFile/stream/play/${this.movieFileId}.mkv?token=${AppStorage.get("token") as string}`
    //
    // logInfo(LogConstants.player, " video url is " + this.url)
  }


  async getInfo() {
    let info = await MovieFileService.getInstance().movieFileInfo(this.movieFileId, { httpCancel: this.httpCancel })
    let movieFiles: Array<MovieFileShowVO> = info.movieFiles
    this.movieFileOrigin = movieFiles ? movieFiles : [];
    this.versionMovieFileList.setData(this.movieFileOrigin.filter(v => v.type === 0));
    this.versionMovieFileLength = this.versionMovieFileList.data.length
    if (!this.title) {
      this.title = info.title;
    }
    this.libraryId = info.libraryId
  }

  private waitForFfmpegPlayerInit() {
    if (!this.ffmpegContext) {
      setTimeout(() => {
        this.waitForFfmpegPlayerInit()
      }, 100)
      return;
    }
  }

  private ffmpegConfig() {

    if (this.mIjkMediaPlayer) {
      logInfo(LogConstants.player, "配置ffmpeg")
    }

    // 使用精确寻帧 例如，拖动播放后，会寻找最近的关键帧进行播放，很有可能关键帧的位置不是拖动后的位置，而是较前的位置.可以设置这个参数来解决问题
    this.mIjkMediaPlayer?.setOption(IjkMediaPlayer.OPT_CATEGORY_PLAYER, "enable-accurate-seek", "1");
    // 预读数据的缓冲区大小
    this.mIjkMediaPlayer?.setOption(IjkMediaPlayer.OPT_CATEGORY_PLAYER, "max-buffer-size", "50240");
    // 停止预读的最小帧数
    this.mIjkMediaPlayer?.setOption(IjkMediaPlayer.OPT_CATEGORY_PLAYER, "min-frames", "100");
    // // 启动预加载
    this.mIjkMediaPlayer?.setOption(IjkMediaPlayer.OPT_CATEGORY_PLAYER, "start-on-prepared", "0");
    // 设置无缓冲，这是播放器的缓冲区，有数据就播放
    this.mIjkMediaPlayer?.setOption(IjkMediaPlayer.OPT_CATEGORY_PLAYER, "packet-buffering", "0");
    // 跳帧处理,放CPU处理较慢时，进行跳帧处理，保证播放流程，画面和声音同步
    this.mIjkMediaPlayer?.setOption(IjkMediaPlayer.OPT_CATEGORY_PLAYER, "framedrop", "5");
    // 最大缓冲cache是3s， 有时候网络波动，会突然在短时间内收到好几秒的数据
    // 因此需要播放器丢包，才不会累积延时
    // 这个和第三个参数packet-buffering无关。
    this.mIjkMediaPlayer?.setOption(IjkMediaPlayer.OPT_CATEGORY_PLAYER, "max_cached_duration", "3000");
    // 无限制收流
    this.mIjkMediaPlayer?.setOption(IjkMediaPlayer.OPT_CATEGORY_PLAYER, "infbuf", "0");
    // 屏幕常亮
    this.mIjkMediaPlayer?.setScreenOnWhilePlaying(true);
    // 设置超时
    this.mIjkMediaPlayer?.setOption(IjkMediaPlayer.OPT_CATEGORY_FORMAT, "timeout", "10000000");
    this.mIjkMediaPlayer?.setOption(IjkMediaPlayer.OPT_CATEGORY_FORMAT, "connect_timeout", "10000000");
    this.mIjkMediaPlayer?.setOption(IjkMediaPlayer.OPT_CATEGORY_FORMAT, "listen_timeout", "10000000");
    this.mIjkMediaPlayer?.setOption(IjkMediaPlayer.OPT_CATEGORY_FORMAT, "addrinfo_timeout", "10000000");
    this.mIjkMediaPlayer?.setOption(IjkMediaPlayer.OPT_CATEGORY_FORMAT, "dns_cache_timeout", "10000000");
    // 设置视频源http请求头
    let headers = new Map([
      ["user_agent", "Mozilla/5.0 BiliDroid/7.30.0 (bbcallen@gmail.com)"],
      ["referer", "https://www.bilibili.com"]
    ]);
    this.mIjkMediaPlayer?.setDataSourceHeader(headers);

    logInfo(LogConstants.player, ` video url is ${this.url}`)

    // 设置视频源
    this.mIjkMediaPlayer?.setDataSource(this.url);
    // this.mIjkMediaPlayer?.reset()

    this.mIjkMediaPlayer?.setOnVideoSizeChangedListener({
      onVideoSizeChanged: (width: number, height: number, sar_num: number, sar_den: number) => {
        // that.aspRatio = width / height;
        logInfo(LogConstants.player,
          "setOnVideoSizeChangedListener-->go:" + width + "," + height + "," + sar_num + "," + sar_den)
        // that.hideLoadIng();
      }
    });
    this.mIjkMediaPlayer?.setOnPreparedListener({
      onPrepared: () => {
        logInfo(LogConstants.player, "setOnPreparedListener-->go");

        logInfo(LogConstants.player, "mIjkMediaPlayer.getVideoWidth()" + this.mIjkMediaPlayer?.getVideoWidth())
        logInfo(LogConstants.player, "mIjkMediaPlayer.getVideoHeight()" + this.mIjkMediaPlayer?.getVideoHeight())
        if (this.mIjkMediaPlayer) {
          this.videoWidth = this.mIjkMediaPlayer.getVideoWidth()
          this.videoHeight = this.mIjkMediaPlayer.getVideoHeight()
          this.duration = this.mIjkMediaPlayer.getDuration()
          this.initPlayerSize()
          // this.mIjkMediaPlayer?.seekTo('500000');
          this.mIjkMediaPlayer?.seekTo(`${this.willSeekProgress / 100 * this.duration}`);

          this.start()
          this.startProgressTimer()
        }

      }
    });

    this.mIjkMediaPlayer?.setOnCompletionListener({
      onCompletion: () => {
        logInfo(LogConstants.player, "OnCompletionListener-->go")
        //TODO that.currentTime = that.stringForTime(mIjkMediaPlayer.getDuration());

        this.onComplete();
        // that.progressValue = PROGRESS_MAX_VALUE;
        this.pause();
      }
    });

    this.mIjkMediaPlayer?.setOnBufferingUpdateListener({
      onBufferingUpdate: (percent: number) => {
        logInfo(LogConstants.player, "OnBufferingUpdateListener-->go:" + percent)
      }
    });

    this.mIjkMediaPlayer?.setOnSeekCompleteListener({
      onSeekComplete: () => {
        logInfo(LogConstants.player, "OnSeekCompleteListener-->go")
        this.startPlayOrResumePlay();
        this.startProgressTimer()
      }
    });

    this.mIjkMediaPlayer?.setOnInfoListener({
      onInfo: (what: number, extra: number) => {
        logInfo(LogConstants.player, "OnInfoListener-->go:" + what + "===" + extra)
      }
    });

    this.mIjkMediaPlayer?.setOnErrorListener({
      onError: (what: number, extra: number) => {
        logInfo(LogConstants.player, "OnErrorListener-->go:" + what + "===" + extra)

        // that.hideLoadIng();
        //TODO  prompt.showToast({
        //   message: "亲，视频播放异常，系统开小差咯"
        // });
      }
    });

    this.mIjkMediaPlayer?.setOnTimedTextListener({
      onTimedText: (text: string) => {
        logInfo(LogConstants.player, "onTimedText-->go:" + text)
      }
    });


    this.mIjkMediaPlayer?.setMessageListener();
    this.mIjkMediaPlayer?.prepareAsync();
  }

  toggleOperateBox() {
    this.showControl = !this.showControl
  }

  rate(rate: number) {

    this.mIjkMediaPlayer?.setSpeed(`${rate}f`)
    logInfo(LogConstants.player, `speed is  ${rate}f`)
    logInfo(LogConstants.player, `speed is  ${this.mIjkMediaPlayer?.getSpeed()}f`)
  }


  initFfmpegDelayPlay(context: object) {
    logInfo(LogConstants.player, `initFfmpegDelayPlay`)

    //多实例模式
    // 如果播放视频，调用setContext接口，参数1为XComponent回调的context， 可选参数2为XComponent的id属性值
    this.mIjkMediaPlayer?.setContext(context, "xcomponentId");
    // 如果只播放音频，则调用setAudioId接口，参数为音频对象的id
    // mIjkMediaPlayer.setAudioId('audioIjkId');
    // 设置debug模式
    this.mIjkMediaPlayer?.setDebug(false);
    // 初始化配置
    this.mIjkMediaPlayer?.native_setup();

    this.ffmpegContext = context;

    this.ffmpegConfig();
  }

  /**
   * 初始化播放器
   * @param width
   * @param height
   */
  initPlayerSize() {
    this.screenWidth = px2vp(display.getDefaultDisplaySync().width);
    this.screenHeight = px2vp(display.getDefaultDisplaySync().height);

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

  startProgressTimer() {
    setTimeout(() => {
      this.playing = this.isPlaying()


      if (this.videoEngineType === 1) {

      } else {
        this.progress = (this.mIjkMediaPlayer!.getCurrentPosition() / this.duration) * 100
        this.time = this.mIjkMediaPlayer!.getCurrentPosition()
      }
      if (this.url && !this.isSeek) {
        this.startProgressTimer()
      }

      this.view(this.time)

    }, 500);
  }

  view(time: number) {
    ClickUtil.throttle(async () => {
      if (this.libraryId) {
        UserEntityService.getInstance().viewing({
          libraryId: this.libraryId,
          entityId: this.movieFileId,
          viewPoint: time / 1000
        }, { httpCancel: this.httpCancel })
      }
    }, 5000, true)

  }

  stop() {
    this.mIjkMediaPlayer?.stop()
    this.videoController?.stop()
  }

  setPlayer(mIjkMediaPlayer: IjkMediaPlayer) {
    this.mIjkMediaPlayer = mIjkMediaPlayer
  }

  release() {
    this.mIjkMediaPlayer?.release()
    this.url = ""
  }

  pause() {
    this.playing = false;
    this.mIjkMediaPlayer?.pause()
    this.videoController?.pause()
    this.playing = this.isPlaying()
  }

  togglePause() {
    if (this.isPlaying()) {
      this.pause()
    } else {
      this.start()
    }

  }

  resume() {
    this.mIjkMediaPlayer?.start()
    this.videoController?.start()
    this.playing = this.isPlaying()
  }

  start() {
    this.playing = true;
    this.mIjkMediaPlayer?.start()
    this.videoController?.start()
    this.playing = this.isPlaying()
  }

  isPlaying(): boolean {
    if (this.videoEngineType === 1) {
      return this.videoControllerPlaying;
    } else {
      return this.mIjkMediaPlayer!.isPlaying()
    }

  }

  startPlayOrResumePlay() {
    this.mIjkMediaPlayer?.start()
    // this.mIjkMediaPlayer?.reset()
    this.videoController?.start()
  }

  startSeek() {
    this.isSeek = true
    this.pause()
  }

  endSeek() {
    this.isSeek = false;
    this.time = this.willSeekTime
    this.progress = this.willSeekProgress
    this.seekTo()
    this.start()
  }

  seekTo() {
    // this.mIjkMediaPlayer.pause()
    logInfo(LogConstants.player,
      `willSeekProgress is ${this.willSeekProgress} duration is ${this.duration} this.willSeekProgress * this.duration is ${this.willSeekProgress /
        100 * this.duration}`)
    this.mIjkMediaPlayer?.pause()
    this.playing = this.isPlaying()

    this.mIjkMediaPlayer?.seekTo(`${this.willSeekProgress / 100 * this.duration}`)
    this.mIjkMediaPlayer?.start()
    // this.mIjkMediaPlayer.start()
    this.videoController?.setCurrentTime(this.willSeekProgress / 100 * this.duration)
    this.playing = this.isPlaying()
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


  destroy() {
    WindowUtils.showStatus();
    this.stop();
    this.release();
    this.setOrientation(window.Orientation.USER_ROTATION_PORTRAIT)
  }
}


