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
  selectDownloadFile(data: CurrentTaskInfoVO) {
    Column() {
      List({ space: 10 }) {
        ForEach(data.fileList, (item: DownloadTaskFileInfoVO) => {
          ListItem() {
            Text(item.fileName)
              .fontColor("#fff")
              .fontSize(12)
              .onClick(() => {
                let param: PlayerParam = {
                  isDownloadTaskFile:true,
                  title: item.fileName,
                  posterUrl: '',
                  movieFileId: item.id
                }
                this.dialogController?.close()
                HMRouterMgr.push({
                  pageUrl: PageConstant.VideoPlayerPage,
                  param
                })

              })
          }
        }, (item: DownloadTaskFileInfoVO) => JSON.stringify(item))


      }

    }
    .width("80%")
    .padding(20)
    .backgroundColor($r("app.color.background_color1"))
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
              if (this.data.status === 1) {
                Image($r("app.media.download_pause"))// .fillColor($r("app.color.point_color"))
                  .fillColor("#ff727272")
                  .width(20)// .padding(20)
                  .height(20)
                  .onClick(async () => {

                    // 暂停
                    await DownloadTaskService.getInstance()
                      .pause({ taskId: this.data.id }, { httpCancel: this.httpCancel })
                    this.data.status = 3
                  })
              }

              if (this.data.status === 3) {
                Image($r("app.media.download"))// .fillColor($r("app.color.point_color"))
                  .fillColor("#ff727272")
                  .width(20)// .padding(20)
                  .height(20)
                  .onClick(async () => {
                    // 恢复
                    await DownloadTaskService.getInstance()
                      .resume({ taskId: this.data.id }, { httpCancel: this.httpCancel })
                    this.data.status = 1
                  })
              }
            }
          }

          // //进度条
          // this.progressLine()

          //remark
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


            // Text(`${this.data.status === 2 ? '已完成' :
            //   this.data.status === 1 ? '正在下载' : this.data.status === 3 ? '已暂停' : '失败'}`)
            //   .maxLines(1)
            //   .textOverflow({ overflow: TextOverflow.Ellipsis })
            //   .wordBreak(WordBreak.BREAK_ALL)
            //   .textAlign(TextAlign.Start)
            //   .fontColor("#ff989898")
            //   .fontSize(12)

            if (this.data.status === 1) {
              Text(`${byteAmountToPretty(this.data.downloadSpeed)}/s`)
                .fontSize(12)
                .maxLines(1)
                .textOverflow({ overflow: TextOverflow.Ellipsis })
                .wordBreak(WordBreak.BREAK_ALL)
                .textAlign(TextAlign.End)
                .fontColor("#fff")
                .layoutWeight(1)
            }
          }

        }
        .layoutWeight(1)
        .justifyContent(FlexAlign.Center)
        .alignItems(HorizontalAlign.Start)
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