import { HMRouterMgr } from '@hadss/hmrouter';
import { LogConstants } from '../../common/LogConstants';
import { PageConstant } from '../../constant/PageConstant';

import { CurrentTaskInfoVO, DownloadTaskFileInfoVO, DownloadTaskListResponseVO } from '../../model/DownloadTaskData';
import { DownloadTaskService } from '../../service/DownloadTaskService';
import { CustomDialogParam } from '../../utils/dialog/CustomDialog';
import { DialogController, DialogUtils } from '../../utils/DialogUtils';
import { byteAmountToPretty } from '../../utils/FileUtils';
import { HttpCancel } from '../../utils/HttpUtil';
import { logInfo } from '../../utils/LogUtils';
import { PlayerParam } from '../../view/video/VideoPlayerPage';
import { CoverImage } from '../CoverImage';


@Component
  // @Reusable
@Preview
export struct DownloadTaskCard {
  @ObjectLink data: DownloadTaskListResponseVO
  private httpCancel: HttpCancel = new HttpCancel()
  private dialogController?: DialogController

  async aboutToAppear(): Promise<void> {
    this.httpCancel.init();
    logInfo(LogConstants.card, "appear" + this.data.name)
  }

  aboutToDisappear(): void {
    this.httpCancel.cancel()
    logInfo(LogConstants.card, "disappear" + this.data.name)
  }

  @Builder
  progressLine() {

    Row() {
      Stack() {
        Row()
          .backgroundColor($r("app.color.login_code_point_color"))
          .height("100%")
          .width("100%")

        Row()
          .backgroundColor($r("app.color.point_color"))
          .height("100%")
          .width((this.data.progress * 100) + "%")
      }.alignContent(Alignment.TopStart)
    }
    .height(3)
    .width("100%")
  }

  @Builder
  showImage(id: number) {
    Column() {
      CoverImage({
        imageUrl: DownloadTaskService.getInstance()
          .getDownloadUrl({
            id: id
          }),
        customBorderRadius: 12,
        imageOpacity: 0.95,
      })
      // .width(320)
      // .height(480)
    }.width("80%")
    .height("50%")
  }

  @Builder
  selectDownloadFile(data: CurrentTaskInfoVO) {
    Column() {
      List({ space: 20 }) {
        ForEach(data.fileList, (item: DownloadTaskFileInfoVO) => {
          ListItem() {
            Row() {
              Column({ space: 5 }) {
                Text(item.fileName)
                  .fontColor("#fff")
                  .fontSize(12)
                  .layoutWeight(1)
                  .textAlign(TextAlign.Start)
                  .width("100%")


                Text(`${byteAmountToPretty(item.downloaded)}/${byteAmountToPretty(item.fileSize)}`)
                  .fontColor("#ffaeaeae")
                  .fontSize(10)
                  .width("100%")
                  .textAlign(TextAlign.Start)

              }
              .justifyContent(FlexAlign.Start)
              .layoutWeight(1)

              Image($r("app.media.toplay"))
                .fillColor($r("app.color.point_color"))
                .padding(5)
                .width(28)
                .height(28)
                .onClick(async () => {
                  if (item.fileName.toLowerCase().endsWith(".mp4")
                    || item.fileName.toLowerCase().endsWith(".mkv")
                    || item.fileName.toLowerCase().endsWith(".avi")
                  ) {
                    let param: PlayerParam = {
                      isDownloadTaskFile: true,
                      title: item.fileName,
                      posterUrl: '',
                      movieFileId: item.id
                    }
                    this.dialogController?.close()
                    HMRouterMgr.push({
                      pageUrl: PageConstant.VideoPlayerPage,
                      param
                    })
                  } else {
                    let param = new CustomDialogParam()
                    param.onClose = () => {
                    }
                    DialogUtils.openCustomDialog(
                      this.getUIContext(),
                      () => {
                        this.showImage(item.id)
                      }, param
                    );
                  }


                })

            }
            .alignItems(VerticalAlign.Center)
            .height(50)

          }
        }, (item: DownloadTaskFileInfoVO) => JSON.stringify(item))


      }

    }
    .width("80%")
    .constraintSize({ maxHeight: "50%" })

    .padding(20)
    .backgroundColor($r("app.color.background_color1"))
  }

  @Builder
  buttonBox() {
    Row({ space: 5 }) {
      Image($r("app.media.play"))
        .fillColor($r("app.color.point_color"))
        .width(25)// .padding(20)
        .height(25)
        .onClick(async () => {
          //TODO 弹出文件选择列表，选择视频则直接播放
          let param = new CustomDialogParam()
          param.onClose = () => {
          }

          let res =
            await DownloadTaskService.getInstance()
              .taskInfo({ taskId: this.data.id }, { httpCancel: this.httpCancel })
          this.dialogController =
            DialogUtils.openCustomDialog(this.getUIContext(), () => {
              this.selectDownloadFile(res)
            }, param)


        })
      if (this.data.torrentState === 'DOWNLOADING') {
        Image($r("app.media.download_pause"))// .fillColor($r("app.color.point_color"))
          .fillColor("#ff727272")
          .width(20)// .padding(20)
          .height(20)
          .onClick(async () => {

            // 暂停
            await DownloadTaskService.getInstance()
              .pause({ taskId: this.data.id }, { httpCancel: this.httpCancel })
          })
      }

      if (this.data.torrentState === "PAUSED") {
        Image($r("app.media.download"))// .fillColor($r("app.color.point_color"))
          .fillColor("#ff727272")
          .width(20)// .padding(20)
          .height(20)
          .onClick(async () => {
            // 恢复
            await DownloadTaskService.getInstance()
              .resume({ taskId: this.data.id }, { httpCancel: this.httpCancel })
          })
      }
    }
  }

