import { get, HttpRequestConfig, post } from '../utils/HttpUtil';
import {
  UserInfo,
  UserLoginCodeVO,
  UserLoginResponseVO,
  UserLoginVO,
  UserStatistics,
  ViewHistoryResponseVO
} from '../model/UserData';
import ResponseResult from '../model/ResponseResult';
import hilog from '@ohos.hilog';
import { HomeStatistics } from '../model/HomeStatistics';
import { LogUtil, PreferencesUtil } from '@pura/harmony-utils';
import _ from '@wolfx/lodash';


export class UserService {
  private static instance: UserService;

  public static getInstance(): UserService {
    if (!UserService.instance) {
      UserService.instance = new UserService();
    }
    return UserService.instance;
  }

  statistics(httpRequestConfig: HttpRequestConfig): Promise<HomeStatistics> {

    return new Promise((resolve: Function, reject: Function) => {
      let url = `/main/statistics`;
      get(url, httpRequestConfig)
        .then((data: ResponseResult) => {
          hilog.error(0x0000, "statistics", JSON.stringify(data))

          resolve(data.data);
        })
        .catch((error: Object) => {
          hilog.error(0x0000, "statistics", JSON.stringify(error))
          reject(error);
        });
    });
  }

  info(httpRequestConfig: HttpRequestConfig): Promise<UserStatistics> {

    return new Promise((resolve: Function, reject: Function) => {
      let url = `/user/info`;
      get(url, httpRequestConfig)
        .then((data: ResponseResult) => {
          resolve(data.data);
        })
        .catch((error: Object) => {
          reject(error);
        });
    });
  }

  putLoginedUser(userInfo: UserInfo) {
    if (!userInfo.username) {
      return;
    }
    let userList = this.getLoginedUserList();
    userList = userList.filter(v => v.username !== userInfo.username)
    userList.push(userInfo)
    PreferencesUtil.putSync("userList", JSON.stringify(userList))
  }

  getLoginedUserList() {
    let userListStr = PreferencesUtil.getStringSync("userList")
    LogUtil.info(`userListstr is ${userListStr}`)
    if (!userListStr) {
      userListStr = "[]"
    }
    return JSON.parse(userListStr) as Array<UserInfo>
  }

  login(param: UserLoginVO, httpRequestConfig: HttpRequestConfig): Promise<UserLoginResponseVO> {

    return new Promise((resolve: Function, reject: Function) => {
      let url = `/login`;
      post(url, param, httpRequestConfig)
        .then((data: ResponseResult) => {
          let res = data.data as UserLoginResponseVO
          //保存token
          AppStorage.setOrCreate("token", res.token)
          let userInfo = _.assign(new UserInfo(), res)
          AppStorage.setOrCreate("user", userInfo)

          this.putLoginedUser(userInfo)
          if (res.token) {
            PreferencesUtil.putSync("token", res.token)
          }
          resolve(data.data);
        })
        .catch((error: Object) => {
          reject(error);
        });
    });
  }

  loginCode(param: UserLoginCodeVO, httpRequestConfig: HttpRequestConfig): Promise<UserLoginResponseVO> {

    return new Promise((resolve: Function, reject: Function) => {
      let url = `/loginCode`;
      post(url, param, httpRequestConfig)
        .then((data: ResponseResult) => {
          let res = data.data as UserLoginResponseVO
          //保存token
          AppStorage.setOrCreate("token", res.token)
          let userInfo = _.assign(new UserInfo(), res)
          AppStorage.setOrCreate("user", userInfo)

          this.putLoginedUser(userInfo)
          resolve(data.data);
        })
        .catch((error: Object) => {
          reject(error);
        });
    });
  }


  viewHistory(httpRequestConfig: HttpRequestConfig): Promise<Array<ViewHistoryResponseVO>> {

    return new Promise((resolve: Function, reject: Function) => {
      let url = `/user/viewHistory`;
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

