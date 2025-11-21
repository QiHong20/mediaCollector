/*
 * Copyright (c) 2025 Huawei Device Co., Ltd.
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

import { avSession } from '@kit.AVSessionKit';
import { media } from '@kit.MediaKit';
import { common } from '@kit.AbilityKit';
import { fileIo } from '@kit.CoreFileKit';
import { BusinessError } from '@kit.BasicServicesKit';
import { hilog } from '@kit.PerformanceAnalysisKit';
import { WindowUtils } from '../utils/WindowUtils';
import { logError, logInfo } from '../utils/LogUtils';
import { LogConstants } from '../common/LogConstants';
import { PlayerBaseController, VideoData } from './PlayerBaseController';
import { util } from '@kit.ArkTS';
import { ResourceService } from '../service/ResourceService';
import { image } from '@kit.ImageKit';

const TAG = 'AVCastPlayerController ';

/**
 * 投播控制器事件
 * https://developer.huawei.com/consumer/cn/doc/harmonyos-references/arkts-apis-avsession-i#avplaybackstate10
 * https://developer.huawei.com/consumer/cn/doc/harmonyos-references/arkts-apis-avsession-avcastcontroller#onmediaitemchange10
 */
export type CastControllerEvent = 'playNext' | 'playPrevious' | 'state' | "speed" | "position" | "bufferedTime"
  | "loopMode" | "isFavorite" | "activeItemId" | "volume" | "maxVolume" | "muted" | "duration" | "videoWidth"
  | "videoHeight" | "mediaItemChange" | "requestPlay" | "endOfStream"
  | "seekDone" | "validCommandChange" | "videoSizeChange" | "error" | "keyRequest" | "castControlGenericError"
  | "castControlIoError" | "castControlParsingError" | "castControlDecodingError" | "castControlAudioRendererError"
  | "castControlDrmError" | "customDataChange";

/**
 * 投播控制器
 * 单例
 */
// [Start VideoCastController]
export class VideoCastController extends PlayerBaseController {
  state: avSession.PlaybackState = avSession.PlaybackState.PLAYBACK_STATE_INITIAL;
  // [StartExclude VideoCastController]
  duration: number = 0;
  volume: number = 0;
  maxVolume: number = 0;
  videoIndex: number = -1;
  avCastController: avSession.AVCastController;
  videoDataArray: VideoData[] = [];
  uid: string;

  constructor(avCastController: avSession.AVCastController) {
    super();
    this.avCastController = avCastController;
    this.uid = util.generateRandomUUID(true)

  }


  /**
   * Releases AV cast controller resources and removes event listeners.
   */
  public async releaseAVCast() {
    logInfo(LogConstants.player, 'releaseAVCast')
    await this.off();
    try {
      await this.avCastController.release();
    } catch (error) {
      logError(LogConstants.player, `releaseAVCast error ${JSON.stringify(error)}`)
    }
    // this.avCastController = undefined
  }


  async off() {
    try {
      this.avCastController.off('playbackStateChange');
      this.avCastController.off('playNext');
      this.avCastController.off('playPrevious');
      this.avCastController.off('endOfStream');
      this.avCastController.off('keyRequest');
      this.avCastController.off('validCommandChange');
      this.avCastController.off('error');
    } catch (e) {
      logError(LogConstants.player, `off error ${JSON.stringify(e)}`)
    }
  }

  /**
   * Sets and casts the specified video resource for playback.
   * @param videoIndex Index of the video in videoDataArray.
   * @param startPosition Starting position for playback in milliseconds.
   */
  async setCastResource(videoIndex: number) {
    this.videoIndex = videoIndex;
    let videoData = this.videoDataArray[videoIndex];
    let uri = videoData.videoSrc
    this.duration = this.videoDataArray[videoIndex].duration
    let imagePixelMap: image.PixelMap | undefined = await ResourceService.getInstance().getImage(videoData.posterUrl);
    let playItem: avSession.AVQueueItem;

    if (uri.startsWith('http') || uri.startsWith('https')) {
      playItem = {
        itemId: videoData.videoId,
        description: {
          assetId: `VIDEO-${videoData.videoId}`,
          title: videoData.title,
          subtitle: 'video',
          mediaUri: videoData.videoSrc as string,
          mediaType: 'VIDEO',
          // mediaImage: imgPixel,
          startPosition: videoData.currentTime,
          duration: this.duration
        }
      };

      // [End ArticleCitationsInitNetwork]
    } else {
      let context = WindowUtils.getUiContext().getHostContext() as common.UIAbilityContext;
      try {
        // [Start ArticleCitationsInitLocalWork]
        let file = await fileIo.open(context.filesDir + '/' + videoData.videoSrc);
        let avFileDescriptor: media.AVFileDescriptor = { fd: file.fd };
        playItem = {
          itemId: videoData.videoId,
          description: {
            assetId: `VIDEO-${videoData.videoId}`,
            title: videoData.title,
            subtitle: 'video',
            mediaType: 'VIDEO',
            // mediaImage: imgPixel,
            fdSrc: avFileDescriptor,
            startPosition: videoData.currentTime,
            duration: videoData.duration
          }
        };
        // [End ArticleCitationsInitLocalWork]
      } catch (err) {
        logError(LogConstants.player, `open file error ${err}`);
        return;
      }
    }


    if (imagePixelMap) {
      playItem.description!.mediaImage = imagePixelMap
    }

    // 准备资源
    logInfo(LogConstants.player, `准备播放远端设备资源 ${JSON.stringify(videoData)} `)
    try {
      await this.avCastController.prepare(playItem);
    } catch (error) {
      logError(LogConstants.player, `prepare CastResource error ${JSON.stringify(error)}`)
    }
    // await this.seekTo(videoData.currentTime)
    //开始播放
    try {
      await this.avCastController.start(playItem);
    } catch (error) {
      logError(LogConstants.player, `start AvCast error ${JSON.stringify(error)}`)
    }
  }


