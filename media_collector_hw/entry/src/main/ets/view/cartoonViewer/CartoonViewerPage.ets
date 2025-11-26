import { HMRouter, HMRouterMgr } from '@hadss/hmrouter';
import { LogUtil, MD5 } from '@pura/harmony-utils';
import { PageConstant } from '../../constant/PageConstant';
import { common } from '@kit.AbilityKit';
import { window } from '@kit.ArkUI';
import { BusinessError } from '@kit.BasicServicesKit';
import { CartoonViewerDialogMode, CartoonViewerViewModel } from '../../viewmodel/CartoonViewerViewModel';
import { CartoonPageShowVO } from '../../model/CartoonData';
import { ResourceService } from '../../service/ResourceService';
import { CoverImage } from '../../components/CoverImage';
import { image } from '@kit.ImageKit';
import { WindowUtils } from '../../utils/WindowUtils';
import { CustomSheetDialogPopupBuilder, CustomSheetDialogViewModel } from '../../components/dialog/CustomSheetDialog';
import { ShareUtils } from '../../utils/ShareUtils';
import { FileUtils } from '../../utils/FileUtils';
import { CustomDrawerDialogParam, DrawerDirection } from '../../utils/dialog/Drawer';
import { DialogUtils } from '../../utils/DialogUtils';
import { SheetDialogParam } from '../../utils/dialog/Sheet';
import { logInfo } from '../../utils/LogUtils';
import { LogConstants } from '../../common/LogConstants';
import { AnimationHelper } from '@pura/harmony-dialog';


const context: Context = getContext(this);


export interface CartoonListItem {
  title: string;
  cartoonId: number;
  type?: number;
  episodeList?: Array<CartoonListItem>
}


export interface CartoonViewVO {
  title?: string;
  cartoonId: number;
  pageId?: number;
  playList?: Array<CartoonListItem>
}

@Component
@Preview
@HMRouter({ pageUrl: PageConstant.CartoonViewerPage, singleton: true })
export struct CartoonViewerPage {
  @StorageLink("cartoonViewer") cartoonViewerViewModel: CartoonViewerViewModel = new CartoonViewerViewModel();
  private windowClass = (context as common.UIAbilityContext).windowStage.getMainWindowSync();
  @StorageProp("deviceStatusHeight") statusHeight: number = 0;
  @StorageProp("deviceNavHeight") navHeight: number = 0;
  @State sheetDialogViewModel: CustomSheetDialogViewModel = new CustomSheetDialogViewModel()
  sheetDialog: CustomDialogController = new CustomDialogController({
    builder: CustomSheetDialogPopupBuilder({
      sheetDialogViewModel: this.sheetDialogViewModel,
      contentBuilder: () => {
        if (this.cartoonViewerViewModel.dialogMode === CartoonViewerDialogMode.setting) {
          this.settingBox()
        }
      }
    }),
    autoCancel: true,
    onWillDismiss: (dismissDialogAction: DismissDialogAction) => {
      this.sheetDialogViewModel.onWillDismiss(dismissDialogAction)
    },
    alignment: DialogAlignment.Bottom,
    // alignment: DialogAlignment.TopStart,
    offset: { dx: 0, dy: 0 },
    // offset: { dx: xOffset, dy: (event.target.area.globalPosition.y as number) + 30 },
    gridCount: 4,
    showInSubWindow: false,
    isModal: true,
    customStyle: true,
    cornerRadius: 0,
  })

  async aboutToAppear(): Promise<void> {
    logInfo(LogConstants.component, `init CartoonViewerPage`)
    let cartoonViewVO = HMRouterMgr.getCurrentParam() as CartoonViewVO
    this.cartoonViewerViewModel.init(cartoonViewVO)
    // this.cartoonViewerViewModel.videoWidth = data.width
    // this.cartoonViewerViewModel.videoHeight = data.height
    this.setOrientation(window.Orientation.AUTO_ROTATION_UNSPECIFIED)

    //窗口监听
    this.windowClass.on('windowSizeChange', (size) => {
      this.cartoonViewerViewModel.screenWidth = px2vp(size.width);
      this.cartoonViewerViewModel.screenHeight = px2vp(size.height);
      this.cartoonViewerViewModel.initPlayerSizeAndStart()
    });


  }

