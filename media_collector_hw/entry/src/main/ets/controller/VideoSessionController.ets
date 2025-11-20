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
import { common, wantAgent } from '@kit.AbilityKit';
import { logError, logInfo } from '../utils/LogUtils';
import { LogConstants } from '../common/LogConstants';
import { VideoCastController } from './VideoCastController';
import { VideoData } from './PlayerBaseController';
import { ResourceService } from '../service/ResourceService';
import { HttpCancel } from '../utils/HttpUtil';
import { image } from '@kit.ImageKit';


export type SessionEvent = 'playNext' | 'playPrevious' | 'outputDeviceChange' | "rewind" | "play" | "stop" | "pause"
  | "fastForward" | "seek";

export interface OutputDeviceChangeData {
  state: avSession.ConnectionState;
  device: avSession.OutputDeviceInfo
}

/**
 *会话管理（与设备视频投播会话
 * https://developer.huawei.com/consumer/cn/doc/harmonyos-references/arkts-apis-avsession-f#avsessioncreateavsession10
 * 一个应用进程仅允许存在一个会话，重复创建会失败，结果通过Promise异步回调方式返回。
 * 使用单例
 */
class VideoSessionController {
  /**
   * 设备名称
   */
  deviceName: string = '';
  videoId: number = 0;
  protected httpCancel: HttpCancel = new HttpCancel();
  /**
   * 连接状态
   */

  connectionState: avSession.ConnectionState = avSession.ConnectionState.STATE_DISCONNECTED;
  isCast: boolean = false;
  public videoSession?: avSession.AVSession;
  sessionEventListener: Array<(event: SessionEvent, extra?: object | number) => void> = []
  public videoCastController?: VideoCastController;

  listenSessionEvent(callback: (event: SessionEvent, extra?: object | number) => void) {
    this.sessionEventListener.push(callback)
  }

  offListenSessionEvent(listenSessionEvent: (sessionEvent: SessionEvent, extra?: object | number) => Promise<void>) {
    this.sessionEventListener.splice(this.sessionEventListener.indexOf(listenSessionEvent), 1)
  }

  emitSessionEvent(sessionEvent: SessionEvent, extra?: object | number) {

    this.sessionEventListener.forEach(callback => {
      callback(sessionEvent, extra)
    })
  }

  isConnected() {
    return this.connectionState === avSession.ConnectionState.STATE_CONNECTED;
  }

  async init(context: common.UIAbilityContext) {
    await this.releaseAvSessionListener()
    await this.initVideoSession(context);
    //配置会话事件监听
    await this.initAvSessionListener();
  }

  async initVideoSession(context: common.UIAbilityContext) {
    await this.releaseAvSessionListener();
    // [Start ArticleCitationsActiveAVSession]
    logInfo(LogConstants.player, 'initVideoSession')
    this.videoSession = await avSession.createAVSession(context, 'VIDEO_SESSION', 'video');
    // Set up a background task.
    // BackgroundTaskManager.startContinuousTask(context);
    const wantAgentInfo: wantAgent.WantAgentInfo = {
      wants: [
        {
          bundleName: context.abilityInfo.bundleName,
          abilityName: context.abilityInfo.name
        }
      ],
      operationType: wantAgent.OperationType.START_ABILITIES,
      requestCode: 0,
      wantAgentFlags: [wantAgent.WantAgentFlags.UPDATE_PRESENT_FLAG]
    };
    let agent = wantAgent.getWantAgent(wantAgentInfo);
    this.videoSession.setLaunchAbility(agent);
    this.videoSession.activate();
  }

  /**
   * 设置会话元数据
   * https://developer.huawei.com/consumer/cn/doc/harmonyos-references/arkts-apis-avsession-i#avmetadata10
   * @param curSource
   * @param duration
   */
  public async setAVMetadata(curSource: VideoData, playList?: VideoData[]) {
    logInfo(LogConstants.player, `setAVMetadata ${JSON.stringify(curSource)}`)

    try {
      let imagePixelMap: image.PixelMap | undefined = undefined;
      try {
        if (curSource.posterUrl) {
          let data =
            await ResourceService.getInstance().getResource(curSource.posterUrl, { httpCancel: this.httpCancel })
          let imageSource = image.createImageSource(data);
          let opts: image.DecodingOptions = { editable: false, desiredPixelFormat: image.PixelMapFormat.RGBA_8888 }
          imagePixelMap = await imageSource.createPixelMap(opts);
          imageSource.release()
        }
      } catch (e) {
        logError(LogConstants.player, `setAVMetadata getImage error  ${JSON.stringify(e)}`)
      }


      this.videoId = curSource.videoId;
      let metadata: avSession.AVMetadata = {
        assetId: `${curSource.videoId}`,
        //TODO previousAssetId: `${curSource.videoId}`,
        //TODO nextAssetId: `${curSource.videoId}`,
        title: curSource.title,
        // description: "123465497979798789",
        duration: curSource.duration,
        filter: avSession.ProtocolType.TYPE_DLNA | avSession.ProtocolType.TYPE_CAST_PLUS_STREAM |
        avSession.ProtocolType.TYPE_LOCAL
      };
      if (curSource.subTitle) {
        {
          metadata.subtitle = curSource.subTitle;
        }
      }
      if (imagePixelMap) {
        metadata.mediaImage = imagePixelMap;
      }
      await this.videoSession?.setAVMetadata(metadata);
    } catch (e) {

      logError(LogConstants.player, `setAVMetadata error ${JSON.stringify(e)}`)
    }
  }

