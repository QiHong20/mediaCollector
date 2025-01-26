import { BaseEntityData } from '../../model/BaseData';
import { ActorService } from '../../service/ActorService';
import { UserEntityService } from '../../service/UserEntityService';
import { BaseCardViewModel } from './BaseCardViewModel';


@Observed
export class ActorCardViewModel extends BaseCardViewModel {
  cardType: string = "actor";

  async getInfo(id: number): Promise<BaseEntityData> {
    let newData = await ActorService.getInstance()
      .info(id, { httpCancel: this.httpCancel });
    return newData as BaseEntityData;
  }


  async rate(value: number) {
    await UserEntityService.getInstance().rate({
      entityId: this.data!.id,
      rate: value,
      type: 9
    },{httpCancel:this.httpCancel})
  }
}