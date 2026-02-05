import { HMRouter, HMRouterMgr } from '@hadss/hmrouter';

import { PageConstant } from '../../constant/PageConstant';
import { common } from '@kit.AbilityKit';
import { display } from '@kit.ArkUI';
import { VideoPlayerViewModel } from '../../viewmodel/VideoPlayerViewModel';

import { LogConstants } from '../../common/LogConstants';
import { logDebug, logInfo } from '../../utils/LogUtils';
import { secondToTime } from '../../utils/TimeUtils';
import { CommonConstants } from '../../common/CommonConstants';
import { CoverImage } from '../../components/CoverImage';
import { ResourceService } from '../../service/ResourceService';
import { DialogUtils } from '../../utils/DialogUtils';
import { CustomDrawerDialogParam, DrawerDirection } from '../../utils/dialog/Drawer';
import { CustomDialogParam } from '../../utils/dialog/CustomDialog';
import { MovieFileShowVO, MovieFileSubtitleVO } from '../../model/MovieData';
import { byteAmountToPretty } from '../../utils/FileUtils';
import { ConfirmDialogParam } from '../../utils/dialog/Confirm';
import { MovieFileService } from '../../service/MovieFileService';
import { PlayerEvent } from '../../controller/PlayerBaseController';
import { AVCastPicker, AVCastPickerState, AVCastPickerStyle } from '@kit.AVSessionKit';
import VideoSessionController from '../../controller/VideoSessionController';
import { CustomSelect, CustomSelectValue } from '../../components/CustomSelect';

const context: Context = getContext(this);

export interface PlayListItem {
  title: string;
  movieFileId: number;
  posterUrl: string;
}

export interface PlayerParam {
  title?: string;
  posterUrl: string;
  movieFileId: number;
  isDownloadTaskFile?: boolean;
  time?: number;
  playList?: Array<PlayListItem>
}

@Component
@Preview
@HMRouter({ pageUrl: PageConstant.VideoPlayerPage, singleton: true })
export struct VideoPlayerPage {
  @State isVideoLock: boolean = false;
  @State previewUri: string = 'common/videoIcon.png'
  @StorageProp("deviceStatusHeight") statusHeight: number = 0;
  @StorageProp("deviceNavHeight") navHeight: number = 0;
  @State curRate: PlaybackSpeed = PlaybackSpeed.Speed_Forward_1_00_X
  @StorageLink("videoPlayer") videoPlayerViewModel: VideoPlayerViewModel = new VideoPlayerViewModel();
  listenStateHandle = async (status: PlayerEvent, extra?: Object | number) => {
    // logInfo(LogConstants.player, `playerPage listenStateHandle: ${status}`)
    switch (status) {

      case 'completed':
        this.videoPlayerViewModel.playing = false;
        if (this.videoPlayerViewModel.nextBtnStatus === 1) {
          let param = new CustomDialogParam()
          param.onClose = () => {
            logInfo(LogConstants.player, `this.videoPlayerViewModel.stopNextCountDown()`)
            this.videoPlayerViewModel.stopNextCountDown();
          }
          this.videoPlayerViewModel.startCompleteCountDown()
          this.videoPlayerViewModel.nextDialogController =
            DialogUtils.openCustomDialog(this.getUIContext(), () => {
              this.completeWaitBox()
            }, param)
        }

        break;
      default:
        this.videoPlayerViewModel.handlePlayerEvent(status, extra)
        break;
    }
  }
  // @StorageLink("videoPlayer") videoPlayerViewModel: VideoPlayerViewModel = new VideoPlayerViewModel(1);
  private windowClass = (context as common.UIAbilityContext).windowStage.getMainWindowSync();

  async aboutToDisappear(): Promise<void> {
    await this.videoPlayerViewModel.destroy();
  }

  async aboutToAppear(): Promise<void> {
    let data = HMRouterMgr.getCurrentParam() as PlayerParam

    this.videoPlayerViewModel.init(data)
    this.videoPlayerViewModel.listenPlayerStateHandle = this.listenStateHandle
    // 窗口监听
    this.windowClass.on('windowSizeChange', (size) => {
      this.videoPlayerViewModel.initPlayerSize()
    });
  }

  /**
   * 隐藏loading
   */
  hideLoadIng() {

  }

  startPlayOrResumePlay() {

  }

  stop() {
    this.videoPlayerViewModel.stop();

  }

  isExpandedOrHalfFolded(): boolean {
    return display.getFoldStatus() === display.FoldStatus.FOLD_STATUS_EXPANDED ||
      display.getFoldStatus() == display.FoldStatus.FOLD_STATUS_HALF_FOLDED
  }

