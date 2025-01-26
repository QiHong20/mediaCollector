import { LogConstants } from '../../common/LogConstants';
import { logInfo } from '../LogUtils';
import { BaseDialogParam } from './CustomDialog';

@Observed
export class CustomSheetDialogParam extends BaseDialogParam {
  data: Array<SheetItemVO> = [];
  title?: string;
  fontColor: string | Resource = "#fff"
  backgroundColor: string | Resource = $r("app.color.background_color3")
  fontSize: number = 14
  textAlign: TextAlign = TextAlign.Start
  titleSize: number = 14
  dividerColor: string | Resource = "#fff"
  show: boolean = true;
  builder?: WrappedBuilder<[
    Object
  ]>;
  args?: Object

  constructor(data: Array<SheetItemVO>, builder?: WrappedBuilder<[
    Object
  ]>, args?: Object) {
    super();
    this.data = data;
    this.builder = builder;
    this.args = args;

  }
}

@Observed
export class _SheetDialogParam extends CustomSheetDialogParam {
  y: number = 0;
  navHeight: number = 0;
  openAnimationDuration: number = 300;
  closeAnimationDuration: number = 300;
  contentNode?: ComponentContent<_SheetDialogParam>;
  context?: UIContext;
  dialogWidth: number = 0
  dialogHeight: number = 0

  constructor() {
    super([]);
  }
}

export interface SheetOperate {
  close: () => void;
}

@Component
export struct SheetDialogComponent {
  @ObjectLink param: _SheetDialogParam

  close() {
    animateTo({
      duration: this.param.closeAnimationDuration, onFinish: () => {
        this.param.onClose();
        this.param.context!.getPromptAction().closeCustomDialog(this.param.contentNode)
      }
    }, () => {
      this.param.show = false;
    })
  }

  build() {

    Column({ space: 10 }) {
      if (this.param.title) {
        Row() {
          Text(this.param.title)// .fontColor(this.listPageViewModel.selectSortOption.itemId === item.itemId ? $r("app.color.point_color") :
            .fontColor(this.param.fontColor)
            .fontSize(this.param.titleSize)
            .textAlign(this.param.textAlign)
            .width("100%")

        }
        .width("100%")
        .padding(10)
        .alignItems(VerticalAlign.Center)

        Divider().color(this.param.dividerColor).strokeWidth(1)
      }


      ForEach(this.param.data, (item: SheetItemVO, index: number) => {
        Row() {
          Text(item.name)// .fontColor(this.listPageViewModel.selectSortOption.itemId === item.itemId ? $r("app.color.point_color") :
            //   "#fff")
            .fontColor(this.param.fontColor)
            .fontSize(this.param.fontSize)
            .textAlign(this.param.textAlign)
            .width("100%")

        }
        .width("100%")
        .justifyContent(FlexAlign.SpaceBetween)
        .padding(10)
        .alignItems(VerticalAlign.Center)

        .onClick(() => {
          this.param.data[index].handler({
            close: () => {
              this.close();
            }
          })
        })

      }, (item: SheetItemVO) => {
        return JSON.stringify(item)
      })
    }
    .gesture(
      PanGesture()
        .onActionStart((event) => {

        })
        .onActionUpdate((event: GestureEvent) => {

          // animateTo({duration:100},()=>{
          if (event.offsetY < 0) {
            this.param.y = 0
          } else {
            this.param.y = event.offsetY
          }
          // })
          logInfo(LogConstants.component, `this.y is ${this.param.y}`)
        })
        .onActionEnd((_: GestureEvent) => {
          if (this.param.y > this.param.dialogHeight / 3) {
            this.close();

          } else {
            animateTo({ duration: 300 }, () => {
              this.param.y = 0
            })
          }
        })
    )
    .padding({
      bottom: this.param.navHeight,
      left: 10,
      right: 10,
      top: 10
    })
    .offset({ y: this.param.show ? this.param.y : this.param.dialogHeight + 120 })

    .onAreaChange((old: Area, newA: Area) => {
      this.param.dialogWidth = newA.width as number
      this.param.dialogHeight = newA.height as number
    })
    // .height("100%")
    .width("100%")
    .backgroundColor(this.param.backgroundColor)
    .transition(TransitionEffect.asymmetric(
      TransitionEffect.OPACITY.animation({ duration: this.param.openAnimationDuration }).combine(
        TransitionEffect.move(TransitionEdge.BOTTOM)
          .animation({ duration: this.param.openAnimationDuration })),
      TransitionEffect.OPACITY.animation({
        delay: this.param.closeAnimationDuration,
        duration: this.param.closeAnimationDuration
      })
      // .combine(
      // TransitionEffect.move(TransitionEdge.BOTTOM).animation({ duration: this.param.closeAnimationDuration }))
    ))
  }
}


@Builder
export function SheetDialogBox(param: _SheetDialogParam) {
  SheetDialogComponent({ param: param })
}

export interface SheetItemVO {
  name: string;
  handler: (operate: SheetOperate) => void;
}
