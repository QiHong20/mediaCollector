
export class LogConstants {
  static readonly system: LogDomain = { domain: 0x0004, tag: "system" }
  static readonly player: LogDomain = { domain: 0x0005, tag: "video" }
  static readonly viewer: LogDomain = { domain: 0x0012, tag: "viewer" }
  static readonly card: LogDomain = { domain: 0x0006, tag: "card" }
  static readonly component: LogDomain = { domain: 0x0007, tag: "component" }
  static readonly notification: LogDomain = { domain: 0x0010, tag: "notification" }
  static readonly db: LogDomain = { domain: 0x0012, tag: "db" }
  static readonly background: LogDomain = { domain: 0x0011, tag: "background" }
  static readonly util: LogDomain = { domain: 0x0008, tag: "util" }
  static readonly http: LogDomain = { domain: 0x0009, tag: "http" }
  static readonly eventHub: LogDomain = { domain: 0x0002, tag: "eventHub" }
  static readonly download: LogDomain = { domain: 0x0003, tag: "download" }
  static readonly websocket: LogDomain = { domain: 0x0001, tag: "websocket" }
  static readonly udp: LogDomain = { domain: 0x0020, tag: "udp" }
  static readonly test: LogDomain = { domain: 0x00099, tag: "test" }
}

export interface LogDomain {
  domain: number;
  tag: string;
}
