import { webSocket } from '@kit.NetworkKit';
import { BusinessError } from '@kit.BasicServicesKit';
import { UserInfo } from '../model/UserData';

import { JSON } from '@kit.ArkTS';
import { LogConstants } from '../common/LogConstants';
import { logError, logInfo } from '../utils/LogUtils';
import { getWsHost } from '../utils/HttpUtil';
import { Context } from '@kit.AbilityKit';
import { NotificationUtils } from '../utils/NotificationUtils';
import { WindowUtils } from '../utils/WindowUtils';
import _ from '@wolfx/lodash';

export class WebsocketService {
  private static context: Context;
  private static stompClient?: StompClient;
  private static url: string = ''
  private static ws: webSocket.WebSocket = webSocket.createWebSocket();
  private static stompConnected = false;
  private static retryTime: number = 5000

  static init(context: Context) {
    WebsocketService.context = context;

  }

  static off(context: Context, event: string, handle: (data: WebsocketMessage) => void) {
    context.getApplicationContext().eventHub.off(event, handle)

  }

  static on(context: Context, event: string, handle: (data: WebsocketMessage) => void) {
    context.getApplicationContext().eventHub.on(event, handle)
  }


  static emit(event: string, data: Object) {
    logInfo(LogConstants.eventHub, `emit ${event}: ${JSON.stringify(data)}`);

    WebsocketService.context.eventHub.emit(event, data)
  }

  static initWebsocket() {
    WebsocketService.initStomp()
    WebsocketService.connect()
  }

  private static connect() {
    WebsocketService.url = `${getWsHost()}/websocketApp`;
    logInfo(LogConstants.websocket, "正在连接" + WebsocketService.url);
    try {
      WebsocketService.ws.close()
    } catch (e) {
    }
    WebsocketService.ws.connect(WebsocketService.url, (err: BusinessError, value: boolean) => {
      if (!err) {
        logInfo(LogConstants.websocket, `websocket connect success:${WebsocketService.url},value is ${value}`);
      } else {
        logInfo(LogConstants.websocket,
          `websocket connect fail url is ${WebsocketService.url}, err:${JSON.stringify(err)}`);
        try {
          WebsocketService.ws.close()
        } catch (e) {
        }
        WebsocketService.retry()
      }
    });
  }

  private static retry() {
    setTimeout(async () => {
      logInfo(LogConstants.websocket, "正在重连");

      // WebsocketService.ws= webSocket.createWebSocket();
      try {
        // await UserService.getInstance().info()
        WebsocketService.initStomp()
        WebsocketService.connect()
      } catch (e) {
        logError(LogConstants.websocket,
          `websocket connect fail error  is ${e}`);
        WebsocketService.retry()
      }


    }, WebsocketService.retryTime)
  }

  private static handleMessage(data: WebsocketMessage) {
    switch (data.event) {
    //刷新
      case "refreshInfo":
      case "addEntity":
      case "deleteEntity":
        if (Array.isArray(data.payload)) {
          let list = data.payload as Array<number>
          for (let item of list) {
            let tempMessage = _.assign(new WebsocketMessage(), data)
            tempMessage.payload = item;
            WebsocketService.emit(data.event, tempMessage)
          }
        } else {
          WebsocketService.emit(data.event, data)
        }

        break;
      case "message":
        WebsocketService.emit(`message`, data)
        //通知
        NotificationUtils.notificationText(WindowUtils.context, new Date().getTime(), JSON.stringify(data.payload))
        break;

      case "task":
        WebsocketService.emit(`task`, data)
        break;
      default:
        WebsocketService.emit(data.event, data)

        break;


    }
  }

  static subscribe(destination: string, callback: (data: WebsocketMessage) => void): SubscribeVO {
    return WebsocketService.stompClient!.subscribe(destination, (frame: Frame) => {
      callback(JSON.parse(frame.body) as WebsocketMessage)
    });
  }

  static unsubscribe(id: string) {
    WebsocketService.stompClient!.unsubscribe(id);
  }

