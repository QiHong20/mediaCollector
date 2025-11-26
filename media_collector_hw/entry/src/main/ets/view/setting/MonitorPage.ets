import { HMRouter } from '@hadss/hmrouter';
import { BaseDetailPage } from '../../components/BaseDetailPage';
import { SettingPageConstant } from '../../constant/SettingPageConstant';
import { MonitorService } from '../../service/MonitorService';
import {
  ChartData,
  ChartDataDataValues,
  CPUInfo,
  getLineChartData,
  getNameCloudChartData,
  MemoryUseReportVO,
  NetworkUsedInfoVO
} from '../../model/MonitorData';
import { DateUtil, LogUtil } from '@pura/harmony-utils';
import { CommonConstants } from '../../common/CommonConstants';
import { ChartService } from '../../service/ChartService';
import { NameCloudReportVO } from '../../model/ChartData';
import { VChart } from '@visactor/harmony-vchart';
import { HttpCancel } from '../../utils/HttpUtil';
import { LogMonitor } from './tab/LogMonitor';
import { DateUtils } from '../../utils/DateUtils';


@Component
@HMRouter({ pageUrl: SettingPageConstant.MonitorPage, singleton: true })
export struct MonitorPage {
  controller: TabsController = new TabsController()
  @State currIndex: number = 0
  @StorageProp("windowWidth") windowWidth: number = 0;
  @StorageProp("windowHeight") @Watch("widthChange") windowHeight: number = 0;
  @StorageProp('currentBreakpoint') currentBreakpoint: string = 'sm';
  @StorageProp("statusHeight") statusHeight: number = 0;
  @StorageProp("navHeight") navHeight: number = 0;
  @State chartWidth: number = 300
  @State chartHeight: number = 300
  private tabHeight: number = 60

  getWidth(): number {
    if (this.currentBreakpoint !== "sm" && this.currentBreakpoint !== "xs") {
      return this.windowWidth - 240
    } else {
      return this.windowWidth
    }

  }

  getHeight(): number {
    return this.windowHeight - this.navHeight - this.statusHeight - this.tabHeight - CommonConstants.header_height

  }

  widthChange() {
    this.init()
  }

  async init() {
    this.chartWidth = this.getWidth();
    this.chartHeight = this.getHeight()
    LogUtil.info(`windowWidth width is ${this.windowWidth} windowHeight is ${this.windowHeight}`)
    LogUtil.info(`chart width is ${this.chartWidth} height is ${this.chartHeight}`)
  }

  async aboutToAppear(): Promise<void> {
    this.init()
  }

  @Builder
  tabBar(title: string, icon: Resource, index: number) {
    Column() {

      Image(icon)
        .fillColor(this.currIndex === index ? $r("app.color.text_color_selected") :
        $r("app.color.text_color_unselected"))
        .layoutWeight(1)
        .padding(12)
      Text(title)
        .fontSize(12)
        .fontColor(this.currIndex === index ? $r("app.color.text_color_selected") :
        $r("app.color.text_color_unselected"))
    }
    .alignItems(HorizontalAlign.Center)
    .height(this.tabHeight)

  }