  aboutToDisappear(): void {
    this.setOrientation(window.Orientation.USER_ROTATION_PORTRAIT)
    this.cartoonViewerViewModel.destroy()

  }

  /**
   * 播放列表
   */
  @Builder
  playListBox() {
    List({ initialIndex: this.cartoonViewerViewModel.playListInitIndex, space: 10 }) {
      LazyForEach(this.cartoonViewerViewModel.playList, (item: CartoonListItem) => {
        if (item.type === 2 && item.cartoonId === this.cartoonViewerViewModel.parentId) {
          ListItemGroup({ header: this.cartoonGroup(item) }) {
            ForEach(item.episodeList, (item: CartoonListItem) => {
              this.playListItem(item)
            }, (item: CartoonListItem) => JSON.stringify(item))
          }

        } else {
          this.playListItem(item)
        }


      }, (item: CartoonListItem) => {
        return JSON.stringify(item)
      })


    }
    .sticky(StickyStyle.Header | StickyStyle.Footer)
    .onScrollIndex((start: number) => {
      this.cartoonViewerViewModel.playListInitIndex = start
    })
    .align(Alignment.TopStart)
    .padding(10)
    .constraintSize({
      maxWidth: "50%",
      minWidth: 100
    })
    .height("100%")
  }

  @Builder
  playListItem(item: CartoonListItem) {
    ListItem() {
      Text(item.title)
        .maxLines(1)
        .width("100%")
        .textAlign(TextAlign.Start)
        .textOverflow({ overflow: TextOverflow.Ellipsis })
        .wordBreak(WordBreak.BREAK_ALL)
        .textAlign(TextAlign.Start)
        .fontColor(item.cartoonId === this.cartoonViewerViewModel.cartoonId
          ? $r("app.color.point_color") :
          "#fff")
        .fontSize(14)
    }
    .onClick(() => {
      this.cartoonViewerViewModel.init({
        title: item.title,
        cartoonId: item.cartoonId,
        playList: this.cartoonViewerViewModel.playListOrigin
      })
    })
    .height(35)
    .width("100%")
    .padding(10)
    .backgroundColor($r("app.color.background_color1"))
    .alignSelf(ItemAlign.Center)
  }

  @Builder
  cartoonGroup(item: CartoonListItem) {
    Row() {
      Text(item.title)
        .maxLines(1)
        .width("100%")
        .textAlign(TextAlign.Start)
        .textOverflow({ overflow: TextOverflow.Ellipsis })
        .wordBreak(WordBreak.BREAK_ALL)
        .textAlign(TextAlign.Start)
        .fontColor($r("app.color.point_color"))
        .fontWeight("bold")
        .fontSize(14)
    }
    .height(35)
    .width("100%")
    .padding(10)
    .backgroundColor($r("app.color.background_color1"))
    .alignSelf(ItemAlign.Center)

  }

  @Builder
  settingBox() {
    Column({ space: 10 }) {
      Text("设置")
        .fontColor("#fff")
        .fontSize(14)
        .onClick(() => {
          this.sheetDialogViewModel.close(this.sheetDialog)
        })
      Row() {
        Text("亮度")
          .fontColor("#ff8f8f8f")
          .fontSize(14)

        Row({ space: 5 }) {
          Image($r("app.media.moon"))
            .fillColor("#ffacacac")
            .width(20)
            .height(20)
          Slider({
            style: SliderStyle.OutSet,
            value: 100,
            max: 100,
            min: 0
          })
            .blockSize({ width: 15, height: 15 })
            .blockBorderColor($r("app.color.point_color"))
            .blockBorderWidth(10)
            .trackColor($r("app.color.text_color_remark"))
            .selectedColor($r("app.color.slide_color"))

            .width("50%")
            .onChange(v => {
              WindowUtils.setWindowBrightness(v / 100)
            })
          Image($r("app.media.sun"))
            .fillColor("#ffffffff")
            .width(20)
            .height(20)
        }

      }
      .width("100%")
      .justifyContent(FlexAlign.SpaceBetween)
    }
    .padding({ bottom: this.navHeight })
  }

