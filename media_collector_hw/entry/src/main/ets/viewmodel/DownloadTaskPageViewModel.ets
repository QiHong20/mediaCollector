import { ClickUtil } from '@pura/harmony-utils';
import _ from '@wolfx/lodash';
import { DownloadTaskListResponseVO } from '../model/DownloadTaskData';
import { LibraryListResponseVO } from '../model/LibraryData';
import { DownloadTakService } from '../service/DownloadTaskService';
import { LibraryService } from '../service/LibraryService';
import { BaseDatasource } from '../utils/BaseDatasource';
import { HttpCancel } from '../utils/HttpUtil';


export interface SearchTypeVO {
  type: number;
  name: string;
}

/**
 *ExitAppLifecycle 添加了动画。所以需要添加Observed
 */
@Observed
export class DownloadPageViewModel {
  loading: boolean = false;
  saveLoading: boolean = false;
  searchDatasource: BaseDatasource<DownloadTaskListResponseVO> = new BaseDatasource<DownloadTaskListResponseVO>()
  httpCancel: HttpCancel = new HttpCancel()
  isSearching: boolean = false;
  type: number = 0;
  text: string = ''
  magnetInputValue: string = ''
  /**
   * 库列表
   */
  libraryList: Array<LibraryListResponseVO> = []

  submitTask() {
    // DownloadTakService.getInstance().add()
  }

  search() {
    let that = this;
    this.loading = true
    this.httpCancel.init()
    ClickUtil.debounce(async () => {
      this.isSearching = true;
      let searchAllRes =
        await DownloadTakService
          .getInstance()
          .list({ keyword: this.text }, { httpCancel: this.httpCancel })
      this.loading = false;
      that.searchDatasource.setData(searchAllRes.map(v => {
        return _.assign(new DownloadTaskListResponseVO(), v);
      }))
      this.isSearching = false;
    }, 500, "search")
  }

  destroy() {
    this.httpCancel.cancel()
  }

  async init() {
    this.libraryList = await LibraryService.getInstance().list({ httpCancel: this.httpCancel })
    this.search()
  }
}

