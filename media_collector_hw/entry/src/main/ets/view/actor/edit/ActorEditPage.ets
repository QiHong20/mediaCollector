import { HMRouter, HMRouterMgr } from '@hadss/hmrouter';
import { PageConstant } from '../../../constant/PageConstant';
import { BaseDetailPage } from '../../../components/BaseDetailPage';

import { displaySync } from '@kit.ArkGraphics2D';
import { EditAreaValueModifier, EditLabelModifier, EditValueModifier } from '../../../style/EditStyle';
import { SubmitButton } from '../../../components/SubmitButton';
import { logInfo } from '../../../utils/LogUtils';
import { LogConstants } from '../../../common/LogConstants';
import { DialogController } from '../../../utils/DialogUtils';
import { ActorEditViewModel } from '../../../viewmodel/ActorEditlViewModel';

export interface ActorEditPageParam {
  id?: number;
  name?: string;
}

@Component
@Preview
@HMRouter({ pageUrl: PageConstant.ACTOR_EDIT })
export struct ActorEditPage {
  @State actorEditViewModel: ActorEditViewModel = new ActorEditViewModel()
  @StorageProp('currentBreakpoint') currentBreakpoint: string = 'sm';
  private displaySync: displaySync.DisplaySync | undefined = undefined;
  @State frame: number = 0
  private tagSelectDialog?: DialogController;

  async aboutToAppear(): Promise<void> {
    let param = HMRouterMgr.getCurrentParam() as ActorEditPageParam
    await this.actorEditViewModel.init(param)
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
    this.actorEditViewModel.destroy()
  }

  @Builder
  wrapperContentBuilder() {
    Stack() {
      this.contentBuilder()

      RelativeContainer() {
        if (this.actorEditViewModel.loading) {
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
      .width("100%").hitTestBehavior(this.actorEditViewModel.loading ? HitTestMode.Default : HitTestMode.None)

    }
    .alignContent(Alignment.TopStart)
    .width("100%")
  }

  @Builder
  editInfo() {
    GridRow({
      columns: 12,
      gutter: { x: 15, y: 10 },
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

      }) {
        Column({ space: 10 }) {
          Text("姓名")
            .attributeModifier(new EditLabelModifier())
          TextInput({ text: this.actorEditViewModel.name })
            .attributeModifier(new EditValueModifier())
            .onChange((value) => {
              this.actorEditViewModel.name = value
            })
        }
      }

      GridCol({
        span: {
          xs: 12,
          sm: 12,
          md: 12,
          lg: 12
        },
      }) {
        Column({ space: 10 }) {
          Text("原始名称")
            .attributeModifier(new EditLabelModifier())
          TextInput({ text: this.actorEditViewModel.originalName })
            .attributeModifier(new EditValueModifier())
            .onChange((value) => {
              this.actorEditViewModel.originalName = value
            })
        }
      }

      GridCol({
        span: {
          xs: 12,
          sm: 12,
          md: 0,
          lg: 0
        }
      }) {
        if (this.currentBreakpoint === 'xs' || this.currentBreakpoint === 'sm') {
          Column({ space: 10 }) {
            Text("总览")
              .attributeModifier(new EditLabelModifier())
            TextArea({ text: this.actorEditViewModel.plot })
              .attributeModifier(new EditAreaValueModifier())
              .onChange((value) => {
                this.actorEditViewModel.plot = value
              })
              .height(150)
          }
        }
      }

    }.width("100%")
    .onAreaChange((old, newValue) => {
      logInfo(LogConstants.component, `newValue is ${newValue.height}`)
      this.actorEditViewModel.areaHeight = (newValue.height as number) - 25
      // this.movieEditViewModel.areaHeight = 200
    })
  }



  @Builder
  outlineArea() {
    Column({ space: 10 }) {
      Text("总览")
        .attributeModifier(new EditLabelModifier())
      TextArea({ text: this.actorEditViewModel.plot })
        .attributeModifier(new EditAreaValueModifier())
        .onChange((value) => {
          this.actorEditViewModel.plot = value
        })
        .height(this.actorEditViewModel.areaHeight)
    }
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
              md: this.actorEditViewModel.actorId ? 6 : 12,
              lg: this.actorEditViewModel.actorId ? 6 : 12,
            },

          }) {
            this.editInfo();
          }


          GridCol({
            span: {
              xs: 0,
              sm: 0,
              md: 6,
              lg: 6
            },
          }) {
            this.outlineArea();
          }

        }
        .width("100%")
      }
      .width("100%")
      .layoutWeight(1)
      .padding({ bottom: 15 })

      // .align(Alignment.TopStart)

      SubmitButton({ title: "保存", loading: this.actorEditViewModel.saveLoading })
        .width("100%")
        .onClick(() => {
          this.actorEditViewModel.save()
        })
    }
    .padding(10)

  }

  build() {

    BaseDetailPage({
      title: this.actorEditViewModel.name,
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


