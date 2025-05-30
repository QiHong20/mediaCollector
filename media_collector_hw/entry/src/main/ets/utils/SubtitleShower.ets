export class SubtitleShower {
  subtitleList: SubtitleItem[] = []

  /**
   * 初始化
   * @param content
   */
  init(content: string) {
    this.subtitleList = [];

    // 去除头部 "WEBVTT" 和空行
    const lines = content.split('\n')
      .filter(line => line.trim() !== '' && !line.startsWith('WEBVTT'));

    let currContent: string | null = null
    let start: number = 0
    let end: number = 0
    for (let i = 0; i < lines.length; i++) {
      const line = lines[i].trim();
      const timeMatch = line.match(/(\d{2}:\d{2}:\d{2}\.\d{3})\s+-->\s+(\d{2}:\d{2}:\d{2}\.\d{3})/)
        || line.match(/(\d{2}:\d{2}\.\d{3})\s+-->\s+(\d{2}:\d{2}\.\d{3})/)
        || line.match(/(\d{2}\.\d{3})\s+-->\s+(\d{2}\.\d{3})/);
      //如果是时间则添加到字幕列表中
      if (timeMatch) {
        if (currContent) {
          this.subtitleList.push(new SubtitleItem(currContent, start, end));
        }
        currContent = null;
        start = this.parseTimeToMs(timeMatch[1]);
        end = this.parseTimeToMs(timeMatch[2]);
      } else {
        if (currContent) {
          currContent = currContent + line
        } else {
          currContent = line
        }
      }
    }
    if (currContent) {
      this.subtitleList.push(new SubtitleItem(currContent, start, end));
    }
    currContent = null;
  }

  /**
   * 将时间字符串转为毫秒数
   * @param timeStr 如：00:01:12.345
   */
  private parseTimeToMs(timeStr: string): number {
    const parts = timeStr.split(/[:\.]/).map(Number);
    if (parts.length === 4) {
      return parts[0] * 3600000 + parts[1] * 60000 + parts[2] * 1000 + (parts[3] || 0);
    } else if (parts.length === 3) {
      return parts[0] * 60000 + parts[1] * 1000 + (parts[2] || 0);
    } else if (parts.length === 2) {
      return parts[0] * 1000 + (parts[1] || 0);
    } else if (parts.length === 1) {
      return (parts[0] || 0);
    } else {
      return 0
    }
  }

  /**
   * 获取字幕
   * @param time 时间毫秒
   */
  getSubtitle(time: number): string {
    for (let subtitleListElement of this.subtitleList) {
      if (time >= subtitleListElement.start && time <= subtitleListElement.end) {
        return subtitleListElement.content
      }
    }
    return ""

  }
}

class SubtitleItem {
  content: string;
  start: number;
  end: number;

  /**
   *
   * @param content 字幕
   * @param start 开始时间 毫秒
   * @param end 结束时间 毫秒
   */
  constructor(content: string, start: number, end: number) {
    this.content = content
    this.start = start
    this.end = end
  }
}