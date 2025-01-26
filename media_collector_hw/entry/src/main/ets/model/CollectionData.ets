import { BaseEntityData, BaseSelectItem } from './BaseData';
import { PageRequest } from './PageData';


@Observed
export class CollectionListResponseVO implements BaseEntityData, BaseSelectItem<number> {
  itemLabel: string = '';
  itemId: number = 0;
  id: number = 0;
  /**
   * 合集名称
   */
  name: string = '';
  movieAmount: number = 0;
  /**
   * 海报版本
   */
  posterVersion: number = 0;
  /**
   * 背景版本
   */
  backgroundVersion: number = 0;
  /**
   * 是否自动收集
   */
  isAutoCollect: number = 0;
  libraryType: number = 0;
  /**
   * 规则
   */
  rule: CollectionRuleDataVO = new CollectionRuleDataVO();
  /**
   *
   */
  createTime: string = '';
  /**
   * 1 刮削 2 用户自定义 3 文件夹
   */
  type: number = 0;
  /**
   * 用户评分
   */
  userRate: number = 0;
  /**
   * 是否一看
   */
  viewed: number = 0;
  /**
   * 上一次观看的点
   */
  lastViewPoint: number = 0;
  /**
   * 上一次观看时间
   */
  lastViewTime: string = '';
  viewCount: number = 0;
  viewedPercent: number = 0;
  /**
   * 库id
   */
  libraryId: number = 0;
  /**
   * 额外的参数
   */
  extendProperty: string = '';
  extendPropertyType: string = '';
}

export class RuleConditionVO {
  value: Object = Object();
  field: string = '';
  operator: string = '';
}

export class CollectionRuleDataVO {
  id: number = 0;
  /**
   * 类型  1 规则组  2 规则
   */
  type: number = 0;
  parentId: number = 0;
  /**
   * 集合id
   */
  collectionId: number = 0;
  /**
   * 规则条件
   */
  condition: RuleConditionVO = new RuleConditionVO();
  /**
   * 逻辑操作符 AND/OR
   */
  operator: string = '';
  child: CollectionRuleDataVO[] = [];
}

export class CollectionListRequestVO extends PageRequest {
  libraryId?: number;
  name?: string;
  keyword?: string;
  /**
   * 属性1
   */
  queryProperty1?: string;
  /**
   * 属性2
   */
  queryProperty2?: string;
  /**
   * 属性2 Value
   */
  queryProperty2Value?: string;
  /**
   * 排序字段
   */
  order?: string;
  /**
   * 是否正序
   */
  asc?: boolean;
  /**
   * @see MovieOrderTypeEnum#type
   */
  orderType?: string;

  constructor() {
    super();
  }
}