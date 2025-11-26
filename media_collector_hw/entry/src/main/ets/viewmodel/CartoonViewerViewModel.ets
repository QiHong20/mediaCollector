import { display, matrix4 } from '@kit.ArkUI';
import { BaseDatasource } from '../utils/BaseDatasource';
import { CartoonInfoResponseVO, CartoonPageShowVO } from '../model/CartoonData';
import { WindowUtils } from '../utils/WindowUtils';
import { CartoonListItem, CartoonViewVO } from '../view/cartoonViewer/CartoonViewerPage';
import { ClickUtil } from '@pura/harmony-utils';
import { CartoonService } from '../service/CartoonService';
import { UserEntityService } from '../service/UserEntityService';
import _ from '@wolfx/lodash';
import { logInfo } from '../utils/LogUtils';
import { LogConstants } from '../common/LogConstants';
import { HttpCancel } from '../utils/HttpUtil';
import { hidebug } from '@kit.PerformanceAnalysisKit';

/**
 * 弹出框类型
 */
export enum CartoonViewerDialogMode {
  /**
   * 设置页面
   */
  setting,
}

/**
 *ExitAppLifecycle 添加了动画。所以需要添加Observed
 */
@Observed
export class CartoonViewerViewModel {
  /**
   * 进度条
   */
  progress: number = 0;

   pntX: number = 0;
   pntY: number = 0;
   curScale: number = 1;
   preScale: number = 1;
   offsetX: number = 0;
   offsetY: number = 0;
  matrix: matrix4.Matrix4Transit = matrix4.identity()
    .translate({ x: this.offsetX, y: this.offsetY })
    .scale({ x: this.curScale, y: this.curScale });
  willSeekProgress: number = 0
  /**
   * 是否显示控制器
   */
  showControl: boolean = false;
  isSeek: boolean = false;
  /**
   * 漫画视频对象
   */
  cartoonId: number = 0;
  parentId?: number;
  // xComponentWidth: number=614.4
  // xComponentHeight: number =345.6
  screenWidth: number = px2vp(display.getDefaultDisplaySync().width);
  screenHeight: number = px2vp(display.getDefaultDisplaySync().height);
  videoWidth: number = 0;
  videoHeight: number = 0;
  playListInitIndex: number = 0
  pageData: BaseDatasource<CartoonPageShowVO> = new BaseDatasource<CartoonPageShowVO>();
  pageTotal: number = 0
  data: CartoonInfoResponseVO = new CartoonInfoResponseVO()
  nowIndex: number = 0;
  scroller: Scroller = new Scroller()
  initialIndex: number = 0;
  isLandscape: boolean = false; // Whether it is in full-screen playback state
  isViewed: boolean = false;
  title: string = '';
  playListOrigin: Array<CartoonListItem> = []
  playList: BaseDatasource<CartoonListItem> = new BaseDatasource();
  httpCancel: HttpCancel = new HttpCancel();
  /**
   * 弹出框类型
   */
  dialogMode: CartoonViewerDialogMode = CartoonViewerDialogMode.setting

  public updateMatrix(): void {
    this.matrix = matrix4.identity()
      .scale({ x: this.curScale, y: this.curScale })
      .translate({ x: vp2px(this.offsetX), y: vp2px(this.offsetY) });
  }

  async init(cartoonViewVO: CartoonViewVO) {
    this.httpCancel.init();
    this.playListInitIndex = 0;
    // WindowUtils.startCustomWindowBrightness()
    WindowUtils.hideStatus()
    if (cartoonViewVO.title) {
      this.title = cartoonViewVO.title
    }
    this.playListOrigin = []
    this.playList.setData([])
    if (cartoonViewVO.playList) {
      this.playListOrigin = cartoonViewVO.playList
      this.playList.setData(cartoonViewVO.playList)
    }
    this.cartoonId = cartoonViewVO.cartoonId
    this.data = await CartoonService.getInstance()
      .info(cartoonViewVO.cartoonId, { needInfo: false, needPreview: true, needRelation: false },
        { httpCancel: this.httpCancel })
    this.parentId = this.data.parentId
    this.title = this.data.title
    //父级漫画
    if (this.data.type === 2) {
      this.initParentCartoon()
      return;
    }


    this.pageData.setData(this.data.pageList!.map(v => {
      return _.assign(new CartoonPageShowVO(), v);
    }))
    this.pageTotal = this.data.pageList!.length


    if (cartoonViewVO.pageId) {
      let index = this.data.pageList!.findIndex(v => v.id === cartoonViewVO.pageId)
      this.scroller.scrollToIndex(index, false)
      this.initialIndex = index;
    } else {
      let index = this.data.pageList!.findIndex(v => v.id ===
      this.data.lastViewPageId)
      logInfo(LogConstants.viewer, `index IS ${index}`)
      this.scroller.scrollToIndex(index, false)
      this.initialIndex = index;
    }

  }

