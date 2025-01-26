import { HttpRequestConfig, post } from '../utils/HttpUtil';
import ResponseResult from '../model/ResponseResult';
import { PageData } from '../model/PageData';

export interface FavoriteListRequestVO {
  libraryId: number;
  type: number;
}

export class FavoriteListResponseVO {
  id: number = 0;
  movieFileId: number = 0;
  role: number = 0;
  startTime: number = 0;
  duration: number = 0;
  width: number = 0;
  height: number = 0;
  movieId: number = 0;
  cartoonId: number = 0;
  fileName: string = '';
  uuid: string = '';
  title: string = '';
  sort: number = 0;
  filePath: string = '';
  isFavorite: number = 0;
}

export class UserFavoriteService {
  private static instance: UserFavoriteService;

  public static getInstance(): UserFavoriteService {
    if (!UserFavoriteService.instance) {
      UserFavoriteService.instance = new UserFavoriteService();
    }
    return UserFavoriteService.instance;
  }

  list(param: FavoriteListRequestVO,
    httpRequestConfig: HttpRequestConfig): Promise<PageData<FavoriteListResponseVO>> {
    return new Promise((resolve: Function, reject: Function) => {
      let url = `/user/favorite/list`;
      post(url, param, httpRequestConfig)
        .then((data: ResponseResult) => {
          resolve(data.data);
        })
        .catch((error: Object) => {
          reject(error);
        });
    });
  }


  addCartoonPage(id: number,
    httpRequestConfig?: HttpRequestConfig) {
    return this.add("cartoonPage", id, httpRequestConfig)
  }

  addMoviePreview(id: number,
    httpRequestConfig?: HttpRequestConfig) {
    return this.add("moviePreview", id, httpRequestConfig)
  }

  /**
   * 收藏
   */
  private add(type: string, id: number,
    httpRequestConfig?: HttpRequestConfig): Promise<void> {

    return new Promise((resolve: Function, reject: Function) => {
      let url = `/user/favorite/add/${type}/${id}`;
      post(url, Object(), httpRequestConfig)
        .then((data: ResponseResult) => {
          resolve(data.data);
        })
        .catch((error: Object) => {
          reject(error);
        });
    });

  }

  cancelCartoonPage(id: number,
    httpRequestConfig?: HttpRequestConfig) {
    return this.cancel("cartoonPage", id, httpRequestConfig)
  }

  cancelMoviePreview(id: number,
    httpRequestConfig?: HttpRequestConfig) {
    return this.cancel("moviePreview", id, httpRequestConfig)
  }

  private cancel(type: string, id: number,
    httpRequestConfig?: HttpRequestConfig): Promise<void> {

    return new Promise((resolve: Function, reject: Function) => {
      let url = `/user/favorite/cancel/${type}/${id}`;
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