  @Builder
  contentBuilder() {
    Column() {
      Tabs({ barPosition: BarPosition.Start, controller: this.controller, index: this.currIndex }) {
        TabContent() {
          LogMonitor()
        }
        .width("100%")
        .height("100%")
        // .padding({ bottom: this.tabHeight })
        .tabBar(this.tabBar("log", $r("app.media.setting"), 0))


        // TabContent() {
        //   CpuMonitor({ chartWidth: this.chartWidth, chartHeight: this.chartHeight })
        // }
        // .width("100%")
        // .height("100%")
        // // .padding({ bottom: this.tabHeight })
        // .tabBar(this.tabBar("cpu", $r("app.media.setting"), 1))
        //
        // TabContent() {
        //   MemoryMonitor({ chartWidth: this.chartWidth, chartHeight: this.chartHeight })
        // }
        // .width("100%")
        // .height("100%")
        // // .padding({ bottom: this.tabHeight })
        // .tabBar(this.tabBar("memory", $r("app.media.setting"), 2))
        //
        // TabContent() {
        //   NetworkMonitor({ chartWidth: this.chartWidth, chartHeight: this.chartHeight })
        // }
        // .width("100%")
        // .height("100%")
        // // .padding({ bottom: this.tabHeight })
        // .tabBar(this.tabBar("network", $r("app.media.setting"), 3))
        //
        // TabContent() {
        //   TagMonitor({ chartWidth: this.chartWidth, chartHeight: this.chartHeight })
        // }
        // .width("100%")
        // .height("100%")
        // // .padding({ bottom: this.tabHeight })
        // .tabBar(this.tabBar("tag", $r("app.media.setting"), 4))


      }
      .barWidth('100%') // 设置TabBar宽度
      .barHeight(this.tabHeight)
      .barPosition(BarPosition.End)
      .barOverlap(false)
      .barBackgroundColor($r("app.color.background_color1"))
      .animationDuration(10)
      .barMode(BarMode.Fixed)
      .width('100%') // 设置Tabs组件宽度
      .height('100%') // 设置Tabs组件高度
      .scrollable(false)
      .onChange((index: number) => {
        this.currIndex = index
      })
    }
    .height("100%")
    .padding({
      bottom: this.navHeight,
      top: CommonConstants.header_height + this.statusHeight
    })

  }

  build() {
    BaseDetailPage({
      detailBuilder: () => {
        this.contentBuilder();
      },
      customBackgroundColor: $r("app.color.background_color1")
    })
      .width("100%")
      .height("100%")

  }
}

@Component
export struct CpuMonitor {
  @Prop spec?: ChartData;
  @Prop @Watch("init") chartWidth: number = 300
  @Prop chartHeight: number = 300
  @Prop loading: boolean = false;
  @Prop httpCancel: HttpCancel = new HttpCancel()

  aboutToDisappear(): void {
    this.httpCancel.cancel()
  }

  async init() {
    this.loading = true
    let res: Array<CPUInfo> = await MonitorService.getInstance().cpu({ httpCancel: this.httpCancel })
    this.spec = getLineChartData(res.map((v: CPUInfo) => {
      let list: Array<ChartDataDataValues> = []
      list.push({ x: v.time, y: v.applicationUseRate, type: "application" })
      list.push({ x: v.time, y: v.systemUseRate, type: "system" })
      return list;
    }).reduce((acc: Array<ChartDataDataValues>, val: Array<ChartDataDataValues>) => acc.concat(val), []),
      this.chartWidth, this.chartHeight,
      {
        orient: 'bottom',

        startValue: DateUtil.getFormatDateStr(DateUtils.addMinutes(new Date(), -5), "yyyy-MM-dd HH:mm:ss"),
      })
    LogUtil.info(`this.spec.dataZoom is ${JSON.stringify(this.spec.dataZoom)} `)
    this.loading = false;
  }

  aboutToAppear(): void {
    this.init()
  }

  build() {
    Row() {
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
            .id(this.chartWidth + "");
        } else {
          LoadingProgress()
            .height(50)
            .width(50)
            .color($r("app.color.point_color"))
        }
      }
      .width('100%')
    }
    .height('100%')
  }
}


@Component
export struct MemoryMonitor {
  @Prop spec?: ChartData;
  @Prop @Watch("init") chartWidth: number = 300
  @Prop chartHeight: number = 300
  @Prop loading: boolean = false;
  @Prop httpCancel: HttpCancel = new HttpCancel()

  aboutToDisappear(): void {
    this.httpCancel.cancel()
  }