  initParentCartoon() {
    let now: CartoonListItem;
    if (this.playListOrigin.length <= 0) {
      now = {
        title: this.data.title,
        cartoonId: this.data.id,
        type: 2
      }
      this.playListOrigin.push(now)
    } else {
      let index = this.playListOrigin.findIndex((v: CartoonListItem) => {
        return v.cartoonId === this.data.id;
      })
      this.playListOrigin[index].type = 2
      now = this.playListOrigin[index]
    }

    now.episodeList = this.data.episodeList.map(v => {
      let episode: CartoonListItem = {
        title: v.title,
        cartoonId: v.id
      }
      return episode;
    })

    //直接启动子漫画
    let targetCartoonId: number;
    let title: string;
    if (this.data.lastViewPageId) {
      //这时候是子漫画id
      targetCartoonId = this.data.lastViewPageId;

      title = this.data.episodeList.find(v => v.id === targetCartoonId)!.name
    } else {
      targetCartoonId = this.data.episodeList[0].id
      title = this.data.episodeList[0].name
    }
    this.init({
      title: title,
      cartoonId: targetCartoonId,
      playList: this.playListOrigin
    })
  }

  /**
   * 初始化播放器
   * @param width
   * @param height
   */
  initPlayerSizeAndStart() {
    this.screenWidth = px2vp(display.getDefaultDisplaySync().width);
    this.screenHeight = px2vp(display.getDefaultDisplaySync().height);
  }


  /**
   * 获取具体的高度
   * @param item
   * @returns
   */
  getHeight(item: CartoonPageShowVO): Length {
    if (!item.height || !item.width) {
      return 300;
    }
    return this.screenWidth * (item.height / item.width)
  }

  toggleOperateBox() {
    this.showControl = !this.showControl
    if (this.showControl) {
      WindowUtils.showStatus()
      // hidebug.getAppNativeMemInfoAsync().then((nativeMemInfo: hidebug.NativeMemInfo)=>{
      //   logInfo(LogConstants.viewer,`pss: ${nativeMemInfo.pss}, vss: ${nativeMemInfo.vss}, rss: ${nativeMemInfo.rss}, ` +
      //     `sharedDirty: ${nativeMemInfo.sharedDirty}, privateDirty: ${nativeMemInfo.privateDirty}, ` +
      //     `sharedClean: ${nativeMemInfo.sharedClean}, privateClean: ${nativeMemInfo.privateClean}`)
      // });

    } else {
      WindowUtils.hideStatus()
    }
  }

  view(index: number) {
    this.nowIndex = index;
    ClickUtil.debounce(async () => {
      UserEntityService.getInstance().viewing({
        libraryId: this.data.libraryId,
        entityId: this.cartoonId,
        viewPoint: this.pageData.data[index].id
      }, { httpCancel: this.httpCancel })
    }, 2000, "viewing")

  }

  destroy() {
    this.httpCancel.cancel()
    WindowUtils.showStatus()
    // WindowUtils.stopCustomWindowBrightness()
  }

  viewed() {
    if (!this.isViewed) {
      this.isViewed = true;
      UserEntityService.getInstance().viewed("cartoon", this.cartoonId, { httpCancel: this.httpCancel })
    }
  }


  seek(index: number) {

    ClickUtil.debounce(async () => {
      this.scroller.scrollToIndex(index, false)
      this.nowIndex = index;
    }, 200, "seek")

  }
}

