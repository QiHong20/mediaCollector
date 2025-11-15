import { LogConstants } from '../common/LogConstants';
import { logError, logInfo } from '../utils/LogUtils';
import { media } from '@kit.MediaKit';
import { BusinessError } from '@kit.BasicServicesKit';
import { audio } from '@kit.AudioKit';
import { PlayerBaseControl, VideoData } from './PlayerBaseController';

@Observed
export class AvPlayerControl extends PlayerBaseControl {

  /**
   * @param {VideoData} source
   */
  url: string = '';
  seekTime?: number;
  avPlayer: media.AVPlayer | null = null;
  surfaceID: string = ''
  duration: number = 0;
  durationTime: number = 0;
  currentTime: number = 0;
  isReady: boolean = false;

  public async initAVPlayer(videoData: VideoData) {
    this.url = videoData.videoSrc;
    if (videoData.seekTime) {
      this.seekTime = videoData.seekTime;
    }


    logInfo(LogConstants.player,
      `initPlayer == this.curSource : ${JSON.stringify(this.url)}`)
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


  // [Start cache_bar_2]
  // [Start cache_bar_3]
  private setAVPlayerCallback() {
    // [StartExclude cache_bar_2]
    // [StartExclude cache_bar_3]
    if (!this.avPlayer) {
      return;
    }
    this.avPlayer!.on('error', (err: BusinessError) => {
      logError(LogConstants.player, `AVPlayer error, code is ${err.code}, message is ${err.message}`)
      this.avPlayer!.reset();
    });
    // Listening function for reporting time
    this.avPlayer!.on('startRenderFrame', () => {
      logInfo(LogConstants.player, `AVPlayer start render frame`)
    });
    this.avPlayer!.on('durationUpdate', (time: number) => {
      this.duration = time;
      logInfo(LogConstants.player, `AVPlayer duration update: ${time}`);
      AppStorage.setOrCreate('DurationTime', time);
    });
    // [EndExclude cache_bar_2]
    this.avPlayer.on('timeUpdate', (time: number) => {
      this.currentTime = time;
      AppStorage.setOrCreate('CurrentTime', time);
      logInfo(LogConstants.player,
        `setAVPlayerCallback timeUpdate success,and new time is = ${this.currentTime}`);
    });
    // [StartExclude cache_bar_2]

    // The error callback function is triggered when an error occurs during avPlayer operations,
    // at which point the reset interface is called to initiate the reset process
    this.avPlayer.on('error', (err: BusinessError) => {
      if (!this.avPlayer) {
        return;
      }
      this.stateListener("error")
      logError(LogConstants.player,
        `Invoke avPlayer failed, code is ${err.code}, message is ${err.message}`);
      this.avPlayer.reset(); // resets the resources and triggers the idle state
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
      logInfo(LogConstants.player,
        `BufferedProgressBar bufferingUpdate, infoType is ${infoType}, value is ${value}.`);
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
      if (!this.avPlayer) {
        return;
      }
      this.stateListener(state)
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
          this.avPlayer.prepare();
          break;
        // [StartExclude set_strategy_2]
        case 'prepared': // This state machine is reported after the prepare interface is successfully invoked.
          logInfo(LogConstants.player, 'setAVPlayerCallback AVPlayer state prepared called.');
          this.isReady = true;
          this.durationTime = this.avPlayer.duration;
          this.currentTime = this.avPlayer.currentTime;
          this.avPlayer.audioInterruptMode = audio.InterruptMode.SHARE_MODE;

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
          // let eventDataFalse: emitter.EventData = {
          //   data: {
          //     'flag': false
          //   }
          // };
          // let innerEvent: emitter.InnerEvent = {
          //   eventId: 1,
          //   priority: emitter.EventPriority.HIGH
          // };
          // emitter.emit(innerEvent, eventDataFalse);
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
    await this.avPlayer!.play()

  }

  async seekTo(time: number): Promise<void> {

    logInfo(LogConstants.player, `avPlayer seekTo time: ${time}`)
    await this.avPlayer!.seek(time)
  }

  async stop(): Promise<void> {
    await this.avPlayer!.stop()

  }

  async pause(): Promise<void> {
    await this.avPlayer!.pause()

  }

  async release(): Promise<void> {
    await this.avPlayer!.release()
  }


  async start(): Promise<void> {
    await this.avPlayer!.play()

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