import _ from '@wolfx/lodash';
import { LogConstants } from '../common/LogConstants';
import { DownloadFileMapper } from '../db/mapper/DownloadFileMapper';
import { ActorListResponseVO } from '../model/ActorData';
import { MovieInfoResponseVO, MovieListResponseVO, MoviePreviewListResponseVO } from '../model/MovieData';
import { MovieService } from '../service/MovieService';
import { BaseDatasource } from '../utils/BaseDatasource';
import { logError, logInfo } from '../utils/LogUtils';
import { request } from '@kit.BasicServicesKit';
import { ResourceService } from '../service/ResourceService';
import { FileUtils } from '../utils/FileUtils';
import { DownloadFile } from '../db/entity/DownloadFile';
import { BaseDetailViewModel } from './base/BaseDetailViewModel';
import { HMRouterMgr } from '@hadss/hmrouter';
import { PageConstant } from '../constant/PageConstant';
import { PlayerParam } from '../view/video/VideoPlayerPage';
import { UserEntityService } from '../service/UserEntityService';


export interface CollectionEntityDataItem {
  name: string;
  entityList: BaseDatasource<MovieListResponseVO>;
}

export interface SameActorMovieData {
  name: string;
  actorId: number;
  entityList: BaseDatasource<MovieListResponseVO>;
}

@Observed
export class MovieDetailViewModel extends BaseDetailViewModel {
  type: string = 'movie';
  movieId: number = 0;
  data: MovieInfoResponseVO = new MovieInfoResponseVO()
  actorList: BaseDatasource<ActorListResponseVO> = new BaseDatasource();
  collectionEntityDataList: Array<CollectionEntityDataItem> = []
  sameActorMovieData?: SameActorMovieData
  relationMovieData?: BaseDatasource<MovieListResponseVO>
  sameNameMovieData?: BaseDatasource<MovieListResponseVO>
  userRate: number = 0
  actorAmount: number = 0
  previewList: Array<MoviePreviewListResponseVO> = [];
  interviewList: Array<MoviePreviewListResponseVO> = [];
  otherList: Array<MoviePreviewListResponseVO> = [];
  /**
   * -1 待下载 0 暂停下载 1 正在下载 2 下载完成 3 下载失败
   */
  fileDownloadStatus: number = -1;
  fileDownloadProgress: number = 0;
  title: string = '';

  getId(): number {
    return this.movieId
  }