  @Builder
  operateBox() {
    Column() {
      //顶部区域
      Row({ space: 10 }) {

        if (!this.videoPlayerViewModel.isSeek && !this.videoPlayerViewModel.lock) {
          Column() {
            Image($r("app.media.back"))
              .height(CommonConstants.header_icon_width)
              .width(CommonConstants.header_icon_width)
              .fillColor($r("app.color.point_color"))
          }
          .justifyContent(FlexAlign.Start)
          .height(CommonConstants.header_height)
          .width(CommonConstants.header_height)
          .onClick(() => {
            HMRouterMgr.pop()
          })

          Text(this.videoPlayerViewModel.title)
            .fontColor("#fff")
            .fontSize(14)
            .maxLines(1)
            .layoutWeight(1)

          // Blank()
          //   .layoutWeight(1)
          Column() {
            Stack() {
              AVCastPicker({
                normalColor: Color.Red,
                pickerStyle: AVCastPickerStyle.STYLE_PANEL,
                sessionType: 'video',
                onStateChange: ((state: AVCastPickerState) => {
                  this.videoPlayerViewModel.avCastStateChange(state);
                })
              })
                .height(CommonConstants.header_icon_width)
                .width(CommonConstants.header_icon_width)
                .border({ width: 1, color: Color.Red })

              Image($r("app.media.avcast"))
                .height(CommonConstants.header_icon_width)
                .width(CommonConstants.header_icon_width)
                .fillColor($r("app.color.point_color"))
                .hitTestBehavior(HitTestMode.None)
            }

          }
          .justifyContent(FlexAlign.Start)
          .height(CommonConstants.header_height)
          .width(CommonConstants.header_height)
          .onClick(() => {
            //显示投播

          })

        }
      }
      .alignItems(VerticalAlign.Top)
      .width('100%')
      .height(CommonConstants.header_height)

      //中间区域
      Stack() {
        Row() {
          Image(this.videoPlayerViewModel.lock ? $r("app.media.lock") : $r("app.media.unlock"))
            .fillColor($r("app.color.point_color"))
            .width(30)
            .height(30)
            .expandSafeArea([SafeAreaType.CUTOUT])

            .onClick(() => {
              this.videoPlayerViewModel.toggleLock()
            })
          Blank()
        }
        .expandSafeArea([SafeAreaType.CUTOUT])
        .width("100%")
        .height("100%")

        Stack() {
          if (!this.videoPlayerViewModel.lock
            && !this.videoPlayerViewModel.isDownloadTaskFile) {
            this.createPreviewBtn();
          }
        }
        .alignContent(Alignment.BottomEnd)
        .width("100%")
        .height("100%")
        .hitTestBehavior(HitTestMode.None)

      }
      .expandSafeArea([SafeAreaType.CUTOUT])
      .padding(15)
      .layoutWeight(1)
      .width('100%') // .backgroundColor("#80acfa90")
      .hitTestBehavior(HitTestMode.None)


      //底部区域
      Row() {
        if (!this.videoPlayerViewModel.lock) {
          this.bottomOperateBox()
        }
      }


      .width('100%')
      .height(70)

    }
    .justifyContent(FlexAlign.SpaceBetween)
    .width('100%')
    .height("100%")
    .hitTestBehavior(HitTestMode.None)
    .padding({ top: this.statusHeight, bottom: this.navHeight })

  }

  @Builder
  createPreviewBtn() {
    Stack() {
      Stack() {
        Row()
          .width(5)
          .height(5)
          .borderRadius("50%")
          .backgroundColor($r("app.color.background_color1"))
      }
      .width(15)
      .height(15)
      .borderRadius("50%")

      .backgroundColor($r("app.color.point_color"))

    }
    // .backgroundColor("#ff0")
    .width(30)
    .height(30)
    .onClick(() => {
      this.videoPlayerViewModel.pause()
      let param: ConfirmDialogParam = {
        title: '是否创建预览',
        onConfirm: async (): Promise<void> => {
          await MovieFileService.getInstance().createPreview({
            movieFileId: this.videoPlayerViewModel.movieFileId,
            time: this.videoPlayerViewModel.currentTime / 1000,
            duration: 10
          }, { httpCancel: this.videoPlayerViewModel.httpCancel })
          this.videoPlayerViewModel.resume()
        },
        onCancel: (): void => {
          this.videoPlayerViewModel.resume()
        }
      }
      DialogUtils.openConfirmDialog(this.getUIContext(), param)
    })
  }

