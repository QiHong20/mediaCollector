import { HMRouter, HMRouterMgr } from '@hadss/hmrouter';

import { PageConstant } from '../../constant/PageConstant';
import { BaseDetailPage } from '../../components/BaseDetailPage';
import {
  AddHeadFilter,
  AddTailFilter,
  BatchRenamePageViewModel,
  RegExpReplaceFilter,
  RenameFilter,
  ReplaceFilter
} from '../../viewmodel/BatchRenamePageViewModel';
import { BatchRenameCard } from '../../components/card/BatchRenameCard';
import { CommonConstants } from '../../common/CommonConstants';
import { EditValueModifier } from '../../style/EditStyle';
import { logInfo } from '../../utils/LogUtils';
import { LogConstants } from '../../common/LogConstants';
import { SubmitButton } from '../../components/SubmitButton';


export class EntityRenameData {
  id: number = 0;
  title: string = '';
  titleAfter: string = ''
}

@Observed
export class EntityRenameCardData {
  id: number = 0;
  originalTitle: string = '';
  title: string = '';
  titleAfter: string = ''
  readonly handle: BatchRenamePageViewModel

  constructor(handle: BatchRenamePageViewModel) {
    this.handle = handle
  }


  changeTitle(title: string) {
    this.title = title;
    this.titleAfter = this.handle.handleTitle(title)
  }
}


export interface BatchRenamePageParam {
  data: Array<EntityRenameData>;
  libraryId: number;
  type: number;
}

@HMRouter({ pageUrl: PageConstant.BatchRename })
@Component
export struct BatchRenamePage {
  @State batchRenamePageViewModel: BatchRenamePageViewModel = new BatchRenamePageViewModel()
  @StorageProp("navHeight") navHeight: number = 0;
  @StorageProp('currentBreakpoint') currentBreakpoint: string = 'sm';

  aboutToAppear(): void {
    this.batchRenamePageViewModel.init(HMRouterMgr.getCurrentParam() as BatchRenamePageParam)
  }

