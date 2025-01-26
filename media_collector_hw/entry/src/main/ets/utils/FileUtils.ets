import { fileUri, fileIo as fs } from '@kit.CoreFileKit';
import { LogConstants } from '../common/LogConstants';
import { logError, logInfo } from './LogUtils';

export class FileUtils {
  /**
   *
   * @param context
   * @param fileName
   * @param data
   * @returns uri 沙箱地址
   */
  static async saveTempFile(context: Context, fileName: string, data: ArrayBuffer): Promise<string> {


    logInfo(LogConstants.util, `data size is ${data.byteLength} ,cache dir is ${context?.cacheDir}`)

    // let path = context.tempDir + "/" + fileName
    let path = context.cacheDir + "/" + fileName

    let uri = fileUri.getUriFromPath(path);
    let file = fs.openSync(uri, fs.OpenMode.READ_WRITE | fs.OpenMode.CREATE);
    logInfo(LogConstants.util, `write data to file  ${file.path} uri is ${uri}`);

    try {

      let writeLen = await fs.write(file.fd, data);
      fs.closeSync(file);
      logInfo(LogConstants.util, `write data to file succeed and size is:${writeLen} `);
      return uri;
    } catch (e) {
      logError(LogConstants.util, e);
      throw Error(e)
    }


  }

  static getSuffixName(filePath: string): string {
    return filePath.substring(filePath.lastIndexOf("."))
  }


}

export function byteAmountToPretty(amount:number) {
  let tail = ["B", "KB", "MB", "GB", "TB"];
  if (!amount) {
    return "未知";
  }
  let num = amount
  let index = 0;
  while (true) {
    if (num < 1024) {
      return num.toFixed(2) + tail[index];
    } else {
      num /= 1024;
      index++;
    }
  }
}