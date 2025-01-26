import { ResourceService } from '../service/ResourceService';
import { getHost, getToken, HttpCancel } from '../utils/HttpUtil';
import { image } from '@kit.ImageKit';
import { LogConstants } from '../common/LogConstants';
import { logInfo } from '../utils/LogUtils';
import { IjkMediaPlayer } from '@ohos/ijkplayer';
import { util } from '@kit.ArkTS';
import { FileUtils } from '../utils/FileUtils';
import { MD5 } from '@pura/harmony-utils';

/**
 * 自定义封面显示
 */
@Component
@Preview
export struct CoverImage {
  @State imagePixelMap: PixelMap | null = null;
  @Prop imageTitle?: string;
  @Prop @Watch("getImage") imageUrl: string;
  @Prop customTextColor: string | Resource = "#fff";
  @Prop customBackgroundColor: string | Resource = $r("app.color.background_color1")
  //图片透明度
  @Prop imageOpacity: number = 1;
  @Prop customTextSize: number = 25;
  //模糊搬家
  @Prop imageBlurRadius: number = 0;
  @Prop progress: number = 0;
  @Prop showProgress: boolean = false;
  @Prop showIsNew: boolean = false;
  @Prop customBorderRadius: number | string = 0;
  @Prop videoUrl: string;
  @Prop showVideo: boolean = false;
  @Prop customDraggable: boolean = true;
  private httpCancel: HttpCancel = new HttpCancel()
  onGetImage?: Function;

  async aboutToAppear(): Promise<void> {
    // setTimeout(()=>{
    this.getImage();
    // },500)
  }

  aboutToDisappear(): void {
    this.httpCancel.cancel()
  }

  async getImage() {
    this.httpCancel.init();
    logInfo(LogConstants.component, `加载图片：${this.imageUrl}`)

    let data = await ResourceService.getInstance().getResource(this.imageUrl, { httpCancel: this.httpCancel })
    logInfo(LogConstants.component, `图片获取成功：${this.imageUrl}`)

    let imageSource = image.createImageSource(data);
    let opts: image.DecodingOptions = { editable: false }
    //注意：这里return的是Promise，因此使用时需要在业务侧拿到最终的PixelMap
    this.imagePixelMap = await imageSource.createPixelMap(opts);
    if (this.onGetImage) {
      this.onGetImage(this.imagePixelMap)
    }
  }

  build() {

    Column() {
      Stack() {
        if (this.imageTitle) {
          Text(this.imageTitle[0])
            .width("100%")
            .height("100%")
            .fontColor(this.customTextColor)
            .fontSize(this.customTextSize)
            .textAlign(TextAlign.Center)

        }
        Image(this.imagePixelMap)
          .visibility(this.imagePixelMap ? Visibility.Visible : Visibility.Hidden)
          .draggable(this.customDraggable)
          .animation({
            duration: 500,
            curve: Curve.EaseOut,
            playMode: PlayMode.Normal
          })
          .foregroundEffect({ radius: this.imageBlurRadius })
          .opacity(this.imageOpacity)
          .backgroundColor(this.customBackgroundColor)
          .width("100%")
          .height("100%")
          .autoResize(true)
        if (this.showVideo) {
          // PreviewVideo({ videoUrl: this.videoUrl, previewPixelMap: this.imagePixelMap })
          // PreviewGif({ gifUrl: this.videoUrl })
          PreviewGif({ gifUrl: this.videoUrl,customDraggable:this.customDraggable })
            .visibility(this.showVideo ? Visibility.Visible : Visibility.Hidden)
            .animation({
              duration: 1000,
              curve: Curve.EaseOut,
              playMode: PlayMode.Normal
            })
            .foregroundEffect({ radius: this.imageBlurRadius })
            .opacity(this.imageOpacity)
        }


        if (this.showProgress) {
          this.showProgressLine()
        }
        if (this.showIsNew) {
          this.showIsNewBox()

        }
      }
      .alignContent(Alignment.TopStart)
      .width("100%")
      .height("100%")

    }
    .borderRadius(this.customBorderRadius)
    .backgroundColor(this.customBackgroundColor)
    .width("100%")
    .height("100%")
  }

