import { LogConstants } from '../common/LogConstants';
import { BaseDatasource } from '../utils/BaseDatasource';
import { logError } from '../utils/LogUtils';
import { HttpCancel } from '../utils/HttpUtil';
import { LibraryService } from '../service/LibraryService';
import { LibraryListResponseVO } from '../model/LibraryData';


@Observed
export class LibraryManagerViewModel {
  list: BaseDatasource<LibraryListResponseVO> = new BaseDatasource();
  loading: boolean = false;
  protected httpCancel: HttpCancel = new HttpCancel();

  async init() {
    try {
      this.loading = true;
      let res =

        await LibraryService.getInstance()
          .list({ httpCancel: this.httpCancel })
      this.list.setData(res)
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
}