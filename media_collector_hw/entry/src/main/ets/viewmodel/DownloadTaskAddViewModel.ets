import { LogConstants } from '../common/LogConstants';
import { MovieService } from '../service/MovieService';
import { logError, logInfo } from '../utils/LogUtils';
import { HttpCancel } from '../utils/HttpUtil';
import { ClickUtil } from '@pura/harmony-utils';
import { LibraryService } from '../service/LibraryService';
import { BaseSelectItem } from '../model/BaseData';
import { CollectionService } from '../service/CollectionService';
import { HMRouterMgr } from '@hadss/hmrouter';
import { EntityEditPageParam } from '../view/movie/edit/MovieEditPage';
import { CartoonService } from '../service/CartoonService';
import { TvService } from '../service/TvService';
import { DownloadTaskInfoResponseVO } from '../model/DownloadTaskData';

@Observed
export class TagSelectItem {
  name: string = '';
  selected: boolean = false;
}

@Observed
export class DownloadTaskAddViewModel {
  protected httpCancel: HttpCancel = new HttpCancel();
  loading: boolean = false;
  saveLoading: boolean = false;
  areaHeight: number = 50


  async init(param: DownloadTaskInfoResponseVO) {

  }

  async save() {
  }





  destroy() {
  }
}