  @Builder
  showIsNewBox() {
    Stack() {
      Path()
        .commands("M50 0 L50 50 L0 0 Z")
        .strokeWidth(0)
        .fill($r("app.color.point_color"))
    }
    .alignContent(Alignment.TopEnd)
    .width("100%")
    .height("100%")
  }

  @Builder
  showProgressLine() {
    Column() {
      Blank()

      Row() {
        Stack() {
          Row()
            .backgroundColor($r("app.color.background_color3"))
            .height("100%")
            .width("100%")

          Row()
            .backgroundColor($r("app.color.point_color"))
            .height("100%")
            .width((this.progress * 100) + "%")
        }.alignContent(Alignment.TopStart)
      }
      .height(4)
      .width("100%")
    }
    .width("100%")
    .height("100%")
  }
}



@Component
struct PreviewGif {
  @Prop gifUrl: string;
  @Prop httpCancel: HttpCancel = new HttpCancel();
  @State ready: boolean = false;
  @State imagePixelMap: PixelMap | null|string = null;
  @Prop customDraggable: boolean = true;


  // private httpCancel: HttpCancel = new HttpCancel()
  // controller: VideoController = new VideoController()

  async aboutToAppear(): Promise<void> {
    // setTimeout(()=>{
    this.getImage();
    // },500)
  }

  aboutToDisappear(): void {
    this.httpCancel.cancel()
  }

  async getImage() {
    this.httpCancel.init();
    logInfo(LogConstants.component, `加载图片：${this.gifUrl}`)

    let data: ArrayBuffer =
      await ResourceService.getInstance().getResource(this.gifUrl, { httpCancel: this.httpCancel })
    logInfo(LogConstants.component, `图片获取成功：${this.gifUrl}`)
    logInfo(LogConstants.component, `createPixelMap成功`)
    let uri = await FileUtils.saveTempFile(getContext(this), MD5.digestSync(this.gifUrl) + ".gif", data)
    this.imagePixelMap=uri;
    this.ready = true;
  }

  build() {

    Stack() {
      Image(this.imagePixelMap)
        .width('100%')
        .height('100%')
        .draggable(this.customDraggable)
        .visibility(this.ready ? Visibility.Visible : Visibility.Hidden)
      RelativeContainer() {
        LoadingProgress()
          .height(30)
          .width(30).color($r("app.color.point_color"))
          .alignRules(
            {
              right: { anchor: "__container__", align: HorizontalAlign.End },
              top: { anchor: "__container__", align: VerticalAlign.Top },
            })
      }.width('100%')
      .height('100%')
      .visibility(this.ready ? Visibility.Hidden : Visibility.Visible)
    }
    .width('100%')
    .height('100%')

  }
}


@Component
struct PreviewVideo {
  @Prop videoUrl: string;
  @Prop previewPixelMap: PixelMap | null = null;
  mIjkMediaPlayer?: IjkMediaPlayer;
  @State ready: boolean = false;
  private xComId: string = util.generateRandomUUID(true)

  // private httpCancel: HttpCancel = new HttpCancel()
  // controller: VideoController = new VideoController()

  aboutToDisappear(): void {
    // this.httpCancel.cancel()
    this.mIjkMediaPlayer?.stop()
    this.mIjkMediaPlayer?.release()
  }

  async aboutToAppear(): Promise<void> {

  }

