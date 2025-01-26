import { BaseEntityData } from '../../model/BaseData';

import { WebsocketMessage, WebsocketService } from '../../service/WebsocketService';
import _ from '@wolfx/lodash';
import { HttpCancel } from '../../utils/HttpUtil';

@Observed
export abstract class BaseCardViewModel {
  loading: boolean = false;
  data?: BaseEntityData;
  abstract cardType: string
  context?: Context;
  protected httpCancel: HttpCancel = new HttpCancel()
  private fun?: (data: WebsocketMessage) => void;

  init(context: Context, data: BaseEntityData) {
    this.httpCancel.init()
    this.data = data;
    this.context = context
    this.fun = (data: WebsocketMessage) => {
      if (this.cardType !== data.subEvent) {
        return;
      }
      this.refreshInfoHandle(data)
    }
    WebsocketService.on(context, `refreshInfo`, this.fun)
  }

  destroy() {
    if (this.context) {
      WebsocketService.off(this.context, `refreshInfo`, this.fun!)
    }
  }

  /**
   * 刷新数据
   * @returns
   */
  async refreshInfoHandle(data: WebsocketMessage): Promise<void> {
    let dataId = data.payload as number
    if (dataId !== this.data?.id) {
      return;
    }
    try {
      this.loading = true;
      let newData = await this.getInfo(this.data.id)
      _.assign(this.data, newData)
    } finally {
      setTimeout(() => {
        this.loading = false;
      }, 1000)
    }
  }


  abstract getInfo(id: number): Promise<BaseEntityData>;
}


