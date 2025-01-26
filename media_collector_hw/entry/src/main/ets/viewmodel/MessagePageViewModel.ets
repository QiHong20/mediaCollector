import { WebsocketMessage } from '../service/WebsocketService';
import { BaseDatasource } from '../utils/BaseDatasource';
import { HttpCancel } from '../utils/HttpUtil';
import { MessagePageParam } from '../view/message/MessagePage';



/**
 *ExitAppLifecycle 添加了动画。所以需要添加Observed
 */
@Observed
export class MessagePageViewModel {
  loading: boolean = false;
  messageDatasource: BaseDatasource<WebsocketMessage> = new BaseDatasource<WebsocketMessage>()
  messageDataOrigin: Array<WebsocketMessage> = []
  httpCancel: HttpCancel = new HttpCancel()
  isSearching: boolean = false;
  type: number = 0;

  async init(param: MessagePageParam) {
    this.messageDataOrigin = param.messageList
    this.messageDatasource.setData(param.messageList)
  }


  destroy() {
    this.httpCancel.cancel()
  }
}

