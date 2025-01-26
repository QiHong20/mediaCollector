import { BaseEntityData } from '../../model/BaseData';
import { BaseCardViewModel } from './BaseCardViewModel';

@Observed
export class LibraryCardViewModel extends BaseCardViewModel {
  cardType: string = "library";

  async getInfo(id: number): Promise<BaseEntityData> {
    return Object();
  }
}