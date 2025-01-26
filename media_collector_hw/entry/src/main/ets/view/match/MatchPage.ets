import { HMRouter, HMRouterMgr } from '@hadss/hmrouter';
import { ClickUtil } from '@pura/harmony-utils';
import { CommonConstants } from '../../common/CommonConstants';
import { LogConstants } from '../../common/LogConstants';
import { BaseDetailPage } from '../../components/BaseDetailPage';
import { MatchCard } from '../../components/card/MatchCard';
import { DialogUtils } from '../../utils/DialogUtils';
import { SubmitButton } from '../../components/SubmitButton';
import { PageConstant } from '../../constant/PageConstant';
import { MatchListResponseVO } from '../../model/MatchPageData';
import { MatchLabelModifier } from '../../style/MatchPageStyle';
import { logInfo } from '../../utils/LogUtils';
import { MatchPageViewModel } from '../../viewmodel/MatchPageViewModel';
import { CustomSelect } from '../../components/CustomSelect';


export interface MatchPageParam {
  /**
   * 类型 1 电影 2 电视剧
   */
  type: number;
  /**
   * 刮削类型
   */
  scraperType?:number;
  entityId: number;
  title: string;
  list?: Array<MatchListResponseVO>;
}


@Component
@HMRouter({ pageUrl: PageConstant.Match_Page })
export struct MatchPage {
  @State matchPageViewModel: MatchPageViewModel = new MatchPageViewModel();
  @StorageProp('currentBreakpoint') currentBreakpoint: string = 'sm';

  aboutToAppear(): void {
    let matchPageParam: MatchPageParam = HMRouterMgr.getCurrentParam() as MatchPageParam;
    this.matchPageViewModel.init(matchPageParam)
  }

  aboutToDisappear(): void {
    this.matchPageViewModel.destroy()
  }

  @Builder
  contentBuilder() {
    Column() {
      GridRow({
        columns: 12,
        gutter: { x: 10, y: 10 },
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
            md: 6,
            lg: 6
          },
          offset: 0,
          order: 0
        }) {
          Column({ space: 10 }) {
            Text("名称").fontColor($r("app.color.text_color1"))
              .attributeModifier(new MatchLabelModifier())

            TextInput({ text: this.matchPageViewModel.title })
              .onChange(v => {
                this.matchPageViewModel.title = v
              })
              .fontColor("#fff")
              .backgroundColor($r("app.color.background_color1"))
              .width("100%")
          }
          .alignItems(HorizontalAlign.Start)
          .width("100%")
        }

        GridCol({
          span: {
            xs: 12,
            sm: 12,
            md: 6,
            lg: 6
          },
          offset: 0,
          order: 0
        }) {
          Column({ space: 10 }) {
            Text("年份").fontColor($r("app.color.text_color1"))
              .attributeModifier(new MatchLabelModifier())

            TextInput({ text: this.matchPageViewModel.year })
              .onChange(v => {
                this.matchPageViewModel.year = v
              })
              .fontColor("#fff")
              .backgroundColor($r("app.color.background_color1"))
              .width("100%")
          }
          .alignItems(HorizontalAlign.Start)
          .width("100%")
        }

        GridCol({
          span: {
            xs: 12,
            sm: 12,
            md: 6,
            lg: 6
          },
          offset: 0,
          order: 0
        }) {
          Column({ space: 10 }) {
            Text("来源")
              .attributeModifier(new MatchLabelModifier())
            CustomSelect({
              selectOption: this.matchPageViewModel.scraperList,
              onSelect: (index: number) => {
                this.matchPageViewModel.selectScraper(index)
              },
              selectBackgroundColor: $r("app.color.background_color1"),
              selectBorderRadius: 20,
              selectHeight: 40
            })


          }
          .alignItems(HorizontalAlign.Start)
          .width("100%")
        }

        GridCol({
          span: {
            xs: 12,
            sm: 12,
            md: 6,
            lg: 6
          },
          offset: 0,
          order: 0
        }) {
          Column({ space: 10 }) {

            Text("操作")
              .visibility(Visibility.Hidden)
              .attributeModifier(new MatchLabelModifier())
            SubmitButton({
              title: "搜索",
              loading: this.matchPageViewModel.loading
            })
              .width("100%")
              .height(45)
              .borderRadius(10)
              .clip(true)
              .onClick(async () => {
                this.getUIContext().getFocusController().clearFocus();
                ClickUtil.debounce(async () => {
                  this.matchPageViewModel.search()
                }, 200, "searchMatch")
              })
          }
          .alignItems(HorizontalAlign.Start)
          .width("100%")
        }

        GridCol({
          span: {
            xs: 12,
            sm: 12,
            md: 12,
            lg: 12
          },
          offset: 0,
          order: 0
        }) {
          Grid() {
            LazyForEach(this.matchPageViewModel.searchList, (item: MatchListResponseVO) => {
              GridItem() {
                MatchCard({ data: item })
              }
              .onClick(() => {
                logInfo(LogConstants.component, 'onClick');

                DialogUtils.openConfirmDialog(this.getUIContext(), {
                  title: `是否匹配该影片`,
                  onConfirm: async () => {
                    await this.matchPageViewModel.bind(item)

                  },
                  onCancel() {
                  }
                })
              })
              .height(CommonConstants.getBoxConfigType(this.currentBreakpoint).match.grid.height)

            }, (item: MatchListResponseVO) => JSON.stringify(item))
          }
          .columnsTemplate(CommonConstants.getBoxConfigType(this.currentBreakpoint).match.grid.columnsTemplate)

          .columnsGap(10)
          .nestedScroll({ scrollForward: NestedScrollMode.PARENT_FIRST, scrollBackward: NestedScrollMode.SELF_FIRST })
          .rowsGap(10)
          .scrollBar(BarState.Off)
          .height("100%")
          .width("100%")

          // .padding({ top: 2, left: 16, right: 16 })
        }
      }
    }
    .padding(10)
  }

  build() {
    BaseDetailPage({
      title: "匹配",
      /*      backgroundImageUrl: ResourceService.getInstance()
              .getCollectionPosterUrl({
                width: 1080,
                quality: 0.1,
                id: this.collectionDetailViewModel.collectionId,
                version: this.collectionDetailViewModel.collectionInfoData.backgroundVersion
              }),*/
      detailBuilder: () => {
        this.contentBuilder();
      },
      paddingHeader: true,
      needRefresh: false,
    })
      .width("100%")
      .height("100%")
  }
}