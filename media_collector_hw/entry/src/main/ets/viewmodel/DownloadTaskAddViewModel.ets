import { HttpCancel } from '../utils/HttpUtil';
import { TreeDownloadFileInfo } from '../model/DownloadTaskData';
import { logInfo } from '../utils/LogUtils';
import { LogConstants } from '../common/LogConstants';
import { DownloadTaskService } from '../service/DownloadTaskService';
import { HMRouterMgr } from '@hadss/hmrouter';
import { LibraryService } from '../service/LibraryService';
import { LibraryListResponseVO } from '../model/LibraryData';
import { ToastUtil } from '@pura/harmony-utils';


@Observed
export class DownloadTaskAddViewModel {
  protected httpCancel: HttpCancel = new HttpCancel();
  loading: boolean = false;
  saveLoading: boolean = false;
  selectFileLoading: boolean = false;
  areaHeight: number = 50
  treeRoot: TreeDownloadFileInfo = new TreeDownloadFileInfo();
  // data: DownloadTaskInfoResponseVO = new DownloadTaskInfoResponseVO();
  magnetUrl: string = ''
  librarySelectList: Array<SelectOption> = []
  libraryList: LibraryListResponseVO[] = []

  async init() {
    // this.data = param
    // this.treeRoot = param.fileTree[0]
    //获取库列表
    this.libraryList = await LibraryService.getInstance().list({ httpCancel: this.httpCancel })

    this.librarySelectList = this.libraryList.map(v => {
      let a: SelectOption = {
        value: v.name
      }
      return a;
    });
  }

  async save() {
    //获取选中的文件
    this.saveLoading = true
    let selectedFiles: TreeDownloadFileInfo[] = this.getSelectedFiles([this.treeRoot])
    let pathList = selectedFiles.map(v => v.id)
    //提交
    logInfo(LogConstants.component, `选中的文件：${JSON.stringify(pathList)}`)

    await DownloadTaskService.getInstance().add({
      url: this.magnetUrl,
      fileList: pathList
    }, { httpCancel: this.httpCancel })
    logInfo(LogConstants.component, `添加任务成功`)

    //返回上一页
    this.saveLoading = false
    HMRouterMgr.pop()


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

  selectFile() {
    try {
      this.selectFileLoading = true;
      if (!this.magnetUrl) {
        ToastUtil.showShort("请输入磁力链接")
        return;
      }
      //TODO 获取该磁力链接的文件树

      //TODO 跳转文件选择页面


    } finally {
      this.selectFileLoading = false
    }
  }

  destroy() {
  }
}