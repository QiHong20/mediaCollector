import { HMRouterMgr } from '@hadss/hmrouter';
import { ClickUtil } from '@pura/harmony-utils';
import _ from '@wolfx/lodash';
import { LogConstants } from '../common/LogConstants';
import { PageConstant } from '../constant/PageConstant';
import {
  DownloadTaskInfoResponseVO,
  DownloadTaskListResponseVO,
  DownloadTaskNoticeVO,
  TreeDownloadFileInfo
} from '../model/DownloadTaskData';
import { LibraryListResponseVO } from '../model/LibraryData';
import { DownloadTaskService } from '../service/DownloadTaskService';
import { LibraryService } from '../service/LibraryService';
import { WebsocketMessage, WebsocketService } from '../service/WebsocketService';
import { BaseDatasource } from '../utils/BaseDatasource';
import { HttpCancel } from '../utils/HttpUtil';
import { logInfo } from '../utils/LogUtils';
import { WindowUtils } from '../utils/WindowUtils';


export interface SearchTypeVO {
  type: number;
  name: string;
}

/**
 *ExitAppLifecycle 添加了动画。所以需要添加Observed
 */
@Observed
export class DownloadPageViewModel {
  loading: boolean = false;
  saveLoading: boolean = false;
  searchDatasource: BaseDatasource<DownloadTaskListResponseVO> = new BaseDatasource<DownloadTaskListResponseVO>()
  httpCancel: HttpCancel = new HttpCancel()
  isSearching: boolean = false;
  type: number = 0;
  text: string = ''
  magnetInputValue: string = ''
  private taskUpdateFun?: (data: WebsocketMessage) => void;
  /**
   * 库列表
   */
  libraryList: Array<LibraryListResponseVO> = []

  async init() {
    this.taskUpdateFun = (data: WebsocketMessage) => {
      this.refreshTaskHandle(data)
    }
    WebsocketService.on(WindowUtils.context, `downloadTask`, this.taskUpdateFun)
    this.libraryList = await LibraryService.getInstance().list({ httpCancel: this.httpCancel })
    this.search()
  }

  destroy() {
    WebsocketService.off(WindowUtils.context, `downloadTask`, this.taskUpdateFun!)
    this.httpCancel.cancel()
  }

  refreshTaskHandle(data: WebsocketMessage) {
    if (data.subEvent !== 'status') {
      return;
    }
    logInfo(LogConstants.component, `refreshTaskHandle${JSON.stringify(data)}`)

    let downloadTaskNotice: DownloadTaskNoticeVO = data.payload as DownloadTaskNoticeVO
    this.searchDatasource.data.forEach(v => {
      if (v.infoHash === downloadTaskNotice.infoHash) {
        v.progress = downloadTaskNotice.progress
        v.downloadSpeed = downloadTaskNotice.downloadSpeed
        v.uploadSpeed = downloadTaskNotice.uploadSpeed
        v.downloaded = downloadTaskNotice.downloaded
        v.torrentState = downloadTaskNotice.torrentState

      }
    })


  }

  async deleteTask(item: DownloadTaskListResponseVO, needDeleteFile: boolean) {
    await DownloadTaskService.getInstance()
      .delete({ taskId: item.id, needDeleteFiles: needDeleteFile }, { httpCancel: this.httpCancel })

    //刷新
    this.search()

  }
  //
  // async submitTask() {
  //   // 获取下载文件详情
  //   let res =
  //     await DownloadTaskService.getInstance().info({ url: this.magnetInputValue }, { httpCancel: this.httpCancel })
  //   logInfo(LogConstants.http, `正在获取种子详情${JSON.stringify(res)}`)
  //
  //   res = _.assign(new DownloadTaskInfoResponseVO(), res)
  //   //res需要重新clone 用于双向绑定init
  //   let fileTree = this._initTree(res.fileTree)
  //   res.fileTree = fileTree
  //   res.fileTree[0].selectedFileCount = res.downloadFileCount
  //   res.fileTree[0].itemCount = res.downloadFileCount
  //   //跳转详情页面
  //   HMRouterMgr.push({ pageUrl: PageConstant.DownloadTaskAddPage, param: res }, {
  //
  //     onResult: () => {
  //       this.search()
  //     }
  //   })
  //   //详情页面确认下载文件
  //
  // }

  _initTree(fileTree: TreeDownloadFileInfo[]): TreeDownloadFileInfo[] {
    let target = fileTree.map(v => {
      v.children = this._initTree(v.children)

      let res = _.assign(new TreeDownloadFileInfo(), v)
      if (res.isFile) {
        res.selectedFileCount = 1
        res.itemCount = 1
      } else {
        res.selectedFileCount = res.children.map(vv => vv.selectedFileCount).reduce((sum, current) => sum + current, 0);
        res.itemCount = res.children.map(vv => vv.itemCount).reduce((sum, current) => sum + current, 0);
      }


      v.children.forEach(v => v.parent = res)
      return res;
    })
    return target;
  }

  search() {
    let that = this;
    this.loading = true
    this.httpCancel.init()
    ClickUtil.debounce(async () => {
      this.isSearching = true;
      let searchAllRes =
        await DownloadTaskService
          .getInstance()
          .list({ keyword: this.text }, { httpCancel: this.httpCancel })
      this.loading = false;
      that.searchDatasource.setData(searchAllRes.map(v => {
        return _.assign(new DownloadTaskListResponseVO(), v);
      }))
      this.isSearching = false;
    }, 500, "search")
  }
}

