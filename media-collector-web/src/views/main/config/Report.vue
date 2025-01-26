<template>
  <div class="config-box report-box entity-box" :class="{'is-small-screen':isSmallScreen}">
    <el-tabs :tab-position="'top'" v-model="tab" type="card">
      <el-tab-pane label="常规" name="common">
        <cpu-chart v-if="tab==='common'"></cpu-chart>
        <memory-chart v-if="tab==='common'"></memory-chart>
        <network-chart v-if="tab==='common'"></network-chart>
      </el-tab-pane>
      <el-tab-pane label="库" name="library">
        <library-pie-chart v-if="tab==='library'"></library-pie-chart>
      </el-tab-pane>
      <el-tab-pane label="空间" name="space">
      </el-tab-pane>
      <el-tab-pane label="日志" name="log">
        <sys-log-chart v-if="tab==='log'"></sys-log-chart>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script>
import NetworkChart from "@/views/main/config/reportEcharts/NetworkChart";
import CpuChart from "@/views/main/config/reportEcharts/CpuChart";
import MemoryChart from "@/views/main/config/reportEcharts/MemoryChart";
import SysLogChart from "@/views/main/config/reportEcharts/SysLogChart";
import LibraryPieChart from "@/views/main/config/reportEcharts/LibraryPieChart";

export default {
  name: 'ReportConfig',
  components: {CpuChart, LibraryPieChart, MemoryChart, NetworkChart, SysLogChart},
  props: {},
  watch: {},
  data() {
    return {
      tab: "common",
      inited: false,
      activeNames: null,
      movieList: [],
      libraryId: null,
      pageType: 2,
    }
  },
  created() {
  },
  mounted() {
    this.init()
  },
  computed: {
    isSmallScreen() {
      return this.$store.state.screen.isSmallScreen
    },
  },
  methods: {


    async init() {
      let res = await this.$http.get('/config/system_proxy/config');

    },


  }
}

</script>

<style lang="scss">
.report-box {
  .el-tabs {
    height: 100%;
    display: flex;
    flex-direction: column;

    .el-tabs__content {
      height: 100%;
      overflow-y: auto;
    }
  }
}

</style>
<style lang="scss" scoped>


</style>
