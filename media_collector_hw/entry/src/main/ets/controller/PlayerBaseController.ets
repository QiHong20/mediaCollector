import { LogConstants } from '../common/LogConstants';
import { logError, logInfo } from '../utils/LogUtils';

export type PlayerEvent = 'idle' | 'initialized' | 'prepared' | 'playing' | 'paused' | 'completed' | 'stopped'| 'duration' | 'videoHeight' |'videoWidth'
  | 'released' | 'error' | 'timeUpdate' | 'playNext' | 'volume' | 'maxVolume' | 'endOfStream' | 'playPrevious';

/**
 * 播放器控制器基类
 */
export abstract class PlayerBaseController {
  /**
   * @param {VideoData} source
   */
  url: string = '';
  surfaceID: string = ''
  duration: number = 0;
  durationTime: number = 0;
  currentTime: number = 0;
  playing: boolean = false;
  isReady: boolean = false;
  private stateListener: (status: PlayerEvent, extra?: Object|number) => void = (status: PlayerEvent, extra?: Object|number) => {
    logInfo(LogConstants.player, `deafult stateListener status is ${status} extra is ${extra}`)
  }

  abstract initPlayer(videoData: VideoData): Promise<void>;

  abstract getCurrentPosition(): Promise<number>;


  /**
   * 修改播放速度
   * @param rate
   * @returns
   */
  abstract speedRate(rate: number): Promise<void>;

  abstract start(): Promise<void>;

  abstract resume(): Promise<void>;

  abstract seekTo(time: number): Promise<void>;

  abstract stop(): Promise<void>;

  abstract reset(): Promise<void>;

  abstract pause(): Promise<void>;

  abstract release(): Promise<void>;

  abstract getDuration(): Promise<number>;

  abstract getWidth(): Promise<number>;

  abstract getHeight(): Promise<number>;

  listenPlayerEvent(callback: (status: PlayerEvent, extra?: Object|number) => void): void {
    this.stateListener = callback
  }

  emitPlayerEvent(status: PlayerEvent, extra?: Object|number) {
    try {
      this.stateListener(status, extra)
    } catch (e) {
      logError(LogConstants.player, `emitPlayerEvent error is ${e}`)
    }
  }
}


export interface VideoData {
  videoId:number,
  videoSrc: string;
  posterUrl:string;
  currentTime: number;
  surfaceId?: string
  extra?: object;
  title: string;
  subTitle?: string;
  duration: number;
}