  @Builder
  bottomOperateBox() {
    Column() {
      //进度条
      Stack() {
        Stack() {
          Row()
            .width(this.videoPlayerViewModel.isSeek ? (this.videoPlayerViewModel.willSeekProgress + "%") :
              (this.videoPlayerViewModel.progress + "%"))// .animation({duration:100})
            .height(3)
            .backgroundColor($r("app.color.point_color"))
        }
        .alignContent(Alignment.TopStart)
        .height(3)
        .width("100%")
        .backgroundColor("#fff")
      }
      .padding({ top: 5, bottom: 5 })
      .width("100%")
      .backgroundColor("#00ffffff")
      .alignContent(Alignment.Center)
      .height(13)
      .gesture(
        GestureGroup(
          GestureMode.Exclusive,
          TapGesture({ count: 1 }).onAction((event: GestureEvent) => {
            // logInfo(LogConstants.player, `event is ${JSON.stringify(event)}`)
            let windowWidth = AppStorage.get("windowWidth") as number

            this.videoPlayerViewModel.willSeekPercentage(event.fingerList[0].globalX / windowWidth)
          }),
          PanGesture({ direction: PanDirection.Horizontal })
            .onActionStart((event: GestureEvent | undefined) => {
              if (this.videoPlayerViewModel.lock) {
                return;
              }
              // console.info('Pan start');
              this.videoPlayerViewModel.startSeek()
            })// 当触发拖动手势时，根据回调函数修改组件的布局位置信息
            .onActionUpdate((event: GestureEvent | undefined) => {
              if (this.videoPlayerViewModel.lock) {
                return;
              }
              if (event) {
                // this.offsetX = this.positionX + event.offsetX;
                // this.offsetY = this.positionY + event.offsetY;
                logDebug(LogConstants.player, " Horizontal event.offsetX" + event.offsetX)
                this.videoPlayerViewModel.willSeek(event.offsetX, 1)
              }
            })
            .onActionEnd(() => {
              if (this.videoPlayerViewModel.lock) {
                return;
              }
              this.videoPlayerViewModel.endSeek()
            }),
        )
      )

      if (!this.videoPlayerViewModel.isSeek) {


        RelativeContainer() {
          Row({ space: 5 }) {
            Text(secondToTime(this.videoPlayerViewModel.isSeek ? this.videoPlayerViewModel.willSeekTime / 1000 :
              this.videoPlayerViewModel.currentTime / 1000))
              .fontColor("#fff")
              .fontSize(12)
            Text("/")
              .fontColor("#fff")
              .fontSize(12)
            Text(secondToTime(this.videoPlayerViewModel.duration / 1000))
              .fontColor("#fff")
              .fontSize(12)


          }
          .alignItems(VerticalAlign.Center)
          .alignRules(
            {
              left: { anchor: "__container__", align: HorizontalAlign.Start },
              center: { anchor: "__container__", align: VerticalAlign.Center },
            })

          Row({ space: 10 }) {
            Column() {
              Image($r("app.media.pre"))
                .fillColor(this.videoPlayerViewModel.preBtnStatus === 1 ? "#fff" : "#ff4c4c4c")
                .fillColor("#fff").width(20).height(20)
            }
            .visibility(this.videoPlayerViewModel.preBtnStatus === 0 ? Visibility.None : Visibility.Visible)
            .alignSelf(ItemAlign.Center)
            .align(Alignment.Center)
            .alignItems(HorizontalAlign.Center)
            .height(40)
            .width(40)
            .padding(10)
            .onClick(() => {
              this.videoPlayerViewModel.playPrevious()

            })

            Stack() {
              if (this.videoPlayerViewModel.playing) {
                Image($r("app.media.download_pause")).fillColor("#fff")
                  .width(20)
                  .height(20)
              } else {
                Image($r("app.media.play_icon_mid"))
                  .fillColor("#fff").width(20).height(20)
              }
            }
            .onClick(() => {
              this.videoPlayerViewModel.togglePause()
            })
            .alignContent(Alignment.Center)
            .alignSelf(ItemAlign.Center)
            .align(Alignment.Center)
            .borderRadius(50)
            .clip(true)
            .backgroundColor($r("app.color.point_color"))
            .height(40)
            .width(40)

            Column() {
              Image($r("app.media.next"))
                .fillColor(this.videoPlayerViewModel.nextBtnStatus === 1 ? "#fff" : "#ff4c4c4c")
                .width(20)
                .height(20)
            }
            .visibility(this.videoPlayerViewModel.nextBtnStatus === 0 ? Visibility.None : Visibility.Visible)
            .alignSelf(ItemAlign.Center)
            .align(Alignment.Center)
            .alignItems(HorizontalAlign.Center)
            .padding(10)
            .height(40)
            .width(40)
            .onClick(() => {
              this.videoPlayerViewModel.playNext()
            })

          }.alignRules(
            {
              center: { anchor: "__container__", align: VerticalAlign.Center },
              middle: { anchor: "__container__", align: HorizontalAlign.Center },
            })

          Row({ space: 10 }) {
            if (this.videoPlayerViewModel.videoEngineType !== -1) {
              if (this.videoPlayerViewModel.subtitleList.totalCount() > 0) {
                Row() {
                  Text("字幕")
                    .fontColor("#fff")
                    .fontSize(14)
                }
                .alignItems(VerticalAlign.Center)
                .height(40)
                .onClick(() => {
                  let param = new CustomDialogParam()
                  // param.direction = DrawerDirection.rightToLeft
                  this.videoPlayerViewModel.subtitleDialogController =
                    DialogUtils.openCustomDialog(this.getUIContext(), () => {
                      this.subtitleList()
                    }, param)
                })

              }
            }
            if (this.videoPlayerViewModel.versionMovieFileLength > 1) {
              Row() {
                Text("版本")
                  .fontColor("#fff")
                  .fontSize(14)
              }
              .alignItems(VerticalAlign.Center)
              .height(40)
              .onClick(() => {
                let param = new CustomDrawerDialogParam()
                param.direction = DrawerDirection.rightToLeft
                DialogUtils.openCustomDrawerDialog(this.getUIContext(), () => {
                  this.versionFileList()
                }, param)
              })
            }

            if (this.videoPlayerViewModel.playListOrigin && this.videoPlayerViewModel.playListOrigin.length > 0) {
              Row() {
                Text("选集")
                  .fontColor("#fff")
                  .fontSize(14)
              }
              .alignItems(VerticalAlign.Center)
              .height(40)
              .onClick(() => {
                let param = new CustomDrawerDialogParam()
                param.direction = DrawerDirection.rightToLeft
                DialogUtils.openCustomDrawerDialog(this.getUIContext(), () => {
                  this.playList()
                }, param)
              })
            }
            if (this.videoPlayerViewModel.videoEngineType !== -1) {
              Row() {
                Image($r("app.media.setting")).fillColor($r("app.color.point_color"))
                  .width(20)
                  .height(20)
              }
              .alignItems(VerticalAlign.Center)
              .height(40)
              .onClick(() => {
                // 显示设置
                let param = new CustomDialogParam()
                // param.direction = DrawerDirection.rightToLeft
                this.videoPlayerViewModel.settingDialogController =
                  DialogUtils.openCustomDialog(this.getUIContext(), () => {
                    this.settingBox()
                  }, param)

              })
            }
          }
          .alignRules(
            {
              center: { anchor: "__container__", align: VerticalAlign.Center },
              right: { anchor: "__container__", align: HorizontalAlign.End },
            })

        }
        .padding(10)
        .width('100%')
      }
    }
    .width('100%')
    .height(70)
    .alignSelf(ItemAlign.Start)
  }

