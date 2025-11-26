import { BaseEntityData, BaseSelectItem } from './BaseData';

@Observed
export class LibraryListResponseVO implements BaseEntityData {
  selectStatus?: number | undefined;
  id: number = 0;
  name: string = '';
  title: string = '';
  /**
   *     MOVIE(1, "电影"),
   *     CARTOON(2, "漫画"),
   *     CARTOON_PAGE(22, "漫画页"),
   *     TV(3, "电视剧"),
   *     MUSIC(4, "音乐");
   */
  type: number = 0;
  needUploadBd: number = 0;
  uploadEncrypt: number = 0;
  totalSize: number = 0;
  totalAmount: number = 0;
  uploadedSize: number = 0;
  uploadedAmount: number = 0;
  posterRate: number = 0;
  collectionMode: number = 0;
}

export interface QueryMetaRequestVO {
  type?: string
  libraryId: number
}

export interface RenameEntityVO {
  id: number
  title: string
}

export interface BatchRenameRequestVO {
  type: number
  libraryId: number
  data: Array<RenameEntityVO>
}

export interface LibraryTagListRequestVO {
  limit?: number
  tag?: string
}

export interface LibraryTagListResponseVO extends BaseSelectItem<number> {
  tag: string
  id: number
}

export interface LibraryGenreListResponseVO extends BaseSelectItem<number> {
  genre: string
  id: number
}

export interface LibraryProducerListResponseVO extends BaseSelectItem<number> {
  name: string
  id: number
}

export interface LibraryStudioListResponseVO extends BaseSelectItem<number> {
  studio: string
  id: number
}

export interface LibraryActorListResponseVO extends BaseSelectItem<number> {
  name: string
  id: number
}



export interface LibrarySortRequestVO {
  preId?: number
  libraryId: number
  nextId?: number
}

export class QueryMetaResponseVO {
  propertyQuery: PropertyQueryVO = new PropertyQueryVO()
  orderList: Array<QueryOrderSelectVO> = []
}

export class QueryOrderSelectVO {
  itemId: string = '';
  itemLabel: string = '';
  asc: boolean = true;
}

export class PropertyQueryVO {
  property1: Array<PropertyData> = []
  property2: Array<PropertyData> = []
  queryMode: Array<PropertyData> = []
}

export class PropertyData {
  name: string = '';
  property: string = '';
  queryUrl: string = '';
  queryKey: string = '';
}

export interface LibrarySearchAllRequestVO {
  keyword: string
  library?: number
  type?: number

}

export class SourceVO {
  libraryId: number = 0;
  type: number = 0;
  libraryName: string = '';
}

@Observed
export class LibrarySearchAllResponseVO {
  /**
   * 类别
   (1),
   * 集合
   (2),
   * 电影
   (3),
   * 电视剧
   (4),
   * 电视剧集
   (5),
   * 漫画
   (6),
   * 标签
   (7),
   * 作者
   (8),
   * 演员
   (9);
   */
  type: number = 0;
  id: number = 0;
  libraryType: number = 0;
  sourceList: SourceVO[] = [];
  title: string = '';
  itemId: string = '';
  remark: string = '';
  remark2: string = '';
  posterVersion: number = 0;
  queryProperty2Value?: string | number;
  queryProperty2ValueName: string = '';
  queryProperty2: string = '';
}
