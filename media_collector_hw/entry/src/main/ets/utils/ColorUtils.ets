export class ColorUtils {
  private static stringToNumber(str: string): number {
    // 将字符串转换为字节数组
    const bytes: Array<number> = [];
    for (let i: number = 0; i < str.length; i++) {
      bytes.push(str.charCodeAt(i));
    }

    // 从字节数组中重新构造数字
    let num = 0;
    for (let i = 0; i < bytes.length; i++) {
      num += bytes[i] * Math.pow(256, i);
    }

    return num;
  }

  static randomColor(seedO: string | number, opacity: number = 1): string {

    let seed: number = 0;
    if (typeof seedO === 'string') {
      seed = ColorUtils.stringToNumber(seedO)
    } else {
      seed = seedO as number;
    }


    const random = () => {
      let x = Math.sin(seed++) * 10000;
      return x - Math.floor(x);
    };
    let min = 120
    let max = 256
    let offset = min

    const r = Math.floor(random() * (max - min)) + offset;
    const g = Math.floor(random() * (max - min)) + offset;
    const b = Math.floor(random() * (max - min)) + offset;

    return `rgba(${r}, ${g}, ${b},${opacity})`;
  }
}