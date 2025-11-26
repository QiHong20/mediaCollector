import { LogDomain } from '../common/LogConstants';
import { hilog } from '@kit.PerformanceAnalysisKit';

export function logInfo(logDomain: LogDomain, text: string) {
  hilog.info(logDomain.domain, logDomain.tag, text)
}
export function logDebug(logDomain: LogDomain, text: string) {
  hilog.debug(logDomain.domain, logDomain.tag, text)
}

export function logError(logDomain: LogDomain, text: string) {
  hilog.error(logDomain.domain, logDomain.tag, text)
}

export function logWarn(logDomain: LogDomain, text: string) {
  hilog.warn(logDomain.domain, logDomain.tag, text)
}