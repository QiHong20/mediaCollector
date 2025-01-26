import { BaseEntityData } from '../../model/BaseData';
import { CollectionListResponseVO } from '../../model/CollectionData';
import { CollectionService } from '../../service/CollectionService';
import { UserEntityService } from '../../service/UserEntityService';
import { BaseCardViewModel } from './BaseCardViewModel';


@Observed
export class CollectionCardViewModel extends BaseCardViewModel {

  cardType: string = "collection";

  async getInfo(id: number): Promise<BaseEntityData> {
    let newData = await CollectionService.getInstance()
      .info(id, { httpCancel: this.httpCancel });
    return newData as BaseEntityData;
  }

  async rate(value: number) {
    let data = this.data as CollectionListResponseVO;
    await UserEntityService.getInstance().rate({
      entityId: data!.id,
      libraryId: data!.libraryId,
      type: 8,
      rate: value
    },{httpCancel:this.httpCancel})
  }
}