  /**
   * Initializes AV session playback state from player controller.
   * @param avPlayerController The player controller providing playback state.
   */
  public initAvSessionPlayState(position: number, duration: number) {
    this.videoSession?.setAVPlaybackState({
      // state: avPlayerController.state === 'playing' ? avSession.PlaybackState.PLAYBACK_STATE_PLAY :
      // avSession.PlaybackState.PLAYBACK_STATE_PAUSE,

      state: avSession.PlaybackState.PLAYBACK_STATE_INITIAL,
      position: {
        elapsedTime: position,
        updateTime: new Date().getTime(),
      },
      speed: 1.0,
      bufferedTime: 14000,
      duration: duration
    });
  }

  /**
   * Updates AV session playback state.
   * @param state Current player state ('playing' or other).
   */
  public async setAvSessionState(state: avSession.PlaybackState) {
    await this.videoSession?.setAVPlaybackState({
      state: state,
    });
  }

  /**
   * Updates playback speed in AV session.
   * @param speed The current playback speed (1.0 = normal speed).
   */
  public async setAvSessionSpeed(speed: number) {
    await this.videoSession?.setAVPlaybackState({
      speed: speed
    });
  }

  /**
   * Updates playback position in AV session.
   * @param position Current playback position in milliseconds.
   */
  public async setAvSessionPosition(position: number) {
    try {
      await this.videoSession?.setAVPlaybackState({
        position: {
          elapsedTime: position,
          updateTime: new Date().getTime()
        }
      });
    } catch (e) {
      logError(LogConstants.player, `setAvSessionPosition error ${JSON.stringify(e)}`)
    }
  }

  public async stopCasting() {
    await this.videoCastController?.releaseAVCast();
    await this.videoSession?.stopCasting();
  }

  /**
   * Sets up AV session event listeners for playback control.
   * Handles play/pause/stop commands, seeking, fast forward/rewind, and device changes.
   * @param avPlayerController The player controller to manage playback.
   */
  public async initAvSessionListener() {

    if (!this.videoSession) {
      logError(LogConstants.player, 'setAvSessionListener videoSession is null')
      return;
    }
    this.off();
    // [Start ArticleCitationsSetSetAvSessionListener]
    this.videoSession.on('play', () => {
      this.emitSessionEvent('play')
      // avPlayerController.start()
    });
    this.videoSession.on('pause', () => {
      logInfo(LogConstants.player, 'avsession on pause')
      this.emitSessionEvent('pause')

      // avPlayerController.pause()
    });
    // [End ArticleCitationsSetSetAvSessionListener]
    this.videoSession.on('stop', () => {
      this.emitSessionEvent('stop')
      // avPlayerController.pause()
    });
    this.videoSession.on('seek', (time: number) => {
      // avPlayerController.seekTo(time);
      this.emitSessionEvent('seek', time)

    });
    this.videoSession.on('fastForward', (time?: number) => {
      if (time) {
        // avPlayerController.seekTo(avPlayerController.currentTime + 15000);
      }
      this.emitSessionEvent('fastForward', time)

    });
    this.videoSession.on('rewind', (time?: number) => {
      if (time) {
        // avPlayerController.seekTo(avPlayerController.currentTime - 15000);
      }
      this.emitSessionEvent('rewind', time)
    });
    this.videoSession.on('outputDeviceChange',
      (state: avSession.ConnectionState, device: avSession.OutputDeviceInfo) => {
        this.connectionState = state;
        this.isCast = (state === avSession.ConnectionState.STATE_CONNECTED &&
          device.devices[0].castCategory === avSession.AVCastCategory.CATEGORY_REMOTE)

        this.deviceName = device.devices[0].deviceName;
        let data: OutputDeviceChangeData = {
          state: state,
          device: device
        }
        this.emitSessionEvent('outputDeviceChange', data)
      })
  }

  public async releaseAvSessionListener() {
    if (!this.videoSession) {
      return;
    }
    await this.off()
    //TODO await BackgroundTaskManager.stopContinuousTask(context);
    await this.videoSession.stopCasting();
    await this.videoSession.destroy();
    await this.videoCastController?.release()
    this.videoCastController = undefined
    this.videoSession = undefined;
  }

  public async off() {
    if (!this.videoSession) {
      return;
    }
    this.videoSession.off('play');
    this.videoSession.off('pause');
    this.videoSession.off('playNext');
    this.videoSession.off('playPrevious');
    this.videoSession.off('setLoopMode');
    this.videoSession.off('seek');
    this.videoSession.off('rewind');
    this.videoSession.off('outputDeviceChange');
  }
}


export default new VideoSessionController();