  async init() {
    this.loading = true
    let res: Array<MemoryUseReportVO> = await MonitorService.getInstance().memory({ httpCancel: this.httpCancel })
    this.spec = getLineChartData(res.map((v: MemoryUseReportVO) => {
      let list: Array<ChartDataDataValues> = []
      list.push({ x: v.time, y: v.applicationUsed, type: "application" })
      list.push({ x: v.time, y: v.systemUsed, type: "system" })
      // list.push({ x: v.time, y: v.total, type: "total" })
      return list;
    }).reduce((acc: Array<ChartDataDataValues>, val: Array<ChartDataDataValues>) => acc.concat(val), []),
      this.chartWidth, this.chartHeight,
      {
        orient: 'bottom',
        startValue: DateUtil.getFormatDateStr(DateUtils.addMinutes(new Date(), -5), "yyyy-MM-dd HH:mm:ss"),
      })
    LogUtil.info(`this.spec.dataZoom is ${JSON.stringify(this.spec.dataZoom)} `)
    this.loading = false;
  }

  aboutToAppear(): void {
    this.init()
  }

  build() {
    Row() {
      Column() {
        if (this.loading) {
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
            .width(50)
            .color($r("app.color.point_color"))
        }
      }
      .width('100%')
    }
    .height('100%')
  }
}


@Component
export struct NetworkMonitor {
  @Prop spec?: ChartData;
  @Prop @Watch("init") chartWidth: number = 300
  @Prop chartHeight: number = 300
  @Prop loading: boolean = false;
  @Prop httpCancel: HttpCancel = new HttpCancel()

  aboutToDisappear(): void {
    this.httpCancel.cancel()
  }

  async init() {
    this.loading = true
    let res: Array<NetworkUsedInfoVO> = await MonitorService.getInstance().network({ httpCancel: this.httpCancel })
    this.spec = getLineChartData(res.map((v: NetworkUsedInfoVO) => {
      let list: Array<ChartDataDataValues> = []
      list.push({ x: v.time, y: v.downloadKb, type: "download" })
      list.push({ x: v.time, y: v.uploadKb, type: "upload" })
      // list.push({ x: v.time, y: v.total, type: "total" })
      return list;
    }).reduce((acc: Array<ChartDataDataValues>, val: Array<ChartDataDataValues>) => acc.concat(val), []),
      this.chartWidth, this.chartHeight,
      {
        orient: 'bottom',
        startValue: DateUtil.getFormatDateStr(DateUtils.addMinutes(new Date(), -5), "yyyy-MM-dd HH:mm:ss"),
      })
    LogUtil.info(`this.spec.dataZoom is ${JSON.stringify(this.spec.dataZoom)} `)
    this.loading = false;
  }

  aboutToAppear(): void {
    this.init()
  }

  build() {
    Row() {
      Column() {
        if (this.loading) {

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
            .id(this.chartWidth + "");
        } else {
          LoadingProgress()
            .height(50)
            .width(50)
            .color($r("app.color.point_color"))
        }
      }
      .width('100%')
    }
    .height('100%')
  }
}


@Component
export struct TagMonitor {
  @Prop spec?: ChartData;
  @Prop @Watch("init") chartWidth: number = 300
  @Prop chartHeight: number = 300
  @Prop loading: boolean = false;
  @Prop httpCancel: HttpCancel = new HttpCancel()

  aboutToDisappear(): void {
    this.httpCancel.cancel()
  }

  async init() {
    this.loading = true
    let res: Array<NameCloudReportVO> =
      await ChartService.getInstance().nameCloud({ libraryType: 2, type: "author" }, { httpCancel: this.httpCancel })
    this.spec = getNameCloudChartData(res, this.chartWidth, this.chartHeight)
    LogUtil.info(`this.spec.dataZoom is ${JSON.stringify(this.spec.dataZoom)} `)
    this.loading = false;
  }

  aboutToAppear(): void {
    this.init()
  }

  build() {
    Row() {
      Column() {
        if (this.loading) {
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
            .width(50)
            .color($r("app.color.point_color"))
        }
      }
      .width('100%')
    }
    .height('100%')
  }
}

