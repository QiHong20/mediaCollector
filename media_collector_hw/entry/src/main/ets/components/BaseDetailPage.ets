import { HMRouterMgr } from '@hadss/hmrouter';

import { CommonConstants } from '../common/CommonConstants';
import { CoverImage } from './CoverImage';
import { HeaderBar } from './HeaderBar';
import { ComponentContent } from '@kit.ArkUI';
import { LogConstants } from '../common/LogConstants';
import { logInfo } from '../utils/LogUtils';


@Builder
export function doNothing() {

}

@Builder
export function customRefreshComponent() {
  Stack() {
    Row() {
      LoadingProgress()
        .height(32)
        .color($r("app.color.point_color"))
    }
    .alignItems(VerticalAlign.Center)
  }
  .backgroundColor($r("app.color.background_color1"))
  .align(Alignment.Center)
  .clip(true)
  .constraintSize({ minHeight: 32 }) // 设置最小高度约束保证自定义组件高度随刷新区域高度变化时自定义组件高度不会低于minHeight
  .width("100%")
}

@Component
@Preview
export struct BaseDetailPage {
  //背景图片
  scroller: Scroller = new Scroller()
  @Prop headerBackgroundOpacity: number = 0.0
  @Prop backgroundImageUrl?: string;
  @State isRefreshing: boolean = false;
  @Prop customBackgroundColor: string | Resource = $r("app.color.background_color3")
  @Prop customHeaderColor: string | Resource = $r("app.color.background_color1")
  @BuilderParam detailBuilder: () => void = doNothing
  @StorageProp('currentBreakpoint') currentBreakpoint: string = 'sm';
  onRefreshHandle?: Function
  @Prop needRefresh: boolean = false;
  @Prop immerseMode: boolean = true;
  @Prop title?: string;
  //是否空出statusHeader距离
  @Prop paddingHeader: boolean = false;
  @StorageProp("navHeight") navHeight: number = 0;
  @StorageProp("deviceStatusHeight") statusHeight: number = 0;
  private refreshContentNode?: ComponentContent<Object> = undefined

  backClick: Function = () => {
    HMRouterMgr.pop()
  }

  // @Builder closerBuilder(){};
  // // 使用父组件的尾随闭包{}(@Builder装饰的方法)初始化子组件@BuilderParam
  // @BuilderParam closer: () => void = this.closerBuilder;

  async aboutToAppear(): Promise<void> {
    this.refreshContentNode = new ComponentContent(this.getUIContext(), wrapBuilder(customRefreshComponent))

  }

  @Builder
  backgroundBuilder() {
    if (this.backgroundImageUrl) {
      CoverImage({
        imageUrl: this.backgroundImageUrl,
        imageOpacity: 0.2,
        imageBlurRadius: 10,
        customBackgroundColor: $r("app.color.background_color3")
      })
        .width("100%")
        .height("100%")
    }

  }

  @Builder
  scrollerContent() {
    Scroll(this.scroller) {
      Column() {

        if (this.detailBuilder) {
          this.detailBuilder()
        }
      }

      // .margin({
      //   top: this.currentBreakpoint !== "sm" && this.currentBreakpoint !== "xs" ? CommonConstants.header_height : 0
      // })
    }
    .padding({
      top: this.paddingHeader ? (this.statusHeight + CommonConstants.header_height) : this.statusHeight,
      bottom: this.navHeight
    })
    .align(Alignment.TopStart)
    .width("100%")
    .height("100%")
    .scrollable(ScrollDirection.Vertical) // 滚动方向纵向
    .scrollBar(BarState.Auto) // 滚动条常驻显示
    // .scrollBarColor(Color.Gray) // 滚动条颜色
    // .scrollBarWidth(10) // 滚动条宽度
    .edgeEffect(EdgeEffect.None)
    .onWillScroll((xOffset: number, yOffset: number, scrollState: ScrollState) => {
      if (!this.immerseMode) {
        return;
      }

      logInfo(LogConstants.component,
        `onWillScroll，yOffset is${yOffset},this.scroller.currentOffset().yOffset is ${this.scroller.currentOffset()
        .yOffset}`)
      if (yOffset > 0) {
        //往下
        //300阈值
        if (this.scroller.currentOffset().yOffset >= 200) {
          this.headerBackgroundOpacity = 1.0
        } else {
          this.headerBackgroundOpacity = 1 - (1 - (this.scroller.currentOffset().yOffset / 200))
        }


      } else if (yOffset < 0) {
        this.headerBackgroundOpacity = 0.0
      }

    })
    .onScrollEdge((side: Edge) => {
      console.info('To the edge')

    })
    .onScrollStop(() => {
      console.info('Scroll Stop')
    })
  }

  @Builder
  contentBuilder() {
    Column() {
      if (this.needRefresh) {
        Refresh({ refreshing: $$this.isRefreshing, refreshingContent: this.refreshContentNode }) {
          this.scrollerContent()
        }
        .layoutWeight(1)
        .onRefreshing(async () => {
          if (this.onRefreshHandle) {
            await this.onRefreshHandle()
          }
          this.isRefreshing = false;
        })
      } else {
        this.scrollerContent()

      }
      // Line().height(this.navHeight).visibility(Visibility.Hidden)
    }

    .justifyContent(FlexAlign.Start)
    .width("100%")
    .height("100%")
  }

  build() {
    Stack() {
      //背景
      this.backgroundBuilder()
      //内容
      this.contentBuilder()
      HeaderBar({
        //顶部padding时，不渐变
        backgroundOpacity: this.paddingHeader ? 1 : this.headerBackgroundOpacity,
        headerBackground: this.customHeaderColor,
        backClick: this.backClick,
        title: this.title
      })
        .hitTestBehavior(HitTestMode.None)
    }
    .alignContent(Alignment.TopStart)
    .backgroundColor(this.customBackgroundColor)
    .width("100%")
    .height("100%")

  }
}


