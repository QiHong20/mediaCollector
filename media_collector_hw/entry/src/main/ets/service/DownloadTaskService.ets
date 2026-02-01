import { HttpRequestConfig, post } from '../utils/HttpUtil';
import ResponseResult from '../model/ResponseResult';
import {
  AddDownloadTaskRequestVO,
  CurrentTaskInfoVO,
  DeleteDownloadTaskRequestVO,
  DownloadTaskInfoResponseVO,
  DownloadTaskListRequestVO,
  DownloadTaskListResponseVO,
  InfoDownloadTaskRequestVO,
  OperateDownloadTaskRequestVO
} from '../model/DownloadTaskData';
import { ResourceRequest } from './ResourceService';


export class DownloadTaskService {
  private static instance: DownloadTaskService;

  public static getInstance(): DownloadTaskService {
    if (!DownloadTaskService.instance) {
      DownloadTaskService.instance = new DownloadTaskService();
    }
    return DownloadTaskService.instance;
  }


  list(param:DownloadTaskListRequestVO,
    httpRequestConfig: HttpRequestConfig): Promise<Array<DownloadTaskListResponseVO>> {
    return new Promise((resolve: Function, reject: Function) => {
      let url = `/downloadTask/list`;
      post(url, param, httpRequestConfig)
        .then((data: ResponseResult) => {
          resolve(data.data);
        })
        .catch((error: Object) => {
          reject(error);
        });
    });
  }

  info(infoDownloadTaskRequestVO: InfoDownloadTaskRequestVO, httpRequestConfig: HttpRequestConfig): Promise<DownloadTaskInfoResponseVO> {
    return new Promise((resolve: Function, reject: Function) => {
      let url = `/downloadTask/info`;
      post(url, infoDownloadTaskRequestVO, httpRequestConfig)
        .then((data: ResponseResult) => {
          resolve(data.data);
        })
        .catch((error: Object) => {
          reject(error);
        });
    });
  }


  add(addDownloadTaskRequestVO: AddDownloadTaskRequestVO, httpRequestConfig: HttpRequestConfig): Promise<void> {
    return new Promise((resolve: Function, reject: Function) => {
      let url = `/downloadTask/add`;
      post(url, addDownloadTaskRequestVO, httpRequestConfig)
        .then((data: ResponseResult) => {
          resolve(data.data);
        })
        .catch((error: Object) => {
          reject(error);
        });
    });
  }

  taskInfo(operateDownloadTaskRequestVO: OperateDownloadTaskRequestVO, httpRequestConfig: HttpRequestConfig): Promise<CurrentTaskInfoVO> {
    return new Promise((resolve: Function, reject: Function) => {
      let url = `/downloadTask/taskInfo`;
      post(url, operateDownloadTaskRequestVO, httpRequestConfig)
        .then((data: ResponseResult) => {
          resolve(data.data);
        })
        .catch((error: Object) => {
          reject(error);
        });
    });
  }


  pause(operateDownloadTaskRequestVO: OperateDownloadTaskRequestVO, httpRequestConfig: HttpRequestConfig): Promise<void> {
    return new Promise((resolve: Function, reject: Function) => {
      let url = `/downloadTask/pause`;
      post(url, operateDownloadTaskRequestVO, httpRequestConfig)
        .then((data: ResponseResult) => {
          resolve(data.data);
        })
        .catch((error: Object) => {
          reject(error);
        });
    });
  }
  resume(operateDownloadTaskRequestVO: OperateDownloadTaskRequestVO, httpRequestConfig: HttpRequestConfig): Promise<void> {
    return new Promise((resolve: Function, reject: Function) => {
      let url = `/downloadTask/resume`;
      post(url, operateDownloadTaskRequestVO, httpRequestConfig)
        .then((data: ResponseResult) => {
          resolve(data.data);
        })
        .catch((error: Object) => {
          reject(error);
        });
    });
  }

  delete(operateDownloadTaskRequestVO: DeleteDownloadTaskRequestVO, httpRequestConfig: HttpRequestConfig): Promise<void> {
    return new Promise((resolve: Function, reject: Function) => {
      let url = `/downloadTask/delete`;
      post(url, operateDownloadTaskRequestVO, httpRequestConfig)
        .then((data: ResponseResult) => {
          resolve(data.data);
        })
        .catch((error: Object) => {
          reject(error);
        });
    });
  }

  getDownloadUrl(request: ResourceRequest): string {
    return `/downloadTaskFile/stream/get/${request.id}`

  }


}

