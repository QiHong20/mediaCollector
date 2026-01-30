import { HttpCancel } from '../utils/HttpUtil';
import { DownloadTaskInfoResponseVO, TreeDownloadFileInfo } from '../model/DownloadTaskData';
import { logInfo } from '../utils/LogUtils';
import { LogConstants } from '../common/LogConstants';
import { DownloadTaskService } from '../service/DownloadTaskService';
import { HMRouterMgr } from '@hadss/hmrouter';


@Observed
export class DownloadTaskSelectFileViewModel {
  protected httpCancel: HttpCancel = new HttpCancel();
  loading: boolean = false;
  saveLoading: boolean = false;
  areaHeight: number = 50
  treeRoot: TreeDownloadFileInfo = new TreeDownloadFileInfo();
  data: DownloadTaskInfoResponseVO = new DownloadTaskInfoResponseVO();

  async init(param: DownloadTaskInfoResponseVO) {
    this.data = param
    this.treeRoot = param.fileTree[0]
  }

  async save() {
    //获取选中的文件
    this.saveLoading = true
    let selectedFiles: TreeDownloadFileInfo[] = this.getSelectedFiles([this.treeRoot])
    let pathList = selectedFiles.map(v => v.id)
    //提交
    logInfo(LogConstants.component, `选中的文件：${JSON.stringify(pathList)}`)

    await DownloadTaskService.getInstance().add({
      url: this.data.magnetUrl,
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


  destroy() {
  }
}