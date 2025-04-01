import { TreeDownloadFileInfo } from '../../model/DownloadTaskData';
import { byteAmountToPretty } from '../../utils/FileUtils';
import { doNothing } from '../BaseDetailPage';


@Component
@Preview
export struct TreeSelect {
  @Prop statusBackground: Resource = $r("app.color.background_color1")
  @Prop headerBackground: string | Resource = $r("app.color.background_color3")
  @BuilderParam
  contentBuilder: () => void = doNothing;
  selectChange: () => void = () => {
  };
  @ObjectLink treeData: TreeDownloadFileInfo;

  build() {
    Column() {
      List({ space: 10 }) {
        ListItem() {
          Row({ space: 5 }) {
            if (!this.treeData.isFile) {
              Image($r("app.media.select_down"))
                .height(18)
                .fillColor("#fff")
                .width(18)
                .rotate({
                  x: 0,
                  y: 0,
                  z: 1,
                  angle: !this.treeData.open ? -180 : 0
                })
                .animation({
                  duration: 200,
                  curve: Curve.EaseOut
                })
                .onClick(() => {
                  this.treeData.open = !this.treeData.open
                })
            }


            if (this.treeData.selectStatus === 1) {
              Image($r("app.media.selected_icon"))
                .height(18)
                .fillColor("#fff")
                .backgroundColor("#f00")
                .width(18)
                .borderWidth(1)
                .borderRadius(5)
                .borderColor("#ff7c7c7c")
                .onClick(() => {
                  this.treeData.unselectAll()

                })
            } else if (this.treeData.selectStatus === 2) {
              Image($r("app.media.one_line"))
                .height(18)
                .fillColor("#fff")
                .backgroundColor("#f00")
                .width(18)
                .borderWidth(1)
                .borderRadius(5)
                .borderColor("#ff7c7c7c")
                .onClick(() => {
                  this.treeData.selectAll()
                })
            } else {
              //未选择
              Image($r("app.media.one_line"))
                .height(18)
                .fillColor($r("app.color.background_color3"))
                .backgroundColor($r("app.color.background_color3"))
                .width(18)
                .borderWidth(1)
                .borderRadius(5)
                .borderColor("#ff7c7c7c")
                .onClick(() => {
                  this.treeData.selectAll()
                })
            }


            Text("选中")
              .fontSize(14)
              .fontColor("#fff")
              .textAlign(TextAlign.Start)
              .onClick(() => {
                //TODO
              })


            Text(this.treeData.path)
              .fontSize(14)
              .fontColor("#fff")
              .textAlign(TextAlign.Start)
              .layoutWeight(1)
              .onClick(() => {
                this.treeData.open = !this.treeData.open
              })

            if (this.treeData.isFile) {
              Text(byteAmountToPretty(this.treeData.fileSize))
                .fontSize(14)
                .fontColor("#fff")
                .textAlign(TextAlign.End)
            }

          }
          .padding(5)
          .backgroundColor($r("app.color.background_color1"))
          .width("100%")
          .align(Alignment.Start)
        }.width("100%")
        .align(Alignment.Start)

        if (this.treeData.open) {
          ForEach(this.treeData.children, (item: TreeDownloadFileInfo) => {
            ListItem() {
              TreeSelect({ treeData: item })
            }
            .padding({ left: 15 })
            .align(Alignment.Start)
          }, (item: TreeDownloadFileInfo) =>item.id)
        }

      }
      .align(Alignment.Start)
    }
    .align(Alignment.Start)
    .layoutWeight(1)
    .width("100%")

  }
}