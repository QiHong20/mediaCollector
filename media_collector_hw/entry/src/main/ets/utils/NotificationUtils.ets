import { notificationManager } from '@kit.NotificationKit';
import { LogConstants } from '../common/LogConstants';
import { logError, logInfo } from './LogUtils';
import { common, wantAgent } from '@kit.AbilityKit';

export class NotificationUtils {

  /**
   *
   * TODO  添加传递的参数
   * @param context 上下文
   * @param id id
   * @param title 标题
   * @param progress 0-100
   * @returns
   */
  public static async notificationText(context: Context, id: number, title: string): Promise<void> {
    try {

      // let id = NotificationUtil.generateNotificationId(); //通知id
      // NotificationUtil.publishLongText({
      //   id: id,
      //   title: "鸿蒙工具包",
      //   text: "HarmonyOS工具包，封装了常用工具类，提供一系列简单易用的方法。帮助开发者快速构建鸿蒙应用",
      //   longText: "harmony-utils 一款高效的OpenHarmony/HarmonyOS工具包，封装了常用工具类，提供一系列简单易用的方法。帮助初学者了解API，帮助开发者快速构建鸿蒙应用",
      //   briefText: "111111111111111111111111111111111111111111",
      //   expandedTitle: "OpenHarmony/HarmonyOS工具包",
      // })
      let isNotificationEnabled = await notificationManager.isNotificationEnabled()
      logInfo(LogConstants.notification,
        "isNotificationEnabled  " + JSON.stringify(isNotificationEnabled));
      if (!isNotificationEnabled) {
        await notificationManager.requestEnableNotification(context as common.UIAbilityContext)
      }

      logInfo(LogConstants.notification, `[ANS] requestEnableNotification success`);

      let wantAgentInfo: wantAgent.WantAgentInfo = {
        wants: [
          {
            deviceId: '',
            bundleName: (context as common.UIAbilityContext).abilityInfo.bundleName,
            moduleName: (context as common.UIAbilityContext).abilityInfo.moduleName,
            abilityName: (context as common.UIAbilityContext).abilityInfo.name,
            action: 'action_notice',
            entities: [],
            uri: '',
            parameters: {
              developerParameters: 'parameters',
              pageParam: 'parameters',
            },
          }
        ],
        actionType: wantAgent.OperationType.START_ABILITY | wantAgent.OperationType.SEND_COMMON_EVENT,
        requestCode: 0,
        actionFlags: [wantAgent.WantAgentFlags.CONSTANT_FLAG]
      };
      let wantAgentE = await wantAgent.getWantAgent(wantAgentInfo);
      let notificationRequest: notificationManager.NotificationRequest = {
        id: id,
        content: {
          notificationContentType: notificationManager.ContentType.NOTIFICATION_CONTENT_BASIC_TEXT,
          normal: {
            title: title,
            text: title
          }
        },
        wantAgent: wantAgentE
      }
      logError(LogConstants.notification,
        `准备发送通知`);

      // 发布通知
      await notificationManager.publish(notificationRequest);
    } catch (err) {
      logError(LogConstants.notification,
        `isNotificationEnabled fail, code is ${err.code}, message is ${err.message}`);
    }

  }


  /**
   *
   * @param context 上下文
   * @param id id
   * @param title 标题
   * @param progress 0-100
   * @returns
   */
  public static async notificationDownloading(context: Context, id: number, title: string,
    progress: number): Promise<void> {
    try {
      let isNotificationEnabled = await notificationManager.isNotificationEnabled()
      logInfo(LogConstants.notification,
        "isNotificationEnabled success, data: " + JSON.stringify(isNotificationEnabled));
      if (!isNotificationEnabled) {
        await notificationManager.requestEnableNotification(context as common.UIAbilityContext)
      }

      logInfo(LogConstants.notification, `[ANS] requestEnableNotification success`);

      let isSupportTemplate = await notificationManager.isSupportTemplate('downloadTemplate')
      if (!isSupportTemplate) {
        return;
      }
      logInfo(LogConstants.notification, 'Succeeded in supporting download template notification.');

      let notificationRequest: notificationManager.NotificationRequest = {
        id: id,
        content: {
          notificationContentType: notificationManager.ContentType.NOTIFICATION_CONTENT_BASIC_TEXT,
          normal: {
            title: title,
            text: title,
          }
        },
        // 构造进度条模板，name字段当前需要固定配置为downloadTemplate
        template: {
          name: 'downloadTemplate',
          data: {
            title: title,
            fileName: title,
            progressValue: progress
          }
        },
        // wantAgent:
        // {
        //   // 点击通知后，将要执行的动作列表
        //   wants: [
        //     {
        //       bundleName: "mediacollector.com.qihong",
        //       abilityName: "EntryAbility"
        //     }
        //   ],
        //   // 点击通知后，动作类型
        //   actionType: wantAgent.OperationType.START_ABILITY,
        //   // 使用者自定义的一个私有值
        //   requestCode: 0,
        //   // 点击通知后，动作执行属性
        //   wantAgentFlags: [wantAgent.WantAgentFlags.UPDATE_PRESENT_FLAG]
        // }
      }

      // 发布通知
      await notificationManager.publish(notificationRequest);
    } catch (err) {
      logError(LogConstants.notification,
        `isNotificationEnabled fail, code is ${err.code}, message is ${err.message}`);
    }

  }
}

