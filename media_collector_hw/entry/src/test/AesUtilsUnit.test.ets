import CryptoJS from '@ohos/crypto-js';
import { describe, beforeAll, beforeEach, afterEach, afterAll, it, expect } from '@ohos/hypium';
import { AES } from '@pura/harmony-utils';
import { SubtitleShower } from '../main/ets/utils/SubtitleShower';

export default function aesUnitTest() {
  describe('AesUnitTest', () => {
    // Defines a test suite. Two parameters are supported: test suite name and test suite function.
    beforeAll(() => {



    });
    beforeEach(() => {
      // Presets an action, which is performed before each unit test case starts.
      // The number of execution times is the same as the number of test cases defined by **it**.
      // This API supports only one parameter: preset action function.
    });
    afterEach(() => {
      // Presets a clear action, which is performed after each unit test case ends.
      // The number of execution times is the same as the number of test cases defined by **it**.
      // This API supports only one parameter: clear action function.
    });
    afterAll(() => {
      // Presets a clear action, which is performed after all test cases of the test suite end.
      // This API supports only one parameter: clear action function.
    });
    it('assertAes', 0, () => {
      let base64="bmSipw29Nmtm10h8Fw9dBcrJ0fUoVElfXQx0I7+azQON15mYuJ5AiiBYi8eDHpDeAwmcSiAmjI5tw/L3RGyzVc1AOiGMnqWoYLn8Luxps/qyTYp9cCxbdHHKyMgQQCSV"
      let key = CryptoJS.enc.Utf8.parse("1234567812345678");

      let decryptResult = CryptoJS.AES.decrypt(base64, key, {
        mode: CryptoJS.mode.ECB,
        padding: CryptoJS.pad.Pkcs7
      })
      console.log(decryptResult.toString(CryptoJS.enc.Base64))
      console.log(decryptResult.toString(CryptoJS.enc.Utf8))

      // // Defines a test case. This API supports three parameters: test case name, filter parameter, and test case function.
      // let a = 'abc';
      // let b = 'b';
      // // Defines a variety of assertion methods, which are used to declare expected boolean conditions.
      // expect(a).assertContain(b);
      // expect(a).assertEqual(a);
    });
  });
}