  private static initStomp() {
    WebsocketService.stompClient = new StompClient(WebsocketService.ws);
    let user = AppStorage.get("user") as UserInfo
    let header: Map<string, string> = new Map<string, string>();

    header.set("login", user.username)
    header.set("passcode", AppStorage.get("token") as string)
    WebsocketService.stompConnected = false
    setTimeout(async () => {
      if (!WebsocketService.stompConnected) {
        try {
          await WebsocketService.ws.close()
        } catch (e) {
          logError(LogConstants.websocket, `ws close error ${JSON.stringify(e)}`)
        }
        WebsocketService.retry()

      }
    }, WebsocketService.retryTime * 2)

    WebsocketService.stompClient!.connect(header, (data) => {
      WebsocketService.stompConnected = true;
      logInfo(LogConstants.websocket, `stomp 连接成功:${JSON.stringify(data)}`);
      WebsocketService.stompClient?.subscribe("/topic/message", (frame: Frame) => {

        logInfo(LogConstants.websocket, "收到订阅消息 " + JSON.stringify(frame));
        WebsocketService.handleMessage(JSON.parse(frame.body) as WebsocketMessage)
      })

      WebsocketService.stompClient?.subscribe("/topic/task", (frame: Frame) => {

        logInfo(LogConstants.websocket, "收到订阅消息 task" + JSON.stringify(frame));
        WebsocketService.handleMessage(JSON.parse(frame.body) as WebsocketMessage)
      })


      logInfo(LogConstants.websocket, `订阅${`/topic/${user.uuid}/message`}`);
      WebsocketService.stompClient?.subscribe(`/topic/${user.uuid}/message`, (frame: Frame) => {

        logInfo(LogConstants.websocket, "收到用户订阅消息 " + JSON.stringify(frame));
        WebsocketService.handleMessage(JSON.parse(frame.body) as WebsocketMessage)
      })

    }, async (error) => {
      logInfo(LogConstants.websocket, "error " + (error));
      if (!WebsocketService.stompClient?.connected) {

        WebsocketService.retry()
      }
    })

  }
}

@Observed
export class WebsocketMessage {
  title: string = '';
  remark: string = '';
  libraryName: string = '';
  url: string = ''
  event: string = '';
  subEvent: string = '';
  messageId: string = '';
  messageTitle: string = ''
  messageRemark: string = ''
  payload?: Object
}

class Heartbeat {
  outgoing: number;
  incoming: number;

  constructor(outgoing: number, incoming: number) {
    this.outgoing = outgoing;
    this.incoming = incoming;
  }
}

export class StompClient {
  ws: webSocket.WebSocket;
  counter: number = 0
  connected: boolean = false;
  heartbeat: Heartbeat = new Heartbeat(10000, 10000)
  maxWebSocketFrameSize: number = 16 * 1024;
  subscriptions: Map<string, (frame: Frame) => void> = new Map();
  connectCallback?: (data: Object) => void;
  onreceipt?: (frame: Frame) => void;
  errorCallback?: (error: Object) => void;
  onreceive?: (frame: Frame) => void;
  serverActivity: number = new Date().getTime();
  pinger?: number;
  ponger?: number;

  constructor(ws: webSocket.WebSocket) {
    this.ws = ws;
    this.serverActivity = new Date().getTime()
  }

  debug(message: string): string {
    logInfo(LogConstants.websocket, message)
    return message;
  };

  private now(): number {
    return Date.now();
  };

  _transmit(command: string, headers?: Map<string, string>, body?: string) {
    let out = Frame.marshall(command, headers, body);
    this.debug(">>> " + out);
    while (true) {
      if (out.length > this.maxWebSocketFrameSize) {
        this.ws.send(out.substring(0, this.maxWebSocketFrameSize));
        out = out.substring(this.maxWebSocketFrameSize);
        this.debug("remaining = " + out.length);
      } else {
        return this.ws.send(out);
      }
    }
  };

