import { BaseEntityData } from './BaseData';
import { MovieListResponseVO } from './MovieData';
import { PageRequest } from './PageData';
import { TvListResponseVO } from './TvData';

export class ActorInfoRequestVO {
  needInfo?: boolean;
  needActor?: boolean;
  needPreview?: boolean;
  needRelation?: boolean;
  actorFileId?: number;

  constructor(needInfo: boolean, needActor: boolean, needPreview: boolean, needRelation: boolean,
    actorFileId?: number,) {
    this.needInfo = needInfo;
    this.actorFileId = actorFileId;
    this.needActor = needActor;
    this.needPreview = needPreview;
    this.needRelation = needRelation;
  }
}

@Observed
export class ActorListResponseVO implements BaseEntityData {
  id: number = 0;
  actorId: number = 0;
  name: string = '';
  role: string = '';
  type: string = '';
  deathday: string = '';
  birthday: string = '';
  sex: string = '';
  plot: string = '';
  alias: string = '';
  /**
   * 爱好
   */
  hobby: string = '';
  /**
   * 身高
   */
  height: number = 0;
  /**
   * 罩杯
   */
  cup: string = '';
  /**
   * 胸围
   */
  bust: number = 0;
  /**
   * 腰围
   */
  waist: number = 0;
  /**
   * 臀围
   */
  hips: number = 0;
  /**
   * 原名
   */
  originalName: string = '';
  /**
   * 出生地
   */
  placeOfBirth: string = '';
  tmdbId: number = 0;
  /**
   * 额外的参数
   */
  extendProperty: string = '';
  extendPropertyType: string = '';
  /**
   * 照片版本
   */
  thumbVersion: number = 0;
  userRate: number = 0;
}

@Observed
export class ActorInfoResponseVO extends ActorListResponseVO {
  movieList: Array<MovieListResponseVO> = [];
  tvList: Array<TvListResponseVO> = [];
}

export interface ActorUpdateRequestVO {

  id:number;

  name: string;

  originalName:string;

  plot:string;


}


export class ActorListRequestVO extends PageRequest {
  name?: string;
  libraryId?: number = 1;
  /**
   * 排序字段
   */
  order?: string;
  keyword: string = '';
  /**
   * 是否正序
   */
  asc: boolean = true;
  /**
   * @see MovieOrderTypeEnum#type
   */
  orderType: string = '';

  constructor() {
    super();
  }
}