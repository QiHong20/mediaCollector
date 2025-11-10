import { LogConstants } from '../../common/LogConstants';
import { UserEntityService } from '../../service/UserEntityService';
import { WebsocketMessage, WebsocketService } from '../../service/WebsocketService';
import { HttpCancel } from '../../utils/HttpUtil';
import { logError, logInfo } from '../../utils/LogUtils';
import { picker } from '@kit.CoreFileKit';
import { common } from '@kit.AbilityKit';
import { request } from '@kit.BasicServicesKit';
import { DownloadFileMapper } from '../../db/mapper/DownloadFileMapper';
import { DownloadFile } from '../../db/entity/DownloadFile';
import { FileUtils } from '../../utils/FileUtils';
import { ResourceService } from '../../service/ResourceService';

@Observed
export abstract class BaseDetailViewModel {
  abstract type: string;
  loading: boolean = false;
  context?: UIContext;
  /**
   * -1 待下载 0 暂停下载 1 正在下载 2 下载完成 3 下载失败
   */
  fileDownloadStatus: number = -1;
  fileDownloadProgress: number = 0;

  protected abstract initHandle();

  protected httpCancel: HttpCancel = new HttpCancel();
  viewed: number = 0;
  private fun?: (data: WebsocketMessage) => void;

  async init(context: UIContext) {
    try {
      this.context = context;
      try {
        await this.initHandle()
      } catch (e) {
        logError(LogConstants.component, `initHandle error is ${e}`)
      }
      try {
        logInfo(LogConstants.download, `检测是否下载`)
        this.checkDownload()
      } catch (e) {
        logError(LogConstants.download, `checkDownload error is ${e}`)
      }
      this.viewed = this.initViewed()

      this.fun = (data: WebsocketMessage) => {
        this.refreshInfoHandle(data)
      }
      WebsocketService.on(context.getHostContext()!, `refreshInfo`, this.fun)

    } catch (e) {
      logError(LogConstants.component, `error is ${e}`)
    }
  }

  destroy() {
    if (this.context) {
      WebsocketService.off(this.context.getHostContext()!, `refreshInfo`, this.fun!)
    }
    this.httpCancel.cancel()
  }

  protected abstract initViewed(): number;

  protected abstract downloadFileHandle(folder: string);

  async downloadFileResume() {
    //TODO task.resume https://developer.huawei.com/consumer/cn/doc/harmonyos-references/js-apis-request#resume10
    logInfo(LogConstants.download, `task resume`)


    let downloadFiles = await this.getDownloadFiles();

    for (let downloadFile of downloadFiles) {
      try {


        let taskInfo: request.agent.TaskInfo = await request.agent.touch(downloadFile.taskId, "123456789")


        logInfo(LogConstants.download, `taskInfo is ${JSON.stringify(taskInfo)}`)

        if (taskInfo.progress.state === request.agent.State.PAUSED) {
          let task: request.agent.Task =
            await request.agent.getTask(this.context?.getHostContext(), downloadFile.taskId, "123456789")
          logInfo(LogConstants.download, `task resume is ${JSON.stringify(task)}`)
          this.setDownloadListener(task)
          await task.resume()
        } else if (taskInfo.progress.state === request.agent.State.STOPPED) {
          let task: request.agent.Task =
            await request.agent.getTask(this.context?.getHostContext(), downloadFile.taskId, "123456789")
          logInfo(LogConstants.download, `task restart is ${JSON.stringify(task)}`)
          this.setDownloadListener(task)
          await task.start()
        }


      } catch (e) {
        logError(LogConstants.download, `pause error is ${e}`)
      }
    }

    this.fileDownloadStatus = 1


  }

  async downloadFilePause() {
    logInfo(LogConstants.download, `task pause`)
    let downloadFiles = await this.getDownloadFiles();

    for (let downloadFile of downloadFiles) {
      try {


        let taskInfo: request.agent.TaskInfo = await request.agent.touch(downloadFile.taskId, "123456789")


        logInfo(LogConstants.download, `taskInfo is ${JSON.stringify(taskInfo)}`)

        if (taskInfo.progress.state === request.agent.State.RUNNING) {
          let task: request.agent.Task =
            await request.agent.getTask(this.context?.getHostContext(), downloadFile.taskId, "123456789")
          logInfo(LogConstants.download, `task is ${JSON.stringify(task)}`)
          await task.pause()
        }

      } catch (e) {
        logError(LogConstants.download, `pause error is ${e}`)
      }
    }
    this.fileDownloadStatus = 0


  }

