<template>
  <div class="config-box" :class="{'is-small-screen':isSmallScreen}">
    <el-tabs :tab-position="'top'" v-model="tab" type="card">
      <el-tab-pane label="总览" name="index">
        <el-col :span="24">
          <el-descriptions title="用户信息" border>

            <el-descriptions-item label="用户名">{{ userInfo.baiduName }}</el-descriptions-item>
            <el-descriptions-item label="网盘昵称">{{ userInfo.netdiskName }}</el-descriptions-item>


          </el-descriptions>
        </el-col>
        <el-col :span="24">
          <el-descriptions title="连接信息" border>

            <el-descriptions-item label="总空间大小">{{ byteAmountToPretty(netdiskInfo.total) }}</el-descriptions-item>
            <el-descriptions-item label="已使用">{{ byteAmountToPretty(netdiskInfo.used) }}</el-descriptions-item>


          </el-descriptions>
        </el-col>

        <el-button @click="bindBd" v-if="!isBinded">绑定百度云</el-button>
      </el-tab-pane>


      <el-tab-pane label="库设置" name="library">
        <library-config v-if="tab==='library'"></library-config>

      </el-tab-pane>

      <el-tab-pane label="计划" name="schedule">
        <schedule v-if="tab==='schedule'"></schedule>
      </el-tab-pane>

      <el-tab-pane label="记录" name="log">
        <upload-log v-if="tab==='log'"></upload-log>
      </el-tab-pane>

      <el-tab-pane label="统计" name="report">
        <upload-chart v-if="tab==='report'"></upload-chart>
      </el-tab-pane>

      <el-tab-pane label="设置" name="setting">
        <baiduyun-config v-if="tab==='setting'"></baiduyun-config>
      </el-tab-pane>

    </el-tabs>
  </div>
</template>

<script>
import {awaitTime, byteAmountToPretty} from "@/utils/FunUtils";
import Schedule from "@/views/main/config/baiduEdit/Schedule";
import UploadLog from "@/views/main/config/baiduEdit/UploadLog";
import UploadChart from "@/views/main/config/baiduEdit/UploadChart";
import LibraryConfig from "@/views/main/config/baiduEdit/LibraryConfig";
import BaiduyunConfig from "@/views/main/config/baiduEdit/BaiduyunConfig.vue";

export default {
  name: 'BaiduConfig',
  components: {Schedule, BaiduyunConfig, LibraryConfig, UploadLog, UploadChart},
  props: {},
  watch: {},
  data() {
    return {
      activeNames: null,
      movieScraperList: [],
      cartoonScraperList: [],
      libraryId: null,
      userInfo: {baiduName: null, netdiskName: null},
      netdiskInfo: {total: 0, used: 0},
      isBinded: false,
      tab: "index",
    }
  },
  created() {
  },
  async mounted() {
    while (true) {
      if (!this.$store.state.user.token) {
        await awaitTime(1000);
      } else {
        this.init();
        break;
      }
    }

  },
  computed: {
    isSmallScreen() {
      return this.$store.state.screen.isSmallScreen
    },
  },
  methods: {
    byteAmountToPretty,
    async init() {
      if (this.$route.query.code) {
        console.debug("绑定用户");
        await this.$http.get("/baiduyun/bind/" + this.$route.query.code);
        this.initInfo()
      }
      this.initInfo();
    },
    async initInfo() {
      let res = await this.$http.get("/baiduyun/info");
      this.isBinded = res.data.isBinded;

      this.userInfo = Object.assign(this.userInfo, res.data.userInfo)
      this.netdiskInfo = Object.assign(this.netdiskInfo, res.data.netdiskInfo)

    },
    async bindBd() {
      let res = await this.$http.get("/baiduyun/bindUrl");
      location.href = res.data;
    },
  }
}

</script>

<style lang="scss" scoped>


</style>
