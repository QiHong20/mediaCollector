import { LogConstants } from '../common/LogConstants';
import { logDebug, logError, logInfo } from '../utils/LogUtils';
import { PlayerBaseController as PlayerBaseController, VideoData } from './PlayerBaseController';
import { IjkMediaPlayer } from '@ohos/ijkplayer';
/**
 * ffmpeg播放器控制器
 */
@Observed
export class FfmpegPlayerController extends PlayerBaseController {
  surfaceID: string = ''
  duration: number = 0;
  durationTime: number = 0;
  currentTime: number = 0;
  isDestroy: boolean = false;
  ffmpegContext?: Object;
  /**
   * 播放器对象
   */
  private mIjkMediaPlayer?: IjkMediaPlayer;

  async speedRate(rate: number): Promise<void> {
    this.mIjkMediaPlayer?.setSpeed(`${rate}f`)
    logInfo(LogConstants.player, `speed is  ${rate}f`)
    logInfo(LogConstants.player, `speed is  ${this.mIjkMediaPlayer?.getSpeed()}f`);
  }

  public async initPlayer(videoData: VideoData) {
    logInfo(LogConstants.player, `initPlayer == initFfmpegPlayer`)
    this.mIjkMediaPlayer = IjkMediaPlayer.getInstance();
    this.url = videoData.videoSrc;
    if (videoData.currentTime) {
      this.currentTime = videoData.currentTime;
    }


    logInfo(LogConstants.player,
      `initPlayer == this.curSource : ${JSON.stringify(this.url)}`)
    if (!this.url) {
      return;
    }
    logInfo(LogConstants.player, `initPlayer == initCamera surfaceId == ${videoData.surfaceId}`)
    // this.surfaceID = videoData.surfaceId;
    logInfo(LogConstants.player, `initFfmpegDelayPlay`)


    //多实例模式
    // 如果播放视频，调用setContext接口，参数1为XComponent回调的context， 可选参数2为XComponent的id属性值
    this.mIjkMediaPlayer?.setContext(videoData.extra!, "xcomponentId");
    // 如果只播放音频，则调用setAudioId接口，参数为音频对象的id
    // mIjkMediaPlayer.setAudioId('audioIjkId');
    // 设置debug模式
    this.mIjkMediaPlayer?.setDebug(false);
    // 初始化配置
    this.mIjkMediaPlayer?.native_setup();

    this.ffmpegContext = videoData.extra;

    this.ffmpegConfig();


  }


