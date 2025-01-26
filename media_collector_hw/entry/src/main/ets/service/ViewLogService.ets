import { HttpRequestConfig, post } from '../utils/HttpUtil';
import ResponseResult from '../model/ResponseResult';
import {
  CartoonInfoRequestVO,
  CartoonInfoResponseVO,
  CartoonLastPlayResponseVO as CartoonLastPlayInfoResponseVO,
  CartoonListRequestVO,
  CartoonListResponseVO,
  CartoonRecommendResponseVO,
  CartoonUpdateRequestVO
} from '../model/CartoonData';
import { PageData } from '../model/PageData';
import { ViewLogPageRequestVO, ViewLogPageResponseVO } from '../model/ViewLogData';


export class ViewLogService {
  private static instance: ViewLogService;

  public static getInstance(): ViewLogService {
    if (!ViewLogService.instance) {
      ViewLogService.instance = new ViewLogService();
    }
    return ViewLogService.instance;
  }


  list(param: ViewLogPageRequestVO, httpRequestConfig: HttpRequestConfig): Promise<PageData<ViewLogPageResponseVO>> {

    return new Promise((resolve: Function, reject: Function) => {
      let url = `/viewLog/page`;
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

