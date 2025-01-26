import _ from '@wolfx/lodash';
import { BaseDatasource } from '../utils/BaseDatasource';
import { HttpCancel } from '../utils/HttpUtil';
import { BatchRenamePageParam, EntityRenameCardData } from '../view/batchRename/BatchRenamePage';
import { util } from '@kit.ArkTS';
import { LibraryService } from '../service/LibraryService';
import { RenameEntityVO } from '../model/LibraryData';


export interface SearchTypeVO {
  type: number;
  name: string;
}

export interface RenameFilter {
  handle(text: string): string;

  id: string;
}


@Observed
export class AddHeadFilter implements RenameFilter {
  content: string = '';
  id: string = util.generateRandomUUID(true)
  readonly bind: BatchRenamePageViewModel

  constructor(bind: BatchRenamePageViewModel) {
    this.bind = bind;
  }


  handle(text: string): string {
    return this.content + text;

  }

  changeContent(v: string) {
    this.content = v;
    this.bind.refresh();
  }
}

@Observed
export class AddTailFilter implements RenameFilter {
  content: string = '';
  id: string = util.generateRandomUUID(true)
  readonly bind: BatchRenamePageViewModel

  constructor(bind: BatchRenamePageViewModel) {
    this.bind = bind;
  }


  handle(text: string): string {
    return text + this.content;

  }

  changeContent(v: string) {
    this.content = v;
    this.bind.refresh();
  }
}

@Observed
export class ReplaceFilter implements RenameFilter {
  target: string = '';
  dest: string = '';
  id: string = util.generateRandomUUID(true)
  readonly bind: BatchRenamePageViewModel

  constructor(bind: BatchRenamePageViewModel) {
    this.bind = bind;
  }


  handle(text: string): string {
    return text.replaceAll(this.target, this.dest);

  }

  changeTarget(v: string) {
    this.target = v;
    this.bind.refresh();
  }

  changeDest(v: string) {
    this.dest = v;
    this.bind.refresh();
  }
}

@Observed
export class RegExpReplaceFilter implements RenameFilter {
  target: string = '';
  dest: string = '';
  id: string = util.generateRandomUUID(true)
  readonly bind: BatchRenamePageViewModel

  constructor(bind: BatchRenamePageViewModel) {
    this.bind = bind;
  }


  handle(text: string): string {
    return text.replaceAll(new RegExp(this.target, 'g'), this.dest);

  }

  changeTarget(v: string) {
    this.target = v;
    this.bind.refresh();
  }

  changeDest(v: string) {
    this.dest = v;
    this.bind.refresh();
  }
}


/**
 *ExitAppLifecycle 添加了动画。所以需要添加Observed
 */
@Observed
export class BatchRenamePageViewModel {
  deleteFilter(index: number) {
    this.filterList.splice(index, 1)
    this.filterListLength = this.filterList.length
    this.refresh()
  }

  addFilter(filter: RenameFilter) {
    this.filterList.push(filter)
    this.filterListLength = this.filterList.length
  }

  loading: boolean = false;
  httpCancel: HttpCancel = new HttpCancel()
  list: BaseDatasource<EntityRenameCardData> = new BaseDatasource()
  filterList: Array<RenameFilter> = []
  filterListLength: number = 0;
  libraryId: number = 0;
  type: number = 0;

  destroy() {
    this.httpCancel.cancel()
  }


  refresh() {
    this.list.data.forEach(v => {
      v.titleAfter = v.title
      for (let filterListElement of this.filterList) {
        v.titleAfter = filterListElement.handle(v.titleAfter)
      }
    })
  }

  handleTitle(title: string): string {
    return title;
  }

  async init(param: BatchRenamePageParam) {
    this.libraryId = param.libraryId
    this.type = param.type
    this.list.setData(param.data.map(v => {
      let data: EntityRenameCardData = _.assign(new EntityRenameCardData(this), v)
      data.originalTitle = data.title
      return data;
    }))

  }

  async save() {
    this.loading = true;
    // 保存
    await LibraryService.getInstance().batchRename({
      libraryId: this.libraryId,
      type: this.type,
      data: this.list.data.map(v => {
        let item: RenameEntityVO = {
          id: v.id,
          title: v.titleAfter
        }
        return item;
      })
    }, { httpCancel: this.httpCancel })

    this.loading = false;
  }
}

