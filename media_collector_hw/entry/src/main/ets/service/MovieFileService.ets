import { HttpRequestConfig, post } from '../utils/HttpUtil';
import ResponseResult from '../model/ResponseResult';
import { MovieFileLastPlayInfoResponseVO, MovieInfoResponseVO } from '../model/MovieData';
import { TvEpisodeInfoResponseVO } from '../model/TvData';
import { CreateMoviePreviewRequestVO } from '../model/MovieFileData';


export class MovieFileService {
  private static instance: MovieFileService;

  public static getInstance(): MovieFileService {
    if (!MovieFileService.instance) {
      MovieFileService.instance = new MovieFileService();
    }
    return MovieFileService.instance;
  }


  lastPlayInfo(movieFileId: number, httpRequestConfig: HttpRequestConfig): Promise<MovieFileLastPlayInfoResponseVO> {
    return new Promise((resolve: Function, reject: Function) => {
      let url = `/movie/file/lastPlayInfo/${movieFileId}`;
      post(url,Object(), httpRequestConfig)
        .then((data: ResponseResult) => {
          resolve(data.data);
        })
        .catch((error: Object) => {
          reject(error);
        });
    });
  }

  movieFileInfo(movieFileId: number,
    httpRequestConfig: HttpRequestConfig): Promise<MovieInfoResponseVO | TvEpisodeInfoResponseVO> {
    return new Promise((resolve: Function, reject: Function) => {
      let url = `/movie/file/parent/info/${movieFileId}`;
      post(url,Object(), httpRequestConfig)
        .then((data: ResponseResult) => {
          resolve(data.data);
        })
        .catch((error: Object) => {
          reject(error);
        });
    });
  }


  createPreview(param: CreateMoviePreviewRequestVO,
    httpRequestConfig: HttpRequestConfig): Promise<void> {
    return new Promise((resolve: Function, reject: Function) => {
      let url = `/movie/preview/create`;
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