  @Builder
  versionFileList() {
    List({ initialIndex: this.videoPlayerViewModel.versionListInitIndex, space: 10 }) {
      LazyForEach(this.videoPlayerViewModel.versionMovieFileList, (item: MovieFileShowVO) => {
        ListItem() {
          GridRow({
            columns: 12,
            gutter: { x: 5, y: 10 },
            breakpoints: {
              value: ["400vp", "600vp", "800vp"],
              reference: BreakpointsReference.WindowSize
            },
            direction: GridRowDirection.Row
          }) {
            GridCol({
              span: {
                xs: 12,
                sm: 12,
                md: 12,
                lg: 12
              },
              offset: 0,
              order: 0
            }) {
              Text(item.fileName)
                .maxLines(1)
                .width("100%")
                .textAlign(TextAlign.Start)
                .textOverflow({ overflow: TextOverflow.Ellipsis })
                .wordBreak(WordBreak.BREAK_ALL)
                .textAlign(TextAlign.Start)
                .fontColor((item.id === this.videoPlayerViewModel.movieFileId) ? $r("app.color.point_color") :
                  "#fff")
                .fontSize(14)
            }

            GridCol({
              span: {
                xs: 12,
                sm: 12,
                md: 4,
                lg: 4
              },
              offset: 0,
              order: 0
            }) {
              Row({ space: 5 }) {
                Text("分辨率：")
                  .maxLines(1)
                  .textAlign(TextAlign.Start)
                  .textOverflow({ overflow: TextOverflow.Ellipsis })
                  .wordBreak(WordBreak.BREAK_ALL)
                  .textAlign(TextAlign.Start)
                  .fontColor((item.id === this.videoPlayerViewModel.movieFileId) ? $r("app.color.point_color") :
                    "#fff")
                  .fontSize(12)
                Text(item.resolution)
                  .maxLines(1)
                  .textAlign(TextAlign.Start)
                  .textOverflow({ overflow: TextOverflow.Ellipsis })
                  .wordBreak(WordBreak.BREAK_ALL)
                  .textAlign(TextAlign.Start)
                  .fontColor((item.id === this.videoPlayerViewModel.movieFileId) ? $r("app.color.point_color") :
                    "#fff")
                  .fontSize(12)
              }
              .width("100%")
              .justifyContent(FlexAlign.Start)

            }

            GridCol({
              span: {
                xs: 12,
                sm: 12,
                md: 4,
                lg: 4
              },
              offset: 0,
              order: 0
            }) {
              Row({ space: 5 }) {
                Text("文件大小：")
                  .maxLines(1)
                  .textAlign(TextAlign.Start)
                  .textOverflow({ overflow: TextOverflow.Ellipsis })
                  .wordBreak(WordBreak.BREAK_ALL)
                  .textAlign(TextAlign.Start)
                  .fontColor((item.id === this.videoPlayerViewModel.movieFileId) ? $r("app.color.point_color") :
                    "#fff")
                  .fontSize(12)
                Text(byteAmountToPretty(item.fileSize))
                  .maxLines(1)
                  .textAlign(TextAlign.Start)
                  .textOverflow({ overflow: TextOverflow.Ellipsis })
                  .wordBreak(WordBreak.BREAK_ALL)
                  .textAlign(TextAlign.Start)
                  .fontColor((item.id === this.videoPlayerViewModel.movieFileId) ? $r("app.color.point_color") :
                    "#fff")
                  .fontSize(12)
              }.width("100%")
              .justifyContent(FlexAlign.Start)

            }

            GridCol({
              span: {
                xs: 6,
                sm: 6,
                md: 4,
                lg: 4
              },
              offset: 0,
              order: 0
            }) {
              Row({ space: 5 }) {
                Text("影片时长：")
                  .maxLines(1)
                  .textAlign(TextAlign.Start)
                  .textOverflow({ overflow: TextOverflow.Ellipsis })
                  .wordBreak(WordBreak.BREAK_ALL)
                  .textAlign(TextAlign.Start)
                  .fontColor((item.id === this.videoPlayerViewModel.movieFileId) ? $r("app.color.point_color") :
                    "#fff")
                  .fontSize(12)
                Text(secondToTime(item.runtime))
                  .maxLines(1)
                  .textAlign(TextAlign.Start)
                  .textOverflow({ overflow: TextOverflow.Ellipsis })
                  .wordBreak(WordBreak.BREAK_ALL)
                  .textAlign(TextAlign.Start)
                  .fontColor((item.id === this.videoPlayerViewModel.movieFileId) ? $r("app.color.point_color") :
                    "#fff")
                  .fontSize(12)
              }.width("100%")
              .justifyContent(FlexAlign.Start)

            }
          }

        }
        .onClick(() => {
          this.videoPlayerViewModel.init({
            title: this.videoPlayerViewModel.title,
            movieFileId: item.id,
            posterUrl: this.videoPlayerViewModel.posterUrl,
            playList: this.videoPlayerViewModel.playListOrigin
          })
        })
        .width("100%")
        .padding({
          bottom: 10,
          top: this.statusHeight,
          left: 10,
          right: 10
        })
        .backgroundColor($r("app.color.background_color1"))
        .alignSelf(ItemAlign.Center)
      }, (item: MovieFileShowVO) => {
        return JSON.stringify(item)
      })


    }
    .onScrollIndex((start: number) => {
      this.videoPlayerViewModel.versionListInitIndex = start
    })
    .align(Alignment.TopStart)
    .padding(10)
    .constraintSize({
      maxWidth: "50%",
      minWidth: 100
    })
    .height("100%")
  }

