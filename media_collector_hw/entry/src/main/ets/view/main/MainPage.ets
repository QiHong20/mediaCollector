import { HMLifecycle, HMLifecycleContext, HMRouter, HMRouterMgr, IHMLifecycle } from '@hadss/hmrouter';
import { PageConstant } from '../../constant/PageConstant';
import { MainPageViewModel } from '../../viewmodel/MainPageViewModel';
import { SideBarContent } from '../../components/SideBarContent';

import { LibraryListResponseVO } from '../../model/LibraryData';
import { EntityIndexPage, TabData } from '../../components/EntityIndexPage';
import {
  MovieActorDataPage,
  MovieCollectionDataPage,
  MovieFavoriteDataPage,
  MovieRecommendDataPage,
  MovieStatisticsDataPage
} from '../movie/tabs/TabsPage';
import {
  CartoonCollectionDataPage,
  CartoonFavoriteDataPage,
  CartoonListDataPage,
  CartoonRecommendDataPage,
  CartoonStatisticsDataPage,
} from '../cartoon/tabs/TabsPage';
import {
  TvActorDataPage,
  TvCollectionDataPage,
  TvFavoriteDataPage,
  TvListDataPage,
  TvRecommendDataPage,
  TvStatisticsDataPage
} from '../tv/tabs/TabsPage';
import { LogConstants } from '../../common/LogConstants';
import { logInfo } from '../../utils/LogUtils';
import { WindowUtils } from '../../utils/WindowUtils';
import { MovieListDataPage } from '../movie/tabs/MovieListTab';


@HMLifecycle({ lifecycleName: 'ExitAppLifecycle' })
export class ExitAppLifecycle implements IHMLifecycle {
  lastTime: number = 0;
  drawerViewModel: MainPageViewModel = new MainPageViewModel()

  onBackPressed(ctx: HMLifecycleContext): boolean {
    if (this.drawerViewModel.sideBarOpen) {
      // let temp = this.drawerViewModel
      // temp.hideSideBar()
      this.drawerViewModel.hideSideBar()
      return true;
    }


    let time = new Date().getTime();
    if (time - this.lastTime > 1000) {
      this.lastTime = time;
      ctx.uiContext.getPromptAction().showToast({
        message: '再次返回退出应用',
        duration: 1000,
      });
      return true;
    } else {
      return false;
    }
  }
}

@Builder
export function CartoonListDataPageBuilder(name: string) {
  CartoonListDataPage()
    .height("100%")

}

@Builder
export function TvListDataPageBuilder(name: string) {
  TvListDataPage()
    .height("100%")
}


@Builder
export function MovieListDataPageBuilder(name: string) {
  MovieListDataPage()
    .height("100%")

}

@Builder
export function MovieCollectionListDataPageBuilder(name: string) {
  MovieCollectionDataPage()
    .height("100%")

}

@Builder
export function MovieActorListDataPageBuilder(name: string) {
  MovieActorDataPage()
    .height("100%")

}

@Builder
export function MovieStatisticsListDataPageBuilder(name: string) {
  MovieStatisticsDataPage()
    .height("100%")

}


@Builder
export function CartoonStatisticsListDataPageBuilder(name: string) {
  CartoonStatisticsDataPage()
    .height("100%")

}

@Builder
export function TvStatisticsListDataPageBuilder(name: string) {
  TvStatisticsDataPage()
    .height("100%")

}


@Builder
export function TvActorListDataPageBuilder(name: string) {
  TvActorDataPage()
    .height("100%")

}

@Builder
export function TvCollectionListDataPageBuilder(name: string) {
  TvCollectionDataPage()
    .height("100%")

}

@Builder
export function CartoonCollectionListDataPageBuilder(name: string) {
  CartoonCollectionDataPage()
    .height("100%")

}

@Builder
export function CartoonFavoriteListDataPageBuilder(name: string) {
  CartoonFavoriteDataPage()
    .height("100%")

}
@Builder
export function MovieFavoriteListDataPageBuilder(name: string) {
  MovieFavoriteDataPage()
    .height("100%")

}@Builder
export function TvFavoriteListDataPageBuilder(name: string) {
  TvFavoriteDataPage()
    .height("100%")

}


@Builder
export function MovieRecommendPageBuilder(name: string) {
  MovieRecommendDataPage()
    .height("100%")

}

@Builder
export function CartoonRecommendPageBuilder(name: string) {
  CartoonRecommendDataPage()
    .height("100%")

}

@Builder
export function TvRecommendPageBuilder(name: string) {
  TvRecommendDataPage()
    .height("100%")

}


