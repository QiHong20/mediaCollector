import { ActorListResponseVO } from './ActorData';
import { BaseEntityData, BaseSelectItem } from './BaseData';
import { PageRequest } from './PageData';

export interface MovieTag extends BaseSelectItem<number> {
  id: number;
  movieId: number;
  tagId: number;
  type: number;
  sourceType: number;
  tag: string;
}

export interface MovieGenre extends BaseSelectItem<number> {
  id: number;
  movieId: number;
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

export interface MovieProducer extends BaseSelectItem<number> {
  id: number
  libraryId: number
  movieId: number
  type: number
  name: string
  role: string
  producerId: number
}

export class MoreActorMovieList {
  actorId: number = 0;
  actorName: string = ''
  movieList: Array<MovieListResponseVO> = []
}

export class MovieFileSubtitleVO {
  name: string = '';
  source: number = 0;
  type: number = 0;
  id: number = 0;
}

export interface MovieStudio extends BaseSelectItem<number> {}

export class MoviePreviewListResponseVO {
  id: number = 0;
  fileName: string = '';
  uuid: string = '';
  sort: number = 0;
  originFileName: string = '';
  runtime: number = 0;
  url: string = '';
  gifUrl: string = '';
  width: number = 0;
  height: number = 0;
  list: MoviePreviewItemVO[] = [];
}

@Observed
export class MoviePreviewItemVO {
  id: number = 0;
  movieFileId: number = 0;
  role: number = 0; // This could potentially be an enum type
  startTime: number = 0;
  duration: number = 0;
  width: number = 0;
  movieId: number = 0;
  tvEpisodeId: number = 0;
  height: number = 0;
  createTime: string = '';
  showVideo: boolean = false;
  isFavorite: number = 0;
}

export interface MovieFileLastPlayInfoResponseVO {
  movieFileId: number
  time: number
  width: number
  height: number
  duration: number
  title: string
}


@Observed
export class MovieFileShowVO {
  id: number = 0;
  uuid: string = '';
  resolution: string = '';
  movieId: number = 0;
  libraryId: number = 0;
  /**
   * 0 视频文件
   */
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

export class RelationCollectionMovieListResponseVO {
  name: string = '';
  movieList: Array<MovieListResponseVO> = []
}


export interface MovieInfoRequestVO {
  needInfo?: boolean;
  needActor?: boolean;
  needPreview?: boolean;
  needRelation?: boolean;
  movieFileId?: number;
}

export interface MovieMixInfoRequestVO {
  movieIdList: Array<number>
}

export interface MovieUpdateRequestVO {
  idList: number[];
  title: string;

  /**
   * 原始名称
   */
  originalTitle: string;

  /**
   * 总览
   */
  plot: string;

  /**
   * 大纲
   */
  outline: string;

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

  /**
   * 制作商列表
   */
  studioList: string[];
  // /**
  //  * 新的父文件夹地址
  //  */
  // newParentFilePath?: string;
}

export class MovieMixInfoResponseVO {
  libraryId: number = 0;
  movieIdList: Array<number> = []
  tags: Array<MovieTag> = []
  genres: Array<MovieGenre> = []
  collections: Array<EntityCollection> = []
  producer: Array<MovieProducer> = []
  studio: Array<MovieStudio> = []
}

export class MovieInfoResponseVO {
  id: number = 0;
  title: string = '';
  type: number = 0;
  originalTitle: string = '';
  libraryType: number = 0;
  year: string = ' ';
  plot: string = '';
  matched: number = 0;
  runtime: string = ' ';
  libraryId: number = 0;
  scraperType: number = 0;
  rate: number = 0.0;
  viewCount: number = 0;
  lastViewPoint: number = 0.0;
  userRate: number = 0.0;
  viewed: number = 0;
  lastViewTime: string = '';
  viewedPercent: number = 0;
  posterVersion: number = 0;
  backgroundVersion: number = 0;
  isCollections: boolean = false;
  name: string = '';
  movieAmount: number = 0;
  extendProperty: string = '';
  tags: Array<MovieTag> = [];
  /**
   * 类型
   */
  genres: Array<MovieGenre> = [];
  /**
   * 收藏
   */
  collections: Array<EntityCollection> = [];
  /**
   * 制作商
   */
  producer: Array<MovieProducer> = [];
  /**
   * 发行商
   */
  studio: Array<MovieStudio> = [];
  /**
   * tmbid
   */
  tmdbId: string = '';
  imdbId: string = '';
  dmmId: string = '';
  doubanId: number = 0;
  /**
   * gechuId
   */
  gechuId: number = 0;
  /**
   * 父文件地址
   */
  parentFilePath: string = '';
  /**
   * 新的父文件地址
   */
  newParentFilePath: string = '';
  /**
   * 原始语言
   */
  originalLanguage: string = '';
  originalLanguageName: string = '';
  /**
   * 添加时间
   */
  createTime: string = '';
  /**
   * 更新时间
   */
  updateTime: string = '';
  /**
   * 是否尝试过自动匹配
   */
  tryMatched: number = 0;
  /**
   * 简介
   */
  outline: string = '';
  /**
   * 首映时间 yyyy-MM-dd
   */
  premiered: string = '';
  videoId: string = '';
  dmmRate: number = 0;
  fc2Rate: number = 0;
  tmdbRate: string = '';
  tmdbRateCount: number = 0;
  imdbRate: string = '';
  imdbRateCount: number = 0;
  doubanRate: string = '';
  doubanRateCount: number = 0;
  /**
   * 影片文件
   */
  movieFiles: Array<MovieFileShowVO> = [];
  actorShowList: Array<ActorListResponseVO> = [];
  moreActorMovieList: MoreActorMovieList = new MoreActorMovieList();
  relationMovieList: Array<MovieListResponseVO> = [];
  sameNameMovieList: Array<MovieListResponseVO> = [];
  previewList: Array<MoviePreviewListResponseVO> = [];
  interviewList: Array<MoviePreviewListResponseVO> = [];
  otherList: Array<MoviePreviewListResponseVO> = [];
  sameCollectionMovieList: Array<RelationCollectionMovieListResponseVO> = [];
  /**
   * 字幕
   */
  subtitleList: Array<MovieFileSubtitleVO> = [];
  isMovie: boolean = true;
  viewConfigJson: string = '';
}

export class MovieRecommendResponseVO {
  continueMovieList: Array<MovieListResponseVO> = []
  unViewedMovieList: Array<MovieListResponseVO> = []
  lastViewMovieList: Array<MovieListResponseVO> = []
  lastAddMovieList: Array<MovieListResponseVO> = []
}

@Observed
export class MovieListResponseVO implements BaseEntityData {
  id: number = 0;
  title: string = '';
  type: number = 0;
  originalTitle: string = '';
  libraryType: number = 0;
  year: string = '';
  matched: number = 0;
  libraryId: number = 0;
  scraperType: number = 0;
  rate: number = 0.0;
  viewCount: number = 0;
  lastViewPoint: number = 0.0;
  userRate: number = 0.0;
  viewed: number = 0;
  lastViewTime: string = '';
  viewedPercent: number = 0;
  posterVersion: number = 0;
  backgroundVersion: number = 0;
  isCollections: boolean = false;
  name: string = '';
  movieAmount: number = 0;
  extendProperty: string = '';
  extendPropertyType: string = '';
  selectStatus: number = 0;
  videoFileId:number=0;
}

export class PropertyValueVO {
  property: string = '';
  value: string | number = '';
}

export class MovieListRequestVO extends PageRequest {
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
  queryMode?:string;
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