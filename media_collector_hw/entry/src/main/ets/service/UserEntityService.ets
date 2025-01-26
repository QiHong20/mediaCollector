import { HttpRequestConfig, post } from '../utils/HttpUtil';
import ResponseResult from '../model/ResponseResult';
import { UserEntityRateRequestVO, UserEntityViewingRequestVO } from '../model/UserEntityData';


export class UserEntityService {
  private static instance: UserEntityService;

  public static getInstance(): UserEntityService {
    if (!UserEntityService.instance) {
      UserEntityService.instance = new UserEntityService();
    }
    return UserEntityService.instance;
  }


  viewing(param: UserEntityViewingRequestVO, httpRequestConfig: HttpRequestConfig): Promise<void> {

    return new Promise((resolve: Function, reject: Function) => {
      let url = `/user/entity/viewing`;
      post(url, param,httpRequestConfig)
        .then((data: ResponseResult) => {
          resolve(data.data);
        })
        .catch((error: Object) => {
          reject(error);
        });
    });
  }

  rate(param: UserEntityRateRequestVO, httpRequestConfig: HttpRequestConfig): Promise<void> {

    return new Promise((resolve: Function, reject: Function) => {
      let url = `/user/entity/rate`;
      post(url, param,httpRequestConfig)
        .then((data: ResponseResult) => {
          resolve(data.data);
        })
        .catch((error: Object) => {
          reject(error);
        });
    });
  }

  viewed(type:string,id: number, httpRequestConfig: HttpRequestConfig): Promise<void> {

    return new Promise((resolve: Function, reject: Function) => {
      let url = `/user/entity/${type}/viewed/${id}`;
      post(url,Object(),httpRequestConfig)
        .then((data: ResponseResult) => {
          resolve(data.data);
        })
        .catch((error: Object) => {
          reject(error);
        });
    });
  }
  unViewed(type:string,id: number, httpRequestConfig: HttpRequestConfig): Promise<void> {

    return new Promise((resolve: Function, reject: Function) => {
      let url = `/user/entity/{type}/unViewed/${id}`;
      post(url,Object(),httpRequestConfig)
        .then((data: ResponseResult) => {
          resolve(data.data);
        })
        .catch((error: Object) => {
          reject(error);
        });
    });
  }
}

