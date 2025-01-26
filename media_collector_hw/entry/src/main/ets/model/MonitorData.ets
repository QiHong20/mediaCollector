import { NameCloudReportVO } from './ChartData';

export interface CPUInfo {
  /**
   * 程序cpu使用率
   */
  applicationUseRate: number;

  /**
   * 系统cpu使用率
   */
  systemUseRate: number;

  /**
   * 逻辑处理器数量
   */
  logicalProcessorCount: number;

  /**
   * 物理处理器数量
   */
  physicalProcessorCount: number;

  /**
   * 处理器名称
   */
  cpuName: string;

  /**
   * 处理器供应商
   */
  cpuVendor: string;
  time: string;

}

export interface MemoryUseReportVO {
  total: number;
  applicationUsed: number;
  systemUsed: number;
  time: string;
}


export interface NetworkUsedInfoVO {
  uploadKb: number;
  downloadKb: number;
  uploadMb: number;
  downloadMb: number;
  time: string;
}

export interface LegendsVo {
  visible: boolean;
  position: string;
  orient: string;
}

export interface AnimationAppear {
  duration: number;
  easing: string;
}

export interface ChartDataDataValues {
  x: string;
  y: number;
  type: string;
}

export interface ChartDataData {
  values: Object[];
  name?: string;
}


export interface DataZoomVo {
  orient: string;
  startValue?: string;
  endValue?: string;
  // backgroundChart: {
  //   area: {
  //     style: {
  //       lineWidth: number;
  //       fill: string;
  //     };
  //   };
  //   line: {
  //     style: {
  //       stroke: string;
  //       lineWidth: number;
  //     };
  //   };
  // };
  // selectedBackgroundChart: {
  //   area: {
  //     style: {
  //       lineWidth: number;
  //       fill: string;
  //     };
  //   };
  //   line: {
  //     style: {
  //       stroke: string;
  //       lineWidth: number;
  //     };
  //   };
  // };
}

export interface LineConfigVO {
  style?: LineStyleVO;
}

export interface PointConfigVO {
  style?: PointStyleVO;
  state?: PointStateVO;
}

export interface PointStateVO {
  myCustomState: PointStateMyCustomStateVO;
}

export interface PointStateMyCustomStateVO {
  size: number;
}

export interface LineStyleVO {
  curveType?: string
}

export interface PointStyleVO {
  size: number;
  fill: string;
  stroke?: string | null;
  lineWidth: number;
}
export interface ChartData {
  type: string;
  data: ChartDataData;
  percent?: boolean;
  xField?: string;
  yField?: string;
  nameField?: string;
  valueField?: string;
  seriesField?: string;
  line?: LineConfigVO;
  point?: PointConfigVO;
  dataZoom?: DataZoomVo[];
  animationAppear?: AnimationAppear;
  legends?: LegendsVo[];
  height?: number;
  width?: number;
}

export function getLineChartData(data: Array<ChartDataDataValues>, width: number, height: number,
  dataZoom?: DataZoomVo): ChartData {

  return {
    type: 'line',
    data: {
      values: data
    },
    dataZoom: dataZoom ? [
      dataZoom
    ] : [],
    xField: 'x',
    yField: 'y',
    seriesField: "type",
    animationAppear: {
      duration: 1500,
      easing: 'linear'
    },
    point: {
      style: {
        size: 0,
        fill: 'white',
        stroke: null,
        lineWidth: 2
      },
      state: {
        myCustomState: {
          size: 10
        }
      }
    },
    line: {
      style: {
        curveType: "monotone"
      }
    },
    legends: [{ visible: true, position: 'middle', orient: 'bottom' }],
    height,
    width
  }

}


export function getNameCloudChartData(data: Array<NameCloudReportVO>, width: number, height: number,
): ChartData {

  return {
    type: 'wordCloud',
    data: {
      name: 'baseData',
      values: data
    },
    nameField: 'name',
    valueField: 'amount',
    seriesField: "name",
    height,
    width
  }

}
