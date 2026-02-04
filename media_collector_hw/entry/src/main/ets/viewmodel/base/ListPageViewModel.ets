import { ClickUtil, LogUtil, PreferencesUtil } from '@pura/harmony-utils';
import { LogConstants } from '../../common/LogConstants';
import { BaseEntityData, FilterSelectItem, SortSelectItem } from '../../model/BaseData';
import { PropertyData } from '../../model/LibraryData';
import { PropertyValueVO } from '../../model/MovieData';
import { LibraryService } from '../../service/LibraryService';
import { WebsocketMessage, WebsocketService } from '../../service/WebsocketService';
import { BaseDatasource } from '../../utils/BaseDatasource';
import { HttpCancel } from '../../utils/HttpUtil';
import { logInfo } from '../../utils/LogUtils';
import { WindowUtils } from '../../utils/WindowUtils';

@Observed
export abstract class ListPageViewModel {

  libraryId?: number;
  abstract libraryType: number;
  abstract entityType: string;
  total: number = 0;
  page: number = 1;
  keyword: string = ''
  loading: boolean = false;
  gridMode: boolean = true;
  httpCancel: HttpCancel = new HttpCancel();
  abstract datasource: BaseDatasource<BaseEntityData>;
  selectSortOption: SortSelectItem<string> = {
    itemId: '',
    itemLabel: '',
    asc: true
  }
  sortOptions: SortSelectItem<string>[] = []
  //已选择
  selectedProperty1: PropertyData = new PropertyData();
  selectedQueryMode: PropertyData = new PropertyData();
  //当前的第二级
  currentProperty2?: PropertyData;
  //第一级的选项
  property1Options: PropertyData[] = [];
  //查询模式选项
  queryModeOptions: PropertyData[] = [];
  //第二级的选项
  property2Options: PropertyData[] = [];
  //已选择的第二级
  selectedProperty2: PropertyValueVO[] = [];
  //第二级的子选项
  // property2OptionOptions: FilterSelectItem<string>[] = []
  property2OptionOptions: BaseDatasource<FilterSelectItem<string>> = new BaseDatasource()
  property2OptionOptionsOrigin: Array<FilterSelectItem<string>> = []
  optionsChanged: boolean = false;
  property2OptionLoading: boolean = false;
  initSelectedProperty2Value?: PropertyValueVO;
  /**
   * 是否多选模式
   */
  selectMode: boolean = false;
  selectedItemId: Array<number> = []
  addEntityFun?: (data: WebsocketMessage) => void
  deleteEntityFun?: (data: WebsocketMessage) => void

  getDatasource() {
    return this.datasource

  }

  /**
   * 包装。用于双向绑定
   */
  wrapData(data: Object): BaseEntityData {
    return data as BaseEntityData;
  };

  async init(libraryId: number) {
    this.libraryId = libraryId

    if (!this.addEntityFun) {
      this.addEntityFun = (data: WebsocketMessage) => {
        if (this.entityType !== data.subEvent) {
          return;
        }
        console.log(`addEntityFun:${JSON.stringify(data)}`)
        this.getDatasource().unshiftData(this.wrapData(data.payload!))
      }
    }
    if (!this.deleteEntityFun) {
      this.deleteEntityFun = (data: WebsocketMessage) => {
        if (this.entityType !== data.subEvent) {
          return;
        }

        let index = this.getDatasource().data.findIndex(v => v.id === data.payload)
        console.log(`deleteEntityFun:${JSON.stringify(data)},index is ${index}`)
        console.log(`this.entityType is ${this.entityType} listlength is ${this.datasource.totalCount()} list:${JSON.stringify(this.getDatasource()
          .data)}`)
        if (index >= 0) {
          this.getDatasource().deleteIndex(index)
          console.log(` list:${JSON.stringify(this.getDatasource().data)}`)

        }
      }
    }

    WebsocketService.off(WindowUtils.context, `addEntity`, this.addEntityFun!)
    WebsocketService.off(WindowUtils.context, `deleteEntity`, this.deleteEntityFun!)


    WebsocketService.on(WindowUtils.context, `addEntity`, this.addEntityFun!)
    WebsocketService.on(WindowUtils.context, `deleteEntity`, this.deleteEntityFun!)
    await this.initQueryMeta()
    this.initData()

  }

  destroy() {
    this.httpCancel.cancel()

    WebsocketService.off(WindowUtils.context, `addEntity`, this.addEntityFun!)
    WebsocketService.off(WindowUtils.context, `deleteEntity`, this.deleteEntityFun!)

  }


  /**
   * 初始化数据
   * @returns
   */
  async initData(): Promise<void> {
    this.loading = true;
    this.page = 1;
    this.selectedItemId = [];
    this.selectMode = false;
    return new Promise(async (resolve: Function, reject: Function) => {
      // 保存当前的排序
      PreferencesUtil.putSync(this.getSortKey(), JSON.stringify(this.selectSortOption))
      await this.initDataHandle()
      this.loading = false;
      resolve();
    })
  }

  nextPage() {
    //TODO
  }

  selectAll() {
    this.selectMode = true;
    this.selectedItemId = this.datasource.data.map(v => v.id)
    this.datasource.data.forEach(v => v.selectStatus = 1)
  }

  cancelSelect() {
    this.selectMode = false;
    this.selectedItemId = []
    this.datasource.data.forEach(v => v.selectStatus = 0)

  }

  getSelectedItemList() {
    return this.datasource.data.filter(v => this.selectedItemId.indexOf(v.id) >= 0)
  }

