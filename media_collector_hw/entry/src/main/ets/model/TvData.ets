import { ActorListResponseVO } from './ActorData';
import { BaseEntityData, BaseSelectItem } from './BaseData';
import {
  MovieFileLastPlayInfoResponseVO,
  MovieFileShowVO,
  MoviePreviewListResponseVO,
  PropertyValueVO
} from './MovieData';
import { PageRequest } from './PageData';

export interface TvTag extends BaseSelectItem<number> {
  id: number;
  tvId: number;
  tagId: number;
  type: number;
  sourceType: number;
  tag: string;
}

export interface TvGenre extends BaseSelectItem<number> {
  id: number;
  tvId: number;
  genreId: number;
  type: number;
  sourceType: number;
  genre: string;
}

export interface EntityCollection extends BaseSelectItem<number> {
  id: number
  collectionId: number
  libraryId: number
  entityId: number
  type: number
  name: string

}

export class TvProducer {
}


export class TvFileSubtitleVO {
}

export interface TvStudio extends BaseSelectItem<number> {
  studio: string

}


export class TvFileShowVO {
  id: number = 0;
  uuid: string = '';
  tvId: number = 0;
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
  tvSeasonId: number = 0;
  tvEpisodeId: number = 0;
  posterVersion?: number;
  backgroundVersion?: number;
}

export class RelationCollectionTvListResponseVO {
}


export interface TvInfoRequestVO {
  needInfo?: boolean;
  needActor?: boolean;
  needPreview?: boolean;
  needRelation?: boolean;
  tvFileId?: number;
}


export interface TvMixInfoRequestVO {
  tvIdList: Array<number>
}

export interface TvSeasonInfoRequestVO {
  needInfo?: boolean;
  needActor?: boolean;
}

export interface TvEpisodeInfoRequestVO {
  needInfo?: boolean;
  needActor?: boolean;
  needPreview?: boolean;
}

export class TvEpisodeInfoResponseVO {
  id: number = 0;
  title: string = '';
  libraryId: number = 0;
  originalTitle: string = '';
  year: string = '';
  plot: string = '';
  runtime: number = 0;
  imageUrl: string = '';
  backgroundUrl: string = '';
  previewUrl: string = '';
  rate: number = 0;
  tmdbId: number = 0;
  gechuId: number = 0;
  viewCount: number = 0;
  userRate: number = 0;
  viewed: number = 0;
  lastViewPoint: number = 0;
  parentFilePath: string = '';
  newParentFilePath: string = '';
  lastViewTime: string = '';
  createTime: string = '';
  updateTime: string = '';
  tryMatched: number = 0;
  outline: string = '';
  premiered: string = '';
  videoId: string = '';
  tags: TvTag[] = [];
  genres: TvGenre[] = [];
  collections: EntityCollection[] = [];
  producer: TvProducer[] = [];
  studio: TvStudio[] = [];
  movieFiles: MovieFileShowVO[] = [];
  seasons: TvSeasonSimpleResponseVO[] = [];
  videoFileId: number = 0;
  subtitleList: TvFileSubtitleVO[] = [];
  isTv: boolean = false;
  actorShowList: ActorListResponseVO[] = [];
  previewList: MoviePreviewListResponseVO[] = [];
  episodes: TvEpisodeSimpleInfoResponseVO[] = [];
  tvInfo: TvListResponseVO = new TvListResponseVO();
  tvSeasonInfo: TvSeasonSimpleResponseVO = new TvSeasonSimpleResponseVO();
  index: number = 0;
  tvId: number = 0;
  number: number = 0;
  posterVersion?: number;
  backgroundVersion?: number;
}

export interface TvLastPlayInfoResponseVO extends MovieFileLastPlayInfoResponseVO {
  episodes: TvEpisodeSimpleInfoResponseVO[]

}

export interface TvUpdateRequestVO {
  idList: number[];
  title: string;
  originalTitle: string;
  plot: string;

  /**
   * 标签列表
   */
  tagList: string[];

  /**
   * 类别列表
   */
  genreList: string[];

  /**
   * 收藏集列表
   */
  collectionList: string[];
  studioList: string[];
  newParentFilePath?: string;


}

export class TvSeasonInfoResponseVO {
  id: number = 0;
  title: string = '';
  libraryId: number = 0;
  originalTitle: string = '';
  year: string = '';
  plot: string = '';
  runtime: number = 0;
  posterUrl: string = '';
  backgroundUrl: string = '';
  previewUrl: string = '';
  rate: number = 0;
  tmdbId: number = 0;
  gechuId: number = 0;
  viewCount: number = 0;
  userRate: number = 0;
  viewed: number = 0;
  lastViewPoint: number = 0;
  lastViewTime: string = '';
  parentFilePath: string = '';
  newParentFilePath: string = '';
  filePath: string = '';
  createTime: string = '';
  updateTime: string = '';
  tryMatched: number = 0;
  outline: string = '';
  premiered: string = '';
  videoId: string = '';
  tags: TvTag[] = [];
  genres: TvGenre[] = [];
  collections: EntityCollection[] = [];
  producer: TvProducer[] = [];
  studio: TvStudio[] = [];
  movieFiles: MovieFileShowVO[] = [];
  episodes: TvEpisodeSimpleInfoResponseVO[] = [];
  seasons: TvSeasonSimpleResponseVO[] = [];
  index: number = 0;
  tvTitle: string = '';
  number: number = 0;
  actorShowList: ActorListResponseVO[] = [];
  tvId: number = 0;
  posterVersion?: number;
  backgroundVersion?: number;
}