  private ffmpegConfig() {

    if (this.mIjkMediaPlayer) {
      logInfo(LogConstants.player, "配置ffmpeg")
    }

    // 使用精确寻帧 例如，拖动播放后，会寻找最近的关键帧进行播放，很有可能关键帧的位置不是拖动后的位置，而是较前的位置.可以设置这个参数来解决问题
    this.mIjkMediaPlayer?.setOption(IjkMediaPlayer.OPT_CATEGORY_PLAYER, "enable-accurate-seek", "1");
    // 预读数据的缓冲区大小
    this.mIjkMediaPlayer?.setOption(IjkMediaPlayer.OPT_CATEGORY_PLAYER, "max-buffer-size", "302400");
    // 停止预读的最小帧数
    this.mIjkMediaPlayer?.setOption(IjkMediaPlayer.OPT_CATEGORY_PLAYER, "min-frames", "600");
    // // 启动预加载
    this.mIjkMediaPlayer?.setOption(IjkMediaPlayer.OPT_CATEGORY_PLAYER, "start-on-prepared", "1");
    // 设置无缓冲，这是播放器的缓冲区，有数据就播放
    this.mIjkMediaPlayer?.setOption(IjkMediaPlayer.OPT_CATEGORY_PLAYER, "packet-buffering", "0");
    // 跳帧处理,放CPU处理较慢时，进行跳帧处理，保证播放流程，画面和声音同步
    this.mIjkMediaPlayer?.setOption(IjkMediaPlayer.OPT_CATEGORY_PLAYER, "framedrop", "0");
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

    this.mIjkMediaPlayer?.setOnTimedTextListener({
      onTimedText: (text: string) => {
        logInfo(LogConstants.player, "onTimedText-->go:" + text)
      }
    })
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
        this.emitPlayerEvent('prepared')


        // this.videoWidth = this.mIjkMediaPlayer.getVideoWidth()
        // this.videoHeight = this.mIjkMediaPlayer.getVideoHeight()
        // this.duration = this.mIjkMediaPlayer.getDuration()
        // //等待视频宽高初始化完成
        //
        // this.initPlayerSize()
        // // this.mIjkMediaPlayer?.seekTo('500000');
        // this.mIjkMediaPlayer?.seekTo(`${this.willSeekProgress / 100 * this.duration}`);
        //
        // this.start()
        // this.startProgressTimer()

      }
    });


    this.mIjkMediaPlayer?.setOnCompletionListener({
      onCompletion: () => {
        logInfo(LogConstants.player, "OnCompletionListener-->go")
        // this.onComplete();
        this.emitPlayerEvent('completed')
        // that.progressValue = PROGRESS_MAX_VALUE;
        this.pause();
      }
    });

    this.mIjkMediaPlayer?.setOnBufferingUpdateListener({
      onBufferingUpdate: (percent: number) => {
        logInfo(LogConstants.player, "OnBufferingUpdateListener-->go:" + percent)
      }
    });

    //TODO this.mIjkMediaPlayer?.setOnSeekCompleteListener({
    //   onSeekComplete: () => {
    //     logInfo(LogConstants.player, "OnSeekCompleteListener-->go")
    //     this.startPlayOrResumePlay();
    //     this.startProgressTimer()
    //   }
    // });

    this.mIjkMediaPlayer?.setOnInfoListener({
      onInfo: (what: number, extra: number) => {
        logDebug(LogConstants.player, "OnInfoListener-->go:" + what + "===" + extra)
      }
    });

    this.mIjkMediaPlayer?.setOnErrorListener({
      onError: (what: number, extra: number) => {
        logInfo(LogConstants.player, "OnErrorListener-->go:" + what + "===" + extra)
      }
    });

    this.mIjkMediaPlayer?.setOnTimedTextListener({
      onTimedText: (text: string) => {
        logInfo(LogConstants.player, "onTimedText-->go:" + text)
      }
    });


    this.mIjkMediaPlayer?.setMessageListener();
    this.mIjkMediaPlayer?.prepareAsync();
    this.startProgressTimer()
  }


  startProgressTimer() {

    setTimeout(async () => {
      logInfo(LogConstants.player, "isDestroy"+this.isDestroy)
      if (this.isDestroy) {
        return;
      }
      this.currentTime=await this.getCurrentPosition()
      this.emitPlayerEvent('timeUpdate', this.currentTime)
      this.startProgressTimer()


    }, 50);
  }

  async getDuration(): Promise<number> {
    return this.mIjkMediaPlayer!.getDuration();
  }

  async getWidth(): Promise<number> {
    return this.mIjkMediaPlayer!.getVideoWidth()
  }

  async getHeight(): Promise<number> {
    return this.mIjkMediaPlayer!.getVideoHeight()

  }

  async pause() {
    this.playing = false;
    this.mIjkMediaPlayer?.pause()
    this.playing = await this.isPlaying()
    if (!this.playing) {
      this.emitPlayerEvent('paused')
    }
  }

  async start() {
    this.playing = true;
    this.mIjkMediaPlayer?.start()
    this.playing = await this.isPlaying()
    if (this.playing) {
      this.emitPlayerEvent('playing')
    }
  }

  async reset(): Promise<void> {
    try {
      await this.mIjkMediaPlayer!.reset()
    } catch (e) {
      logError(LogConstants.player, `avPlayer reset error: ${e}`)
    }
  }
  async resume() {
    this.mIjkMediaPlayer?.start()
    this.playing = await this.isPlaying()
    if (this.playing) {
      this.emitPlayerEvent('playing')
    }

  }

  async seekTo(time: number) {
    this.mIjkMediaPlayer?.seekTo(`${time}`)
  }

  async stop() {
    this.mIjkMediaPlayer?.stop()
    this.emitPlayerEvent('stopped')
  }

  async release() {
    this.isDestroy = true;
    this.mIjkMediaPlayer?.release()
    this.url = ""
    this.emitPlayerEvent('released')
  }

  async isPlaying(): Promise<boolean> {
    return (this.mIjkMediaPlayer?.isPlaying()) ?? false;
  }

  async getCurrentPosition(): Promise<number> {
    return this.mIjkMediaPlayer!.getCurrentPosition()
  }
}