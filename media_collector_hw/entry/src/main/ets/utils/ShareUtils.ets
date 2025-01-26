import { common } from '@kit.AbilityKit';
import { systemShare } from '@kit.ShareKit';
import { uniformTypeDescriptor as utd } from '@kit.ArkData';

export class ShareUtils {
  static shareImage(context: Context, fileUri: string) {
    let data: systemShare.SharedData = new systemShare.SharedData({
      // utd: utd.UniformDataType.IMAGE,
      utd: utd.getUniformDataTypeByFilenameExtension('.jpg', utd.UniformDataType.IMAGE),
      uri: fileUri,
      label:"IMAGE",
      // title: '图片标题', // 不传title字段时,显示图片文件名
      // description: '图片描述', // 不传description字段时,显示图片大小
    });
    let controller: systemShare.ShareController = new systemShare.ShareController(data);
    // 获取UIAbility上下文对象
    controller.show(context as common.UIAbilityContext, {
      previewMode: systemShare.SharePreviewMode.DETAIL,
      selectionMode: systemShare.SelectionMode.SINGLE
      // selectionMode: systemShare.SelectionMode.BATCH
    });
  }

  static shareText(context: Context, text: string) {
    let data: systemShare.SharedData = new systemShare.SharedData({
      utd: utd.UniformDataType.PLAIN_TEXT,
      content: text
    });
    // data.addRecord({
    //   utd: utd.UniformDataType.PLAIN_TEXT,
    //   // uri: 'file://.../test.png'
    //   content: text
    // });    data.addRecord({
    //   utd: utd.UniformDataType.PLAIN_TEXT,
    //   // uri: 'file://.../test.png'
    //   content: 'text2'
    // });

    let controller: systemShare.ShareController = new systemShare.ShareController(data);
    // 获取UIAbility上下文对象
    controller.show(context as common.UIAbilityContext, {
      previewMode: systemShare.SharePreviewMode.DETAIL,
      selectionMode: systemShare.SelectionMode.SINGLE
      // selectionMode: systemShare.SelectionMode.BATCH
    });

  }
}