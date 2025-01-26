
import { VChart } from '@visactor/harmony-vchart';
import { LogConstants } from '../../common/LogConstants';
import { NameCloudReportVO } from '../../model/ChartData';
import { LibraryListResponseVO } from '../../model/LibraryData';
import { ChartData, getNameCloudChartData } from '../../model/MonitorData';
import { ChartService } from '../../service/ChartService';
import { HttpCancel } from '../../utils/HttpUtil';
import { logInfo } from '../../utils/LogUtils';


@Component
export struct NameCloudComponent {
  @Prop spec?: ChartData;
  @Prop @Watch("init") chartWidth: number = 300
  @Prop chartHeight: number = 300
  @Prop @Watch("init") currLibrary: LibraryListResponseVO;
  @Prop libraryType: number;
  @Prop type: string;
  @State loading: boolean = false;
  @Prop httpCancel:HttpCancel=new HttpCancel()
  aboutToDisappear(): void {
    this.httpCancel.cancel()
  }

  async init() {
    this.loading = true;
    let res: Array<NameCloudReportVO> =
      await ChartService.getInstance()
        .nameCloud({
          libraryType: this.currLibrary ? this.currLibrary.type : this.libraryType,
          libraryId: this.currLibrary?.id,
          type: this.type
        },{httpCancel:this.httpCancel})
    this.spec = getNameCloudChartData(res, this.chartWidth, this.chartHeight)
    logInfo(LogConstants.component, `this.spec.dataZoom is ${JSON.stringify(this.spec.dataZoom)} `)
    this.loading = false;
  }

  aboutToAppear(): void {
    this.init()
  }

  build() {
    Column() {
      if (!this.loading) {
        VChart({
          spec: this.spec,
          w: this.chartWidth,
          h: this.chartHeight,
          onChartInitCb: () => {
          },
          onChartReadyCb: () => {
          },
          initOption: {
            theme: "dark"
          },
        })

          .key(this.chartWidth + "")
          .id(this.chartWidth + "");


      } else {
        LoadingProgress()
          .height(50)
          .width(50).color($r("app.color.point_color"))
      }
    }
    .width(this.chartWidth)
    .height(this.chartHeight)
  }
}