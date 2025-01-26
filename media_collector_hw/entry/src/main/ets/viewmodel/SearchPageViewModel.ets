import { ClickUtil } from '@pura/harmony-utils';
import _ from '@wolfx/lodash';
import { LibraryListResponseVO, LibrarySearchAllResponseVO } from '../model/LibraryData';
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
export class SearchPageViewModel {
  loading: boolean = false;
  searchDatasource: BaseDatasource<LibrarySearchAllResponseVO> = new BaseDatasource<LibrarySearchAllResponseVO>()
  httpCancel: HttpCancel = new HttpCancel()
  isSearching: boolean = false;
  libraryId: number = 0;
  type: number = 0;
  text: string = ''
  typeList: Array<SearchTypeVO> = [{
    type: 0,
    name: "最佳结果"
  },
    {
      type: 1,
      name: "类别"
    },
    {
      type: 2,
      name: "合集"
    },
    {
      type: 3,
      name: "电影"
    },
    {
      type: 4,
      name: "电视剧"
    },
    {
      type: 5,
      name: "电视剧集"
    },
    {
      type: 6,
      name: "漫画"
    },
    {
      type: 7,
      name: "标签"
    },
    {
      type: 8,
      name: "漫画作者"
    }, {
      type: 9,
      name: "演员"
    }
  ]
  /**
   * 库列表
   */
  libraryList: Array<LibraryListResponseVO> = []

  search() {
    let that = this;
    this.loading = true
    this.httpCancel.init()
    ClickUtil.debounce(async () => {
      this.isSearching = true;
      let searchAllRes =
        await LibraryService.getInstance()
          .searchAll({
            keyword: this.text,
            type: this.type === 0 ? undefined : this.type,
            library: this.libraryId === 0 ? undefined : this.libraryId,
          },
            { httpCancel: this.httpCancel })
      this.loading = false;
      that.searchDatasource.setData(searchAllRes.map(v => {
        return _.assign(new LibrarySearchAllResponseVO(), v);
      }))
      this.isSearching = false;
    }, 500, "search")
  }

  destroy() {
    this.httpCancel.cancel()
  }

  async init() {
    this.libraryList = await LibraryService.getInstance().list({httpCancel:this.httpCancel})
  }
}

