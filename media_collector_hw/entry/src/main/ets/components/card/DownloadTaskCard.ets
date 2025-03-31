import { LogConstants } from '../../common/LogConstants';

import { DownloadTaskListResponseVO } from '../../model/DownloadTaskData';
import { byteAmountToPretty } from '../../utils/FileUtils';
import { HttpCancel } from '../../utils/HttpUtil';
import { logInfo } from '../../utils/LogUtils';


@Component
  // @Reusable
@Preview
export struct DownloadTaskCard {
  @ObjectLink data: DownloadTaskListResponseVO
  private httpCancel: HttpCancel = new HttpCancel()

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

  build() {
    Row({ space: 10 }) {
      // CoverImage({
      //   imageTitle: this.data.title,
      //   imageUrl: this.getUrl()
      // })
      //   .borderRadius(5)
      //   .height('100%')
      //   .width(100)
      Text("BT")
        .padding(10)
        .fontSize(20)
        .fontWeight("bold")
        .fontColor("#fff")
        .borderRadius(15)
        .backgroundColor($r("app.color.point_color"))


      Column({ space: 5 }) {
        //标题
        Text(this.data.name)
          .maxLines(1)
          .textOverflow({ overflow: TextOverflow.Ellipsis })
          .wordBreak(WordBreak.BREAK_ALL)
          .textAlign(TextAlign.Start)
          .fontColor("#fff")
          .fontSize(14)
        //进度条
        this.progressLine()


        //remark
        Row({ space: 10 }) {
          Text(`(已下载 ${this.data.completeFileCount}/${this.data.fileCount})`)
            .maxLines(1)
            .textOverflow({ overflow: TextOverflow.Ellipsis })
            .wordBreak(WordBreak.BREAK_ALL)
            .textAlign(TextAlign.Start)
            .fontColor($r("app.color.point_color"))
            .fontSize(12)
          Text(`${byteAmountToPretty(this.data.downloaded)}/${byteAmountToPretty(this.data.totalSize)}`)
            .maxLines(1)
            .textOverflow({ overflow: TextOverflow.Ellipsis })
            .wordBreak(WordBreak.BREAK_ALL)
            .textAlign(TextAlign.Start)
            .fontColor("#ff989898")
            .fontSize(12)

          Blank()

          Text(`${this.data.status === 2 ? '已完成' :
            this.data.status === 1 ? '正在下载' : this.data.status === 3 ? '已暂停' : '失败'}`)
            .maxLines(1)
            .textOverflow({ overflow: TextOverflow.Ellipsis })
            .wordBreak(WordBreak.BREAK_ALL)
            .textAlign(TextAlign.Start)
            .fontColor("#ff989898")
            .fontSize(12)

        }

      }
      .layoutWeight(1)
      .justifyContent(FlexAlign.Center)
      .alignItems(HorizontalAlign.Start)
      .height('100%')

      Blank()

      Image($r("app.media.play"))
        .fillColor($r("app.color.point_color"))
        .width(25)// .padding(20)
        .height(25)
      Image($r("app.media.download"))// .fillColor($r("app.color.point_color"))
        .fillColor("#ff727272")
        .width(20)// .padding(20)
        .height(20)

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

  }

  onClickHandle() {
  }
}