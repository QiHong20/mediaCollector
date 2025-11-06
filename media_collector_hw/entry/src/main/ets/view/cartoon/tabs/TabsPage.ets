import { CartoonCard } from '../../../components/card/CartoonCard'
import { DrawerHeaderBar } from '../../../components/DrawerHeaderBar'
import { CollectionCard } from '../../../components/card/CollectionCard'
import { ListPage } from '../../../components/ListPage'
import { BaseEntityData } from '../../../model/BaseData'
import { CartoonListResponseVO, CartoonPageShowVO } from '../../../model/CartoonData'
import { CollectionListResponseVO } from '../../../model/CollectionData'
import { CartoonListViewModel } from '../../../viewmodel/CartoonListViewModel'
import { CollectionListViewModel } from '../../../viewmodel/CollectionListViewModel'
import { CartoonRecommendListViewModel } from '../../../viewmodel/CartoonRecommendPageViewModel'
import { RecommendPage } from '../../../components/RecoomendPage'
import { CollectionCardBuild } from '../../movie/tabs/TabsPage'
import { CommonConstants } from '../../../common/CommonConstants'
import { LibraryListResponseVO } from '../../../model/LibraryData'
import { NameCloudComponent } from '../../statistics/Charts'
import { CartoonFavoriteListViewModel } from '../../../viewmodel/CartoonFavoriteListViewModel'
import { SheetDialogParam } from '../../../utils/dialog/Sheet'
import { CartoonPageCard } from '../../../components/card/CartoonPageCard'
import { CartoonViewVO } from '../../cartoonViewer/CartoonViewerPage'
import { HMRouterMgr } from '@hadss/hmrouter'
import { PageConstant } from '../../../constant/PageConstant'
import { ResourceService } from '../../../service/ResourceService'
import { FileUtils } from '../../../utils/FileUtils'
import { ShareUtils } from '../../../utils/ShareUtils'
import { WindowUtils } from '../../../utils/WindowUtils'
import { MD5, ToastUtil } from '@pura/harmony-utils'
import { DialogUtils } from '../../../utils/DialogUtils'
import { CartoonDetailPageParam } from '../detail/CartoonDetailPage'
import { UserFavoriteService } from '../../../service/UserFavoriteService'

@Builder
function CartoonCardBuild(data: BaseEntityData) {
  if ((data as CartoonListResponseVO).isCollections) {
    CollectionCard({ data: data as CollectionListResponseVO })
  } else {
    CartoonCard({ data: data as CartoonListResponseVO })
  }

}


@Component
export struct CartoonCollectionDataPage {
  @Prop listPageViewModel: CollectionListViewModel = new CollectionListViewModel()
  @Consume("currLibrary") library: LibraryListResponseVO;

  build() {
    Column() {
      //头部
      DrawerHeaderBar()
      ListPage({
        libraryId: this.library.id,
        entityCardBuilder: CollectionCardBuild,
        listPageViewModel: this.listPageViewModel,
      }).layoutWeight(1)
    }
  }
}

@Builder
export function CartoonFavoriteCardBuild(data: BaseEntityData) {
  CartoonPageCard({
    data: data as CartoonPageShowVO,
    showFavoriteIcon: false,
    onClickHandle: () => {

      let param: CartoonViewVO = {
        cartoonId: (data as CartoonPageShowVO).cartoonId,
        pageId: (data as CartoonPageShowVO).id,
      }
      HMRouterMgr.push({ pageUrl: PageConstant.CartoonViewerPage, param: param })


    },
    onLongPressHandle: (cartoonPageShowData) => {
      let param: SheetDialogParam = new SheetDialogParam([{
        name: "跳转主页",
        handler: (operate) => {
          let pageParam: CartoonDetailPageParam = {
            id: (data as CartoonPageShowVO).cartoonId,
          }
          HMRouterMgr.push({ pageUrl: PageConstant.CARTOON_DETAIL, param: pageParam })
          operate.close();
        }
      }, {
        name: "分享",
        handler: async (operate) => {
          operate.close();
          let downloadUrl = ResourceService.getInstance()
            .getCartoonPageDownloadUrl({
              id: cartoonPageShowData.id
            })
          // 下载
          let data = await ResourceService.getInstance()
            .getResource(downloadUrl)
          //保存临时位置
          let uri = await FileUtils.saveTempFile(WindowUtils.context, MD5.digestSync(downloadUrl) + ".jpg", data)
          //分享
          ShareUtils.shareImage(WindowUtils.context, uri)

        }
      },
        {
          name: "下载",
          handler: async (operate) => {
            operate.close();
            let downloadUrl = ResourceService.getInstance()
              .getCartoonPageDownloadUrl({
                id: cartoonPageShowData.id
              })
            // 下载
            let data = await ResourceService.getInstance()
              .getResource(downloadUrl)
            if(await FileUtils.saveFileToDownloadDirectory(WindowUtils.getUiContext().getHostContext() as Context,data,"",cartoonPageShowData.fileName)){
              ToastUtil.showShort("下载成功")
            }else{
              ToastUtil.showShort("下载失败")
            }

          }
        },{
        name: (data as CartoonPageShowVO).isFavorite === 1 ? "取消收藏" : "收藏",
        handler: async (operate) => {
          operate.close();
          if ((data as CartoonPageShowVO).isFavorite === 1) {
            let temp = (data as CartoonPageShowVO)
            await UserFavoriteService.getInstance().cancelCartoonPage(temp.id)
            temp.isFavorite = 0;
          } else {
            let temp = (data as CartoonPageShowVO)
            await UserFavoriteService.getInstance().addCartoonPage(temp.id)
            temp.isFavorite = 1;
          }
        }
      }]);
      DialogUtils.openSheetDialog(WindowUtils.getUiContext(), param)


    }
  })


}

