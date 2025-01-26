import { LogConstants } from '../common/LogConstants';
import { BaseEntityData } from '../model/BaseData';
import { LibraryListResponseVO } from '../model/LibraryData';
import { BaseDatasource } from '../utils/BaseDatasource';
import { logInfo } from '../utils/LogUtils';
import { RecommendPageViewModel } from '../viewmodel/base/RecommendPageViewModel';
import { doNothing } from './BaseDetailPage';

@Component
export struct RecommendPage {
  @Prop recommendListViewModel: RecommendPageViewModel
  @Consume("currLibrary") @Watch("onLibraryChange") library: LibraryListResponseVO;
  @StorageProp('currentBreakpoint') currentBreakpoint: string = 'sm';
  @BuilderParam entityCardBuilder: (item: BaseEntityData) => void = doNothing

  aboutToAppear(): void {
    this.init()
  }

  onLibraryChange() {
    if (this.library.type === this.recommendListViewModel.libraryType) {
      logInfo(LogConstants.component,
        `onLibraryChange this.library.id is ${this.library.id} this.library.name:${this.library.name} ,this.getUniqueId() is ${this.getUniqueId()} `)
      this.init()
    }
  }

  async init() {
    this.recommendListViewModel.httpCancel.init()
    this.recommendListViewModel.library = this.library
    this.recommendListViewModel.initData()
  }

  @Builder
  recommend(title: string, continueDatasource: BaseDatasource<BaseEntityData>) {
    Column() {
      Text(title)
        .fontColor("#fff")
        .width("100%")
        .textAlign(TextAlign.Start)
      List({ space: 5 }) {
        LazyForEach(continueDatasource, (item: BaseEntityData) => {
          ListItem() {
            // MovieCard({ data: item })
            this.entityCardBuilder(item)
          }

          .padding(5)
          .width(this.currentBreakpoint === "sm" ? 130 : 180)
          .height("100%")
        }, (item: BaseEntityData) => JSON.stringify(item))
      }
      .scrollBar(BarState.Off)
      .width("100%")
      .height(this.currentBreakpoint === "sm" ? 200 : 300)
      .listDirection(Axis.Horizontal)
    }
  }

  build() {
    Column() {
      List() {
        ListItem() {
          this.recommend("继续观看", this.recommendListViewModel.continueDatasource)
        }

        ListItem() {
          this.recommend(`最近添加的${this.recommendListViewModel.entityName}`,
            this.recommendListViewModel.lastAddDatasource)
        }

        ListItem() {
          this.recommend(`未播放的${this.recommendListViewModel.entityName}`,
            this.recommendListViewModel.unViewDatasource)
        }

        ListItem() {
          this.recommend(`最近播放的${this.recommendListViewModel.entityName}`,
            this.recommendListViewModel.lastViewDatasource)
        }
      }
      .height("100%")
      .width("100%")

    }
    .padding(10)
    .backgroundColor($r("app.color.background_color3"))
    .layoutWeight(1)
  }
}