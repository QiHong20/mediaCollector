import { LogConstants } from '../../common/LogConstants';
import { UserEntityService } from '../../service/UserEntityService';
import { WebsocketMessage, WebsocketService } from '../../service/WebsocketService';
import { HttpCancel } from '../../utils/HttpUtil';
import { logError, logInfo } from '../../utils/LogUtils';

@Observed
export abstract class BaseDetailViewModel {
  abstract type: string;
  loading: boolean = false;
  context?: Context;
  protected abstract initHandle();
  protected  httpCancel: HttpCancel = new HttpCancel();

  viewed: number = 0;
  private fun?: (data: WebsocketMessage) => void;

  async init(context: Context) {
    try {
      await this.initHandle()
      this.viewed = this.initViewed()

      this.fun = (data: WebsocketMessage) => {
        this.refreshInfoHandle(data)
      }
      WebsocketService.on(context, `refreshInfo`, this.fun)

    } catch (e) {
      logError(LogConstants.component, `error is ${e}`)
    }
  }

  destroy() {
    if(this.context){
      WebsocketService.off(this.context, `refreshInfo`, this.fun!)
    }
    this.httpCancel.cancel()
  }

  protected abstract initViewed(): number;

  protected abstract downloadFileHandle();

  async downloadFile() {
    try {
      this.downloadFileHandle()
    } catch (e) {
      logError(LogConstants.component, `error is ${e}`)
    }
  }

  abstract getId(): number;

  toggleViewed() {
    if (this.viewed === 1) {
      UserEntityService.getInstance().unViewed(this.type, this.getId(),{httpCancel:this.httpCancel})
      this.viewed = 0
    } else {
      UserEntityService.getInstance().viewed(this.type, this.getId(),{httpCancel:this.httpCancel})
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