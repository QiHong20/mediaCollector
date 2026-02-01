import { HttpCancel } from '../utils/HttpUtil';
import { DownloadFileInfoVO, DownloadTaskInfoResponseVO, TreeDownloadFileInfo } from '../model/DownloadTaskData';
import { logInfo } from '../utils/LogUtils';
import { LogConstants } from '../common/LogConstants';
import { DownloadTaskService } from '../service/DownloadTaskService';
import { HMRouterMgr } from '@hadss/hmrouter';
import { LibraryService } from '../service/LibraryService';
import { LibraryListResponseVO } from '../model/LibraryData';
import { ToastUtil } from '@pura/harmony-utils';
import _ from '@wolfx/lodash';
import { PageConstant } from '../constant/PageConstant';


@Observed
export class DownloadTaskAddViewModel {
  protected httpCancel: HttpCancel = new HttpCancel();
  loading: boolean = false;
  saveLoading: boolean = false;
  selectFileLoading: boolean = false;
  areaHeight: number = 50
  libraryId: number = -1
  treeRoot: TreeDownloadFileInfo = new TreeDownloadFileInfo();
  // data: DownloadTaskInfoResponseVO = new DownloadTaskInfoResponseVO();
  magnetUrl: string = ''
  fileList: number[] = []
  originFileList: DownloadFileInfoVO[] = []
  librarySelectList: Array<SelectOption> = []
  libraryList: LibraryListResponseVO[] = []

  async init() {
    // this.data = param
    // this.treeRoot = param.fileTree[0]
    //获取库列表
    this.libraryList = await LibraryService.getInstance().list({ httpCancel: this.httpCancel })
    this.libraryId = this.libraryList[0].id
    this.librarySelectList = this.libraryList.map(v => {
      let a: SelectOption = {
        value: v.name
      }
      return a;
    });
  }

  async save() {
    //获取选中的文件
    try {

      this.saveLoading = true
      if (!this.magnetUrl) {
        ToastUtil.showShort("请输入磁力链接")
        return;
      }

      await DownloadTaskService.getInstance().add({
        magnetUrl: this.magnetUrl,
        fileList: this.fileList,
        libraryId: this.libraryId,
      }, { httpCancel: this.httpCancel })
      logInfo(LogConstants.component, `添加任务成功`)
      //返回上一页

      HMRouterMgr.pop()
    } finally {
      this.saveLoading = false
    }

  }

  getSelectedFiles(data: TreeDownloadFileInfo[]) {

    let result: TreeDownloadFileInfo[] = []
    data.forEach(v => {

      if (v.isFile) {
        if (v.selectStatus === 1) {
          result.push(v)
        }
      } else {
        if (v.children.length > 0) {
          let t = (this.getSelectedFiles(v.children))
          if (t.length > 0) {
            result.push(...t)
          }
        }
      }
    })
    return result


  }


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

  async selectFile() {
    try {
      this.selectFileLoading = true;
      if (!this.magnetUrl) {
        ToastUtil.showShort("请输入磁力链接")
        return;
      }
      logInfo(LogConstants.http, `正在获取种子详情${this.magnetUrl}`)

      // 获取该磁力链接的文件树
      let magnetInfo = await DownloadTaskService.getInstance().info({ magnetUrl: this.magnetUrl }, {
        connectTimeout: 30000,
        readTimeout: 30000,
        httpCancel: this.httpCancel
      })
      this.originFileList = magnetInfo.fileList
      //x 跳转文件选择页面

      // 获取下载文件详情

      logInfo(LogConstants.download, `种子详情${JSON.stringify(magnetInfo)}`)

      magnetInfo = _.assign(new DownloadTaskInfoResponseVO(), magnetInfo)
      //res需要重新clone 用于双向绑定init
      let fileTree = this._initTree(magnetInfo.fileTree)
      magnetInfo.fileTree = fileTree
      magnetInfo.fileTree[0].selectedFileCount = magnetInfo.downloadFileCount
      magnetInfo.fileTree[0].itemCount = magnetInfo.downloadFileCount
      //跳转详情页面
      HMRouterMgr.push({ pageUrl: PageConstant.DownloadTaskSelectFilePage, param: magnetInfo }, {
        onResult: async (param) => {
          if (param && param.result) {
            logInfo(LogConstants.component, `onResult${JSON.stringify(param.result)}`)
            this.fileList = param.result as number[]
            logInfo(LogConstants.component, `添加任务成功`)
          }

        }
      })

      // HMRouterMgr.push({ pageUrl: PageConstant.DownloadTaskSelectFilePage, param: magnetInfo })


    } finally {
      this.selectFileLoading = false
    }
  }

  destroy() {
  }
}