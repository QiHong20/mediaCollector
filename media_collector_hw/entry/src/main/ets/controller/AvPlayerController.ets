import { LogConstants } from '../common/LogConstants';
import { logError, logInfo } from '../utils/LogUtils';
import { media } from '@kit.MediaKit';
import { BusinessError } from '@kit.BasicServicesKit';
import { audio } from '@kit.AudioKit';
import { PlayerBaseController, VideoData } from './PlayerBaseController';
import { UnsupportedVideoTypeError } from '../error/Error';

/**
 * avPlayer 控制器
 */
@Observed
export class AvPlayerController extends PlayerBaseController {
  /**
   * @param {VideoData} source
   */
  url: string = '';
  avPlayer: media.AVPlayer | null = null;
  surfaceID: string = ''
  duration: number = 0;
  durationTime: number = 0;
  currentTime: number = 0;
  isReady: boolean = false;

  public async initPlayer(videoData: VideoData) {
    this.url = videoData.videoSrc;
    this.currentTime = videoData.currentTime;
    logInfo(LogConstants.player,
      `initAvPlayer  : ${JSON.stringify(this.url)} currentTime is ${this.currentTime}`)
    if (!this.url) {
      return;
    }
    logInfo(LogConstants.player, `initPlayer == initCamera surfaceId == ${videoData.surfaceId}`)
    this.surfaceID = videoData.surfaceId!;
    try {
      this.avPlayer = await media.createAVPlayer();
      //添加回调
      this.setAVPlayerCallback();
      this.avPlayer.url = this.url;
      logInfo(LogConstants.player,
        `initPlayer videoPlay url = ${JSON.stringify(this.avPlayer.url)}`);
      // await this.setCaption();
    } catch (err) {
      logError(LogConstants.player,
        `initPlayer initPlayer, code is ${err.code}, message is ${err.message}`);
    }

  }


  private setAVPlayerCallback() {
    if (!this.avPlayer) {
      return;
    }
    this.avPlayer.on('startRenderFrame', () => {
      logInfo(LogConstants.player, `AVPlayer start render frame`)
    });
    this.avPlayer.on('videoSizeChange', (width: number, height: number) => {
      logInfo(LogConstants.player, 'videoSizeChange called,and width is:' + width + ', height is :' + height)
      // 回调size变化
      this.emitPlayerEvent('videoWidth', width)
      this.emitPlayerEvent('videoHeight', height)

    });


    this.avPlayer.on('seekDone', () => {
      logInfo(LogConstants.player, `AVPlayer seekDone`)
    });


    this.avPlayer.on('durationUpdate', (time: number) => {
      this.duration = time;
      // 回调总时长
      logInfo(LogConstants.player, `AVPlayer duration update: ${time}`);
      this.emitPlayerEvent('duration', time)

    });
    this.avPlayer.on('timeUpdate', (time: number) => {
      if (!this.isReady) {
        return;
      }

      this.currentTime = time;
      this.emitPlayerEvent('timeUpdate', time)
    });
    this.avPlayer.on('error', (err: BusinessError) => {
      if (!this.avPlayer) {
        return;
      }
      this.emitPlayerEvent("error")
      logError(LogConstants.player,
        `Invoke avPlayer failed, code is ${err.code}, message is ${err.message}`);
      this.avPlayer.reset(); // resets the resources and triggers the idle state

      if (err.code === 5400106) {
        this.emitPlayerEvent("error", new UnsupportedVideoTypeError())
      } else {
        this.emitPlayerEvent("error")
      }



    })

    //TODO this.avPlayer.on('subtitleUpdate', (info: media.SubtitleInfo) => {
    //   if (!!info) {
    //     let text = (!info.text) ? '' : info.text;
    //     let startTime = (!info.startTime) ? 0 : info.startTime;
    //     let duration = (!info.duration) ? 0 : info.duration;
    //     this.currentCaption = text;
    //    logInfo(LogConstants.player,
    //       'subtitleUpdate info:' + ` text:${text},startTime:${startTime},duration:${duration}`);
    //   } else {
    //     this.currentCaption = '';
    //     hilog.error(CommonConstants.LOG_DOMAIN, TAG, 'subtitleUpdate info is null');
    //   }
    // });

    this.avPlayer.on('bufferingUpdate', (infoType: media.BufferingInfoType, value: number) => {
      // logInfo(LogConstants.player,
      //   `BufferedProgressBar bufferingUpdate, infoType is ${infoType}, value is ${value}.`);
      // if (infoType === media.BufferingInfoType.BUFFERING_START) {
      //   this.isLoading = true;
      // } else if (infoType === media.BufferingInfoType.BUFFERING_END) {
      //   this.isLoading = false;
      // }
      //
      // if (this.durationTime === 0) {
      //   return;
      // }
      // // [EndExclude cache_bar_3]
      // if (infoType === media.BufferingInfoType.CACHED_DURATION && this.avPlayer) {
      //   this.currentBufferTime = Math.max(this.currentBufferTime, this.currentTime + value);
      //  logInfo(LogConstants.player, `currentBufferTime: ${this.currentBufferTime}`)
      // }
    });

    //TODO  this.avPlayer.on('subtitleUpdate', (info: media.SubtitleInfo) => {
    //   if (!!info) {
    //     let text = (!info.text) ? '' : info.text;
    //     let startTime = (!info.startTime) ? 0 : info.startTime;
    //     let duration = (!info.duration) ? 0 : info.duration;
    //     this.currentCaption = text; //update current caption content
    //    logInfo(LogConstants.player,
    //       `subtitleUpdate info: text:${text},startTime:${startTime},duration:${duration}`);
    //   } else {
    //     this.currentCaption = '';
    //     hilog.error(CommonConstants.LOG_DOMAIN, TAG, 'subtitleUpdate info is null');
    //   }
    // });

    //TODO this.setInterruptCallback()
    this.setStateChangeCallback();
    //TODO  this.setOutputDeviceChangeCallback();
  }


