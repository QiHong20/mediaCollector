import { HMRouter, HMRouterMgr } from '@hadss/hmrouter';
import { PageConstant } from '../../constant/PageConstant';
import { displaySync } from '@kit.ArkGraphics2D';
import { SubmitButton } from '../../components/SubmitButton';
import { BaseDetailPage } from '../../components/BaseDetailPage';
import { DownloadTaskAddViewModel } from '../../viewmodel/DownloadTaskAddViewModel';
import { DownloadTaskInfoResponseVO } from '../../model/DownloadTaskData';
import { TreeSelectComponent } from '../../components/treeSelect/TreeSelectComponent';
import { byteAmountToPretty } from '../../utils/FileUtils';
import { DownloadTaskSelectFileViewModel } from '../../viewmodel/DownloadTaskSelectFileViewModel';


@Component
@Preview
@HMRouter({ pageUrl: PageConstant.DownloadTaskSelectFilePage })
export struct DownloadTaskAddPage {
  @State downloadTaskAddViewModel: DownloadTaskSelectFileViewModel = new DownloadTaskSelectFileViewModel()
  @StorageProp('currentBreakpoint') currentBreakpoint: string = 'sm';
  private displaySync: displaySync.DisplaySync | undefined = undefined;
  @State frame: number = 0

  async aboutToAppear(): Promise<void> {
    let param = HMRouterMgr.getCurrentParam() as DownloadTaskInfoResponseVO
    await this.downloadTaskAddViewModel.init(param)
    this.displaySync = displaySync.create()
    // 设置期望帧率
    const range: ExpectedFrameRateRange = {
      expected: 120,
      min: 60,
      max: 120
    };
    this.displaySync.setExpectedFrameRateRange(range);
    // 添加帧回调
    this.displaySync.on('frame', () => {
      this.frame += 1;

      if (this.frame > 120) {
        this.displaySync?.stop();
      }
    });
    // 开启帧回调监听
    this.displaySync.start();
  }

  aboutToDisappear(): void {
    this.downloadTaskAddViewModel.destroy()
  }

  @Builder
  wrapperContentBuilder() {
    Stack() {
      this.contentBuilder()

      RelativeContainer() {
        if (this.downloadTaskAddViewModel.loading) {
          LoadingProgress()
            .height(50)
            .width(50).color($r("app.color.point_color"))
            .alignRules(
              {
                center: { anchor: "__container__", align: VerticalAlign.Center },
                middle: { anchor: "__container__", align: HorizontalAlign.Center }
              })
        }
      }.height("100%")
      .width("100%").hitTestBehavior(this.downloadTaskAddViewModel.loading ? HitTestMode.Default : HitTestMode.None)

    }
    .alignContent(Alignment.TopStart)
    .width("100%")
  }

  @Builder
  contentBuilder() {

    Column() {
      Scroll() {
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
              lg: 12,
            },

          }) {
            Column({ space: 10 }) {
              //顶部
              this.titleBox()
              //分割线
              Line().borderColor($r("app.color.point_color"))
                .width("100%")
                .height(5)
              //树形
              TreeSelectComponent({ treeRoot: this.downloadTaskAddViewModel.treeRoot })

            }.align(Alignment.TopStart)
            .width("100%")

          }
          .align(Alignment.TopStart)

        }
        .align(Alignment.TopStart)
        .width("100%")
      }
      .align(Alignment.TopStart)
      .width("100%")
      .layoutWeight(1)
      .padding({ bottom: 15 })

      // .align(Alignment.TopStart)

      SubmitButton({ title: "保存", loading: this.downloadTaskAddViewModel.saveLoading })
        .width("100%")
        .onClick(() => {
          this.downloadTaskAddViewModel.save()
        })
    }
    .padding(10)

  }

  @Builder
  titleBox() {
    Row({ space: 10 }) {

      Text("BT")
        .padding(10)
        .fontSize(20)
        .fontWeight("bold")
        .fontColor("#fff")
        .borderRadius(15)
        .backgroundColor($r("app.color.point_color"))

      Column({ space: 10 }) {
        Text(this.downloadTaskAddViewModel.data.name)
          .fontSize(20)
          .fontWeight("bold")
          .fontColor("#fff")
          .width("100%")
          .textAlign(TextAlign.Start)

          Text(byteAmountToPretty(this.downloadTaskAddViewModel.data.totalSize))
            .fontSize(10)
            .fontWeight("bold")
            .width("100%")
            .fontColor("#ff9d9d9d")
            .textAlign(TextAlign.Start)

      }
      .layoutWeight(1)

    }
    .width("100%")
    .align(Alignment.Start)
  }

  build() {

    BaseDetailPage({
      title: "添加下载任务",
      customBackgroundColor: $r("app.color.background_color3"),
      paddingHeader: true,
      detailBuilder: () => {
        this.wrapperContentBuilder();
      },
    })
      .width("100%")
      .height("100%")

  }
}