  async downloadFile() {
    try {
      //保存文件参考https://developer.huawei.com/consumer/cn/doc/harmonyos-guides/save-user-file


      //https://developer.huawei.com/consumer/cn/doc/harmonyos-guides/app-file-upload-download#%E4%B8%8B%E8%BD%BD%E7%BD%91%E7%BB%9C%E8%B5%84%E6%BA%90%E6%96%87%E4%BB%B6%E8%87%B3%E7%94%A8%E6%88%B7%E6%96%87%E4%BB%B6

      let uri: string = '';
      let context = this.context!.getHostContext()! as common.UIAbilityContext;

      const documentViewPicker = new picker.DocumentViewPicker(context);
      const documentSaveOptions = new picker.DocumentSaveOptions();

      documentSaveOptions.pickerMode = picker.DocumentPickerMode.DOWNLOAD;
      let documentSaveResult: Array<string> = await documentViewPicker.save(documentSaveOptions)
      // 开始保存
      uri = documentSaveResult[0];
      logInfo(LogConstants.download,
        'documentViewPicker succeed and uri is:' + uri);
      await this.downloadFileHandle(uri)
      // const testFilePath = new fileUri.FileUri(uri + '/test.txt').path;
      // const file = fs.openSync(testFilePath, fs.OpenMode.CREATE | fs.OpenMode.READ_WRITE);
      // fs.writeSync(file.fd, 'Hello World!');
      // fs.closeSync(file.fd);
    } catch (e) {
      logError(LogConstants.download, ` downloadFile error is ${e}`)
    }
  }

  abstract getId(): number;

  toggleViewed() {
    if (this.viewed === 1) {
      UserEntityService.getInstance().unViewed(this.type, this.getId(), { httpCancel: this.httpCancel })
      this.viewed = 0
    } else {
      UserEntityService.getInstance().viewed(this.type, this.getId(), { httpCancel: this.httpCancel })
      this.viewed = 1
    }
  }

  /**
   * 刷新数据
   * @returns
   */
  async refreshInfoHandle(data: WebsocketMessage): Promise<void> {

    logInfo(LogConstants.component, ` refreshInfo dataId is ${JSON.stringify(data)} ${this.getId()}}`);
    if (data.subEvent !== this.type) {
      return;
    }
    if (data.payload !== this.getId()) {
      return;
    }
    try {
      this.loading = true;
      try {
        this.initHandle()
      } catch (e) {
        logError(LogConstants.component, `initHandle error is ${e}`)
      }
      try {
        logInfo(LogConstants.download, `检测是否下载`)
        this.checkDownload()
      } catch (e) {
        logError(LogConstants.download, `checkDownload error is ${e}`)
      }
    } finally {
      setTimeout(() => {
        this.loading = false;
      }, 1000)
    }
  }

  async getDownloadFiles(): Promise<DownloadFile[]> {
    logInfo(LogConstants.download, `未实现下载逻辑，返回空`)
    return [];
  }

