import { BaseEntityData } from '../../model/BaseData';
import { LibraryListResponseVO } from '../../model/LibraryData';
import { BaseDatasource } from '../../utils/BaseDatasource';
import { HttpCancel } from '../../utils/HttpUtil';

@Observed
export abstract class RecommendPageViewModel {
  abstract libraryType: number;
  abstract entityName: string;
  library?: LibraryListResponseVO;
  httpCancel:HttpCancel=new HttpCancel()
  //继续观看
  abstract continueDatasource: BaseDatasource<BaseEntityData>;
  //最近添加
  abstract lastAddDatasource: BaseDatasource<BaseEntityData>;
  //最近观看
  abstract lastViewDatasource: BaseDatasource<BaseEntityData>;
  //未观看
  abstract unViewDatasource: BaseDatasource<BaseEntityData>;

  /**
   * 初始化数据
   * @returns
   */
  abstract initData(): Promise<void>
}

