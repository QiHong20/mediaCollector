import _ from '@wolfx/lodash';
import { CommonConstants } from '../common/CommonConstants';
import { LogConstants } from '../common/LogConstants';
import { MoviePreviewItemVO, MoviePreviewListResponseVO } from '../model/MovieData';
import { BaseDatasource } from '../utils/BaseDatasource';
import { logInfo } from '../utils/LogUtils';
import { PreviewCard } from './card/PreviewCard';
import { CustomSelect } from './CustomSelect';

@Component
export struct VideoPreviewList {
  private previewListScroller = new Scroller()
  @Prop previewList: Array<MoviePreviewListResponseVO> = []
  previewDatasource: BaseDatasource<MoviePreviewItemVO> = new BaseDatasource();
  @StorageProp('currentBreakpoint') currentBreakpoint: string = 'sm';
  private startIndex?: VisibleListContentInfo;
  private endIndex?: VisibleListContentInfo;
  @Prop title: string = '预览'
  previewNameList: Array<SelectOption> = []

  aboutToAppear(): void {
    this.previewNameList = this.previewList.map(v => {
      let a: SelectOption = {
        value: v.fileName
      }
      return a;
    })
    this.previewDatasource.setData(this.previewList[0].list.map(v => {
      return _.assign(new MoviePreviewItemVO(), v)
    }))


  }

  build() {
    Column({ space: 10 }) {

      if (this.previewNameList.length > 1) {
        Row({ space: 10 }) {
          Text(this.title)
            .fontSize(14)
            .fontColor("#fff")
          CustomSelect({
            selectOption: this.previewNameList,
            onSelect: (index: number) => {
              this.previewDatasource.setData(this.previewList[index].list.map(v => {
                return _.assign(new MoviePreviewItemVO(), v)
              }))

            }
          })
            .layoutWeight(1)
        }
      } else {
        Text(this.title)
          .fontSize(14)
          .fontColor("#fff")
      }
      List({ space: 5, scroller: this.previewListScroller }) {
        LazyForEach(this.previewDatasource, (item: MoviePreviewItemVO, index: number) => {
          ListItem() {
            PreviewCard({ data: item, showVideo: item.showVideo })
          }

          .padding(5)
          .width(CommonConstants.getBoxConfigType(this.currentBreakpoint).preview.line.width)
          .height("100%")
        }, (item: MoviePreviewItemVO) => JSON.stringify(item))
      }
      .scrollBar(BarState.Off)
      .onScrollVisibleContentChange((start: VisibleListContentInfo, end: VisibleListContentInfo) => {

        this.startIndex = start;
        this.endIndex = end;
        this.checkPlay()

      })
      .onScrollStop(() => {
        this.checkPlay()
      })
      .width("100%")
      .height((CommonConstants.getBoxConfigType(this.currentBreakpoint).preview.line.width) *
        (this.previewList[0].height / this.previewList[0].width))
      .listDirection(Axis.Horizontal)
    }
    .alignItems(HorizontalAlign.Start)
  }

  checkPlay() {
    if (!this.startIndex || !this.endIndex) {
      return
    }
    let startRect = this.previewListScroller.getItemRect(this.startIndex?.index)
    let endRect = this.previewListScroller.getItemRect(this.endIndex?.index)
    logInfo(LogConstants.component,
      `startRect  xis ${startRect.x} yis ${startRect.y} endRect xis ${endRect.x} yis ${endRect.y}`)
    logInfo(LogConstants.component,
      `onScrollVisibleContentChange start is ${this.startIndex?.index} end is ${this.endIndex?.index}`)


    let showIndex = startRect!.x >= 0 ? this.startIndex.index : this.startIndex.index + 1
    this.previewDatasource.data.forEach((item, index) => {
      if (item.showVideo && index !== showIndex) {
        item.showVideo = false;
      }
    })
    this.previewDatasource.data[showIndex].showVideo = true
  }
}