@HMRouter({ pageUrl: PageConstant.MAIN, lifecycle: 'ExitAppLifecycle' })
@Component
@Entry
export struct MainPage {
  normalIcon: Resource = $r("app.media.tianjia")
  selectedIcon: Resource = $r("app.media.tianjia")
  @State sideBarStatus: boolean = true;
  @StorageProp('currentBreakpoint') currentBreakpoint: string = 'sm';
  @State arr: number[] = [1, 2, 3]
  @State current: number = 1
  @Provide("currLibrary") currLibrary: LibraryListResponseVO = new LibraryListResponseVO();
  @Provide("drawerViewModel") drawerViewModel: MainPageViewModel = new MainPageViewModel()
  @StorageProp("navHeight") navHeight: number = 0;
  @State cartoonTabData: Array<TabData> = [{
    name: "推荐",
    icon: $r("app.media.recommend"),
    contentBuilder: wrapBuilder(CartoonRecommendPageBuilder)
  }, {
    name: "资料库",
    icon: $r("app.media.library"),
    contentBuilder: wrapBuilder(CartoonListDataPageBuilder)
  }, {
    name: "集合",
    icon: $r("app.media.collection"),
    contentBuilder: wrapBuilder(CartoonCollectionListDataPageBuilder)
  }, {
    name: "收藏",
    icon: $r("app.media.favorite"),
    contentBuilder: wrapBuilder(CartoonFavoriteListDataPageBuilder)
  },
    {
      name: "统计",
      icon: $r("app.media.statistics"),
      contentBuilder: wrapBuilder(CartoonStatisticsListDataPageBuilder)
    }]
  @State tvTabData: Array<TabData> = [
    {
      name: "推荐",
      icon: $r("app.media.recommend"),
      contentBuilder: wrapBuilder(TvRecommendPageBuilder)
    },
    {
      name: "资料库",
      icon: $r("app.media.library"),
      contentBuilder: wrapBuilder(TvListDataPageBuilder)
    },
    {
      name: "集合",
      icon: $r("app.media.collection"),
      contentBuilder: wrapBuilder(TvCollectionListDataPageBuilder)
    },
    {
      name: "演员",
      icon: $r("app.media.actor"),
      contentBuilder: wrapBuilder(TvActorListDataPageBuilder)
    },

    {
      name: "统计",
      icon: $r("app.media.statistics"),
      contentBuilder: wrapBuilder(TvStatisticsListDataPageBuilder)
    }]
  @State movieTabData: Array<TabData> = [{
    name: "推荐",
    icon: $r("app.media.recommend"),
    contentBuilder: wrapBuilder(MovieRecommendPageBuilder)
  },
    {
      name: "资料库",
      icon: $r("app.media.library"),
      contentBuilder: wrapBuilder(MovieListDataPageBuilder)
    },
    {
      name: "集合",
      icon: $r("app.media.collection"),
      contentBuilder: wrapBuilder(MovieCollectionListDataPageBuilder)
    },
    {
      name: "演员",
      icon: $r("app.media.actor"),
      contentBuilder: wrapBuilder(MovieActorListDataPageBuilder)
    },
    {
      name: "收藏",
      icon: $r("app.media.favorite"),
      contentBuilder: wrapBuilder(MovieFavoriteListDataPageBuilder)
    },
    {
      name: "统计",
      icon: $r("app.media.statistics"),
      contentBuilder: wrapBuilder(MovieStatisticsListDataPageBuilder)
    }]

  async aboutToAppear(): Promise<void> {

    WindowUtils.showStatus()
    WindowUtils.updateStatusNavHeight()

    let exitAppLifecycle: ExitAppLifecycle = HMRouterMgr.getCurrentLifecycleOwner()?.getLifecycle() as ExitAppLifecycle
    this.drawerViewModel = exitAppLifecycle.drawerViewModel

    await this.drawerViewModel.init();
    logInfo(LogConstants.component, `主页面初始化 ${JSON.stringify(this.drawerViewModel)}`)

    this.currLibrary = this.drawerViewModel.libraryList[0]


  }

  @Builder
  content() {
    Column() {
      if (this.currLibrary?.type === 1) {
        EntityIndexPage({
          tabData: this.movieTabData
        }).layoutWeight(1)
      } else if (this.currLibrary?.type === 2) {
        EntityIndexPage({
          tabData: this.cartoonTabData
        }).layoutWeight(1)
      } else if (this.currLibrary?.type === 3) {
        EntityIndexPage({
          tabData: this.tvTabData
        }).layoutWeight(1)
      }
      Line().height(this.navHeight).visibility(Visibility.Hidden)
    }.height("100%").width("100%").backgroundColor($r("app.color.background_color1"))
  }

  build() {
    SideBarContainer(SideBarContainerType.Overlay) {
      //左侧
      Column() {
        SideBarContent()
      }
      .width('100%')
      .height('100%')
      .offset({
        y: 0
      , x: this.drawerViewModel.offsetX
      })
      .gesture(PanGesture({ direction: PanDirection.Horizontal })
        .onActionUpdate((event: GestureEvent) => {
          logInfo(LogConstants.component, `${event.offsetX}`)
          this.drawerViewModel.offsetXPan(event.offsetX)
        })
        .onActionEnd((_: GestureEvent) => {
          this.drawerViewModel.offsetXPanEnd()
        }))

      //内容区域
      Column() {
        Stack() {
          this.content()

          //遮罩层
          if (this.drawerViewModel.sideBarOpen) {
            Column()
              .backgroundColor("#33000000")
              .height("100%")
              .width("100%")
              .onClick(() => {
                this.drawerViewModel.hideSideBar()
              })
          }
        }
      }
      .height("100%")
      .width("100%")

    }
    .controlButton({
      left: 24,
      top: 16,
      width: 24,
      height: 24
    })
    .showSideBar(this.drawerViewModel.sideBarOpen)
    .autoHide(true)
    .showControlButton(false)
    .sideBarWidth(this.currentBreakpoint === "xs" || this.currentBreakpoint === 'sm' ? "85%" : this.drawerViewModel.mdWidth)
    .minSideBarWidth(this.currentBreakpoint === "xs" || this.currentBreakpoint === 'sm' ? "85%" :  this.drawerViewModel.mdWidth)
    .width('100%')
    .onChange((value: boolean) => {
      this.drawerViewModel.sideBarOpen = value;
    })
  }
}