  build() {

    Stack() {
      XComponent({
        id: this.xComId,
        type: 'surface',
        libraryname: 'ijkplayer_napi'
      })
        .width('100%')
        .height('100%')
        .onLoad((context: object) => {
          this.initPlayer(context)
        })
        .onDestroy(() => {
        })
        .visibility(this.ready ? Visibility.Visible : Visibility.Hidden)
      RelativeContainer() {
        LoadingProgress()
          .height(30)
          .width(30).color($r("app.color.point_color"))
          .alignRules(
            {
              right: { anchor: "__container__", align: HorizontalAlign.End },
              top: { anchor: "__container__", align: VerticalAlign.Top },
            })
      }.width('100%')
      .height('100%')
      .visibility(this.ready ? Visibility.Hidden : Visibility.Visible)
    }
    .width('100%')
    .height('100%')

  }

  initPlayer(context: object) {
    this.mIjkMediaPlayer = new IjkMediaPlayer();


    logInfo(LogConstants.component, "initFfmpegDelayPlay url is " + (getHost() + this.videoUrl))

    //多实例模式
    // let mIjkMediaPlayer = new IjkMediaPlayer();
    // 如果播放视频，调用setContext接口，参数1为XComponent回调的context， 可选参数2为XComponent的id属性值
    this.mIjkMediaPlayer?.setContext(context, this.xComId);
    // 如果只播放音频，则调用setAudioId接口，参数为音频对象的id
    // mIjkMediaPlayer.setAudioId('audioIjkId');
    // 设置debug模式
    this.mIjkMediaPlayer?.setDebug(true);
    // 初始化配置
    this.mIjkMediaPlayer?.native_setup();
    // 设置视频源

    this.mIjkMediaPlayer?.setDataSource((getHost() + this.videoUrl));
    // this.mIjkMediaPlayer?.setDataSource("http://192.168.208.1:9099/api/movie/stream/play/16281");
    // this.mIjkMediaPlayer?.setDataSource("http://192.168.208.1:8000/1.mp4");
    // 设置视频源http请求头
    let headers = new Map([
      ["user_agent", "Mozilla/5.0 BiliDroid/7.30.0 (bbcallen@gmail.com)"],
      ["referer", "https://www.bilibili.com"],
    ]);
    headers.set("authorization", getToken())
    this.mIjkMediaPlayer?.setDataSourceHeader(headers);
    // 使用精确寻帧 例如，拖动播放后，会寻找最近的关键帧进行播放，很有可能关键帧的位置不是拖动后的位置，而是较前的位置.可以设置这个参数来解决问题
    this.mIjkMediaPlayer?.setOption(IjkMediaPlayer.OPT_CATEGORY_PLAYER, "enable-accurate-seek", "0");
    // 预读数据的缓冲区大小
    this.mIjkMediaPlayer?.setOption(IjkMediaPlayer.OPT_CATEGORY_PLAYER, "max-buffer-size", "1024");
    // 停止预读的最小帧数
    this.mIjkMediaPlayer?.setOption(IjkMediaPlayer.OPT_CATEGORY_PLAYER, "min-frames", "100");
    // // 启动预加载
    this.mIjkMediaPlayer?.setOption(IjkMediaPlayer.OPT_CATEGORY_PLAYER, "start-on-prepared", "1");
    // 设置无缓冲，这是播放器的缓冲区，有数据就播放
    this.mIjkMediaPlayer?.setOption(IjkMediaPlayer.OPT_CATEGORY_PLAYER, "packet-buffering", "1");
    // 跳帧处理,放CPU处理较慢时，进行跳帧处理，保证播放流程，画面和声音同步
    this.mIjkMediaPlayer?.setOption(IjkMediaPlayer.OPT_CATEGORY_PLAYER, "framedrop", "5");
    // 最大缓冲cache是3s， 有时候网络波动，会突然在短时间内收到好几秒的数据
    // 因此需要播放器丢包，才不会累积延时
    // 这个和第三个参数packet-buffering无关。
    this.mIjkMediaPlayer?.setOption(IjkMediaPlayer.OPT_CATEGORY_PLAYER, "max_cached_duration", "3000");
    // 无限制收流
    this.mIjkMediaPlayer?.setOption(IjkMediaPlayer.OPT_CATEGORY_PLAYER, "infbuf", "1");
    // 屏幕常亮
    this.mIjkMediaPlayer?.setScreenOnWhilePlaying(true);
    // 设置超时
    this.mIjkMediaPlayer?.setOption(IjkMediaPlayer.OPT_CATEGORY_FORMAT, "timeout", "10000000");
    this.mIjkMediaPlayer?.setOption(IjkMediaPlayer.OPT_CATEGORY_FORMAT, "connect_timeout", "10000000");
    this.mIjkMediaPlayer?.setOption(IjkMediaPlayer.OPT_CATEGORY_FORMAT, "listen_timeout", "10000000");
    this.mIjkMediaPlayer?.setOption(IjkMediaPlayer.OPT_CATEGORY_FORMAT, "addrinfo_timeout", "10000000");
    this.mIjkMediaPlayer?.setOption(IjkMediaPlayer.OPT_CATEGORY_FORMAT, "dns_cache_timeout", "10000000");
    this.mIjkMediaPlayer?.setVolume('0', '0')
    this.mIjkMediaPlayer?.setLoopCount(true)

    this.mIjkMediaPlayer?.setOnVideoSizeChangedListener({
      onVideoSizeChanged(width: number, height: number, sar_num: number, sar_den: number) {
        // that.aspRatio = width / height;
        logInfo(LogConstants.player,
          "setOnVideoSizeChangedListener-->go:" + width + "," + height + "," + sar_num + "," + sar_den)
        // that.hideLoadIng();
      }
    });
    let that = this;
    this.mIjkMediaPlayer?.setOnPreparedListener({
      onPrepared() {
        logInfo(LogConstants.player, "setOnPreparedListener-->go");

        logInfo(LogConstants.player, "mIjkMediaPlayer.getVideoWidth()" + this.mIjkMediaPlayer?.getVideoWidth())
        logInfo(LogConstants.player, "mIjkMediaPlayer.getVideoHeight()" + this.mIjkMediaPlayer?.getVideoHeight())

        this.mIjkMediaPlayer?.start()
        setTimeout(() => {
          that.ready = true;
        }, 200)

      }
    });

    this.mIjkMediaPlayer?.setOnCompletionListener({
      onCompletion() {
        logInfo(LogConstants.player, "OnCompletionListener-->go")
        //TODO that.currentTime = that.stringForTime(mIjkMediaPlayer.getDuration());
        // that.progressValue = PROGRESS_MAX_VALUE;
        this.mIjkMediaPlayer?.stop();
      }
    });

    this.mIjkMediaPlayer?.setOnBufferingUpdateListener({
      onBufferingUpdate(percent: number) {
        logInfo(LogConstants.player, "OnBufferingUpdateListener-->go:" + percent)
      }
    });

    this.mIjkMediaPlayer?.setOnSeekCompleteListener({
      onSeekComplete() {
        logInfo(LogConstants.player, "OnSeekCompleteListener-->go")
      }
    });

    this.mIjkMediaPlayer?.setOnInfoListener({
      onInfo(what: number, extra: number) {
        // logInfo(LogConstants.player, "OnInfoListener-->go:" + what + "===" + extra)
      }
    });

    this.mIjkMediaPlayer?.setOnErrorListener({
      onError(what: number, extra: number) {
        logInfo(LogConstants.player, "OnErrorListener-->go:" + what + "===" + extra)
        setTimeout(() => {
          that.ready = false
        }, 600)

        // that.hideLoadIng();
        //TODO  prompt.showToast({
        //   message: "亲，视频播放异常，系统开小差咯"
        // });
      }
    });

    this.mIjkMediaPlayer?.setOnTimedTextListener({
      onTimedText(text: string) {
        logInfo(LogConstants.player, "onTimedText-->go:" + text)
      }
    });


    this.mIjkMediaPlayer?.setMessageListener();

    this.mIjkMediaPlayer?.prepareAsync();
  }

  // }
  // .width('100%')
  // .height('100%')

}