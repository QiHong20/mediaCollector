import { window } from '@kit.ArkUI';

import { BusinessError } from '@kit.BasicServicesKit';
import { LogConstants } from '../common/LogConstants';
import { logInfo } from './LogUtils';

export class WindowUtils {
  static windowStage: window.WindowStage
  static windowClass: window.Window
  static context: Context

  static init(windowClass: window.WindowStage) {
    WindowUtils.windowStage = windowClass
    WindowUtils.windowClass = windowClass.getMainWindowSync()
  }


  static async startCustomWindowBrightness() {
    await WindowUtils.setWindowBrightness(1.0)
  }

  static async stopCustomWindowBrightness() {
    await WindowUtils.setWindowBrightness(-1)
  }

  static getUiContext(): UIContext {
    return WindowUtils.windowClass.getUIContext()
  }


  static async updateStatusNavHeight() {
    setTimeout(() => {
      //获取状态栏和导航栏高度
      let areas = WindowUtils.windowClass.getWindowAvoidArea(window.AvoidAreaType.TYPE_SYSTEM); //以状态栏为避让
      const statusHeight = px2vp(areas.topRect.height);

      areas = WindowUtils.windowClass.getWindowAvoidArea(window.AvoidAreaType.TYPE_NAVIGATION_INDICATOR); // 以导航条避让
      const navHeight = px2vp(areas.bottomRect.height);

      if (statusHeight > 0) {
        //设备如果有状态栏的话，状态栏的高度
        AppStorage.setOrCreate('deviceStatusHeight', statusHeight);
      }
      //设备如果有状态栏的话，状态栏的高度
      AppStorage.setOrCreate('deviceNavHeight', 28);
      //保存到到全局变量
      //当前的状态栏高度
      AppStorage.setOrCreate('statusHeight', statusHeight);
      AppStorage.setOrCreate('navHeight', navHeight);
      // AppStorage.setOrCreate('navHeight', 0);
      logInfo(LogConstants.system, `statusHeight is ${statusHeight}  navHeight is ${navHeight}  `)
    }, 100)

  }

  /**
   *
   * @param v 0.0-1.0 -1表示切换回默认
   */
  static async setWindowBrightness(v: number) {
    logInfo(LogConstants.util, `正在设置屏幕亮度：${v}`)
    let window = await WindowUtils.windowStage?.getMainWindow()
    // await window.setWindowBrightness(v)
    window.setWindowBrightness(v, (err: BusinessError) => {
      const errCode: number = err.code;
      if (errCode) {
        console.error(`Failed to set the brightness. Cause code: ${err.code}, message: ${err.message}`);
        return;
      }
      console.info('Succeeded in setting the brightness.' + v);
    });
  }

  static async showStatus() {
    await WindowUtils.windowClass.setSpecificSystemBarEnabled('status', true);
    // await WindowUtils.updateStatusNavHeight()


  }

  static async hideStatus() {
    // window?.setSpecificSystemBarEnabled('navigationIndicator', false);
    await WindowUtils.windowClass.setSpecificSystemBarEnabled('status', false);
    // await WindowUtils.updateStatusNavHeight()
  }
}