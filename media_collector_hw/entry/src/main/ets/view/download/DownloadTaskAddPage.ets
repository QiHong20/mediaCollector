import { HMRouter, HMRouterMgr } from '@hadss/hmrouter';
import { PageConstant } from '../../constant/PageConstant';
import { displaySync } from '@kit.ArkGraphics2D';
import { SubmitButton } from '../../components/SubmitButton';
import { BaseDetailPage } from '../../components/BaseDetailPage';
import { DownloadTaskAddViewModel } from '../../viewmodel/DownloadTaskAddViewModel';
import { DownloadTaskInfoResponseVO } from '../../model/DownloadTaskData';
import { EditLabelModifier, EditValueModifier } from '../../style/EditStyle';
import { CustomSelect } from '../../components/CustomSelect';


@Component
@Preview
@HMRouter({ pageUrl: PageConstant.DownloadTaskAddPage })
export struct DownloadTaskAddPage {
  @State downloadTaskAddViewModel: DownloadTaskAddViewModel = new DownloadTaskAddViewModel()
  @StorageProp('currentBreakpoint') currentBreakpoint: string = 'sm';
  private displaySync: displaySync.DisplaySync | undefined = undefined;
  @State frame: number = 0

  async aboutToAppear(): Promise<void> {
    let param = HMRouterMgr.getCurrentParam() as DownloadTaskInfoResponseVO
    await this.downloadTaskAddViewModel.init()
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
              Text("磁力链接")
                .attributeModifier(new EditLabelModifier())
              TextInput({ placeholder: "" })
                .attributeModifier(new EditValueModifier())
                .onChange((value) => {
                  this.downloadTaskAddViewModel.magnetUrl = value
                })
              Text("所属库")
                .attributeModifier(new EditLabelModifier())
              CustomSelect({
                selectOption: this.downloadTaskAddViewModel.librarySelectList,
                selectBackgroundColor: $r("app.color.background_color1"),
                selectBorderRadius: 5,
                onSelect: (index: number) => {
                  this.downloadTaskAddViewModel.libraryId = this.downloadTaskAddViewModel.libraryList[index].id
                }
              })

              if (this.downloadTaskAddViewModel.fileList.length > 0) {
                Text(`已选择${this.downloadTaskAddViewModel.fileList.length}/${this.downloadTaskAddViewModel.originFileList.length}个文件`)
                  .attributeModifier(new EditLabelModifier())
              }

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
      // .layoutWeight(1)
      .padding({ bottom: 15 })


      Row({ space: 10 }) {
        SubmitButton({
          title: "选择文件",
          color: "#ffa0a0a0",
          loading: this.downloadTaskAddViewModel.selectFileLoading
        })
          .width("100%")
          .onClick(() => {
            this.downloadTaskAddViewModel.selectFile()
          })
          .layoutWeight(1)

        SubmitButton({ title: "立即下载", loading: this.downloadTaskAddViewModel.saveLoading })
          .width("100%")
          .onClick(() => {
            this.downloadTaskAddViewModel.save()
          })
          .layoutWeight(1)
      }
    }
    .padding(10)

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


