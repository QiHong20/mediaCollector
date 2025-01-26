import { HttpRequestConfig, post } from '../utils/HttpUtil';
import ResponseResult from '../model/ResponseResult';
import { MovieInfoResponseVO } from '../model/MovieData';


export class MessageService {
  private static instance: MessageService;

  public static getInstance(): MessageService {
    if (!MessageService.instance) {
      MessageService.instance = new MessageService();
    }
    return MessageService.instance;
  }

  /**
   * 处理了消息
   */
  handled(messageId: string,
    httpRequestConfig?: HttpRequestConfig): Promise<MovieInfoResponseVO> {
    return new Promise((resolve: Function, reject: Function) => {
      let url = `/message/handled/${messageId}`;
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