  private _ref1(headers: Map<string, string>) {
    let _ref1 = headers.get('heart-beat')!.split(",");
    let _results: Array<number> = [];
    for (let _i = 0, _len = _ref1.length; _i < _len; _i++) {
      let v = _ref1[_i];
      _results.push(parseInt(v));
    }
    return _results;
  }

  _setupHeartbeat(headers: Map<string, string>): void {
    // var serverIncoming, serverOutgoing, ttl, v, _ref, _ref1;
    let _ref = headers.get('version')
    if ((_ref) !== StompVERSIONS.V1_1 && _ref !== StompVERSIONS.V1_2) {
      return;
    }

    let _ref1: Array<number> = this._ref1(headers);


    let serverOutgoing = _ref1[0]

    let serverIncoming = _ref1[1];
    if (!(this.heartbeat.outgoing === 0 || serverIncoming === 0)) {
      let ttl = Math.max(this.heartbeat.outgoing, serverIncoming);
      this.debug("send PING every " + ttl + "ms");
      // 心跳发送
      this.pinger = setInterval(() => {
        this.ws.send(Byte.LF);
        this.debug(">>> PING")
      }, ttl);
    }
    if (!(this.heartbeat.incoming === 0 || serverOutgoing === 0)) {
      let ttl = Math.max(this.heartbeat.incoming, serverOutgoing);
      this.debug("check PONG every " + ttl + "ms");
      //  心跳发送
      this.ponger = setInterval(() => {
        let delta = this.now() - this.serverActivity;
        if (delta > ttl * 2) {
          this.debug(`did not receive server activity for the last ${delta} ms`);
          this.ws.close();
        }
      }, ttl);
    }
  };


  /**
   *
   * @param header 默认参数 login,passcode,host
   * @param connectCallback
   * @param errorCallbackFun
   */
  connect(headers: Map<string, string>, connectCallback: (data: Object) => void,
    errorCallback: (error: Object) => void) {
    // var args, errorCallback, headers, out;
    // args = 1 <= arguments.length ? __slice.call(arguments, 0) : [];
    this.connectCallback = connectCallback;
    this.errorCallback = errorCallback;

    this.debug("添加message 监听")
    this.ws.on("message", (err: BusinessError<void>, value: string | ArrayBuffer) => {
      // var arr, c, client, data, frame, messageID, onreceive, subscription, _i, _len, _ref, _results;

      let data: string = '';
      if (typeof ArrayBuffer !== 'undefined' && value instanceof ArrayBuffer) {
        let arr = new Uint8Array(value);
        this.debug("--- got data length: " + arr.length)
        // var _i, _len, _results;
        let _results: Array<string> = [];
        for (let _i = 0, _len = arr.length; _i < _len; _i++) {
          let c = arr[_i];
          _results.push(String.fromCharCode(c));
        }
        data = _results.join('')

      } else {
        data = value as string;
      }

      this.serverActivity = this.now();
      if (data === Byte.LF) {
        this.debug("<<< PONG");
        return;
      }
      this.debug("<<< " + data);
      let _ref = Frame.unmarshall(data);
      for (let _i = 0, _len = _ref.length; _i < _len; _i++) {
        let frame = _ref[_i];
        switch (frame.command) {
          case "CONNECTED":
            this.debug("connected to server " + frame.headers.get("server"));
            this.connected = true;
            this._setupHeartbeat(frame.headers);
            if (this.connectCallback) {
              this.connectCallback(frame)
            }
            break;
          case "MESSAGE":
            let subscription = frame.headers.get("subscription")!;
            let onreceive =
              this.subscriptions.get(subscription) ? this.subscriptions.get(subscription) : this.onreceive;
            if (onreceive) {
              let client = this;
              let messageID: string | undefined = frame.headers.get("message-id")
              frame.ack = (headers: Map<string, string>) => {
                if (headers == null) {
                  headers = new Map<string, string>()
                }
                client.ack(messageID, subscription, headers);
              };

              frame.nack = (headers: Map<string, string>) => {
                if (headers == null) {
                  headers = new Map<string, string>();
                }
                client.nack(messageID, subscription, headers);
              };
              if (onreceive) {
                onreceive(frame)
              }
            } else {
              this.debug("Unhandled received MESSAGE: " + frame)
            }
            break;
          case "RECEIPT":
            if (this.onreceipt) {
              this.onreceipt(frame)
            }
            break;
          case "ERROR":
            if (this.errorCallback) {
              this.errorCallback(frame)

            }
            break;
          default:
            this.debug("Unhandled frame: " + frame)
        }
      }
    })
    this.debug("添加 close监听")
    this.ws.on("close", (err: BusinessError, value: webSocket.CloseResult) => {
      let msg = "Whoops! Lost connection to ";
      this.debug(msg);
      this._cleanUp();
      if (this.errorCallback) {
        this.errorCallback(msg);
      }
    })
    this.debug("添加 open监听")
    this.ws.on("open", (err: BusinessError, value: Object) => {
      this.debug('Web Socket Opened...');
      headers.set("accept-version", StompVERSIONS.supportedVersions());
      headers.set("heart-beat", [this.heartbeat.outgoing, this.heartbeat.incoming].join(','));
      return this._transmit("CONNECT", headers);
    })


  };

