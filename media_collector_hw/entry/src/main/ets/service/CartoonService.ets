import { HttpRequestConfig, post } from '../utils/HttpUtil';
import ResponseResult from '../model/ResponseResult';
import {
  CartoonInfoRequestVO,
  CartoonInfoResponseVO,
  CartoonLastPlayResponseVO as CartoonLastPlayInfoResponseVO,
  CartoonListRequestVO,
  CartoonListResponseVO,
  CartoonMixInfoRequestVO,
  CartoonMixInfoResponseVO,
  CartoonRecommendResponseVO,
  CartoonUpdateRequestVO
} from '../model/CartoonData';
import { PageData } from '../model/PageData';


export class CartoonService {
  private static instance: CartoonService;

  public static getInstance(): CartoonService {
    if (!CartoonService.instance) {
      CartoonService.instance = new CartoonService();
    }
    return CartoonService.instance;
  }


  info(cartoonId: number, cartoonInfoRequestVO: CartoonInfoRequestVO,
    httpRequestConfig: HttpRequestConfig): Promise<CartoonInfoResponseVO> {
    return new Promise((resolve: Function, reject: Function) => {
      let url = `/cartoon/info/${cartoonId}`;
      post(url, cartoonInfoRequestVO, httpRequestConfig)
        .then((data: ResponseResult) => {
          resolve(data.data);
        })
        .catch((error: Object) => {
          reject(error);
        });
    });
  }

  mixInfo(cartoonInfoRequestVO: CartoonMixInfoRequestVO,
    httpRequestConfig: HttpRequestConfig): Promise<CartoonMixInfoResponseVO> {
    return new Promise((resolve: Function, reject: Function) => {
      let url = `/cartoon/mixInfo`;
      post(url, cartoonInfoRequestVO, httpRequestConfig)
        .then((data: ResponseResult) => {
          resolve(data.data);
        })
        .catch((error: Object) => {
          reject(error);
        });
    });
  }

  update(cartoonUpdateRequestVO: CartoonUpdateRequestVO,
    httpRequestConfig: HttpRequestConfig): Promise<void> {
    return new Promise((resolve: Function, reject: Function) => {
      let url = `/cartoon/update`;
      post(url, cartoonUpdateRequestVO, httpRequestConfig)
        .then((data: ResponseResult) => {
          resolve(data.data);
        })
        .catch((error: Object) => {
          reject(error);
        });
    });
  }


  lastPlayInfo(cartoonId: number, httpRequestConfig: HttpRequestConfig): Promise<CartoonLastPlayInfoResponseVO> {
    return new Promise((resolve: Function, reject: Function) => {
      let url = `/cartoon/lastPlayInfo/${cartoonId}`;
      post(url, Object(), httpRequestConfig)
        .then((data: ResponseResult) => {
          resolve(data.data);
        })
        .catch((error: Object) => {
          reject(error);
        });
    });
  }

  list(param: CartoonListRequestVO, httpRequestConfig: HttpRequestConfig): Promise<PageData<CartoonListResponseVO>> {

    return new Promise((resolve: Function, reject: Function) => {
      let url = `/cartoon/list`;
      post(url, param, httpRequestConfig)
        .then((data: ResponseResult) => {
          resolve(data.data);
        })
        .catch((error: Object) => {
          reject(error);
        });
    });

  }


  recommend(libraryId: number, httpRequestConfig: HttpRequestConfig): Promise<CartoonRecommendResponseVO> {

    return new Promise((resolve: Function, reject: Function) => {
      let url = `/cartoon/recommend/${libraryId}`;
      post(url, Object(), httpRequestConfig)
        .then((data: ResponseResult) => {
          resolve(data.data);
        })
        .catch((error: Object) => {
          reject(error);
        });
    });

  }
}