  async initPlayer(videoData: VideoData): Promise<void> {
    this.videoDataArray = [videoData];
    await this.setCastResource(0);
    try {
      let currentItem = await this.avCastController.getCurrentItem();
      logInfo(LogConstants.player, `initCast Player currentItem ${JSON.stringify(currentItem)}`);
      this.duration = currentItem.description!.duration!;
      this.initAVCastEventListener();
    } catch (e) {
      logError(LogConstants.player, `initPlayer error ${JSON.stringify(e)}`)
    }
  }

  /**
   * 设置AVCast事件监听器。
   */
  initAVCastEventListener() {
    logInfo(LogConstants.player, 'setAVCastCallback')

    this.off();
    try {
      this.avCastController.on('seekDone', (pos: number) => {
        logInfo(LogConstants.player, `avCastEvent on seekDone pos：${pos} `);
        // this.emitCastEvent('seekDone', pos);
      });
      this.avCastController.on('keyRequest', (assetId: string, requestData: Uint8Array) => {
        logInfo(LogConstants.player,`avCastEvent keyRequest assetId: ${assetId}, requestData: ${requestData}`);
      });
      this.avCastController.on('validCommandChange', (validCommands: avSession.AVCastControlCommandType[]) => {
        logInfo(LogConstants.player, `avCastEvent validCommandChange : SUCCESS : size : ${validCommands.length}`);
        logInfo(LogConstants.player,
          `avCastEvent validCommandChange : SUCCESS : validCommands : ${JSON.stringify(validCommands)}`);
      });
      this.avCastController.on('playNext', async () => {
        logInfo(LogConstants.player, 'avCastEvent playNext');

        if (this.videoIndex < this.videoDataArray.length - 1) {
          this.videoIndex = this.videoIndex + 1;
        } else {
          this.videoIndex = 0;
        }
        this.emitPlayerEvent('playNext')
      });
      this.avCastController.on('playPrevious', () => {
        logInfo(LogConstants.player, 'avCastEvent playPrevious');

        if (this.videoIndex === 0) {
          this.videoIndex = 0;
        } else {
          this.videoIndex = this.videoIndex - 1;
        }
        // this.emitCastEvent('playPrevious');
        this.emitPlayerEvent('playPrevious')

      });
      this.avCastController.on('endOfStream', async () => {
        logInfo(LogConstants.player, 'avCastEvent endOfStream');
        if (this.videoIndex < this.videoDataArray.length - 1) {
          this.videoIndex = this.videoIndex + 1;
        } else {
          this.videoIndex = 0;
        }
        this.emitPlayerEvent('endOfStream')

      });
      this.avCastController.on('error', (error: BusinessError) => {
        logError(LogConstants.player, `error happened, error code: ${error.code}, error message : ${error.message}.`);
        this.emitPlayerEvent('error')

      })
      this.avCastController.on('playbackStateChange', 'all', async (playbackState: avSession.AVPlaybackState) => {
        if (playbackState.state) {
          logInfo(LogConstants.player, `playbackStateChange state ${JSON.stringify(playbackState)} uid=${this.uid}`);

          this.state = playbackState.state;
          // this.emitCastEvent('state', playbackState);
          switch (playbackState.state) {
            case avSession.PlaybackState.PLAYBACK_STATE_PLAY:
              this.emitPlayerEvent('playing')
              break;
            case avSession.PlaybackState.PLAYBACK_STATE_PREPARE:
              // this.emitPlayerEvent("prepared")
              await this.seekTo(this.currentTime)
              break;
            case avSession.PlaybackState.PLAYBACK_STATE_PAUSE:
              this.emitPlayerEvent("paused")
              break;
            case avSession.PlaybackState.PLAYBACK_STATE_STOP:
              this.emitPlayerEvent("stopped")
              break;
            case avSession.PlaybackState.PLAYBACK_STATE_COMPLETED:
              this.emitPlayerEvent("completed")
              break;
            case avSession.PlaybackState.PLAYBACK_STATE_RELEASED:
              this.emitPlayerEvent("released")
              break;
            case avSession.PlaybackState.PLAYBACK_STATE_ERROR:
              this.emitPlayerEvent("error")
              break;

          }

        }
        if (playbackState.position) {
          // logInfo(LogConstants.player, `playbackStateChange position ${JSON.stringify(playbackState)}`);

          this.currentTime = playbackState.position.elapsedTime;
          this.emitPlayerEvent('timeUpdate', this.currentTime);
        }
        if (playbackState.volume) {
          logInfo(LogConstants.player, `playbackStateChange volume ${JSON.stringify(playbackState)}`);

          this.volume = playbackState.volume;
          this.emitPlayerEvent('volume', this.volume);
        }
        if (playbackState.maxVolume) {
          logInfo(LogConstants.player, `playbackStateChange maxVolume ${JSON.stringify(playbackState)}`);

          this.maxVolume = playbackState.maxVolume;
          this.emitPlayerEvent('maxVolume', this.maxVolume);
        }


      });
      logInfo(LogConstants.player, 'setAVCastCallback end')

    } catch (e) {
      logError(LogConstants.player, `initAVCastEventListener error ${JSON.stringify(e)}`)
    }

  }


