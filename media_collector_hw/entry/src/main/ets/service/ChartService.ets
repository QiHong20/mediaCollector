import { HttpRequestConfig, post } from '../utils/HttpUtil';
import ResponseResult from '../model/ResponseResult';
import { NameCloudReportVO, NameCloudRequestVO } from '../model/ChartData';


export class ChartService {
  private static instance: ChartService;

  public static getInstance(): ChartService {
    if (!ChartService.instance) {
      ChartService.instance = new ChartService();
    }
    return ChartService.instance;
  }


  nameCloud(param: NameCloudRequestVO, httpRequestConfig: HttpRequestConfig): Promise<Array<NameCloudReportVO>> {
    return new Promise((resolve: Function, reject: Function) => {
      let url = `/chart/nameCloud`;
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

