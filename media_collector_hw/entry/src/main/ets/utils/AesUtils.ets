import { CryptoJS } from '@ohos/crypto-js'
import { buffer, util } from '@kit.ArkTS'
import { logInfo } from './LogUtils';
import { LogConstants } from '../common/LogConstants';

export function encrypt(word:string, key:string) {
  // 使用AES加密，配置为ECB模式和Pkcs7填充（对应后端的PKCS5Padding）
  let encrypted = CryptoJS.AES.encrypt(word, key, {
    mode: CryptoJS.mode.ECB,
    padding: CryptoJS.pad.Pkcs7 // 在AES中，Pkcs7与PKCS5Padding是相同的[citation:7]
  })
  // 返回Base64格式的加密结果
  return encrypted.toString()
}

// 将 Uint8Array 转换为 WordArray
export function uint8ArrayToWordArray(u8arr: Uint8Array) {
  // 先将 Uint8Array 转换为 Latin1 字符串
  const latin1String = CryptoJS.enc.Latin1.stringify(u8arr);
  // 再将 Latin1 字符串解析为 WordArray
  return CryptoJS.enc.Latin1.parse(latin1String);
}

// // 将 WordArray 转换回 Uint8Array
// export function wordArrayToUint8Array(wordArray: CryptoJS.lib.WordArray) {
//   // 将 WordArray 转换为 Latin1 字符串
//   const latin1String = CryptoJS.enc.Latin1.stringify(wordArray);
//   // 使用 TextEncoder 将 Latin1 字符串编码为 Uint8Array
//   return new TextEncoder().encode(latin1String);
// }

// 解密函数
export function decrypt(data:ArrayBuffer, keyHex:string) {
  let wordArray:CryptoJS.lib.WordArray=CryptoJS.lib.WordArray.create(data);
  let base64=wordArray.toString(CryptoJS.enc.Base64)
  logInfo(LogConstants.util, `message base64:  ${base64}`)
  let key = CryptoJS.enc.Utf8.parse(keyHex);

  let decryptResult = CryptoJS.AES.decrypt(base64, key, {
    mode: CryptoJS.mode.ECB,
    padding: CryptoJS.pad.Pkcs7
  })
  // 将解密结果转换为UTF-8字符串
  return decryptResult.toString(CryptoJS.enc.Utf8)
}

// 十六进制转Uint8Array方法
function  hexStrToUint8Array(data: string): Uint8Array {
  return new Uint8Array(buffer.from(data, 'hex').buffer);
}
// 字节流转成可理解的字符串
function uint8ArrayToString(input: Uint8Array): string {
  let textDecoder = util.TextDecoder.create('utf-8');
  return textDecoder.decodeToString(input);
}

// // 使用示例
// const key = "1234567890123456" // 密钥必须是16/24/32位
// const originalText = "需要加密的密码"
//
// // 加密
// const encryptedText = encrypt(originalText, key)
// console.log("加密结果:", encryptedText)
//
// // 解密
// const decryptedText = decrypt(encryptedText, key)
// console.log("解密结果:", decryptedText)