  @Builder
  speedBox(transparent: boolean) {
    Column() {
      if (this.data.torrentState === "DOWNLOADING") {

        Text(`${byteAmountToPretty(this.data.downloadSpeed)}/s`)
          .fontSize(10)
          .maxLines(1)
          .textOverflow({ overflow: TextOverflow.Ellipsis })
          .wordBreak(WordBreak.BREAK_ALL)
          .textAlign(TextAlign.End)
          .fontColor("#ff1c5c74")
        Text(`${byteAmountToPretty(this.data.uploadSpeed)}/s`)
          .fontSize(10)
          .maxLines(1)
          .textOverflow({ overflow: TextOverflow.Ellipsis })
          .wordBreak(WordBreak.BREAK_ALL)
          .textAlign(TextAlign.End)
          .fontColor("#ffc06c14")


      } else if (this.data.torrentState === "SEEDING") {
        Text(`${byteAmountToPretty(this.data.uploadSpeed)}/s`)
          .fontSize(10)
          .maxLines(1)
          .textOverflow({ overflow: TextOverflow.Ellipsis })
          .wordBreak(WordBreak.BREAK_ALL)
          .textAlign(TextAlign.End)
          .fontColor("#ffc06c14")
      }
    }.opacity(transparent ? 0 : 1)
  }

  build() {
    Column() {
      Row({ space: 10 }) {

        Text("BT")
          .padding(10)
          .fontSize(20)
          .fontWeight("bold")
          .fontColor("#fff")
          .borderRadius(15)
          .backgroundColor($r("app.color.point_color"))


        Column({ space: 10 }) {
          Row() {
            //标题
            Text(this.data.name)
              .maxLines(1)
              .textOverflow({ overflow: TextOverflow.Ellipsis })
              .wordBreak(WordBreak.BREAK_ALL)
              .textAlign(TextAlign.Start)
              .fontColor("#fff")
              .fontWeight("bold")
              .fontSize(16)
              .layoutWeight(1)


          }


          Row({ space: 10 }) {
            Text(`(已下载 ${this.data.completeFileCount}/${this.data.needDownloadFileCount})`)
              .maxLines(1)
              .textOverflow({ overflow: TextOverflow.Ellipsis })
              .wordBreak(WordBreak.BREAK_ALL)
              .textAlign(TextAlign.Start)
              .fontColor($r("app.color.point_color"))
              .fontSize(12)
            Text(`${byteAmountToPretty(this.data.downloaded)}/${byteAmountToPretty(this.data.needDownloadFileSize)}`)
              .maxLines(1)
              .textOverflow({ overflow: TextOverflow.Ellipsis })
              .wordBreak(WordBreak.BREAK_ALL)
              .textAlign(TextAlign.Start)
              .fontColor("#ff989898")
              .fontSize(12)
          }

          Row({ space: 0 }) {
            //下载节点显示
            Image($r("app.media.toBottom"))
              .fillColor("#ff1c5c74")
              .width(14)
              .height(14)

            Text(`${this.data.connections}`)
              .fontColor("#ff1c5c74")
              .fontSize(10)
              .padding({ right: 5 })

            //上传节点显示
            Image($r("app.media.toTop"))
              .fillColor("#ffc06c14")
              .width(14)
              .height(14)

            Text(`${this.data.seeds}`)
              .fontColor("#ffc06c14")
              .fontSize(10)
              .padding({ right: 5 })

            if (this.data.torrentState === "DOWNLOADING") {
              Text(`正在下载`)
                .fontColor("#ffc4c4c4")
                .fontSize(10)
            } else if (this.data.torrentState === "SEEDING") {
              Text(`正在做种`)
                .fontColor("#ffc4c4c4")
                .fontSize(10)
            } else if (this.data.torrentState === "FINISHED") {
              Text(`已完成`)
                .fontColor("#ffc4c4c4")
                .fontSize(10)
            } else if (this.data.torrentState === "PAUSED") {
              Text(`已暂停`)
                .fontColor("#ffc4c4c4")
                .fontSize(10)
            } else if (this.data.torrentState === "STOPPED") {
              Text(`已停止`)
                .fontColor("#ffc4c4c4")
                .fontSize(10)
            }

          }

        }
        .layoutWeight(1)
        .justifyContent(FlexAlign.SpaceBetween)
        .alignItems(HorizontalAlign.Start)
        .height('100%')

        Column({ space: 10 }) {
          this.speedBox(true)
          //播放暂停按钮组
          this.buttonBox()
          this.speedBox(false)

        }
        .justifyContent(FlexAlign.SpaceAround)
        .alignItems(HorizontalAlign.End)
        .height('100%')


        Blank()
      }
      .onClick(() => {
        this.onClickHandle()
      })
      .padding({
        left: 10,
        right: 10,
        top: 10,
        bottom: 10
      })
      .height('100%')
      .borderRadius(5)
      .width('100%')
      .backgroundColor($r("app.color.background_color1"))

      //进度条
      this.progressLine()
    }
    .height('100%')
    .width('100%')
  }

  onClickHandle() {
  }
}