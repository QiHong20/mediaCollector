import { BaseEntityData } from '../../model/BaseData';
import { TvService } from '../../service/TvService';
import { UserEntityService } from '../../service/UserEntityService';
import { BaseCardViewModel } from './BaseCardViewModel';


@Observed
export class TvCardViewModel extends BaseCardViewModel {
  cardType: string = "tv";

  async getInfo(id: number): Promise<BaseEntityData> {
    let newData = await TvService.getInstance()
      .info(id, {
        needInfo: false,
        needActor: false,
        needPreview: false,
        needRelation: false
      }, { httpCancel: this.httpCancel });
    return newData as BaseEntityData;
  }

  async rate(value: number) {
    await UserEntityService.getInstance().rate({
      entityId: this.data!.id,
      type: 3,
      rate: value
    },{httpCancel:this.httpCancel})
  }
}