  setOrientation(orientation: number) {
    this.windowClass.setPreferredOrientation(orientation).then(() => {
      LogUtil.info('setWindowOrientation: ' + orientation + ' Succeeded.');
    }).catch((err: BusinessError) => {
      LogUtil.info('setWindowOrientation: ' + orientation + ' Failed. Cause: ' + JSON.stringify(err));
    });
  }

  @Builder
  operateBox() {
    Column() {
      //顶部区域
      Row({ space: 5 }) {
        Image($r("app.media.back"))
          .width(20)
          .height(20)
          .fillColor($r("app.color.point_color"))
          .onClick(() => {
            HMRouterMgr.pop()
          })
        Text(this.cartoonViewerViewModel.title)
          .fontColor("#fff")

      }
      .padding({
        top: this.statusHeight,
        left: 10,
        bottom: 5,
        right: 10
      })
      .width('100%')
      .height(40 + this.statusHeight)
      .backgroundColor("#bf161616")
      // .transition(TransitionEffect.SLIDE.animation({duration: 2000, curve: Curve.Ease }))
      // .transition(TransitionEffect.OPACITY.animation({ duration: 2000, curve: Curve.Ease }).combine(
      //   TransitionEffect.rotate({ z: 1, angle: 180 })))
      .transition(AnimationHelper.transitionInUp(300))

      //中间区域
      Row() {

      }
      .layoutWeight(1)
      .width('100%')
      .onClick(() => {
        this.cartoonViewerViewModel.toggleOperateBox()
      })

      //底部区域
      Row() {
        Column({ space: 10 }) {
          if (this.cartoonViewerViewModel.pageTotal > 0) {
            Row() {
              Image($r("app.media.pre"))
                .fillColor("#ffacacac")
                .width(20)
                .height(20)

              Slider({
                style: SliderStyle.OutSet,
                value: $$this.cartoonViewerViewModel.nowIndex,
                max: this.cartoonViewerViewModel.pageTotal - 1,
                step: 1,
                min: 0
              })
                .blockSize({ width: 15, height: 15 })
                .blockBorderColor($r("app.color.point_color"))
                .blockBorderWidth(10)
                .trackColor($r("app.color.text_color_remark"))
                .selectedColor($r("app.color.slide_color"))

                .width("80%")
                .onChange(v => {

                  this.cartoonViewerViewModel.seek(v)
                })
              Image($r("app.media.next"))
                .fillColor("#ffacacac")
                .width(20)
                .height(20)
            }
            .width("100%")
            .justifyContent(FlexAlign.SpaceAround)
          }

          Row() {
            Image($r("app.media.setting"))
              .fillColor("#fff")
              .width(25)
              .height(25)
              .onClick(() => {
                this.cartoonViewerViewModel.dialogMode = CartoonViewerDialogMode.setting
                this.sheetDialogViewModel.open(this.sheetDialog)


              })

            Text(`${this.cartoonViewerViewModel.nowIndex}/${this.cartoonViewerViewModel.pageTotal}`)
              .fontSize(12)
              .fontColor("#fff")

            Image($r("app.media.cartoons"))
              .fillColor("#fff")
              .width(25)
              .height(25)
              .onClick(() => {
                if (this.cartoonViewerViewModel.playListOrigin.length <= 0) {
                  return;
                }
                let param = new CustomDrawerDialogParam()
                param.direction = DrawerDirection.rightToLeft
                DialogUtils.openCustomDrawerDialog(this.getUIContext(), () => {
                  this.playListBox()
                }, param)
              })
              .visibility(this.cartoonViewerViewModel.playListOrigin.length > 0 ? Visibility.Visible :
              Visibility.Hidden)


          }
          .width("100%")
          .justifyContent(FlexAlign.SpaceAround)

        }
      }
      .width('100%')
      .height(80 + this.navHeight)
      .padding({
        bottom: this.navHeight,
        left: 5,
        right: 5,
        top: 5
      })
      .transition(AnimationHelper.transitionInDown(300))
      // .backgroundColor("#8093b1ff")

      .backgroundColor("#bf161616")
    }
    .justifyContent(FlexAlign.SpaceBetween)
    .width('100%')
    .height("100%")
    .transition(TransitionEffect.OPACITY.animation({ duration: 300, curve: Curve.Ease }))
  }

