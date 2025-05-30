import localUnitTest from './LocalUnit.test';
import subtitleUnitTest from './SubtitleShowerUnit.test';

export default function testsuite() {
  localUnitTest();
  subtitleUnitTest();
}