  /**
   * 播放列表
   */
  @Builder
  playList() {
    List({ initialIndex: this.videoPlayerViewModel.playListInitIndex, space: 10 }) {
      LazyForEach(this.videoPlayerViewModel.playList, (item: PlayListItem) => {
        ListItem() {
          Text(item.title)
            .maxLines(1)
            .width("100%")
            .textAlign(TextAlign.Start)
            .textOverflow({ overflow: TextOverflow.Ellipsis })
            .wordBreak(WordBreak.BREAK_ALL)
            .textAlign(TextAlign.Start)
            .fontColor((item.movieFileId === this.videoPlayerViewModel.movieFileId) ? $r("app.color.point_color") :
              "#fff")
            .fontSize(14)
        }
        .onClick(() => {
          this.videoPlayerViewModel.init({
            title: item.title,
            movieFileId: item.movieFileId,
            posterUrl: item.posterUrl,
            playList: this.videoPlayerViewModel.playListOrigin
          })
        })
        .height(35)
        .width("100%")
        .padding(10)
        .backgroundColor($r("app.color.background_color1"))
        .alignSelf(ItemAlign.Center)
      }, (item: PlayListItem) => {
        return JSON.stringify(item)
      })
    }
    .onScrollIndex((start: number) => {
      this.videoPlayerViewModel.playListInitIndex = start
    })
    .align(Alignment.TopStart)
    .padding({
      top: this.statusHeight,
      bottom: 10,
      left: 10,
      right: 10
    })
    .constraintSize({
      maxWidth: "50%",
      minWidth: 100
    })
    .height("100%")
  }

  /**
   *
   * 选择字幕弹出框
   */
  @Builder
  subtitleList() {
    List({ initialIndex: this.videoPlayerViewModel.playListInitIndex, space: 10 }) {
      LazyForEach(this.videoPlayerViewModel.subtitleList, (item: MovieFileSubtitleVO) => {
        ListItem() {
          Text(item.name)
            .maxLines(1)
            .width("100%")
            .textAlign(TextAlign.Start)
            .textOverflow({ overflow: TextOverflow.Ellipsis })
            .wordBreak(WordBreak.BREAK_ALL)
            .textAlign(TextAlign.Start)
            .fontColor((item.id === this.videoPlayerViewModel.subtitleId ? $r("app.color.point_color") :
              "#fff"))
            .fontSize(14)
        }
        .onClick(() => {
          this.videoPlayerViewModel.chooseSubtitle(item.id)
        })
        .height(35)
        .width("100%")
        .padding(10)
        .backgroundColor($r("app.color.background_color1"))
        .alignSelf(ItemAlign.Center)
      }, (item: PlayListItem) => {
        return JSON.stringify(item)
      })
    }
    .onScrollIndex((start: number) => {
      this.videoPlayerViewModel.playListInitIndex = start
    })
    .align(Alignment.TopStart)
    .padding(10)
    .constraintSize({
      maxWidth: "60%",
      minWidth: 100
    })
    .height("50%")
  }

