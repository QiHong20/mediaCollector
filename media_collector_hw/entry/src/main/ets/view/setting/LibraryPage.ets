import { HMRouter } from '@hadss/hmrouter';
import { CommonConstants } from '../../common/CommonConstants';
import { BaseDetailPage } from '../../components/BaseDetailPage';
import { LibraryCard } from '../../components/card/LibraryCard';
import { SettingPageConstant } from '../../constant/SettingPageConstant';
import { LibraryListResponseVO } from '../../model/LibraryData';
import { LibraryManagerViewModel } from '../../viewmodel/LibraryManagerViewModel';


@Component
@HMRouter({ pageUrl: SettingPageConstant.LibraryPage, singleton: true })
export struct MonitorPage {
  @StorageProp('currentBreakpoint') currentBreakpoint: string = 'sm';
  @State libraryManagerViewModel: LibraryManagerViewModel = new LibraryManagerViewModel()

  async aboutToAppear(): Promise<void> {
    this.libraryManagerViewModel.init()
  }

  @Builder
  contentBuilder() {
    Grid() {
      LazyForEach(this.libraryManagerViewModel.list, (item: LibraryListResponseVO) => {
        GridItem() {
          LibraryCard({ data: item })
        }
        .height(CommonConstants.getBoxConfigType(this.currentBreakpoint).library.grid.height)

      }, (item: LibraryListResponseVO) => JSON.stringify(item))
    }
    .columnsTemplate(CommonConstants.getBoxConfigType(this.currentBreakpoint).library.grid.columnsTemplate)
    .columnsGap(10)
    // .nestedScroll({ scrollForward: NestedScrollMode.PARENT_FIRST, scrollBackward: NestedScrollMode.SELF_FIRST })
    .rowsGap(10)
    .padding(10)
    .scrollBar(BarState.Off)
    .height("100%")
    .width("100%")
  }

  @Builder
  wrapperContentBuilder() {
    Stack() {
      this.contentBuilder()

      RelativeContainer() {
        if (this.libraryManagerViewModel.loading) {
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
      .width("100%").hitTestBehavior(HitTestMode.None)

    }
    .alignContent(Alignment.TopStart)
    .width("100%")
  }

  build() {
    BaseDetailPage({
      title: "库管理",
      // backgroundImageUrl: ResourceService.getInstance()
      //   .getMovieBackgroundUrl({
      //     id: this.movieDetailViewModel.movieId,
      //     version: this.movieDetailViewModel.data.backgroundVersion
      //   }),
      paddingHeader: true,
      detailBuilder: () => {
        this.wrapperContentBuilder();
      },
    })
      .width("100%")
      .height("100%")
  }
}
