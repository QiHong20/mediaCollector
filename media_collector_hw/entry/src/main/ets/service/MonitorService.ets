import { get, HttpRequestConfig } from '../utils/HttpUtil';
import ResponseResult from '../model/ResponseResult';
import { CPUInfo, MemoryUseReportVO, NetworkUsedInfoVO } from '../model/MonitorData';


export class MonitorService {
  private static instance: MonitorService;

  public static getInstance(): MonitorService {
    if (!MonitorService.instance) {
      MonitorService.instance = new MonitorService();
    }
    return MonitorService.instance;
  }


  cpu(httpRequestConfig: HttpRequestConfig): Promise<Array<CPUInfo>> {
    return new Promise((resolve: Function, reject: Function) => {
      let url = `/monitor/cpu`;
      get(url, httpRequestConfig)
        .then((data: ResponseResult) => {
          resolve(data.data);
        })
        .catch((error: Object) => {
          reject(error);
        });
    });
  }


  memory(httpRequestConfig: HttpRequestConfig): Promise<Array<MemoryUseReportVO>> {
    return new Promise((resolve: Function, reject: Function) => {
      let url = `/monitor/memory`;
      get(url, httpRequestConfig)
        .then((data: ResponseResult) => {
          resolve(data.data);
        })
        .catch((error: Object) => {
          reject(error);
        });
    });
  }

  network(httpRequestConfig: HttpRequestConfig): Promise<Array<NetworkUsedInfoVO>> {
    return new Promise((resolve: Function, reject: Function) => {
      let url = `/monitor/network`;
      get(url, httpRequestConfig)
        .then((data: ResponseResult) => {
          resolve(data.data);
        })
        .catch((error: Object) => {
          reject(error);
        });
    });
  }
}

