import aesUnitTest from './AesUtilsUnit.test';
import localUnitTest from './LocalUnit.test';
import subtitleUnitTest from './SubtitleShowerUnit.test';

export default function testsuite() {
  localUnitTest();
  subtitleUnitTest();
  aesUnitTest();
}