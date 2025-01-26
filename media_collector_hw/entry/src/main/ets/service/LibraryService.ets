import { get, HttpRequestConfig, post } from '../utils/HttpUtil';
import ResponseResult from '../model/ResponseResult';
import {
  BatchRenameRequestVO,
  LibraryActorListResponseVO,
  LibraryGenreListResponseVO,
  LibraryListResponseVO,
  LibraryProducerListResponseVO,
  LibrarySearchAllRequestVO,
  LibrarySearchAllResponseVO,
  LibrarySortRequestVO,
  LibraryStudioListResponseVO,
  LibraryTagListRequestVO,
  LibraryTagListResponseVO,
  PropertyData,
  QueryMetaRequestVO,
  QueryMetaResponseVO
} from '../model/LibraryData';
import { BaseSelectItem } from '../model/BaseData';


export class LibraryService {
  private static instance: LibraryService;

  public static getInstance(): LibraryService {
    if (!LibraryService.instance) {
      LibraryService.instance = new LibraryService();
    }
    return LibraryService.instance;
  }

  list( httpRequestConfig: HttpRequestConfig): Promise<Array<LibraryListResponseVO>> {
    return new Promise((resolve: Function, reject: Function) => {
      let url = `/library/list`;
      get(url,httpRequestConfig)
        .then((data: ResponseResult) => {
          resolve(data.data);
        })
        .catch((error: Object) => {
          reject(error);
        });
    });

  }

  batchRename(data: BatchRenameRequestVO, httpRequestConfig: HttpRequestConfig): Promise<void> {
    return new Promise((resolve: Function, reject: Function) => {
      let url = `/batch/rename`;
      post(url, data, httpRequestConfig)
        .then((data: ResponseResult) => {
          resolve(data.data);
        })
        .catch((error: Object) => {
          reject(error);
        });
    });

  }

  tagList(param: LibraryTagListRequestVO, httpConfig: HttpRequestConfig): Promise<Array<LibraryTagListResponseVO>> {
    return new Promise((resolve: Function, reject: Function) => {
      let url = `/library/tag/list`;
      post(url, param, httpConfig)
        .then((data: ResponseResult) => {
          resolve(data.data);
        })
        .catch((error: Object) => {
          reject(error);
        });
    });

  }

  studioList(param: LibraryTagListRequestVO,
    httpConfig: HttpRequestConfig): Promise<Array<LibraryStudioListResponseVO>> {
    return new Promise((resolve: Function, reject: Function) => {
      let url = `/library/studio/list`;
      post(url, param, httpConfig)
        .then((data: ResponseResult) => {
          resolve(data.data);
        })
        .catch((error: Object) => {
          reject(error);
        });
    });

  }

  genreList(param: LibraryTagListRequestVO, httpConfig: HttpRequestConfig): Promise<Array<LibraryGenreListResponseVO>> {
    return new Promise((resolve: Function, reject: Function) => {
      let url = `/library/tag/list`;
      post(url, param, httpConfig)
        .then((data: ResponseResult) => {
          resolve(data.data);
        })
        .catch((error: Object) => {
          reject(error);
        });
    });

  }

  producerList(param: LibraryTagListRequestVO,
    httpConfig: HttpRequestConfig): Promise<Array<LibraryProducerListResponseVO>> {
    return new Promise((resolve: Function, reject: Function) => {
      let url = `/library/producer/list`;
      post(url, param, httpConfig)
        .then((data: ResponseResult) => {
          resolve(data.data);
        })
        .catch((error: Object) => {
          reject(error);
        });
    });

  }

  actorList(param: LibraryTagListRequestVO, httpConfig: HttpRequestConfig): Promise<Array<LibraryActorListResponseVO>> {
    return new Promise((resolve: Function, reject: Function) => {
      let url = `/library/actor/list`;
      post(url, param, httpConfig)
        .then((data: ResponseResult) => {
          resolve(data.data);
        })
        .catch((error: Object) => {
          reject(error);
        });
    });

  }



  sort(param: LibrarySortRequestVO, httpRequestConfig: HttpRequestConfig): Promise<void> {
    return new Promise((resolve: Function, reject: Function) => {
      let url = `/library/sort`;
      post(url, param,httpRequestConfig)
        .then((data: ResponseResult) => {
          resolve(data.data);
        })
        .catch((error: Object) => {
          reject(error);
        });
    });

  }

  searchAll(param: LibrarySearchAllRequestVO,
    httpRequestConfig: HttpRequestConfig): Promise<Array<LibrarySearchAllResponseVO>> {
    return new Promise((resolve: Function, reject: Function) => {
      let url = `/library/searchAll`;
      post(url, param, httpRequestConfig)
        .then((data: ResponseResult) => {
          resolve(data.data);
        })
        .catch((error: Object) => {
          reject(error);
        });
    });

  }


  searchLibraryProperty<T>(item: PropertyData, libraryId: number, httpRequestConfig: HttpRequestConfig): Promise<Array<BaseSelectItem<T>>> {
    return new Promise((resolve: Function, reject: Function) => {
      let url = `${item.queryUrl}`;

      let param: QueryMetaRequestVO = {
        libraryId
      }
      post(url, param,httpRequestConfig)
        .then((data: ResponseResult) => {
          resolve(data.data);
        })
        .catch((error: Object) => {
          reject(error);
        });
    });
  }


  queryMeta(param: QueryMetaRequestVO, httpRequestConfig: HttpRequestConfig): Promise<QueryMetaResponseVO> {
    return new Promise((resolve: Function, reject: Function) => {
      let url = `/library/queryMeta`;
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

