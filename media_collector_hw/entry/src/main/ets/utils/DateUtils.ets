import { i18n } from '@kit.LocalizationKit';

export class DateUtils {
  static addMinutes(time: Date, minute: number): Date {
    let calendar: i18n.Calendar = i18n.getCalendar('zh-Hans');

    calendar.setTime(time);
    calendar.add("minute", minute);
    return new Date(calendar.getTimeInMillis());


  }
}