  /**
   * 设置页面弹出框
   */
  @Builder
  settingBox() {
    Column({ space: 10 }) {
      Row() {
        Image($r("app.media.cebian"))
          .height(CommonConstants.header_icon_width)
          .width(CommonConstants.header_icon_width)
          .fillColor($r("app.color.point_color"))
          .visibility(Visibility.None)
        Text("设置")
          .fontColor("#ffffff")
          .fontSize(12)
          .textAlign(TextAlign.Center)
          .layoutWeight(1)
        Image($r("app.media.cebian"))
          .height(CommonConstants.header_icon_width)
          .width(CommonConstants.header_icon_width)
          .fillColor($r("app.color.point_color"))
          .onClick(() => {
            this.videoPlayerViewModel.settingDialogController?.close()
          })
      }.justifyContent(FlexAlign.SpaceBetween)

      Row({ space: 10 }) {
        Text("播放器引擎")
          .fontColor("#ffffff")
          .fontSize(12)
          .textAlign(TextAlign.Center)
          .width(60)

        Column() {
          CustomSelect({
            selectOption: this.videoPlayerViewModel.engineSelectList,
            selectBackgroundColor: $r("app.color.background_color3"),
            selectBorderRadius: 5,
            customerSelectValue: new CustomSelectValue(this.videoPlayerViewModel.videoEngineType === 3 ? 0 : 1),
            onSelect: (index: number) => {
              this.videoPlayerViewModel.changeVideoEngine(index)
            }
          })
        }.layoutWeight(1)
      }
    }
    .backgroundColor($r("app.color.background_color1"))
    .align(Alignment.TopStart)
    .padding(10)
    .constraintSize({
      maxWidth: "70%",
      minWidth: 100
    })
    .height("50%")
  }

  @Builder
  infoBox() {
    Column() {
      Text(`屏幕宽度:${this.videoPlayerViewModel.screenWidth}`)
        .fontColor("#ffffff").hitTestBehavior(HitTestMode.None)
      Text(`屏幕高度:${this.videoPlayerViewModel.screenHeight}`)
        .fontColor("#ffffff").hitTestBehavior(HitTestMode.None)
      Text(`组件宽度:${this.videoPlayerViewModel.xComponentWidth}`)
        .fontColor("#ffffff").hitTestBehavior(HitTestMode.None)
      Text(`组件高度:${this.videoPlayerViewModel.xComponentHeight}`)
        .fontColor("#ffffff").hitTestBehavior(HitTestMode.None)

      Text(`视频宽度:${this.videoPlayerViewModel.videoWidth}`)
        .fontColor("#ffffff").hitTestBehavior(HitTestMode.None)
      Text(`视频高度:${this.videoPlayerViewModel.videoHeight}`)
        .fontColor("#ffffff")
      Text(`视频长度:${secondToTime(this.videoPlayerViewModel.duration / 1000)}`)
        .fontColor("#ffffff").hitTestBehavior(HitTestMode.None)
      Text(`当前进度:${this.videoPlayerViewModel.progress}`)
        .fontColor("#ffffff").hitTestBehavior(HitTestMode.None)
      Text(`字幕bottomPadding:${this.videoPlayerViewModel.isLandscape ?
        ((this.videoPlayerViewModel.screenHeight - (this.videoPlayerViewModel.xComponentHeight as number)) / 2) +
          (this.videoPlayerViewModel.showControl ? 85 : 5)
        : ((this.videoPlayerViewModel.screenHeight - (this.videoPlayerViewModel.xComponentHeight as number)) / 2) + 5}`)
        .fontColor("#ffffff").hitTestBehavior(HitTestMode.None)
      // Text(`视频地址:${this.videoPlayerViewModel.url}`)
      //   .fontColor("#ffffff").hitTestBehavior(HitTestMode.None)
      Text(`当前时间:${secondToTime(this.videoPlayerViewModel.currentTime / 1000)}`)
        .fontColor("#ffffff").hitTestBehavior(HitTestMode.None)
      Text(`即将seek:${this.videoPlayerViewModel.willSeekProgress}`)
        .fontColor("#ffffff")
        .hitTestBehavior(HitTestMode.None)

      Text(`AvSession state:${VideoSessionController.connectionState}`)
        .fontColor("#ffffff")
        .hitTestBehavior(HitTestMode.None)
    }
    .hitTestBehavior(HitTestMode.None)
    .alignItems(HorizontalAlign.Start)
    .width('100%')
    .height("100%")
    .hitTestBehavior(HitTestMode.None)
    .padding({ top: this.statusHeight + 40, bottom: this.navHeight })
  }

