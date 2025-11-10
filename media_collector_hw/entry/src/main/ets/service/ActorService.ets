import { HttpRequestConfig, post } from '../utils/HttpUtil';
import ResponseResult from '../model/ResponseResult';
import { ActorInfoResponseVO, ActorListRequestVO, ActorListResponseVO, ActorUpdateRequestVO } from '../model/ActorData';
import { PageData } from '../model/PageData';


export class ActorService {
  private static instance: ActorService;

  public static getInstance(): ActorService {
    if (!ActorService.instance) {
      ActorService.instance = new ActorService();
    }
    return ActorService.instance;
  }



  info(actorId: number,
    httpRequestConfig: HttpRequestConfig): Promise<ActorInfoResponseVO> {
    return new Promise((resolve: Function, reject: Function) => {
      let url = `/actor/info/${actorId}`;
      post(url, Object(), httpRequestConfig)
        .then((data: ResponseResult) => {
          resolve(data.data);
        })
        .catch((error: Object) => {
          reject(error);
        });
    });
  }

  refresh(actorId: number,
    httpRequestConfig: HttpRequestConfig): Promise<ActorInfoResponseVO> {
    return new Promise((resolve: Function, reject: Function) => {
      let url = `/actor/refreshInfo/${actorId}`;
      post(url, Object(), httpRequestConfig)
        .then((data: ResponseResult) => {
          resolve(data.data);
        })
        .catch((error: Object) => {
          reject(error);
        });
    });
  }


  update(requestVO: ActorUpdateRequestVO,
    httpRequestConfig: HttpRequestConfig): Promise<ActorInfoResponseVO> {
    return new Promise((resolve: Function, reject: Function) => {
      let url = `/actor/update`;
      post(url,requestVO, httpRequestConfig)
        .then((data: ResponseResult) => {
          resolve(data.data);
        })
        .catch((error: Object) => {
          reject(error);
        });
    });
  }


  list(param: ActorListRequestVO,httpRequestConfig: HttpRequestConfig): Promise<PageData<ActorListResponseVO>> {

    return new Promise((resolve: Function, reject: Function) => {
      let url = `/library/actor/page`;
      post(url, param,httpRequestConfig)
        .then((data: ResponseResult) => {
          resolve(data.data);
        })
        .catch((error: Object) => {
          reject(error);
        });
    });

  }
}

