import { CommonConstants } from "../../../common/CommonConstants";
import { DrawerHeaderBar } from "../../../components/DrawerHeaderBar";
import { ListPage } from "../../../components/ListPage";
import { LibraryListResponseVO } from "../../../model/LibraryData";
import { MovieListViewModel } from "../../../viewmodel/MovieListViewModel";
import { MovieCardBuild } from "./TabsPage";

@Component
export struct MovieListDataPage {
  @Prop listPageViewModel: MovieListViewModel = new MovieListViewModel()
  @StorageProp('currentBreakpoint') currentBreakpoint: string = 'sm';
  @Consume("currLibrary") library: LibraryListResponseVO;

  build() {
    Column() {
      //头部
      DrawerHeaderBar()

      ListPage({
        libraryId: this.library.id,
        canMultiSelect: true,
        entityCardBuilder: MovieCardBuild,
        listPageViewModel: this.listPageViewModel,
        gridItemHeight: CommonConstants.getBoxConfigType(this.currentBreakpoint).movie.grid.height,
        gridColumnsTemplate: CommonConstants.getBoxConfigType(this.currentBreakpoint).movie.grid.columnsTemplate,

      }).layoutWeight(1)
    }
  }
}