  public async setAVCastFastForward() {
    try {
      let avCommand: avSession.AVCastControlCommand = { command: 'fastForward', parameter: 15 };
      await this.avCastController?.sendControlCommand(avCommand);
    } catch (e) {
      logError(LogConstants.player, `setAVCastFastForward error ${e}`);
    }
  }


  public async setAVCastRewind() {
    try {
      let avCommand: avSession.AVCastControlCommand = { command: 'rewind', parameter: 15 };
      await this.avCastController?.sendControlCommand(avCommand);
    } catch (e) {
      logError(LogConstants.player, `setAVCastRewind error ${e}`);
    }
  }


  public async setAVCastVolume(volume: number) {
    try {
      let avCommand: avSession.AVCastControlCommand = { command: 'setVolume', parameter: volume };
      await this.avCastController?.sendControlCommand(avCommand);
    } catch (e) {
      logError(LogConstants.player, `setAVCastVolume error ${e}`);
    }
  }

  public async speedRate(rate: number): Promise<void> {
    logInfo(LogConstants.player, `video cast speedRate rate: ${rate}`)
    switch (rate) {
      case 1:
        let avCommand: avSession.AVCastControlCommand =
          { command: 'setSpeed', parameter: media.PlaybackSpeed.SPEED_FORWARD_1_00_X };
        try {
          await this.avCastController?.sendControlCommand(avCommand);
        } catch (error) {
          logError(LogConstants.player, `speedRate error ${error}`);
        }

        break;
      case 2:
        let avCommand2: avSession.AVCastControlCommand =
          { command: 'setSpeed', parameter: media.PlaybackSpeed.SPEED_FORWARD_2_00_X };
        try {
          await this.avCastController?.sendControlCommand(avCommand2);
        } catch (error) {
          logError(LogConstants.player, `speedRate error ${error}`);
        }
        break;
      case 3:
        let avCommand3: avSession.AVCastControlCommand =
          { command: 'setSpeed', parameter: media.PlaybackSpeed.SPEED_FORWARD_3_00_X };
        try {
          await this.avCastController?.sendControlCommand(avCommand3);
        } catch (error) {
          logError(LogConstants.player, `speedRate error ${error}`);
        }
        break;
    }

  }

  public async start(): Promise<void> {
    let avCommand: avSession.AVCastControlCommand = { command: 'play' };
    try {
      await this.avCastController?.sendControlCommand(avCommand);
    } catch (error) {
      logError(LogConstants.player, `start error ${error}`);
    }
  }

  public async resume(): Promise<void> {
    let avCommand: avSession.AVCastControlCommand = { command: 'play' };
    try {
      await this.avCastController?.sendControlCommand(avCommand);
    } catch (error) {
      logError(LogConstants.player, `resume error ${error}`);
    }
  }

  public async seekTo(time: number): Promise<void> {
    let avCommand: avSession.AVCastControlCommand = { command: 'seek', parameter: time };
    try {
      await this.avCastController?.sendControlCommand(avCommand);
    } catch (error) {
      logError(LogConstants.player, `video cast seekTo error ${error}`);
    }
  }

  public async stop(): Promise<void> {
    let avCommand: avSession.AVCastControlCommand = { command: 'stop' };
    try {
      await this.avCastController?.sendControlCommand(avCommand);
    } catch (error) {
      logError(LogConstants.player, `stop error ${error}`);
    }
  }

  public async reset(): Promise<void> {
    await this.stop();
  }

  public async pause(): Promise<void> {
    let avCommand: avSession.AVCastControlCommand = { command: 'pause' };
    try {
      await this.avCastController?.sendControlCommand(avCommand);
    } catch (error) {
      logError(LogConstants.player, `pause error ${error}`);
    }
  }

  getCurrentPosition(): Promise<number> {
    throw new Error('Method not implemented.');
  }


  async release(): Promise<void> {
    try {
      await this.avCastController.release()
    } catch (e) {
      logError(LogConstants.player, `avCast release error ${e}`)
    }
  }

  public async getDuration(): Promise<number> {
    return this.duration
  }

  public async getWidth(): Promise<number> {
    throw new Error('Method not implemented.');
  }

  public async getHeight(): Promise<number> {
    throw new Error('Method not implemented.');
  }
}


