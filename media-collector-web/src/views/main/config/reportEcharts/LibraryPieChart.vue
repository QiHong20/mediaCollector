<template>
  <div v-loading="loading">
    <div ref="chart" style="width: 100%;" :style="{height:(innerHeight-200)+'px'}"></div>
  </div>
</template>

<script>

import {byteAmountToPretty} from "@/utils/FunUtils";

export default {
  name: 'LibraryChart',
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
  destroyed() {
    clearInterval(this.refreshInterval)
    this.refreshInterval = null;
  },
  methods: {
    initChart() {
      let chart = this.$echarts.init(this.$refs.chart);
      chart.setOption(this.chartOption);
    },
    async checkChartData() {
      this.loading = true;
      this.chartData.splice(0, 999999);
      let res = await this.$http.get('/monitor/library')
      this.chartData = this.chartData.concat(this.chartData, res.data)
      console.debug("chartData", this.chartData);
      this.initChart()
      this.loading = false;
      // setTimeout(() => this.checkChartData(), 100);
    },
  },
  computed: {
    innerHeight() {
      return this.$store.state.screen.innerHeight;
    },

    chartOption() {
      return {
        title: {
          text: `库统计`,
          textStyle: {
            fontWeight: 'bold',    //粗细
            padding: 10,
            color: "#fff",
            fontSize: 12,     //大小
          },
        },
        tooltip: {
          trigger: 'item',
          valueFormatter(value) {
            return byteAmountToPretty(value);
          },
        },
        calculable: true,
        series: [
          {
            type: 'pie',
            radius: '50%',
            data: this.chartData.map(v => {
              return {value: v.libraryUsed, name: v.libraryName}
            }),
            emphasis: {
              itemStyle: {
                shadowBlur: 10,
                shadowOffsetX: 0,
                shadowColor: 'rgba(0, 0, 0, 0.5)'
              }
            }
          }
        ]
      }
    },
  },
}
</script>

<style>

</style>
