import { LogConstants } from '../common/LogConstants';
import { logError, logInfo } from '../utils/LogUtils';
import { HttpCancel } from '../utils/HttpUtil';
import { HMRouterMgr } from '@hadss/hmrouter';
import { ActorEditPageParam } from '../view/actor/edit/ActorEditPage';
import { ActorService } from '../service/ActorService';

@Observed
export class TagSelectItem {
  name: string = '';
  selected: boolean = false;
}

@Observed
export class ActorEditViewModel {
  actorId?: number;
  protected httpCancel: HttpCancel = new HttpCancel();
  loading: boolean = false;
  saveLoading: boolean = false;
  areaHeight: number = 50
  name: string = ''
  originalName: string = ''
  plot: string = ''
  libraryId: number = 0

  tagType: string = 'tag'

  async init(param: ActorEditPageParam) {
    this.actorId = param.id
    try {
      this.loading = true;
      let data =
        await ActorService.getInstance()
          .info(this.actorId!,  { httpCancel: this.httpCancel })
      logInfo(LogConstants.component, `movieInfoData is ${JSON.stringify(data)}`)
      this.name = data.name
      this.originalName= data.originalName
      this.plot = data.plot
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

  }

  async save() {
    this.saveLoading = true;
      await ActorService.getInstance().update({
        id: this.actorId!,
        name:this.name,
        plot:this.plot,
        originalName:this.originalName
      }, {
        httpCancel: this.httpCancel
      })
    this.saveLoading = false;
    HMRouterMgr.pop()
  }




  destroy() {
  }
}