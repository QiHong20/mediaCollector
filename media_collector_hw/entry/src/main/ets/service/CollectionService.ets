import { get, HttpRequestConfig, post } from '../utils/HttpUtil';
import ResponseResult from '../model/ResponseResult';
import { CollectionListRequestVO, CollectionListResponseVO } from '../model/CollectionData';
import { PageData } from '../model/PageData';


export class CollectionService {
  private static instance: CollectionService;

  public static getInstance(): CollectionService {
    if (!CollectionService.instance) {
      CollectionService.instance = new CollectionService();
    }
    return CollectionService.instance;
  }


  info(collectionId: number,
    httpRequestConfig: HttpRequestConfig): Promise<CollectionListResponseVO> {
    return new Promise((resolve: Function, reject: Function) => {
      let url = `/collection/info/${collectionId}`;
      get(url, httpRequestConfig)
        .then((data: ResponseResult) => {
          resolve(data.data);
        })
        .catch((error: Object) => {
          reject(error);
        });
    });
  }


  list(param: CollectionListRequestVO,
    httpRequestConfig: HttpRequestConfig): Promise<PageData<CollectionListResponseVO>> {

    return new Promise((resolve: Function, reject: Function) => {
      let url = `/collection/list`;
      post(url, param, httpRequestConfig)
        .then((data: ResponseResult) => {
          resolve(data.data);
        })
        .catch((error: Object) => {
          reject(error);
        });
    });

  }
}