  disconnect(disconnectCallback: () => void, headers: Map<string, string>) {
    if (headers == null) {
      headers = new Map<string, string>();
    }
    this.debug("disconnect")
    this._transmit("DISCONNECT", headers);
    this.ws.off("close")
    this.ws.off("message")
    this.ws.off("open")
    this.ws.close();
    this._cleanUp();
    if (disconnectCallback) {
      disconnectCallback();
    }
  };

  send(destination: string, headers: Map<string, string>, body: string) {
    if (headers == null) {
      headers = new Map<string, string>();
    }
    if (body == null) {
      body = '';
    }
    headers.set("destination", destination)
    this._transmit("SEND", headers, body);
  };

  subscribe(destination: string, callback: (frame: Frame) => void, headers?: Map<string, string>): SubscribeVO {
    if (!headers) {
      headers = new Map<string, string>();
    }
    if (!headers.get("id")) {
      headers.set("id", "sub-" + this.counter++);
    }
    headers.set("destination", destination);
    this.subscriptions.set(headers.get("id")!, callback)
    this._transmit("SUBSCRIBE", headers);
    let client = this;
    return new SubscribeVO(headers.get("id")!, () => {
      client.unsubscribe(headers!.get("id")!);
    })

  };

  unsubscribe(id: string) {
    this.subscriptions.delete(id)
    this._transmit("UNSUBSCRIBE", this.newMap("id", id));
  };

  private newMap(key: string, value: string) {
    let map = new Map<string, string>()
    map.set(key, value)
    return map;
  }

  begin(transaction: string) {
    let txid = transaction ? transaction : ("tx-" + this.counter++);
    this._transmit("BEGIN", this.newMap(
      "transaction", txid
    ));
    let client = this;

    return new BeginVO(txid, () => {
      client.commit(txid);
    }, () => {
      client.abort(txid);
    })

  };

  commit(transaction: string) {
    this._transmit("COMMIT", this.newMap("transaction", transaction));
  };

  abort(transaction: string) {
    this._transmit("ABORT", this.newMap("transaction", transaction));
  };

  ack(messageID: string | undefined, subscription: string | undefined, headers: Map<string, string>) {

    if (headers == null) {
      headers = new Map<string, string>();
    }
    headers.set("message-id", messageID!)
    headers.set("subscription", subscription!)
    this._transmit("ACK", headers);
  }

  nack(messageID: string | undefined, subscription: string | undefined, headers: Map<string, string>) {
    if (headers == null) {
      headers = new Map<string, string>();
    }
    headers.set("message-id", messageID!)
    headers.set("subscription", subscription!)

    this._transmit("NACK", headers);
  }

  private _cleanUp() {
    this.connected = false;
    if (this.pinger) {
      clearInterval(this.pinger)
    }
    if (this.ponger) {
      clearInterval(this.ponger)
    }

  };
}