  async checkDownload(): Promise<void> {
    //查询该电影是否有关联的下载文件，检测是否已经下载了该文件
    let downloadFiles: DownloadFile[] = await this.getDownloadFiles()
    logInfo(LogConstants.download, `downloadFiles is ${JSON.stringify(downloadFiles)}`)
    // 更新下载任务进度
    for (let downloadFile of downloadFiles) {
      try {
        if (downloadFile.status === 1 || downloadFile.status === 3 || downloadFile.status === 0) {
          //查询任务状态
          let taskInfo: request.agent.TaskInfo = await request.agent.touch(downloadFile.taskId, "123456789")
          logInfo(LogConstants.download, `TaskInfo is ${JSON.stringify(taskInfo)}`)

          let task: request.agent.Task =
            await request.agent.getTask(this.context?.getHostContext(), downloadFile.taskId, "123456789")
          logInfo(LogConstants.download, `task is ${JSON.stringify(task)}`)

          this.setDownloadListener(task);


          downloadFile.downloadedSize = taskInfo.progress.processed
          downloadFile.fileSize = taskInfo.progress.sizes[0]
          this.fileDownloadProgress = taskInfo.progress.processed / taskInfo.progress.sizes[0] * 100
          if (taskInfo.progress.state === request.agent.State.COMPLETED) {
            //走完成分支
            this.onCompleted(task.tid)
          } else if (taskInfo.progress.state === request.agent.State.RUNNING) {
            downloadFile.status = 1
            this.fileDownloadStatus = 1
          } else if (taskInfo.progress.state === request.agent.State.PAUSED) {
            downloadFile.status = 0
            this.fileDownloadStatus = 0
          } else {
            downloadFile.status = 0
            this.fileDownloadStatus = 0
          }
          logInfo(LogConstants.download,
            `Succeeded in querying a  task.taskId is ${downloadFile.taskId}  result: ${JSON.stringify(taskInfo.progress)}`);
          logInfo(LogConstants.download, ` result: ${JSON.stringify(taskInfo)}`);
          await DownloadFileMapper.getInstance().updateById(downloadFile)
        } else if (downloadFile.status === 2) {
          // 检测是否存在，并且更新任务状态（删除或者更新）
          let isExist = (await FileUtils.isExist(downloadFile.filePath))
          logInfo(LogConstants.download, `isExist is ${isExist}`)
          if (!isExist) {
            this.fileDownloadStatus = -1
            await DownloadFileMapper.getInstance().deleteById(downloadFile)
          } else {
            this.fileDownloadStatus = 2
          }
        }

      } catch (e) {
        logError(LogConstants.download, `${e}`)
      }
    }

  }

  setDownloadListener(task: request.agent.Task) {
    task.on("progress", (progress: request.agent.Progress) => {
      this.onProgress(task.tid, progress)
    })
    task.on("completed", () => {
      this.onCompleted(task.tid)
    })
    task.on("pause", (progress: request.agent.Progress) => {
      this.onPause(task.tid, progress)
    })
    task.on("resume", (progress: request.agent.Progress) => {
      this.onResume(task.tid, progress)
    })

    task.on("remove", (progress: request.agent.Progress) => {
      this.onRemove(task.tid, progress)
    })
    task.on("failed", (progress: request.agent.Progress) => {
      this.onFailed(task.tid, progress)
    })
    try {
      task.on("wait", (progress: request.agent.WaitingReason) => {
        this.onWait(task.tid, progress)
      })
    } catch (e) {
      logError(LogConstants.download, `添加wait事件监听异常${e}`)
    }
    try {
      task.on("faultOccur", (faults: request.agent.Faults) => {
        this.onFaultOccur(task.tid, faults)
      })
    } catch (e) {
      logError(LogConstants.download, `添加faultOccur事件监听异常${e}`)
    }


  }

  async onPause(taskId: string, progress: request.agent.Progress) {
    logInfo(LogConstants.download, `暂停任务：${taskId}`)
    let downloadFile: DownloadFile | null = await DownloadFileMapper.getInstance().getByTaskId(taskId)
    if (!downloadFile) {
      logInfo(LogConstants.download, `未找到下载任务：${taskId}`)
      return;
    }
    this.fileDownloadProgress = progress.processed / progress.sizes[0] * 100
    this.fileDownloadStatus = 0
    downloadFile.downloadedSize = progress.processed
    DownloadFileMapper.getInstance().updateById(downloadFile)
  }

  async onResume(taskId: string, progress: request.agent.Progress) {
    logInfo(LogConstants.download, `恢复任务：${taskId}`)
    let downloadFile: DownloadFile | null = await DownloadFileMapper.getInstance().getByTaskId(taskId)
    if (!downloadFile) {
      logInfo(LogConstants.download, `未找到下载任务：${taskId}`)
      return;
    }
    this.fileDownloadProgress = progress.processed / progress.sizes[0] * 100
    this.fileDownloadStatus = 1
    downloadFile.downloadedSize = progress.processed
    DownloadFileMapper.getInstance().updateById(downloadFile)
  }

  async onRemove(taskId: string, progress: request.agent.Progress) {
    logInfo(LogConstants.download, `移除任务：${taskId}`)
    // let downloadFile: DownloadFile | null = await DownloadFileMapper.getInstance().getByTaskId(taskId)
    // if (!downloadFile) {
    //   logInfo(LogConstants.download, `未找到下载任务：${taskId}`)
    //   return;
    // }
    // this.fileDownloadProgress = progress.processed / progress.sizes[0] * 100
    // this.fileDownloadStatus = 1
    // downloadFile.downloadedSize = progress.processed
    // DownloadFileMapper.getInstance().updateById(downloadFile)
  }

