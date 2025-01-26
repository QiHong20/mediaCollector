import { HttpRequestConfig, post } from '../utils/HttpUtil';
import ResponseResult from '../model/ResponseResult';
import {
  TvEpisodeInfoRequestVO,
  TvEpisodeInfoResponseVO,
} from '../model/TvData';
import { MovieFileLastPlayInfoResponseVO } from '../model/MovieData';


export class TvEpisodeService {
  private static instance: TvEpisodeService;

  public static getInstance(): TvEpisodeService {
    if (!TvEpisodeService.instance) {
      TvEpisodeService.instance = new TvEpisodeService();
    }
    return TvEpisodeService.instance;
  }


  info(tvEpisodeId: number, tvInfoRequestVO: TvEpisodeInfoRequestVO,
    httpRequestConfig: HttpRequestConfig): Promise<TvEpisodeInfoResponseVO> {
    return new Promise((resolve: Function, reject: Function) => {
      let url = `/tv/episode/info/${tvEpisodeId}`;
      post(url, tvInfoRequestVO, httpRequestConfig)
        .then((data: ResponseResult) => {
          resolve(data.data);
        })
        .catch((error: Object) => {
          reject(error);
        });
    });
  }


  lastPlayInfo(tvEpisodeId: number, httpRequestConfig: HttpRequestConfig): Promise<MovieFileLastPlayInfoResponseVO> {
    return new Promise((resolve: Function, reject: Function) => {
      let url = `/tv/lastPlayInfo/tvEpisode/${tvEpisodeId}`;
      post(url,Object(), httpRequestConfig)
        .then((data: ResponseResult) => {
          resolve(data.data);
        })
        .catch((error: Object) => {
          reject(error);
        });
    });
  }
}

