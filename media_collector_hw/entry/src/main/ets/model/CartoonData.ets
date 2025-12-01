import { BaseEntityData, BaseSelectItem } from './BaseData';
import { PropertyValueVO } from './MovieData';
import { PageRequest } from './PageData';

export interface CartoonTag extends BaseSelectItem<number> {
  id: number;
  cartoonId: number;
  tagId: number;
  type: number;
  sourceType: number;
  tag: string;
}

export interface EntityCollection extends BaseSelectItem<number> {
  id: number
  collectionId: number
  libraryId: number
  entityId: number
  type: number
  name: string

}


export class CartoonPreviewListResponseVO {
}

export class CartoonLastPlayResponseVO {
  cartoonFileId: number = 0;
  time: string = ''
  width: number = 0;
  height: number = 0;
}


export class CartoonFileShowVO {
  id: number = 0;
  uuid: string = '';
  cartoonId: number = 0;
  libraryId: number = 0;
  type: number = 0;
  typeName: string = '';
  isImage: boolean = false;
  isVideo: boolean = false;
  isNfo: boolean = false;
  isSubtitle: boolean = false;
  fileName: string = '';
  md5: string = '';
  source: number = 0;
  downloaded: number = 0;
  height: number = 0;
  width: number = 0;
  encode: string = '';
  sort: number = 0;
  runtime: number = 0;
  fileSize: number = 0;
  url: string = '';
  filePath: string = '';
  lastUploadPath: string = '';
  bdUploadId: string = '';
  tvId: number = 0;
  tvSeasonId: number = 0;
  tvEpisodeId: number = 0;
}

export class RelationCollectionCartoonListResponseVO {
}


export interface CartoonInfoRequestVO {
  needInfo?: boolean;
  needPreview?: boolean;
  needRelation?: boolean;
}


export interface CartoonMixInfoRequestVO {
  cartoonIdList: Array<number>
}

export interface CartoonUpdateRequestVO {
  idList: number[];
  title: string;
  desc: string;

  /**
   * 标签列表
   */
  tagList: string[];

  /**
   * 作者列表
   */
  authorList: string[];

  /**
   * 收藏集列表
   */
  collectionList: string[];
  newParentFilePath?: string;


}

export class CartoonRecommendResponseVO {
  continueCartoonList: Array<CartoonListResponseVO> = []
  unViewedCartoonList: Array<CartoonListResponseVO> = []
  lastViewCartoonList: Array<CartoonListResponseVO> = []
  lastAddCartoonList: Array<CartoonListResponseVO> = []
}

export class CartoonMixInfoResponseVO {
  cartoonIdList: Array<number> = []
  newParentFilePath: string = ''
  libraryId: number = 0
  collections: Array<EntityCollection> = []
  tagList: Array<CartoonTag> = []
  authorList: Array<CartoonAuthor> = []
}
export class CartoonInfoResponseVO {
  id: number = 0;
  title: string = '';
  episodeName: string = '';
  type: number = 0;
  coverUrl: string = '';
  jmttId: number = 0;
  nhentaiId: number = 0;
  newParentFilePath: string = '';
  libraryId: number = 0;
  viewCount: number = 0;
  userRate: number = 0;
  coverVersion: number = 0;
  viewed: number = 0;
  lastViewPageId: number = 0;
  pageAmount: number = 0;
  pageList?: CartoonPageShowVO[] = [];
  episodeList: CartoonListResponseVO[] = [];
  tagList: CartoonTag[] = [];
  authorList: CartoonAuthor[] = [];
  filePath: string = '';
  parentFilePath: string = '';
  createTime: string = '';
  updateTime: string = '';
  lastViewTime: string = '';
  collections: EntityCollection[] = [];
  relationList: CartoonListResponseVO[] = [];
  sameNameList: CartoonListResponseVO[] = [];
  sameAuthorList?: MoreAuthorCartoonList;
  parentId?: number;
}

@Observed
export class CartoonPageShowVO implements BaseEntityData {
  id: number = 0;
  uuid: string = '';
  cartoonId: number = 0;
  isCover: number = 0;
  libraryType: number = 0;
  fileName: string = '';
  title: string = '';
  sort: number = 0;
  width: number = 0;
  height: number = 0;
  downloaded: number = 0;
  isVideo:boolean=false;
  source: number = 0;
  jmttParts: number = 0;
  filePath: string = '';
  isFavorite: number = 0;
}

export interface CartoonAuthor extends BaseSelectItem<number> {
  id: number
  cartoonId: number
  authorId: number
  type: number
  sourceType: number
  name: string
}

export class MoreAuthorCartoonList {
  authorId: number = 0;
  authorName: string = '';
  cartoonList: Array<CartoonListResponseVO> = []
}

@Observed
export class CartoonListResponseVO implements BaseEntityData {
  id: number = 0;
  title: string = '';
  type: number = 0;
  pageAmount: number = 0;
  childAmount: number = 0;
  extendProperty: string = '';
  extendPropertyType: string = '';
  libraryType: number = 0;
  coverUrl: string = '';
  libraryId: number = 0;
  source: number = 0;
  downloaded: number = 0;
  episodeName: string = '';
  episode: number = 0;
  viewCount: number = 0;
  userRate: number = 0;
  viewed: number = 0;
  lastViewTime: string = '';
  viewedPercent: number = 0;
  name: string = '';
  cartoonAmount: number = 0;
  isCollections: boolean = false;
  coverVersion: number = 0;
  selectStatus: number = 0;
}

export interface FavoritePageRequestVO {
  libraryId: number;
}

export class CartoonListRequestVO extends PageRequest {
  libraryId?: number;
  keyword?: string;
  title?: string;
  actorName?: string;
  actorId?: number;
  genreName?: string;
  genreId?: number;
  collectionId?: number;
  exclude?: number;
  genreIdList?: number[];
  tagIdList?: number[];
  actorIdList?: number[];
  notActorIdList?: number[];
  actorList?: string[];
  notActorList?: string[];
  notGenreIdList?: number[];
  notTagIdList?: number[];
  order?: string;
  asc?: boolean = false;
  childOfPath?: string;
  orderType?: string;
  newParentFilePath?: string;
  newParentFilePathRecursive?: string;
  queryProperty1?: string;
  queryProperty2?: string;
  queryProperty2Value?: string;
  /**
   * 属性2组合
   */
  queryProperty2List?: PropertyValueVO[]
  constructor() {
    super();
  }
}