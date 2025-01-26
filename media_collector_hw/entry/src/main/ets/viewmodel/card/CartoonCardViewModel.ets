import { BaseEntityData } from '../../model/BaseData';
import { CartoonListResponseVO } from '../../model/CartoonData';
import { CartoonService } from '../../service/CartoonService';
import { UserEntityService } from '../../service/UserEntityService';
import { BaseCardViewModel } from './BaseCardViewModel';

@Observed
export class CartoonCardViewModel extends BaseCardViewModel {
  cardType: string = "cartoon";

  async getInfo(id: number): Promise<BaseEntityData> {
    let newData = await CartoonService.getInstance()
      .info(id, {
        needInfo: false,
        needPreview: false,
        needRelation: false
      }, { httpCancel: this.httpCancel });
    return newData as BaseEntityData;
  }

  async rate(value: number) {
    let data = this.data as CartoonListResponseVO
    await UserEntityService.getInstance().rate({
      entityId: data!.id,
      libraryId: data!.libraryId,
      rate: value
    },{httpCancel:this.httpCancel})
  }
}