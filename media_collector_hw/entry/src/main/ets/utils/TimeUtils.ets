export function secondToTimePretty(seconds: number): string {
  if (!seconds) {
    return ""
  }
  let hours = Math.floor(seconds / (60 * 60));
  let hoursStr = hours <= 0 ? '' : hours + '小时';
  let minus = Math.floor(seconds / 60 % 60)
  let minusStr = minus <= 0 ? '' : minus + '分钟';

  let second = Math.floor(seconds % 60)
  let secondsStr = second <= 0 ? '' : second + '秒';

  return hoursStr + minusStr + secondsStr;
}

export function secondToTime(curr: number): string {
  if (curr <= 0) {
    return "00:00:00"
  }
  let hours = Math.floor(curr / 60 / 60)
  let hoursStr = hours <= 0 ? '' : hours + ':';
  let minus = Math.floor((curr % (60 * 60)) / 60)
  let minusStr = minus <= 0 ? '00:' : (minus + ':').padStart(3, '0')
  let seconds = curr % 60
  let secondsStr = seconds <= 0 ? '00' : (Math.floor(seconds).toString()).padStart(2, '0')
  // console.debug(curr, hoursStr + minusStr + secondsStr)
  return hoursStr + minusStr + secondsStr;
}
