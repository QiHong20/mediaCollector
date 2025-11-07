import { getData, getHost, getToken, HttpRequestConfig } from '../utils/HttpUtil';
import { request } from '@kit.BasicServicesKit';
import { LogConstants } from '../common/LogConstants';

import { logInfo } from '../utils/LogUtils';


export class ResourceRequest {
  id: number = 0;
  width?: number;
  version?: number
  quality?: number = 1;
  uuid?: string
}

export interface DownloadConfig {
  url: string;
  fileName: string;
  title: string;

  //下载完成后移动至哪个位置
  completeSavePath: string;
  description: string;
  progress: (taskId: string, progress: request.agent.Progress) => void;
  complete: (taskId: string, progress: request.agent.Progress) => void
  pause: (taskId: string, progress: request.agent.Progress) => void
}

export class ResourceService {
  private static instance: ResourceService;

  public static getInstance(): ResourceService {
    if (!ResourceService.instance) {
      ResourceService.instance = new ResourceService();
    }
    return ResourceService.instance;
  }

  async download(context: Context, downloadConfig: DownloadConfig): Promise<request.agent.Task | null> {
    try {
      let downloadUrl = getHost() + downloadConfig.url

      let savePath = context.filesDir + '/' + downloadConfig.fileName
      logInfo(LogConstants.download,
        `开始下载:${downloadUrl} token is ${getToken()} filePath is ${savePath}`);

      //添加下载任务；获取下载id
      let config: request.agent.Config = {
        action: request.agent.Action.DOWNLOAD,
        url: downloadUrl,
        title: downloadConfig.title,
        description: downloadConfig.title,
        mode: request.agent.Mode.BACKGROUND,
        overwrite: true,
        method: "GET",
        headers: {
          'authorization': getToken()
        },
        saveas: savePath,
        network: request.agent.Network.WIFI,
        metered: false,
        roaming: true,
        retry: true,
        redirect: true,
        index: 0,
        begins: 0,
        ends: -1,
        gauge: true,
        precise: true,
        token: "123456789"
      };
      logInfo(LogConstants.download, `创建下载：${JSON.stringify(downloadConfig)}`)
      let task: request.agent.Task = await request.agent.create(context, config)
      logInfo(LogConstants.download, `创建下载done,taskid is ${task.tid}`)

      task.on('progress', (progress) => {
        downloadConfig.progress(task.tid, progress)
      });
      task.on('completed', async (progress) => {
        // await FileUtils.moveFile(savePath,downloadConfig.completeSavePath)
        downloadConfig.complete(task.tid, progress)
        // 该方法需用户管理任务生命周期，任务结束后调用remove释放task对象
        request.agent.remove(task.tid).catch((e: Object) => {
          logInfo(LogConstants.download, `remove task failed. error: ${JSON.stringify(e)}`)
        });
      });
      task.on('pause', (progress) => {
        downloadConfig.pause(task.tid, progress)
      });
      task.on('failed', async (progress: request.agent.Progress) => {

        logInfo(LogConstants.download, `upload task failed.${progress.extras}`)

        let taskInfo: request.agent.TaskInfo = await request.agent.touch(task.tid, "123456789")
        logInfo(LogConstants.download, `TaskInfo is ${JSON.stringify(taskInfo)}`)
      });
      // task.on('remove', (progress) => {
      //   downloadConfig.remove(task.tid, progress)
      // });
      logInfo(LogConstants.download, `Succeeded in creating a download task. result: ${task.tid}`);
      return task;

    } catch (e) {
      logInfo(LogConstants.download, `error is ${JSON.stringify(e)}}`);

      return null;
    }
  }

  async removeTask(taskId: string) {
    await request.agent.remove(taskId);
  }

  getResource(url: string, httpRequestConfig?: HttpRequestConfig): Promise<ArrayBuffer> {
    return new Promise((resolve: Function, reject: Function) => {
      getData(url, httpRequestConfig)
        .then((data: Object) => {
          resolve(data);
        })
        .catch((error: Object) => {
          reject(error);
        });
    });
  }

  getPreviewUrl(request: ResourceRequest): string {
    return `/resource/preview/${request.id}/thumb/byte?width=${request.width}`
  }

