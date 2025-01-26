import _ from '@wolfx/lodash';
import { CartoonInfoResponseVO, CartoonListResponseVO, CartoonPageShowVO } from '../model/CartoonData';
import { CartoonService } from '../service/CartoonService';
import { UserEntityService } from '../service/UserEntityService';
import { BaseDatasource } from '../utils/BaseDatasource';
import { BaseDetailViewModel } from './base/BaseDetailViewModel';


export interface SameAuthorCartoonData {
  name: string;
  authorId: number;
  entityList: BaseDatasource<CartoonListResponseVO>;
}

@Observed
export class CartoonDetailViewModel extends BaseDetailViewModel {

  type: string = 'cartoon';

  protected downloadFileHandle(): void {
    throw new Error('Method not implemented.');
  }

  getId(): number {
    return this.cartoonId;
  }
  cartoonId: number = 0;
  data: CartoonInfoResponseVO = new CartoonInfoResponseVO()
  sameAuthorCartoonData?: SameAuthorCartoonData
  relationCartoonData?: BaseDatasource<CartoonListResponseVO>
  pageData: BaseDatasource<CartoonPageShowVO> = new BaseDatasource()
  episodeData: BaseDatasource<CartoonListResponseVO> = new BaseDatasource()
  sameNameCartoonData?: BaseDatasource<CartoonListResponseVO>
  userRate: number = 0


  async initHandle() {
    this.loading = true;
    this.data =

      await CartoonService.getInstance()
        .info(this.cartoonId, { needInfo: true, needPreview: true, needRelation: true },
          { httpCancel: this.httpCancel })

    if (this.data.pageList) {
      this.pageData.setData(this.data.pageList.map(v => {
        return _.assign(new CartoonPageShowVO(), v);
      }))
    }
    if (this.data.episodeList) {
      this.episodeData.setData(this.data.episodeList.map(v => {
        return _.assign(new CartoonListResponseVO(), v);
      }))
    }

    if (this.data.sameAuthorList?.authorName && this.data.sameAuthorList.cartoonList.length > 0) {
      let temp: SameAuthorCartoonData = { name: '', authorId: 0, entityList: new BaseDatasource() }
      temp.name = this.data.sameAuthorList.authorName
      temp.authorId = this.data.sameAuthorList.authorId
      temp.entityList.setData(this.data.sameAuthorList.cartoonList.map(v => {
        return _.assign(new CartoonListResponseVO(), v);
      }))
      this.sameAuthorCartoonData = temp;

    }

    if (this.data.relationList.length > 0) {
      this.relationCartoonData = new BaseDatasource()
      this.relationCartoonData.setData(this.data.relationList.map(v => {
        return _.assign(new CartoonListResponseVO(), v);
      }))
    }
    if (this.data.sameNameList.length > 0) {
      this.sameNameCartoonData = new BaseDatasource()
      this.sameNameCartoonData.setData(this.data.sameNameList.map(v => {
        return _.assign(new CartoonListResponseVO(), v);
      }))
    }
    this.userRate = this.data.userRate

    this.loading = false;
  }

  async rate(value: number) {
    await UserEntityService.getInstance().rate({
      entityId: this.cartoonId,
      libraryId: this.data.libraryId,
      rate: value
    },{httpCancel:this.httpCancel})
  }
  protected initViewed(): number {
    return this.data.viewed
  }
}