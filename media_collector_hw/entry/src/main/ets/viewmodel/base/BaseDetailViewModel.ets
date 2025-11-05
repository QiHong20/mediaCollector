import { LogConstants } from '../../common/LogConstants';
import { UserEntityService } from '../../service/UserEntityService';
import { WebsocketMessage, WebsocketService } from '../../service/WebsocketService';
import { HttpCancel } from '../../utils/HttpUtil';
import { logError, logInfo } from '../../utils/LogUtils';
import { picker } from '@kit.CoreFileKit';
import { common } from '@kit.AbilityKit';

@Observed
export abstract class BaseDetailViewModel {
  abstract type: string;
  loading: boolean = false;
  context?: UIContext;

  protected abstract initHandle();

  protected httpCancel: HttpCancel = new HttpCancel();
  viewed: number = 0;
  private fun?: (data: WebsocketMessage) => void;

  async init(context: UIContext) {
    try {
      await this.initHandle()
      this.viewed = this.initViewed()

      this.context = context;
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
        'documentViewPicker.save succeed and uri is:' + uri);
      this.downloadFileHandle(uri)

      // const testFilePath = new fileUri.FileUri(uri + '/test.txt').path;
      // const file = fs.openSync(testFilePath, fs.OpenMode.CREATE | fs.OpenMode.READ_WRITE);
      // fs.writeSync(file.fd, 'Hello World!');
      // fs.closeSync(file.fd);


    } catch (e) {
      logError(LogConstants.component, `error is ${e}`)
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
      this.initHandle()
    } finally {
      setTimeout(() => {
        this.loading = false;
      }, 1000)
    }
  }
}