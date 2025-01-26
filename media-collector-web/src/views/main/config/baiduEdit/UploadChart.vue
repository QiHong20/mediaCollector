<template>
  <div v-loading="loading" style="padding-top: 250px">
    <div ref="chart" style="width: 100%;height:300px;"></div>
  </div>
</template>

<script>

import {byteAmountToPretty} from "@/utils/FunUtils";

export default {
  name: 'UploadChart',
  data() {
    return {
      loading: false,
      chartData: []
    }
  },
  mounted() {
    // this.checkChartData()
  },
  async created() {
    this.loading = true;
    await this.checkChartData()
    this.loading = false;
  },

  methods: {
    initChart() {
      let chart = this.$echarts.init(this.$refs.chart);
      chart.setOption(this.chartOption);
    },
    async checkChartData() {
      // this.loading = true;
      this.chartData.splice(0, 999999);
      let res = await this.$http.get('/baiduyun/report')
      this.chartData = this.chartData.concat(this.chartData, res.data)
      this.initChart()
      // this.loading = false;
      // setTimeout(() => this.checkChartData(), 100);
    },
  },
  computed: {
    chartOption() {
      let libraryIdList = [...new Set(this.chartData.map(v => v.libraryId))]
      let timeList = [...new Set(this.chartData.map(v => v.time))]

      let option = {
        title: {
          text: `上传统计`,
          textStyle: {
            fontWeight: 'bold',    //粗细
            padding: 10,
            color: "#fff",
            fontSize: 12,     //大小
          },
        },
        tooltip: {
          trigger: 'axis',
          valueFormatter: function (value) {
            return byteAmountToPretty(value);
          },
          // formatter: function(a){
          //   console.debug(a)
          //   // return a.value
          //   return null;
          // }
        },
        legend: {
          // x: 'left',
          // top: 40,
          textStyle: {
            color: "#fff",
          },
          data: libraryIdList.map(v => this.chartData[this.chartData.findIndex(vv => vv.libraryId === v)].libraryName)
        },
        toolbox: {
          show: true,
          feature: {
            // dataView: {show: true, readOnly: false},
            magicType: {show: true, type: ['line', 'bar']},
            // restore: {show: true},
            // saveAsImage: {show: true}
          }
        },
        calculable: true,
        xAxis: [
          {
            type: 'category',
            data: timeList
          }
        ],
        yAxis: [
          {
            type: 'value',
            // max: this.chartData[0].total,
            splitLine: {
              lineStyle: {
                color: "#ffffff66"
              }
            },
            axisLabel: {
              formatter: function (value) {
                console.debug("value is ", value)
                // if (value > 1024) {
                //   return (value / 1024).toFixed(2) + "GB";
                // }
                // return value.toFixed(2) + "MB";
                return byteAmountToPretty(value);
              }
            }
          }
        ],
        // dataZoom: [{
        //   type: 'inside',
        //   // start: 0,    //数据窗口范围的起始百分比,表示0%
        //   // end: 10
        //   startValue: this.chartData.length > 0 ? this.chartData[(this.chartData.length - 1 - 30) < 0 ? 0 : (this.chartData.length - 1 - 30)].time : "",                           //数据窗口范围的起始数值
        //   endValue: this.chartData.length > 0 ? this.chartData[this.chartData.length - 1].time : "",
        // }, {
        //   start: 0,
        //   end: 10,
        //   handleIcon: 'M10.7,11.9v-1.3H9.3v1.3c-4.9,0.3-8.8,4.4-8.8,9.4c0,5,3.9,9.1,8.8,9.4v1.3h1.3v-1.3c4.9-0.3,8.8-4.4,8.8-9.4C19.5,16.3,15.6,12.2,10.7,11.9z M13.3,24.4H6.7V23h6.6V24.4z M13.3,19.6H6.7v-1.4h6.6V19.6z',
        //   handleSize: '80%',
        //   handleStyle: {
        //     color: '#fff',
        //     shadowBlur: 3,
        //     shadowColor: 'rgba(255, 255, 255, 0.6)',
        //     shadowOffsetX: 2,
        //     shadowOffsetY: 2
        //   }
        // }],
        series: libraryIdList.map(libraryId => {
          return {
            name: this.chartData[this.chartData.findIndex(vv => vv.libraryId === libraryId)].libraryName,
            type: 'line',
            smooth: true,
            stack: 'Ad',
            showSymbol: false,
            emphasis: {
              focus: 'series'
            },
            // itemStyle: {
            //   color: '#67C23A'
            // },
            label: {
              normal: {
                show: true,
                formatter: function (value) {
                  return byteAmountToPretty(value.value)
                },
                textStyle: {
                  fontSize: 14,
                  color: '#ffffff99',
                  fontWeight: 600,
                  fontFamily: 'Microsoft YaHei',
                }
              }
            },
            data: timeList.map(v => {
              let index = this.chartData.findIndex(vv => vv.libraryId === libraryId && vv.time === v);
              if (index >= 0) {
                return this.chartData[index].total;
              } else {
                return 0;
              }

            }),
            // markPoint: {
            //   data: [
            //     {type: 'max', name: '最大值', symbolSize: 35},
            //     // {type: 'min', name: '最小值'}
            //   ]
            // },
            // markLine: {
            //   data: [
            //     {type: 'average', name: '平均值'}
            //   ]
            // }
          }
        })
      }
      console.debug("option is ", option);
      return option;
    },
  },
}
</script>

<style>

</style>