class BeginVO {
  id: string;
  commit: () => void
  abort: () => void

  constructor(id: string, commit: () => void, abort: () => void) {
    this.id = id;
    this.commit = commit;
    this.abort = abort;
  }
}

export class SubscribeVO {
  id: string;
  unsubscribe: () => void

  constructor(id: string, unsubscribe: () => void) {
    this.id = id;
    this.unsubscribe = unsubscribe;
  }
}


class StompVERSIONS {
  static readonly V1_0: string = '1.0';
  static readonly V1_1: string = '1.1';
  static readonly V1_2: string = '1.2';

  static supportedVersions(): string {
    return '1.1,1.0';
  }
}


class Byte {
  static readonly LF = '\x0A';
  static readonly NULL = '\x00';
}

export class Frame {
  command: string;
  headers: Map<string, string>;
  body: string;
  ack?: (headers: Map<string, string>) => void
  nack?: (headers: Map<string, string>) => void

  constructor(command: string, headers: Map<string, string> = new Map(), body: string = '') {
    this.command = command;
    this.headers = headers;
    this.body = body;
  }

  toString(): string {
    let lines = [this.command];

    let skipContentLength = !this.headers.get('content-length') ? true : false;
    if (skipContentLength) {
      this.headers.delete('content-length')
    }
    let _ref = this.headers;
    _ref.forEach((value, key) => {
      lines.push("" + key + ":" + value);
    })
    // for (let name of _ref.keys()) {
    //   lines.push("" + name + ":" + this.headers.get(name));
    // }
    if (this.body && !skipContentLength) {
      lines.push("content-length:" + (this.sizeOfUTF8(this.body)));
    }
    lines.push(Byte.LF + this.body);
    return lines.join(Byte.LF);
    // return `["${lines.join(Byte.LF)}"]`;
  };

  sizeOfUTF8(s: string) {
    if (s) {
      //TODO return encodeURI(s).match(/%..|./g).length;
      return s.length;
    } else {
      return 0;
    }
  };

  private static trim(str: string): string {
    return str.replace(/^\s+|\s+$/g, '');
  }

  static unmarshallSingle(data: string) {
    let divider = data.search(RegExp("" + Byte.LF + Byte.LF));
    let headerLines = data.substring(0, divider).split(Byte.LF);
    let command = headerLines.shift();
    let headers = new Map<string, string>();

    let _ref = headerLines.reverse();
    for (let _i = 0, _len = _ref.length; _i < _len; _i++) {
      let line = _ref[_i];
      let idx = line.indexOf(':');

      headers.set(Frame.trim(line.substring(0, idx)), Frame.trim(line.substring(idx + 1)));

    }
    let body = '';
    let start = divider + 2;
    if (headers.get('content-length')) {
      let v = headers.get('content-length')
      if (v) {
        let len = parseInt(v);
        body = ('' + data).substring(start, start + len);
      } else {
        //TODO
      }
    } else {
      let chr = null;
      let _j: number;
      for (let i = _j = start, _ref1 = data.length; start <= _ref1 ? _j < _ref1 : _j > _ref1;
        i = start <= _ref1 ? ++_j : --_j) {
        let chr = data.charAt(i);
        if (chr === Byte.NULL) {
          break;
        }
        body += chr;
      }
    }
    return new Frame(command!, headers!, body);
  };


  static unmarshall(datas: string): Array<Frame> {
    let _ref = datas.split(RegExp("" + Byte.NULL + Byte.LF + "*"));
    let _results: Array<Frame> = [];
    for (let _i = 0, _len = _ref.length; _i < _len; _i++) {
      let data = _ref[_i];
      if ((data != null ? data.length : 0) > 0) {
        _results.push(Frame.unmarshallSingle(data));
      }
    }
    return _results;
  }

  static marshall(command: string, headers?: Map<string, string>, body?: string) {
    let frame = new Frame(command, headers, body);
    return frame.toString() + Byte.NULL;
  };
}