  @Builder
  operateBox() {
    Column() {
      Row({ space: 5 }) {
        Button("普通替换")
          .fontSize(12)
          .height(35)
          .backgroundColor($r("app.color.background_color1"))
          .padding(10)
          .onClick(() => {
            this.batchRenamePageViewModel.addFilter(new ReplaceFilter(this.batchRenamePageViewModel))
            logInfo(LogConstants.component, `${this.batchRenamePageViewModel.filterList.length}`)
          })

        Button("正则替换")
          .fontSize(12)
          .height(35)

          .backgroundColor($r("app.color.background_color1"))
          .padding(10)
          .onClick(() => {
            this.batchRenamePageViewModel.addFilter(new RegExpReplaceFilter(this.batchRenamePageViewModel))
            logInfo(LogConstants.component, `${this.batchRenamePageViewModel.filterList.length}`)
          })

        Button("添加前缀")
          .height(35)
          .fontSize(12)
          .backgroundColor($r("app.color.background_color1"))
          .padding(10)
          .onClick(() => {
            this.batchRenamePageViewModel.addFilter(new AddHeadFilter(this.batchRenamePageViewModel))
            logInfo(LogConstants.component, `${this.batchRenamePageViewModel.filterList.length}`)
          })
        Button("添加后缀")
          .backgroundColor($r("app.color.background_color1"))
          .fontSize(12)
          .height(35)
          .padding(10)
          .onClick(() => {
            this.batchRenamePageViewModel.addFilter(new AddTailFilter(this.batchRenamePageViewModel))
            logInfo(LogConstants.component, `${this.batchRenamePageViewModel.filterList.length}`)
          })
      }.width("100%")

      .alignItems(VerticalAlign.Center)
      .justifyContent(FlexAlign.SpaceAround)

      SubmitButton({ title: "保存", loading: this.batchRenamePageViewModel.loading })
        .margin({ top: 10, bottom: 10 })
        .onClick(() => {
          if (this.batchRenamePageViewModel.loading) {
            return
          }
          this.batchRenamePageViewModel.save();
        })
    }
    .width("100%")
    .padding(5)
    .backgroundColor($r("app.color.background_color3"))

    // Text(`${this.batchRenamePageViewModel.filterListLength}`)
    //   .fontColor("#fff")
    //   .fontSize(14)
    //   .width("100%")
    ForEach(this.batchRenamePageViewModel.filterList, (item: RenameFilter, index: number) => {
      if (item instanceof ReplaceFilter || item instanceof RegExpReplaceFilter) {
        Column({ space: 10 }) {


          Row() {
            Text(item instanceof ReplaceFilter ? "简单替换" : "正则替换")
              .fontColor("#fff")
              .fontSize(14)
            Blank()
            Image($r("app.media.delete"))
              .fillColor($r("app.color.point_color"))
              .height(20)
              .width(20)
              .onClick(() => {
                this.batchRenamePageViewModel.deleteFilter(index)

              })
          }.width("100%")

          TextInput({ text: item.target })
            .attributeModifier(new EditValueModifier())
            .onChange((v => {
              item.changeTarget(v)
            }))
          Image($r("app.media.select_down"))
            .fillColor("#fff")
            .height(20)
            .width(20)
          TextInput({ text: item.dest })
            .attributeModifier(new EditValueModifier())
            .onChange((v => {
              item.changeDest(v)
            }))

        }.width("100%")
        .padding(10)
        .backgroundColor($r("app.color.background_color3"))
        .alignItems(HorizontalAlign.Center)
      } else if (item instanceof AddHeadFilter || item instanceof AddTailFilter) {
        Column({ space: 10 }) {
          Row() {
            Text(item instanceof AddHeadFilter ? "添加前缀" : "添加后缀")
              .fontColor("#fff")
              .fontSize(14)
            Blank()
            Image($r("app.media.delete"))
              .fillColor($r("app.color.point_color"))
              .height(20)
              .width(20)
              .onClick(() => {

                this.batchRenamePageViewModel.deleteFilter(index)

              })
          }.width("100%")

          TextInput({ text: item.content })
            .attributeModifier(new EditValueModifier())
            .onChange((v => {
              item.changeContent(v)
            }))

        }.width("100%")
        .padding(10)
        .backgroundColor($r("app.color.background_color3"))
        .alignItems(HorizontalAlign.Center)
      }
    }, (item: RenameFilter, index: number) => item.id)


  }

  @Builder
  contentBuilder() {
    Column() {
      this.operateBox()
      Grid() {
        LazyForEach(this.batchRenamePageViewModel.list, (item: EntityRenameCardData) => {
          GridItem() {
            BatchRenameCard({ data: item })
          }
          .height(CommonConstants.getBoxConfigType(this.currentBreakpoint).batchRename.grid.height)

        }, (item: EntityRenameCardData) => item.id + item.originalTitle)
      }
      .columnsTemplate(CommonConstants.getBoxConfigType(this.currentBreakpoint).batchRename.grid.columnsTemplate)
      .columnsGap(10)
      .nestedScroll({ scrollForward: NestedScrollMode.PARENT_FIRST, scrollBackward: NestedScrollMode.SELF_FIRST })
      .rowsGap(10)
      .padding(10)
      .scrollBar(BarState.Off)
      .height("100%")
      .width("100%")
    }

  }

  @Builder
  wrapperContentBuilder() {
    Stack() {
      this.contentBuilder()

      RelativeContainer() {
        if (this.batchRenamePageViewModel.loading) {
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
      title: "批量修改名称",
      // backgroundImageUrl: ResourceService.getInstance()
      //   .getMovieBackgroundUrl({
      //     id: this.movieDetailViewModel.movieId,
      //     version: this.movieDetailViewModel.data.backgroundVersion
      //   }),
      customBackgroundColor: $r("app.color.background_color1"),
      paddingHeader: true,
      detailBuilder: () => {
        this.wrapperContentBuilder();
      },
    })
      .width("100%")
      .height("100%")
  }
}