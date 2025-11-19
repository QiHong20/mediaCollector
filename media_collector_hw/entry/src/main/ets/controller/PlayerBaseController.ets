import { media } from '@kit.MediaKit';
export type PlayerEvent = 'idle' | 'initialized' | 'prepared' | 'playing' | 'paused' | 'completed' | 'stopped' | 'released' | 'error' | 'timeUpdate';
/**
 * 播放器控制器基类
 */
export abstract class PlayerBaseController {

  /**
   * @param {VideoData} source
   */
  url: string = '';
  seekTime?: number;
  surfaceID: string = ''
  duration: number = 0;
  durationTime: number = 0;
  currentTime: number = 0;
  playing: boolean = false;
  isReady: boolean = false;
  stateListener: (status: PlayerEvent,extra?:Object) => void = () => {
  }

  abstract initPlayer(videoData: VideoData): Promise<void>;
  abstract getCurrentPosition(): Promise<number> ;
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
  abstract pause(): Promise<void>;
  abstract release(): Promise<void>;
  abstract  getDuration():Promise<number>;
  abstract getWidth():Promise<number>;
  abstract getHeight():Promise<number>;

  listenStatus(callback: (status: PlayerEvent,extra?:Object) => void): void {
    this.stateListener = callback
  }
}


export interface VideoData {
  videoSrc: string;
  seekTime?: number;
  surfaceId?: string
  extra?: object;
  name:string;
  duration:number;
}