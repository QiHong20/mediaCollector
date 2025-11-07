import _ from '@wolfx/lodash';
import { LogConstants } from '../common/LogConstants';
import { DownloadFile } from '../db/entity/DownloadFile';
import { DownloadFileMapper } from '../db/mapper/DownloadFileMapper';
import { CartoonInfoResponseVO, CartoonListResponseVO, CartoonPageShowVO } from '../model/CartoonData';
import { CartoonService } from '../service/CartoonService';
import { ResourceService } from '../service/ResourceService';
import { UserEntityService } from '../service/UserEntityService';
import { BaseDatasource } from '../utils/BaseDatasource';
import { logError, logInfo } from '../utils/LogUtils';
import { BaseDetailViewModel } from './base/BaseDetailViewModel';
import { request } from '@kit.BasicServicesKit';
import { FileUtils } from '../utils/FileUtils';
import { fileUri, fileIo as fs } from '@kit.CoreFileKit';


export interface SameAuthorCartoonData {
  name: string;
  authorId: number;
  entityList: BaseDatasource<CartoonListResponseVO>;
}

@Observed
export class CartoonDetailViewModel extends BaseDetailViewModel {
  type: string = 'cartoon';

  getId(): number {
    return this.cartoonId;
  }

  cartoonId: number = 0;
  data: CartoonInfoResponseVO = new CartoonInfoResponseVO()
  sameAuthorCartoonData?: SameAuthorCartoonData
  relationCartoonData?: BaseDatasource<CartoonListResponseVO>
  pageData: BaseDatasource<CartoonPageShowVO> = new BaseDatasource()
  episodeData: BaseDatasource<CartoonListResponseVO> = new BaseDatasource()
  sameNameCartoonData?: BaseDatasource<CartoonListResponseVO>
  userRate: number = 0

  async initHandle() {
    this.loading = true;
    this.data =

      await CartoonService.getInstance()
        .info(this.cartoonId, { needInfo: true, needPreview: true, needRelation: true },
          { httpCancel: this.httpCancel })

    if (this.data.pageList) {
      this.pageData.setData(this.data.pageList.map(v => {
        return _.assign(new CartoonPageShowVO(), v);
      }))
    }
    if (this.data.episodeList) {
      this.episodeData.setData(this.data.episodeList.map(v => {
        return _.assign(new CartoonListResponseVO(), v);
      }))
    }

    if (this.data.sameAuthorList?.authorName && this.data.sameAuthorList.cartoonList.length > 0) {
      let temp: SameAuthorCartoonData = { name: '', authorId: 0, entityList: new BaseDatasource() }
      temp.name = this.data.sameAuthorList.authorName
      temp.authorId = this.data.sameAuthorList.authorId
      temp.entityList.setData(this.data.sameAuthorList.cartoonList.map(v => {
        return _.assign(new CartoonListResponseVO(), v);
      }))
      this.sameAuthorCartoonData = temp;

    }

    if (this.data.relationList.length > 0) {
      this.relationCartoonData = new BaseDatasource()
      this.relationCartoonData.setData(this.data.relationList.map(v => {
        return _.assign(new CartoonListResponseVO(), v);
      }))
    }
    if (this.data.sameNameList.length > 0) {
      this.sameNameCartoonData = new BaseDatasource()
      this.sameNameCartoonData.setData(this.data.sameNameList.map(v => {
        return _.assign(new CartoonListResponseVO(), v);
      }))
    }
    this.userRate = this.data.userRate

    this.loading = false;
  }

  async rate(value: number) {
    await UserEntityService.getInstance().rate({
      entityId: this.cartoonId,
      libraryId: this.data.libraryId,
      rate: value
    }, { httpCancel: this.httpCancel })
  }

  protected initViewed(): number {
    return this.data.viewed
  }

  async getDownloadFiles(): Promise<DownloadFile[]> {
    let downloadFiles: DownloadFile[] = await DownloadFileMapper.getInstance().selectByCartoonId(this.data.id)
    logInfo(LogConstants.download,
      `check download cartoon is ${this.data.id},downloadFiles is ${JSON.stringify(downloadFiles)}`)
    return downloadFiles;
  }

  async createPageDownloadTask(folder: string, page: CartoonPageShowVO): Promise<request.agent.Task> {
    logInfo(LogConstants.download, `开始下载 cartoon page:${JSON.stringify(page)}`)
    let url = ResourceService.getInstance().getCartoonPageDownloadUrl({ id: page.id })
    let fileName = `${page.title}`
    // 创建下载任务            添加监听，回写数据库，刷新通知进度
    let completeSavePath: string =
      `${folder}/${this.data.title}/${fileName}`;
    const parentFile1 = new fileUri.FileUri(`${folder}/${this.data.title}`).path;
    if (!fs.accessSync(parentFile1, fs.AccessModeType.EXIST)) {
      logInfo(LogConstants.download, `创建父级文件夹:${parentFile1}`)
      fs.mkdirSync(parentFile1)
    }
    let task: request.agent.Task | null = await ResourceService.getInstance().download(
      this.context?.getHostContext()!,
      {
        url,
        completeSavePath,
        title: fileName,
        description: fileName,
        fileName,

      }
    );
    if (!task) {
      logError(LogConstants.download, `下载失败:${JSON.stringify(task)}`)
      throw Error("下载失败")
    }
    this.setDownloadListener( task)

    // 入库
    let downloadFile: DownloadFile = new DownloadFile()
    downloadFile.taskId = task.tid
    downloadFile.fileName = fileName
    downloadFile.filePath = completeSavePath
    downloadFile.cartoonId = this.data.id
    downloadFile.cartoonPageId = page.id
    downloadFile.libraryId = this.data.libraryId
    // downloadFile.type=this.movieDetailViewModel.movieInfoData.
    downloadFile.downloadTime = new Date().getTime()
    await DownloadFileMapper.getInstance().save(downloadFile)
    return task;
  }

  protected async downloadFileHandle(folder: string): Promise<void> {
    if (this.fileDownloadStatus !== -1) {
      return;
    }
    this.fileDownloadStatus = 1;
    let taskList: Array<request.agent.Task> = []

    for (let page of this.data.pageList!) {
      taskList.push(await this.createPageDownloadTask(folder, page));
    }


    //添加任务组
    let config: request.agent.GroupConfig = {
      notification: {
        title: this.data.title,
        text: this.data.title
      },
    };
    try {
      let gid = await request.agent.createGroup(config);
      await request.agent.attachGroup(gid, taskList.map(v => v.tid))
    } catch (error) {
      logError(LogConstants.download, `创建任务组失败:${error}`)
    }
    taskList.forEach(async v => {
      // 启动下载
      try {
      await   v.start()
        await awaitTime(50)
      } catch (e) {
        logError(LogConstants.download, `启动下载失败:${v.tid}`)
      }
    })


  }

}
export function awaitTime(timeout:number):Promise<void>{
  return new Promise((resolve, reject) => {
    setTimeout(() => {
      resolve()
    }, timeout)
  })
}