  getMoviePreviewSecondUrl(request: ResourceRequest, second: number): string {
    return `/resource/previewSecond/${request.id}/${second}/byte`
  }

  getMovieFilePreviewSecondUrl(request: ResourceRequest, second: number): string {
    return `/resource/movieFilePreviewSecond/${request.id}/${second}/byte`
  }

  getPreviewVideoUrl(request: ResourceRequest): string {
    return `/resource/preview/${request.id}/mp4/byte`
  }

  getPreviewGifUrl(request: ResourceRequest): string {
    return `/resource/preview/${request.id}/gif/byte?width=${request.width ? request.width : 400}`
  }

  getMoviePosterUrl(request: ResourceRequest): string {
    return `/resource/movie/${request.id}/poster/byte?width=${request.width}${request.version ?
      ("&version=" + request.version) : ""}`
  }

  getMovieFilePosterUrl(request: ResourceRequest): string {
    return `/resource/movieFile/${request.id}/poster/byte?width=${request.width}`
  }

  getMovieBackgroundUrl(request: ResourceRequest): string {
    return `/resource/movie/${request.id}/background/byte?width=1080&quality=0.1${request.version !== 1 ?
      '&version=' + request.version : ''}`
  }

  getTvEpisodePosterUrl(request: ResourceRequest): string {
    return `/resource/tvEpisode/${request.id}/poster/byte?width=${request.width}${request.version ?
      ("&version=" + request.version) : ""}`
  }

  getTvEpisodeBackgroundUrl(request: ResourceRequest): string {
    return `/resource/tvEpisode/${request.id}/background/byte?width=1080&quality=0.1${request.version !== 1 ?
      '&version=' + request.version : ''}`
  }

  getTvSeasonPosterUrl(request: ResourceRequest): string {
    return `/resource/tvSeason/${request.id}/poster/byte?width=${request.width}${request.version ?
      ("&version=" + request.version) : ""}`
  }

  getTvSeasonBackgroundUrl(request: ResourceRequest): string {
    return `/resource/tvSeason/${request.id}/background/byte?width=1080&quality=0.1${request.version !== 1 ?
      '&version=' + request.version : ''}`
  }

  getTvPosterUrl(request: ResourceRequest): string {
    return `/resource/tv/${request.id}/poster/byte?width=${request.width}${request.version ?
      ("&version=" + request.version) : ""}`
  }

  getTvBackgroundUrl(request: ResourceRequest): string {
    return `/resource/tv/${request.id}/background/byte?width=1080&quality=0.1${request.version !== 1 ?
      '&version=' + request.version : ''}`
  }

  getActorPosterUrl(request: ResourceRequest): string {
    return `/resource/actor/${request.id}/thumb/byte?width=${request.width}${request.version !== 1 ?
      '&version=' + request.version : ''}${request.quality !== 1 && request.quality !== undefined ?
      '&quality=' + request.quality : ''}`
  }

  getCartoonPosterUrl(request: ResourceRequest): string {
    return `/resource/cartoon/${request.id}/cover/byte?width=${request.width}${request.version !== 1 ?
      '&version=' + request.version : ''}${request.quality !== 1 && request.quality !== undefined ?
      '&quality=' + request.quality : ''}`
  }

  getCollectionPosterUrl(request: ResourceRequest): string {
    return `/resource/collection/${request.id}/poster/byte?width=${request.width}${request.version !== 1 ?
      '&version=' + request.version : ''}${request.quality !== 1 && request.quality !== undefined ?
      '&quality=' + request.quality : ''}`
  }

  getCartoonPageUrl(request: ResourceRequest): string {
    return `/resource/cartoon/${request.id}/${request.uuid}/byte?quality=1&width=${request.width}`
  }

  getCartoonPageDownloadUrl(request: ResourceRequest): string {
    return `/resource/download/cartoon/page/${request.id}`
  }

  getMovieDownloadUrl(request: ResourceRequest): string {
    return `/resource/download/movie/movie/${request.id}`
  }

  getTvEpisodeDownloadUrl(request: ResourceRequest): string {
    return `/resource/download/tvEpisode/movieFile/${request.id}`
  }

  getCartoonBackgroundUrl(request: ResourceRequest): string {
    return `/resource/cartoon/${request.id}/cover/byte?${request.version !== 1 ? '&version=' + request.version : ''}`
  }
}



