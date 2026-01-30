/*
 * Copyright (c) 2022 Huawei Device Co., Ltd.
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

import { http } from '@kit.NetworkKit';
import ResponseResult from '../model/ResponseResult';

import { PreferencesUtil, ToastUtil } from '@pura/harmony-utils';
import { PageConstant } from '../constant/PageConstant';
import { HMRouterMgr } from '@hadss/hmrouter';
import BuildProfile from 'entry/BuildProfile';
import { LogConstants } from '../common/LogConstants';
import { logError, logInfo } from './LogUtils';
import { deviceInfo } from '@kit.BasicServicesKit';

export function getHost(): string {
  logInfo(LogConstants.http, `default baseUrl is ${BuildProfile.baseUrl}`)
  //获取用户新配置,如果有则使用用户配置的
  let address = getUserHost()
  if (address) {
    if (address.indexOf("http")>=0) {
      return address;
    } else {
      return "http://" + address;
    }
  }

  return "http://" + BuildProfile.baseUrl;

}

export function getWsHost(): string {
  logInfo(LogConstants.websocket, `defaultbaseUrl is ${BuildProfile.baseUrl}`)
  //获取用户新配置,如果有则使用用户配置的
  let address = getUserHost()
  if (address) {
    address = address.replace("http", "")
    address = address.replace("https", "")
    return "ws" + address;
  }
  return "ws://" + BuildProfile.baseUrl;

}

 function getUserHost(): string {
  let address = PreferencesUtil.getStringSync("serverAddress")

  if (address) {
    return address;
  }
  return ""

}

export function getToken(): string {
  return AppStorage.get("token") as string
}

export class HttpCancel {
  isCancel: boolean = false;
  httpRequests: Array<http.HttpRequest> = []

  init() {
    this.isCancel = false;
    this.httpRequests.forEach(v => {
      v.destroy()
    })
    this.httpRequests.splice(0, 99999)
  }

  cancel() {
    this.isCancel = true;

    this.httpRequests.forEach(v => {
      logInfo(LogConstants.http, "终止请求")
      v.destroy()
    })
    this.httpRequests.splice(0, 99999)
  }

  add(httpRequest: http.HttpRequest): boolean {
    if (this.isCancel) {
      logError(LogConstants.http, "已终止")
      throw new Error("已终止")
    }
    this.httpRequests.push(httpRequest)
    return true;
  }
}

export function get(url: string, httpRequestConfig: HttpRequestConfig): Promise<ResponseResult> {
  let httpRequest = http.createHttp();
  httpRequestConfig?.httpCancel?.add(httpRequest)

  let responseResult = httpRequest.request(getHost() + url, {
    method: http.RequestMethod.GET,
    readTimeout: 10000,
    header: getHeader(),
    connectTimeout: 10000,
    extraData: {}
  });
  let serverData: ResponseResult = new ResponseResult();
  // Processes the data and returns.
  return responseResult.then((value: http.HttpResponse) => {
    logInfo(LogConstants.http, "http get" + JSON.stringify(value))
    tokenIntercept(value)
    if (value.responseCode === 200) {
      // Obtains the returned data.
      let result = `${value.result}`;
      let resultJson: ResponseResult = JSON.parse(result);
      if (resultJson.code === 0) {
        serverData.data = resultJson.data;
      } else if (resultJson.code === 403) {
        PreferencesUtil.delete("token")
        AppStorage.setOrCreate("token", "")
        AppStorage.setOrCreate("user", {})
        HMRouterMgr.replace({ pageUrl: PageConstant.LOGIN })
        return Promise.reject(resultJson.msg)
      } else {
        return Promise.reject(resultJson.msg)
      }
      serverData.code = resultJson.code;
      serverData.msg = resultJson.msg;
    } else {
      serverData.msg = `${$r('app.string.http_error_message')}&${value.responseCode}`;
    }

    return serverData;
  }).catch((error: Object) => {
    // serverData.msg = $r('app.string.http_error_message');
    // return serverData;
    logError(LogConstants.http, `error  is ${JSON.stringify(error)} url is ${(getHost() + url)}`)
    return Promise.reject(error)
  })
}


export function post(url: string, data: Object = Object(),
  httpRequestConfig?: HttpRequestConfig): Promise<ResponseResult> {
  let httpRequest = http.createHttp();
  httpRequestConfig?.httpCancel?.add(httpRequest)
  // let responseResult = httpRequest.request("http://172.30.224.1:9091"+url, {
  logInfo(LogConstants.http, getHost() + url + "," + JSON.stringify(data));
  let readTimeout: number | undefined = httpRequestConfig ? httpRequestConfig.readTimeout ?? 10000 : 10000;
  let connectTimeout: number | undefined = httpRequestConfig ? httpRequestConfig.connectTimeout ?? 10000 : 10000;

  logInfo(LogConstants.http, `readTimeout is ${readTimeout} connectTimeout is ${connectTimeout}`);

  let responseResult = httpRequest.request(getHost() + url, {
    method: http.RequestMethod.POST,
    readTimeout: readTimeout,
    header: getHeader(),
    connectTimeout: connectTimeout,
    extraData: data
  });
  let serverData: ResponseResult = new ResponseResult();
  // Processes the data and returns.
  return responseResult
    .then((value: http.HttpResponse) => {
      tokenIntercept(value)

      if (value.responseCode === 200) {
        // Obtains the returned data.
        let result = `${value.result}`;
        let resultJson: ResponseResult = JSON.parse(result);
        if (resultJson.code === 0) {
          serverData.data = resultJson.data;
        } else if (resultJson.code === 403) {
          PreferencesUtil.delete("token")
          AppStorage.setOrCreate("token", "")
          AppStorage.setOrCreate("user", {})
          HMRouterMgr.replace({ pageUrl: PageConstant.LOGIN })
          return Promise.reject(resultJson.msg)
        } else {

          ToastUtil.showShort(resultJson.msg)
          return Promise.reject(resultJson.msg)
        }
        serverData.code = resultJson.code;
        serverData.msg = resultJson.msg;
      } else {
        serverData.msg = `${$r('app.string.http_error_message')}&${value.responseCode}`;
        return Promise.reject( serverData.msg )
      }
      logInfo(LogConstants.http, `serverData is ${JSON.stringify(serverData)}`);
      return serverData;
    }).catch((error: Object) => {
      // serverData.msg = $r('app.string.http_error_message');
      // return serverData;
      logError(LogConstants.http, ` error  is ${JSON.stringify(error)} url is ${(getHost() + url)}`)
      return Promise.reject(error)
    })
}

export class HttpRequestConfig {
  httpCancel?: HttpCancel;
  readTimeout?: number = 10000;
  connectTimeout?: number = 10000;

}


export function getData(url: string, httpRequestConfig?: HttpRequestConfig): Promise<Object> {
  let httpRequest = http.createHttp();

  httpRequestConfig?.httpCancel?.add(httpRequest)

  let responseResult = httpRequest.request(getHost() + url, {
    method: http.RequestMethod.GET,
    readTimeout: 30000,
    header: getHeader(),
    maxLimit: 100 * 1024 * 1024,
    expectDataType: http.HttpDataType.ARRAY_BUFFER,
    connectTimeout: 30000,
    usingCache: true,
    extraData: {},
  });

  // Processes the data and returns.
  return responseResult.then((value: http.HttpResponse) => {
    if (value.responseCode === 200) {
      return value.result;
    } else {
      logError(LogConstants.http, `response error ${(getHost() +
        url)} getData1 result is ${(value.result as ArrayBuffer).byteLength} all is  ${JSON.stringify(value)}`)
      return Promise.reject(value)
    }


  }).catch((error: Object) => {
    // serverData.msg = $r('app.string.http_error_message');
    // return serverData;
    logError(LogConstants.http, "getData" + JSON.stringify(error) + ((getHost() + url)))
    return Promise.reject(error)
  })
}

function tokenIntercept(value: http.HttpResponse) {
  if (value.header['authorization']) {
    logInfo(LogConstants.http, "刷新token")
    AppStorage.setOrCreate("token", value.header['authorization'])
  }
}


function getHeader(): ESObject {
  return {
    'Content-Type': 'application/json',
    'authorization': getToken(),
    "os": deviceInfo.osFullName,
    "deviceName": deviceInfo.marketName + deviceInfo.softwareModel,
    "platform": "MC",
  }
}