  @Builder
  completeWaitBox() {
    Column({ space: 20 }) {
      Row({ space: 10 }) {
        Text("即将播放下一集")
          .fontColor("#fff")
          .fontSize(16)
          .textAlign(TextAlign.Start)

        Text(`${this.videoPlayerViewModel.nextRestSeconds}`)
          .fontColor("#ff9f9f9f")
          .fontSize(16)
          .layoutWeight(1)
          .textAlign(TextAlign.Start)
      }

      Row() {
        Text(`${this.videoPlayerViewModel.nextVideo?.title}`)
          .fontColor($r("app.color.point_color"))
          .fontSize(14)
          .layoutWeight(1)
          .textAlign(TextAlign.End)
      }
    }
    .constraintSize({
      maxWidth: "50%",
      minWidth: 10
    })
    .padding(20)
    .backgroundColor($r("app.color.background_color3"))
    .borderWidth(1)
    // .borderColor($r("app.color.point_color"))
    .backgroundColor($r("app.color.background_color1"))

  }

  @Builder
  videoBox() {

    RelativeContainer() {
      if (this.videoPlayerViewModel.videoEngineType === 1) { /*
        Video({
          controller: this.videoPlayerViewModel.videoController,
          src: this.videoPlayerViewModel.url
        })
          .width(this.videoPlayerViewModel.xComponentWidth)
          .height(this.videoPlayerViewModel.xComponentHeight)
          .autoPlay(true)
          .controls(false)
          .onUpdate((event) => {
            this.videoPlayerViewModel.progress = event.time / this.videoPlayerViewModel.duration * 100
            this.videoPlayerViewModel.time = event.time
          })
          .onStart(() => {
            this.videoPlayerViewModel.videoControllerPlaying = true

          })
          .onPause(() => {
            this.videoPlayerViewModel.videoControllerPlaying = false
          })
          .onFinish(() => {
            this.videoPlayerViewModel.videoControllerPlaying = false
          })
          .onPrepared((event) => {
            this.videoPlayerViewModel.duration = event.duration
            this.videoPlayerViewModel.initPlayerSize()
          })
          .onError(() => {
            logInfo(LogConstants.player, `播放器发生异常,${this.videoPlayerViewModel.url}`)
          })
          .alignRules(
            {
              middle: { anchor: "__container__", align: HorizontalAlign.Center },
              center: { anchor: "__container__", align: VerticalAlign.Center },
            })*/
      } else if (this.videoPlayerViewModel.videoEngineType === 2) {
        if (this.videoPlayerViewModel.xComponentWidth) {
          XComponent({
            id: 'xcomponentId',
            type: 'surface',
            libraryname: 'ijkplayer_napi'
          })
            .width(this.videoPlayerViewModel.xComponentWidth)
            .height(this.videoPlayerViewModel.xComponentHeight)// .width(614.4)
            .onLoad((context: object) => {
              logInfo(LogConstants.player, `initFfmpegPlayer=======================================`)
              this.videoPlayerViewModel.initVideoPlayer(context);


            })
            .onDestroy(() => {
            })
            .alignRules(
              {
                middle: { anchor: "__container__", align: HorizontalAlign.Center },
                center: { anchor: "__container__", align: VerticalAlign.Center },
              })
        }


      }
      //videoPlayer
      else if (this.videoPlayerViewModel.videoEngineType === 3) {
        XComponent({
          type: XComponentType.SURFACE,
          controller: this.videoPlayerViewModel.videoPlayerXComponentController,
        })
          .width(this.videoPlayerViewModel.xComponentWidth)
          .height(this.videoPlayerViewModel.xComponentHeight)
          // .width("100%")
          // .height("100%")
          .onLoad(() => {
            logInfo(LogConstants.player, `initAvPlayer=======================================`)
            logInfo(LogConstants.player, `xComponentWidth is ${this.videoPlayerViewModel.xComponentWidth}`)
            logInfo(LogConstants.player, `xComponentHeight is ${this.videoPlayerViewModel.xComponentHeight}`)
            this.videoPlayerViewModel.initVideoPlayer();
          })
          .onDestroy(() => {
          })
          .alignRules(
            {
              middle: { anchor: "__container__", align: HorizontalAlign.Center },
              center: { anchor: "__container__", align: VerticalAlign.Center },
            })
      }


    }
    .width("100%")
    .height("100%")
    .gesture(
      GestureGroup(
        GestureMode.Exclusive,
        TapGesture({ count: 2 }).onAction(() => {
          if (this.videoPlayerViewModel.lock) {
            return;
          }
          this.videoPlayerViewModel.togglePause()
        }),
        TapGesture({ count: 1 }).onAction(() => {
          this.videoPlayerViewModel.toggleOperateBox()
        }),
        LongPressGesture({ repeat: false })// 由于repeat设置为true，长按动作存在时会连续触发，触发间隔为duration（默认值500ms）
          .onAction((event: GestureEvent) => {
            if (this.videoPlayerViewModel.lock) {
              return;
            }
            this.videoPlayerViewModel.rate(3.0)
          })// 长按动作一结束触发
          .onActionEnd(() => {
            if (this.videoPlayerViewModel.lock) {
              return;
            }
            this.videoPlayerViewModel.rate(1.0)
          }),
        PanGesture({ direction: PanDirection.Horizontal })
          .onActionStart(() => {
            if (this.videoPlayerViewModel.lock) {
              return;
            }
            console.info('Pan start');
            this.videoPlayerViewModel.startSeek()
          })// 当触发拖动手势时，根据回调函数修改组件的布局位置信息
          .onActionUpdate((event: GestureEvent | undefined) => {
            if (this.videoPlayerViewModel.lock) {
              return;
            }
            if (event) {
              // this.offsetX = this.positionX + event.offsetX;
              // this.offsetY = this.positionY + event.offsetY;
              logDebug(LogConstants.player, " Horizontal event.offsetX" + event.offsetX)
              this.videoPlayerViewModel.willSeek(event.offsetX)
            }
          })
          .onActionEnd(() => {
            if (this.videoPlayerViewModel.lock) {
              return;
            }
            this.videoPlayerViewModel.endSeek()
          }),
        PanGesture({ direction: PanDirection.Vertical })
          .onActionStart(() => {
            if (this.videoPlayerViewModel.lock) {
              return;
            }
            console.info('Pan start');
          })// 当触发拖动手势时，根据回调函数修改组件的布局位置信息
          .onActionUpdate((event: GestureEvent | undefined) => {
            if (this.videoPlayerViewModel.lock) {
              return;
            }
            if (event) {
              // this.offsetX = this.positionX + event.offsetX;
              // this.offsetY = this.positionY + event.offsetY;
              logInfo(LogConstants.player, " Vertical event.offsetY" + event.offsetY)

            }
          })
          .onActionEnd(() => {
            if (this.videoPlayerViewModel.lock) {
              return;
            }
            // this.positionX = this.offsetX;
            // this.positionY = this.offsetY;
          })
      )
    )

  }