  private setStateChangeCallback() {
    if (!this.avPlayer) {
      return;
    }
    // [Start set_strategy_2]
    // Callback function for state machine changes
    this.avPlayer.on('stateChange', async (state) => {
      logInfo(LogConstants.player, `AVPlayer stateChange: ${state}`);
      if (!this.avPlayer) {
        return;
      }
      this.emitPlayerEvent(state)
      switch (state) {
        // [StartExclude set_strategy_2]
        case 'idle': // This state machine is triggered after the reset interface is successfully invoked.
          this.avPlayer.release();
          logInfo(LogConstants.player, 'setAVPlayerCallback AVPlayer state idle called.');
          break;
        // [EndExclude set_strategy_2]
        case 'initialized': // This status is reported after the playback source is set on the AVPlayer.
          logInfo(LogConstants.player, 'setAVPlayerCallback AVPlayerState initialized called.');
          // Set the display screen. This parameter is not required when the resource to be played is audio-only.
          this.avPlayer.surfaceId = this.surfaceID;
          logInfo(LogConstants.player,
            `setAVPlayerCallback this.avPlayer.surfaceId = ${this.avPlayer.surfaceId}`);
          await this.avPlayer.setPlaybackStrategy({
            preferredBufferDurationForPlaying: 0.3,
            preferredBufferDuration: 20,
            showFirstFrameOnPrepare: true
          });
          await this.avPlayer.prepare();
          break;
        // [StartExclude set_strategy_2]
        case 'prepared': // This state machine is reported after the prepare interface is successfully invoked.
          logInfo(LogConstants.player, 'setAVPlayerCallback AVPlayer state prepared called.');
          this.isReady = true;
          this.durationTime = this.avPlayer.duration;
          this.avPlayer.audioInterruptMode = audio.InterruptMode.SHARE_MODE;
          // this.avPlayer.audioInterruptMode = audio.InterruptMode.INDEPENDENT_MODE;

          break;
        case 'playing': // After the play interface is successfully invoked, the state machine is reported.
          logInfo(LogConstants.player, 'setAVPlayerCallback AVPlayer state playing called.');
          this.playing = true;
          // let eventDataTrue: emitter.EventData = {
          //   data: {
          //     'flag': true
          //   }
          // };
          // let innerEventTrue: emitter.InnerEvent = {
          //   eventId: 2,
          //   priority: emitter.EventPriority.HIGH
          // };
          // emitter.emit(innerEventTrue, eventDataTrue);
          break;
        case 'completed': // This state machine is triggered to report when the playback ends.
          logInfo(LogConstants.player, 'setAVPlayerCallback AVPlayer state completed called.');
          this.currentTime = 0;
          this.avPlayer.seek(0)
          await this.avPlayer.play()
          break;
        case "stopped":
          break;
        default:
          logInfo(LogConstants.player, 'setAVPlayerCallback AVPlayer state unknown called.' + state);
          break;
      }
    });
  }

  async getCurrentPosition(): Promise<number> {
    return this.avPlayer!.currentTime
  }

  async resume(): Promise<void> {
    try {
      await this.avPlayer!.play()
      // this.emitPlayerEvent("playing")
    } catch (e) {
      logError(LogConstants.player, `avPlayer resume error: ${e}`)
    }
  }

  async seekTo(time: number): Promise<void> {
    try {
      logInfo(LogConstants.player, `avPlayer seekTo time: ${time}`)
      this.avPlayer!.seek(time)
    } catch (e) {
      logError(LogConstants.player, `avPlayer seekTo error: ${e}`)
    }
  }

  async stop(): Promise<void> {
    try {
      await this.avPlayer!.stop()
      logInfo(LogConstants.player, 'avPlayer stop called.')
    } catch (e) {
      logError(LogConstants.player, `avPlayer pause error: ${e}`)
    }
  }

  async reset(): Promise<void> {
    try {
      await this.avPlayer!.reset()
    } catch (e) {
      logError(LogConstants.player, `avPlayer reset error: ${e}`)
    }
  }


  async pause(): Promise<void> {
    try {
      await this.avPlayer!.pause()
    } catch (e) {
      logError(LogConstants.player, `avPlayer pause error: ${e}`)
    }

  }

  async release(): Promise<void> {
    try {
      await this.avPlayer?.release()
      logInfo(LogConstants.player, 'avPlayer release called.')
    } catch (e) {
      logError(LogConstants.player, `avPlayer release error: ${e}`)
    }
    this.isReady = false;
  }


  async start(): Promise<void> {
    try {
      await this.avPlayer!.play()
    } catch (e) {
      logError(LogConstants.player, `avPlayer start error: ${e}`)
    }
  }

  async speedRate(rate: number): Promise<void> {
    logInfo(LogConstants.player, `speedRate rate: ${rate}`)
    switch (rate) {
      case 1:
        this.avPlayer!.setSpeed(
          media.PlaybackSpeed.SPEED_FORWARD_1_00_X,
        )
        break;
      case 2:
        this.avPlayer!.setSpeed(
          media.PlaybackSpeed.SPEED_FORWARD_2_00_X,
        )
        break;
      case 3:
        this.avPlayer!.setSpeed(
          media.PlaybackSpeed.SPEED_FORWARD_3_00_X,
        )
        break;
    }

  }

  async getDuration(): Promise<number> {
    return this.avPlayer!.duration
  }

  async getWidth(): Promise<number> {
    return this.avPlayer!.width

  }

  async getHeight(): Promise<number> {
    return this.avPlayer!.height

  }
}