@Component
export struct CartoonFavoriteDataPage {
  @Prop listPageViewModel: CartoonFavoriteListViewModel = new CartoonFavoriteListViewModel()
  @Consume("currLibrary") library: LibraryListResponseVO;

  build() {
    Column() {
      //头部
      DrawerHeaderBar()
      ListPage({
        libraryId: this.library.id,
        entityCardBuilder: CartoonFavoriteCardBuild,
        listPageViewModel: this.listPageViewModel
      }).layoutWeight(1)
    }
  }
}


@Component
export struct CartoonStatisticsDataPage {
  @Consume("currLibrary") currLibrary: LibraryListResponseVO;
  @StorageProp('currentBreakpoint') currentBreakpoint: string = 'sm';
  @StorageProp("windowWidth") windowWidth: number = 0;

  getNameCloudWidth() {
    if (this.currentBreakpoint !== 'xs' && this.currentBreakpoint !== 'sm') {
      return this.windowWidth / 2 - 10
    } else {
      return this.windowWidth - 10
    }
  }

  build() {
    Column() {
      //头部
      DrawerHeaderBar()
      Grid() {
        GridItem() {
          Column() {
            Text("作者")
              .fontColor("#fff")
              .width("100%")
              .textAlign(TextAlign.Start)
            NameCloudComponent({
              chartWidth: this.getNameCloudWidth(),
              chartHeight: this.getNameCloudWidth(),
              currLibrary: this.currLibrary,
              type: "author"
            })

          }
        }
        .padding(10)

        GridItem() {
          Column() {
            Text("标签")
              .fontColor("#fff")
              .width("100%")
              .textAlign(TextAlign.Start)
            NameCloudComponent({
              chartWidth: this.getNameCloudWidth(),
              chartHeight: this.getNameCloudWidth(),
              currLibrary: this.currLibrary,
              type: "tag"
            })
          }
        }
        .padding(10)

      }
      .columnsTemplate(this.currentBreakpoint != 'sm' && this.currentBreakpoint != 'xs' ? '1fr 1fr' : '1fr')
      .columnsGap(10)
      .rowsGap(10)
      .scrollBar(BarState.Off)
      .layoutWeight(1)
      .width("100%")
      .backgroundColor($r("app.color.background_color3"))

    }
  }
}

@Component
export struct CartoonRecommendDataPage {
  @Prop listPageViewModel: CartoonRecommendListViewModel = new CartoonRecommendListViewModel()

  build() {
    Column() {
      //头部
      DrawerHeaderBar()
      RecommendPage({
        recommendListViewModel: this.listPageViewModel,
        entityCardBuilder: CartoonCardBuild
      });
    }
  }
}

@Component
export struct CartoonListDataPage {
  @State listPageViewModel: CartoonListViewModel = new CartoonListViewModel()
  @StorageProp('currentBreakpoint') currentBreakpoint: string = 'sm';
  @Consume("currLibrary") library: LibraryListResponseVO;

  build() {
    Column() {
      //头部
      DrawerHeaderBar()
      ListPage({
        libraryId: this.library.id,
        canMultiSelect: true,
        entityCardBuilder: CartoonCardBuild,
        listPageViewModel: this.listPageViewModel,
        gridItemHeight: CommonConstants.getBoxConfigType(this.currentBreakpoint).cartoon.grid.height,
        gridColumnsTemplate: CommonConstants.getBoxConfigType(this.currentBreakpoint).cartoon.grid.columnsTemplate,

      })
        .layoutWeight(1)
    }
  }
}