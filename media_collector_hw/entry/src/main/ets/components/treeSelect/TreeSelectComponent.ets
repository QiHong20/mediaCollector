import { TreeDownloadFileInfo } from '../../model/DownloadTaskData';
import { TreeSelect } from './TreeSelect';
import { TreeSelectComponentViewModel } from './TreeSelectComponentViewModel';


@Component
@Preview
export struct TreeSelectComponent {
  @Prop treeSelectComponentViewModel: TreeSelectComponentViewModel = new TreeSelectComponentViewModel();
  @ObjectLink treeRoot: TreeDownloadFileInfo;
  selectChange: () => void = () => {
  };

  aboutToAppear(): void {
    this.treeSelectComponentViewModel.treeRoot=this.treeRoot
  }

  build() {
    Column({ space: 10 }) {

      Row({ space: 5 }) {
        if (this.treeRoot.selectStatus === 1) {
          Image($r("app.media.selected_icon"))
            .height(18)
            .fillColor("#fff")
            .backgroundColor("#f00")
            .width(18)
            .borderWidth(1)
            .borderRadius(5)
            .borderColor("#ff7c7c7c")
            .onClick(() => {

              this.treeRoot.unselectAll()
            })
        } else if (this.treeRoot.selectStatus === 2) {
          Image($r("app.media.one_line"))
            .height(18)
            .fillColor("#fff")
            .backgroundColor("#f00")
            .width(18)
            .borderWidth(1)
            .borderRadius(5)
            .borderColor("#ff7c7c7c")
            .onClick(() => {
              this.treeRoot.selectStatus = 1
              this.treeRoot.selectAll()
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
              this.treeRoot.selectStatus = 1
              this.treeRoot.selectAll()
            })
        }
        Row({space:5}){
          Text(`全选`)
            .fontSize(14)
            .fontColor("#fff")
            .textAlign(TextAlign.Start)
          Text(`${this.treeRoot.selectedFileCount}/${this.treeRoot.itemCount}`)
            .fontSize(14)
            .fontColor("#fff")
            .textAlign(TextAlign.Start)


        }


      }
      .width("100%")
      .align(Alignment.Start)

      //树形
      TreeSelect({ treeData: this.treeRoot })
    }
    .align(Alignment.Start)
    .layoutWeight(1)
    .width("100%")

  }
}