  async onFailed(taskId: string, progress: request.agent.Progress) {
    logInfo(LogConstants.download, `任务失败：${taskId}`)
    // let downloadFile: DownloadFile | null = await DownloadFileMapper.getInstance().getByTaskId(taskId)
    // if (!downloadFile) {
    //   logInfo(LogConstants.download, `未找到下载任务：${taskId}`)
    //   return;
    // }
    // this.fileDownloadProgress = progress.processed / progress.sizes[0] * 100
    // this.fileDownloadStatus = 1
    // downloadFile.downloadedSize = progress.processed
    // DownloadFileMapper.getInstance().updateById(downloadFile)
  }

  async onWait(taskId: string, reason: request.agent.WaitingReason) {
    logInfo(LogConstants.download, `任务等待：${taskId}`)
    // let downloadFile: DownloadFile | null = await DownloadFileMapper.getInstance().getByTaskId(taskId)
    // if (!downloadFile) {
    //   logInfo(LogConstants.download, `未找到下载任务：${taskId}`)
    //   return;
    // }
    // this.fileDownloadProgress = progress.processed / progress.sizes[0] * 100
    // this.fileDownloadStatus = 1
    // downloadFile.downloadedSize = progress.processed
    // DownloadFileMapper.getInstance().updateById(downloadFile)
  }

  async onFaultOccur(taskId: string, faults: request.agent.Faults) {
    logInfo(LogConstants.download, `任务onFaultOccur：${taskId}`)
    // let downloadFile: DownloadFile | null = await DownloadFileMapper.getInstance().getByTaskId(taskId)
    // if (!downloadFile) {
    //   logInfo(LogConstants.download, `未找到下载任务：${taskId}`)
    //   return;
    // }
    // this.fileDownloadProgress = progress.processed / progress.sizes[0] * 100
    // this.fileDownloadStatus = 1
    // downloadFile.downloadedSize = progress.processed
    // DownloadFileMapper.getInstance().updateById(downloadFile)
  }


  async onProgress(taskId: string, progress: request.agent.Progress) {
    logInfo(LogConstants.download, "download receivedSize:" + progress.processed + " totalSize:" + progress.sizes[0]);
    this.fileDownloadProgress = progress.processed / progress.sizes[0] * 100

    // await NotificationUtils.notificationDownloading(getContext(this), videoFile.id,
    //   this.movieDetailViewModel.movieInfoData.title, (progress.processed / progress.sizes[0] * 100))
    let downloadFile: DownloadFile | null = await DownloadFileMapper.getInstance().getByTaskId(taskId)
    if (!downloadFile) {
      logInfo(LogConstants.download, `未找到下载任务：${taskId}`)
      return;
    }
    downloadFile.downloadedSize = progress.processed
    downloadFile.fileSize = progress.sizes[0]
    DownloadFileMapper.getInstance().updateById(downloadFile)
  }

  async onCompleted(taskId: string) {
    logInfo(LogConstants.download, `任务完成：${taskId}`)
    // fs.closeSync(file.fd);
    let downloadFile: DownloadFile | null = await DownloadFileMapper.getInstance().getByTaskId(taskId)
    if (!downloadFile) {
      logInfo(LogConstants.download, `未找到下载任务：${taskId}`)
      return;
    }
    try {
      let task: request.agent.Task =
        await request.agent.getTask(this.context?.getHostContext(), downloadFile.taskId, "123456789")
      if (await FileUtils.moveFile(task.config.saveas!, downloadFile.filePath)) {
        downloadFile.status = 2;
        downloadFile.downloadedSize = downloadFile.fileSize
        downloadFile.downloadedTime = new Date().getTime()
        DownloadFileMapper.getInstance().updateById(downloadFile)
        ResourceService.getInstance().removeTask(taskId)
        this.fileDownloadProgress = 100
        this.fileDownloadStatus = 2
      }
    } catch (error) {
      logInfo(LogConstants.download, `下载完成异常：${error}`)
    }
  }
}