  @Builder
  infoBox() {
    Column() {
      Text(`屏幕宽度:${this.cartoonViewerViewModel.screenWidth}`)
        .fontColor("#ffffff")
      Text(`屏幕高度:${this.cartoonViewerViewModel.screenHeight}`)
        .fontColor("#ffffff")


      Text(`页面宽度:${this.cartoonViewerViewModel.videoWidth}`)
        .fontColor("#ffffff")
      Text(`页面高度:${this.cartoonViewerViewModel.videoHeight}`)
        .fontColor("#ffffff")

      Text(`当前进度:${this.cartoonViewerViewModel.progress}`)
        .fontColor("#ffffff")
      Text(`即将seek:${this.cartoonViewerViewModel.willSeekProgress}`)
        .fontColor("#ffffff")
    }
    .alignItems(HorizontalAlign.Start)
    .width('100%')
    .height("100%")
    .hitTestBehavior(HitTestMode.None)
  }

  @Builder
  viewerBox() {
    List({ scroller: this.cartoonViewerViewModel.scroller, initialIndex: this.cartoonViewerViewModel.initialIndex }) {
      LazyForEach(this.cartoonViewerViewModel.pageData, (item: CartoonPageShowVO, index: number) => {
        ListItem() {
          CoverImage({
            customDraggable: false,
            imageUrl: ResourceService.getInstance()
              .getCartoonPageUrl({ id: item.cartoonId, uuid: item.uuid, width: 1080 }),
            onGetImage(pixelMap: PixelMap) {
              if (!item.width || !item.height) {
                pixelMap.getImageInfo().then((imageInfo: image.ImageInfo) => {
                  LogUtil.info("重新指定宽高")
                  let itemTemp = item
                  itemTemp.width = imageInfo.size.width
                  itemTemp.height = imageInfo.size.height
                })

              }
            },

          })
            .onClick(() => {
              this.cartoonViewerViewModel.toggleOperateBox()
            })
            .height("100%")
            .width("100%")
        }
        .gesture(GestureGroup(GestureMode.Exclusive,
          LongPressGesture({ repeat: false }).onAction(() => {
            LogUtil.info(`LongPressGesture`)
            let param = new SheetDialogParam([{
              name: "分享", handler: async (operate) => {
                operate.close();
                let downloadUrl = ResourceService.getInstance()
                  .getCartoonPageDownloadUrl({
                    id: this.cartoonViewerViewModel.pageData.data[index].id
                  })
                logInfo(LogConstants.component, `下载原图并分享:${downloadUrl}`)
                //下载原图
                let data = await ResourceService.getInstance()
                  .getResource(downloadUrl, { httpCancel: this.cartoonViewerViewModel.httpCancel })
                //保存临时位置
                let uri = await FileUtils.saveTempFile(getContext(this), MD5.digestSync(downloadUrl) + ".jpg", data)
                //分享
                ShareUtils.shareImage(getContext(this), uri)
              }
            }]);
            DialogUtils.openSheetDialog(this.getUIContext(), param)
          })
          ,
          PinchGesture({ fingers: 2 })
            .onActionStart((event: GestureEvent) => {
              // 图片本次缩放前展示大小
              const displayWidth = this.cartoonViewerViewModel.screenWidth * this.cartoonViewerViewModel.curScale;
              const displayHeight = this.cartoonViewerViewModel.screenHeight * this.cartoonViewerViewModel.curScale;
              // 图片本次缩放前左上角顶点
              const left =
                (this.cartoonViewerViewModel.screenWidth - displayWidth) / 2 + this.cartoonViewerViewModel.offsetX;
              const top =
                (this.cartoonViewerViewModel.screenHeight - displayHeight) / 2 + this.cartoonViewerViewModel.offsetY;
              // 本次缩放前手指终点相对图片左上角顶点尺寸占图片展示尺寸的百分比
              this.cartoonViewerViewModel.pntX = (event.pinchCenterX - left) / displayWidth;
              this.cartoonViewerViewModel.pntY = (event.pinchCenterY - top) / displayHeight;
              // 图片本次缩放前的缩放比例
              this.cartoonViewerViewModel.preScale = this.cartoonViewerViewModel.curScale;


              logInfo(LogConstants.component, `pinchGesture start ${JSON.stringify(event)}`)

            })
            .onActionUpdate((event: GestureEvent) => {
              // 目标缩放比
              this.cartoonViewerViewModel.curScale = this.cartoonViewerViewModel.preScale * event.scale;
              let targetDisplayWidth = this.cartoonViewerViewModel.screenWidth * this.cartoonViewerViewModel.curScale;
              let targetDisplayHeight = this.cartoonViewerViewModel.screenHeight * this.cartoonViewerViewModel.curScale;
              // 本次缩放前手指中点在本次缩放后的坐标
              const pointX = (this.cartoonViewerViewModel.screenWidth - targetDisplayWidth) / 2 +
                targetDisplayWidth * this.cartoonViewerViewModel.pntX;
              const pointY = (this.cartoonViewerViewModel.screenHeight - targetDisplayHeight) / 2 +
                targetDisplayHeight * this.cartoonViewerViewModel.pntY;
              // 将pointX、pointY移动到缩放后的手指中点，需要移动的距离
              this.cartoonViewerViewModel.offsetX = event.pinchCenterX - pointX;
              this.cartoonViewerViewModel.offsetY = event.pinchCenterY - pointY;
              this.cartoonViewerViewModel.updateMatrix();

              logInfo(LogConstants.component, `pinchGesture update ${JSON.stringify(event)}`)

            })
            .onActionEnd((event: GestureEvent) => {
              if (this.cartoonViewerViewModel.curScale < 1 || this.cartoonViewerViewModel.curScale > 30) {
                this.cartoonViewerViewModel.curScale = 1;
                this.cartoonViewerViewModel.offsetX = 0;
                this.cartoonViewerViewModel.offsetY = 0;
                this.cartoonViewerViewModel.updateMatrix();
              }
              logInfo(LogConstants.component, `pinchGesture end ${JSON.stringify(event)}`)

            })
        ))
        .width("100%")
        .height(this.cartoonViewerViewModel.getHeight(item))
      }, (item: CartoonPageShowVO) => {
        return item.id.toString()
      })
    }
    .onScrollIndex((start: number, end, center) => {
      this.cartoonViewerViewModel.view(start)
      if (end >= this.cartoonViewerViewModel.pageTotal - 1) {
        this.cartoonViewerViewModel.viewed()
      }

    })
    .transform(this.cartoonViewerViewModel.matrix)
    .height("100%")
    .width("100%")

  }

  build() {
    Stack() {
      this.viewerBox()
      // this.operateBox();

      if (this.cartoonViewerViewModel.showControl) {
        this.operateBox();
        // Column(){
        //   Image($r("app.media.toTop"))
        //     .height(100)
        //     .width(100)
        //     .transition(TransitionEffect.OPACITY.animation({ duration: 2000, curve: Curve.Ease }).combine(
        //       TransitionEffect.rotate({ z: 1, angle: 180 })))
        // }

      }
      // this.infoBox();
    }
    // .backgroundColor("#ff0000")
    .backgroundColor($r("app.color.background_color3"))
    .height("100%")
    .width("100%")

  }
}