@Observed
export class TvEpisodeSimpleInfoResponseVO implements BaseEntityData {
  id: number = 0;
  title: string = '';
  videoFileId: number = 0;
  imageUrl: string = '';
  backgroundUrl: string = '';
  number: number = 0;
  matchedId: string = '';
  viewCount: number = 0;
  viewed: number = 0;
  lastViewPoint: string = '';
  viewedPercent: number = 0;
  userRate: number = 0;
  runtime: number = 0;
  lastViewTime: string = '';
  tvId: number = 0;
  posterVersion?: number;
  backgroundVersion?: number;
}

export class TvMixInfoResponseVO {
  libraryId: number = 0;
  tvIdList: Array<number> = []
  tags: Array<TvTag> = []
  genres: Array<TvGenre> = []
  collections: Array<EntityCollection> = []
  producer: Array<TvProducer> = []
  studio: Array<TvStudio> = []
  newParentFilePath: string = ''
}

export class TvInfoResponseVO implements BaseEntityData {
  id: number = 0;
  title: string = '';
  libraryId: number = 0;
  originalTitle: string = '';
  originalLanguage: string = '';
  originalLanguageName: string = '';
  year: string = '';
  plot: string = '';
  runtime: number = 0;
  posterUrl: string = '';
  backgroundUrl: string = '';
  previewUrl: string = '';
  rate: number = 0;
  tmdbId: number = 0;
  imdbId: string = '';
  doubanId: number = 0;
  tvdbId: number = 0;
  gechuId: number = 0;
  viewCount: number = 0;
  userRate: number = 0;
  viewed: number = 0;
  lastViewPoint: number = 0;
  parentFilePath: string = '';
  newParentFilePath: string = '';
  filePath: string = '';
  lastViewTime: string = '';
  createTime: string = '';
  updateTime: string = '';
  tryMatched: number = 0;
  outline: string = '';
  premiered: string = '';
  videoId: string = '';
  tmdbRate: number = 0;
  tmdbRateCount: number = 0;
  imdbRate: number = 0;
  imdbRateCount: number = 0;
  doubanRate: number = 0;
  doubanRateCount: number = 0;
  posterVersion?: number;
  backgroundVersion?: number;
  tags: TvTag[] = [];
  genres: TvGenre[] = [];
  collections: EntityCollection[] = [];
  producer: TvProducer[] = [];
  studio: TvStudio[] = [];
  movieFiles: MovieFileShowVO[] = [];
  seasons: TvSeasonSimpleResponseVO[] = [];
  actorShowList: ActorListResponseVO[] = [];
  relationList: TvListResponseVO[] = [];
  sameNameList: TvListResponseVO[] = [];
}

@Observed
export class TvSeasonSimpleResponseVO implements BaseEntityData {
  id: number = 0;
  title: string = '';
  posterUrl: string = '';
  backgroundUrl: string = '';
  number: number = 0;
  matchedId: string = '';
  viewCount: number = 0;
  userRate: number = 0;
  viewed: number = 0;
  lastViewPoint: number = 0;
  lastViewTime: string = '';
  episodeAmount: number = 0;
  posterVersion?: number;
  backgroundVersion?: number;
}

@Observed
export class TvListResponseVO implements BaseEntityData {
  id: number = 0;
  /**
   * 标题
   */
  title: string = '';
  /**
   * 类别
   */
  type: number = 0;
  /**
   * 原名（original movie name）
   */
  originalTitle: string = '';
  libraryType: number = 0;
  /**
   * 发行年份
   */
  year: string = '';
  /**
   * 季数量
   */
  seasonAmount: number = 0;
  /**
   * 额外
   */
  extendProperty: string = '';
  extendPropertyType: string = '';
  /**
   * 是否已经匹配过 1 匹配过 0 未匹配
   */
  matched: number = 0;
  posterUrl: string = '';
  backgroundUrl: string = '';
  previewUrl: string = '';
  /**
   * 库id
   */
  libraryId: number = 0;
  /**
   * 刮削类型
   */
  scraperType: number = 0;
  /**
   * 评价
   */
  rate: number = 0;
  /**
   * 观看次数
   */
  viewCount: number = 0;
  /**
   * 上一次观看的点
   */
  lastViewPoint: number = 0;
  /**
   * 用户评价
   */
  userRate: number = 0;
  /**
   * 是否一看
   */
  viewed: number = 0;
  /**
   * 上一次观看事件
   */
  lastViewTime: string = '';
  /**
   * 海报版本
   */
  posterVersion: number = 0;
  /**
   * 背景图版本
   */
  backgroundVersion: number = 0;
  selectStatus: number = 0;
}

export class TvRecommendResponseVO {
  continueTvList: Array<TvListResponseVO> = []
  unViewedTvList: Array<TvListResponseVO> = []
  lastViewTvList: Array<TvListResponseVO> = []
  lastAddTvList: Array<TvListResponseVO> = []
}

export class TvListRequestVO extends PageRequest {
  libraryId?: number;
  keyword?: string;
  title?: string;
  actorName?: string;
  actorId?: number;
  genreName?: string;
  genreId?: number;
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
  collectionId?: number;
  /**
   * 属性2组合
   */
  queryProperty2List?: PropertyValueVO[]

  constructor() {
    super();
  }
}