  async initHandle() {
    try {
      this.loading = true;
      this.data =

        await MovieService.getInstance()
          .info(this.movieId, {
            needInfo: true,
            needActor: true,
            needPreview: true,
            needRelation: true
          }, { httpCancel: this.httpCancel })
      logInfo(LogConstants.component, `movieInfoData is ${JSON.stringify(this.data)}`)

      this.title = this.data.title
      this.actorList.setData(this.data.actorShowList.map(v => {
        return _.assign(new ActorListResponseVO(), v);
      }))
      if (this.data.previewList) {
        this.previewList = this.data.previewList
      }
      if (this.data.interviewList) {
        this.interviewList = this.data.interviewList
      }
      if (this.data.otherList) {
        this.otherList = this.data.otherList
      }
      this.actorAmount = this.data.actorShowList.length

      for (let collectionsElement of this.data.sameCollectionMovieList) {
        let temp: CollectionEntityDataItem = { name: collectionsElement.name, entityList: new BaseDatasource() }
        temp.entityList.setData(collectionsElement.movieList.map(v => {
          return _.assign(new MovieListResponseVO(), v);
        }))
        this.collectionEntityDataList.push(temp)
      }
      if (this.data.moreActorMovieList.actorName &&
        this.data.moreActorMovieList.movieList.length > 0) {
        let temp: SameActorMovieData = { name: '', actorId: 0, entityList: new BaseDatasource() }
        temp.name = this.data.moreActorMovieList.actorName
        temp.actorId = this.data.moreActorMovieList.actorId
        temp.entityList.setData(this.data.moreActorMovieList.movieList.map(v => {
          return _.assign(new MovieListResponseVO(), v);
        }))
        this.sameActorMovieData = temp;
      }

      if (this.data.relationMovieList.length > 0) {
        this.relationMovieData = new BaseDatasource()
        this.relationMovieData.setData(this.data.relationMovieList.map(v => {
          return _.assign(new MovieListResponseVO(), v);
        }))
      }


      if (this.data.sameNameMovieList.length > 0) {
        this.sameNameMovieData = new BaseDatasource()
        this.sameNameMovieData.setData(this.data.sameNameMovieList.map(v => {
          return _.assign(new MovieListResponseVO(), v);
        }))
      }
      this.userRate = this.data.userRate


      animateTo({
        duration: 300,
        curve: Curve.EaseOut,
        playMode: PlayMode.Normal,
      }, () => {
        this.loading = false;
      })

    } catch (e) {
      logError(LogConstants.component, `error is ${e}`)

    }

    //查询该电影是否有关联的下载文件，检测是否已经下载了该文件
    let downloadFiles: DownloadFile[] = await DownloadFileMapper.getInstance().selectByMovieId(this.movieId)
    // let downloadFiles = await DownloadFileMapper.getInstance().list()
    logInfo(LogConstants.download,
      `check download movieId is ${this.movieId},downloadFiles is ${JSON.stringify(downloadFiles)}`)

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

          task.on("progress", (progress: request.agent.Progress) => {
            this.onProgress(task.tid, progress)
          })
          task.on("completed", () => {
            this.onCompleted(task.tid)
          })
          task.on("pause", (progress: request.agent.Progress) => {
            this.onPause(task.tid, progress)
          })


          downloadFile.downloadedSize = taskInfo.progress.processed
          downloadFile.fileSize = taskInfo.progress.sizes[0]
          this.fileDownloadProgress = taskInfo.progress.processed / taskInfo.progress.sizes[0] * 100
          if (taskInfo.progress.state === request.agent.State.COMPLETED) {
            // 完成的话完成后续的操作（移动任务文件

            this.onCompleted(task.tid)
            // let flag = await FileUtils.moveFile(taskInfo.saveas!, downloadFile.filePath)
            //
            // if (flag) {
            //   downloadFile.downloadedTime = new Date().getTime()
            //   downloadFile.status = 2
            //   this.fileDownloadStatus = 2
            //   await ResourceService.getInstance().removeTask(downloadFile.taskId)
            // }


          } else if (taskInfo.progress.state === request.agent.State.RUNNING) {
            downloadFile.status = 1
            this.fileDownloadStatus = 1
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

  async rate(value: number) {
    await UserEntityService.getInstance().rate({
      entityId: this.movieId,
      libraryId: this.data.libraryId,
      rate: value
    }, { httpCancel: this.httpCancel })
  }


  async downloadFileHandle(folder: string) {
    if (this.fileDownloadStatus !== -1) {
      return;
    }
    this.fileDownloadStatus = 1;


    let url = ResourceService.getInstance().getMovieDownloadUrl({ id: this.movieId })
    let videoFile = this.data.movieFiles.filter((v) => v.type === 0)[0]
    // let fileName = `${this.movieDetailViewModel.movieInfoData.id}-${videoFile.id}${FileUtils.getSuffixName(videoFile.filePath)}`
    let fileName =
      `${this.data.title}${FileUtils.getSuffixName(videoFile.filePath)}`

    // const documentSaveOptions = new picker.DocumentSaveOptions(); // 创建文件管理器选项实例
    // documentSaveOptions.newFileNames = [fileName]; // 保存文件名（可选）
    // const documentViewPicker = new picker.DocumentViewPicker(); // 创建文件选择器实例
    // let documentSaveResult: Array<string> = await documentViewPicker.save(documentSaveOptions)
    //
    // let URI = documentSaveResult[0];
    // logInfo(LogConstants.download, 'documentViewPicker.save to file succeed and URI is:' + URI);
    // logInfo(LogConstants.test, `${fileName}`)
    // let file = fs.openSync(URI, fs.OpenMode.READ_WRITE);
    // let policyInfo: fileShare.PolicyInfo = {
    //   uri: URI,
    //   operationMode: fileShare.OperationMode.READ_MODE,
    // };
    // let policies: Array<fileShare.PolicyInfo> = [policyInfo];
    // await fileShare.persistPermission(policies)


    //创建通知
    // await NotificationUtils.notificationDownloading(getContext(this), videoFile.id,
    //   this.movieDetailViewModel.movieInfoData.title, 0)

    // const URI = new fileUri.FileUri(folder + '/test.mp4').path;
    // const file = fs.openSync(URI, fs.OpenMode.CREATE | fs.OpenMode.READ_WRITE);
    // fs.writeSync(file.fd, 'Hello World!');
    // fs.closeSync(file.fd);
    // 创建下载任务            添加监听，回写数据库，刷新通知进度
    let completeSavePath: string = folder + '/' + fileName;

    let task: request.agent.Task | null = await ResourceService.getInstance().download(
      this.context?.getHostContext()!,
      {
        url,
        // savePath: folder+'/xxx.mp4',
        completeSavePath,
        title: this.data.title,
        description: this.data.title,
        fileName,
        progress: async (taskId: string, progress: request.agent.Progress) => {
          this.onProgress(taskId, progress)
        },
        complete: async (taskId: string) => {
          this.onCompleted(taskId);

        },
        pause: async (taskId: string, progress: request.agent.Progress) => {

          this.onPause(taskId, progress)
        },
      }
    )
    if (!task) {
      //TODO 报错
      return;
    }

    // 入库
    let downloadFile: DownloadFile = new DownloadFile()
    downloadFile.taskId = task.tid
    downloadFile.fileName = fileName
    downloadFile.filePath = completeSavePath
    downloadFile.movieId = this.data.id
    downloadFile.movieFileId = videoFile.id
    downloadFile.libraryId = this.data.libraryId
    // downloadFile.type=this.movieDetailViewModel.movieInfoData.
    downloadFile.downloadTime = new Date().getTime()
    await DownloadFileMapper.getInstance().save(downloadFile)

    // 启动下载
    task.start()
  }

  protected initViewed(): number {
    return this.data.viewed
  }

  async play() {
    let param: PlayerParam = {
      movieFileId: this.data.movieFiles.filter(v => v.type === 0)[0].id,
      title: this.data.title
    }
    HMRouterMgr.push({
      pageUrl: PageConstant.VideoPlayerPage,
      param
    })
  }

  async onPause(taskId: string, progress: request.agent.Progress) {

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

  async onProgress(taskId: string, progress: request.agent.Progress) {
    logInfo(LogConstants.download,
      "download receivedSize:" + progress.processed + " totalSize:" + progress.sizes[0]);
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
    // fs.closeSync(file.fd);
    let downloadFile: DownloadFile | null = await DownloadFileMapper.getInstance().getByTaskId(taskId)
    if (!downloadFile) {
      logInfo(LogConstants.download, `未找到下载任务：${taskId}`)
      return;
    }
    try {
      let task: request.agent.Task =
        await request.agent.getTask(this.context?.getHostContext(), downloadFile.taskId, "123456789")
      if(await FileUtils.moveFile(task.config.saveas!, downloadFile.filePath)){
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