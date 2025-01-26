import { BaseEntityData } from '../../model/BaseData';
import { MovieService } from '../../service/MovieService';
import { UserEntityService } from '../../service/UserEntityService';
import { BaseCardViewModel } from './BaseCardViewModel';

@Observed
export class MovieCardViewModel extends BaseCardViewModel {
  cardType: string = "movie";

  async getInfo(id: number): Promise<BaseEntityData> {
    let newData = await MovieService.getInstance()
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
      type: 1,
      rate: value
    },{httpCancel:this.httpCancel})
  }
}