  @Builder
  subtitleBox() {
    // if (this.videoPlayerViewModel.videoEngineType === 2) {
    Column() {
      Text(this.videoPlayerViewModel.subtitleLine)
        .fontColor("#ffffff")
        .hitTestBehavior(HitTestMode.None)
    }
    .height("100%")
    .width("100%")
    .justifyContent(FlexAlign.End)
    .padding({
      left: 20,
      right: 20,
      // bottom:20
      bottom: this.videoPlayerViewModel.isLandscape ?
        ((this.videoPlayerViewModel.screenHeight - (this.videoPlayerViewModel.xComponentHeight as number)) / 2) +
          (this.videoPlayerViewModel.showControl ? 85 : 5)
        : ((this.videoPlayerViewModel.screenHeight - (this.videoPlayerViewModel.xComponentHeight as number)) / 2) + 5
    })
    .hitTestBehavior(HitTestMode.None)

    // }
  }

  build() {
    Stack() {
      if (this.videoPlayerViewModel.url) {
        this.videoBox()
      }
      if (this.videoPlayerViewModel.showControl || this.videoPlayerViewModel.isSeek) {
        this.operateBox();
      }
      if (this.videoPlayerViewModel.isDebug) {
        this.infoBox()
      }
      if (this.videoPlayerViewModel.subtitleId) {
        this.subtitleBox()
      }

      if (this.videoPlayerViewModel.isSeek) {
        this.seekBox()
      }
    }
    .backgroundColor($r("app.color.background_color1"))
    // .backgroundColor("#ff0000")
    .height("100%")
    .width("100%")

  }

  @Builder
  seekBox() {
    Column({ space: 10 }) {
      CoverImage({
        customBackgroundColor: "#00ffffff",
        imageUrl: ResourceService.getInstance()
          .getMovieFilePreviewSecondUrl({ id: this.videoPlayerViewModel.movieFileId },
            Math.floor(this.videoPlayerViewModel.willPreviewTime / 1000))

      })
        .width(200)
        .height(150)
      Row({ space: 5 }) {
        Text(secondToTime(this.videoPlayerViewModel.isSeek ? this.videoPlayerViewModel.willSeekTime / 1000 :
          this.videoPlayerViewModel.currentTime / 1000))
          .fontColor("#fff")
          .fontSize(12)
        Text("/")
          .fontColor("#fff")
          .fontSize(12)
        Text(secondToTime(this.videoPlayerViewModel.duration / 1000))
          .fontColor("#fff")
          .fontSize(12)
      }.alignRules(
        {
          left: { anchor: "__container__", align: HorizontalAlign.Start },
          center: { anchor: "__container__", align: VerticalAlign.Center },
        })
    }
    .padding({ top: this.statusHeight, bottom: this.navHeight })
  }
}