  selectedItem(item: BaseEntityData) {
    if (this.selectedItemId.indexOf(item.id) >= 0) {
      this.selectedItemId.splice(this.selectedItemId.indexOf(item.id), 1)
      if (this.selectedItemId.length <= 0) {
        this.selectMode = false;
      }
    } else {
      this.selectMode = true;
      this.selectedItemId.push(item.id)
    }
    this.datasource.data.forEach(v => {
      if (!this.selectMode) {
        v.selectStatus = 0
      } else {
        if (this.selectedItemId.indexOf(v.id) >= 0) {
          v.selectStatus = 1
        } else {
          v.selectStatus = 2
        }
      }
    })
    logInfo(LogConstants.component,
      `selectedItem ${JSON.stringify(item)} selectedId ${JSON.stringify(this.selectedItemId)}`)


  }

  isSelectItem(item: BaseEntityData) {
    return this.selectedItemId.indexOf(item.id) >= 0;
  }


  /**
   * 初始化数据
   * @returns
   */
  async search(): Promise<void> {
    this.selectedItemId = [];
    this.selectMode = false;
    this.page = 1
    return new Promise(async (resolve: Function, reject: Function) => {
      ClickUtil.debounce(async () => {
        this.loading = true;
        resolve();
        // 保存当前的排序
        PreferencesUtil.putSync(this.getSortKey(), JSON.stringify(this.selectSortOption))
        await this.initDataHandle()
        this.loading = false;
      }, 500, "search")
    })
  }

  private getSortKey() {
    return `sort.${this.getLibraryId()}.${this.entityType}`
  }

  abstract initDataHandle(): Promise<void>;

  async initQueryMeta() {
    this.httpCancel.init();
    let res = await LibraryService.getInstance()
      .queryMeta({ libraryId: this.getLibraryId(), type: this.entityType }, { httpCancel: this.httpCancel })
    //初始化排序及过滤
    this.sortOptions = res.orderList
    this.property1Options = res.propertyQuery.property1
    this.queryModeOptions = res.propertyQuery.queryMode
    this.property2Options = res.propertyQuery.property2
    this.selectedProperty1 = this.property1Options[0]
    if (this.queryModeOptions && this.queryModeOptions.length > 0) {
      this.selectedQueryMode = this.queryModeOptions[0]
    }

    if (this.sortOptions.length > 0) {
      //通过本地获取
      let sortV = PreferencesUtil.getStringSync(this.getSortKey())
      if (sortV) {
        this.selectSortOption = JSON.parse(sortV,) as SortSelectItem<string>
      } else {
        this.selectSortOption = this.sortOptions[0]
      }
    }

    this.selectedProperty2 = []
    if (this.initSelectedProperty2Value) {
      this.selectedProperty2.push(this.initSelectedProperty2Value)
    }
  }

  filterProperty2(text: string) {
    if (!text) {
      this.property2OptionOptions.setData(this.property2OptionOptionsOrigin)
    } else {
      //过滤
      this.property2OptionOptions.setData(this.property2OptionOptionsOrigin.filter(v => v.itemLabel.indexOf(text) >= 0))
    }
  }

  protected getLibraryId(): number {
    return this.libraryId!;
  }

  async searchProperty2(item: PropertyData) {
    this.currentProperty2 = item
    this.property2OptionLoading = true;

    //搜索
    this.property2OptionOptionsOrigin = (await LibraryService.getInstance()
      .searchLibraryProperty<string>(item, this.getLibraryId(), { httpCancel: this.httpCancel }))
      .map((item) => {
        let res: FilterSelectItem<string> = {
          itemLabel: item.itemLabel,
          itemId: item.itemId,
          selected: false
        }
        for (let propertyItem of this.selectedProperty2) {
          if (propertyItem.property === this.currentProperty2?.property &&
            propertyItem.value === item.itemId) {
            res.selected = true;
            break;
          }
        }
        return res;
      })
    this.property2OptionOptions.setData(this.property2OptionOptionsOrigin)
    this.property2OptionLoading = false;
  }

  isSelected(item: FilterSelectItem<string>) {
    return item.selected
  }

  clearSelectedProperty2() {
    this.selectedProperty2.splice(0, 999999)
    for (let dataElement of this.property2OptionOptions.data) {
      dataElement.selected = false;
    }
    this.property2OptionOptions.dataReloaded()
    this.optionsChanged = true
  }

  toggleProperty2(item: FilterSelectItem<string>) {
    let needDeleteIndex: number = -1;

    for (let i = 0; i < this.selectedProperty2.length; i++) {

      let selectedProperty2Element = this.selectedProperty2[i]
      if (selectedProperty2Element.property === this.currentProperty2!.property &&
        selectedProperty2Element.value === item.itemId) {
        needDeleteIndex = i
        break;
      }
    }

    let index = this.property2OptionOptions.data.findIndex((v) => v.itemId === item.itemId)
    logInfo(LogConstants.component, `item is ${JSON.stringify(item)} index is ${index}}`)

    if (needDeleteIndex >= 0) {
      this.selectedProperty2.splice(needDeleteIndex, 1)

      let property2OptionOptionsElement = this.property2OptionOptions.data[index]

      property2OptionOptionsElement.selected = false;
      this.property2OptionOptions.dataChange(index)


    } else {
      this.selectedProperty2.push({
        property: this.currentProperty2!.property,
        value: item.itemId
      })
      let property2OptionOptionsElement = this.property2OptionOptions.data[index]
      property2OptionOptionsElement.selected = true;
      this.property2OptionOptions.dataChange(index)
    }

    LogUtil.info(`click item res ${item.itemLabel} :${item.itemId} ${item.selected}`)
    this.optionsChanged = true;
  }
}

