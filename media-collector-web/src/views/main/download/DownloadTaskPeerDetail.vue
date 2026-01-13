<template>
  <el-dialog
      :append-to-body="true"
      :modal-append-to-body="true"
      :visible="visible"
      title="peer交互详情"
      :show-close="true"
      :width="isSmallScreen?'95%':'70%'"
      @update:visible="updateVisible"
  >

    <div style="display: flex;flex-direction: column">
      <!-- Peers 列表 -->
      <template>
        <div style="padding: 8px 0;">
          <!-- 空状态 -->
          <el-empty v-if="interactionLogList.length<=0" description="暂无Peers节点交互数据"/>

          <!-- 列表展示 -->
          <el-table
              :data="interactionLogList"
              border
              :loading="peersLoading"
              style="width: 100%;"
              :max-height="isSmallScreen ? 300 : 400"
          >
            <el-table-column prop="messageType" label="类型" min-width="120"/>
            <el-table-column prop="desc" label="详情" min-width="120"/>
            <el-table-column prop="incoming" label="方向" width="100">
              <template #default="scope">

                {{ scope.row.incoming ? '入站' : '出站' }}
              </template>
            </el-table-column>
            <el-table-column prop="timestamp" label="时间" min-width="120"/>

          </el-table>
        </div>
      </template>
    </div>
  </el-dialog>
</template>

<script>

import {byteAmountToPretty} from "@/utils/FunUtils";

export default {
  name: 'DownloadTaskPeerDetail',
  components: {},
  props: {},
  data() {
    return {
      inited: false,
      checkLoading: false,
      downloadLoading: false,
      saveLoading: false,
      interactionLogList: [],
      interactionLogVisible: false,
      defaultCheckedKeys: [],
      checkedFile: [],

      downloadTaskInfo: Object.assign({}, {name: null, totalSize: 0}),
      // 新增：Tab 标签页相关
      activeTab: 'basic', // 默认选中基本信息标签
      // 新增：Peers 相关
      peersLoading: false,
      peersList: [] // Peers 列表数据
    };
  },
  computed: {
    // 弹窗是否打开
    visible() {
      return this.$store.state.downloadTaskPeerDetail.visible
    },
    downloadTaskId() {
      return this.$store.state.downloadTaskPeerDetail.downloadTaskId
    },
    ip() {
      return this.$store.state.downloadTaskPeerDetail.ip
    },
    port() {
      return this.$store.state.downloadTaskPeerDetail.port
    },

    isSmallScreen() {
      return this.$store.state.screen.isSmallScreen;
    },
  },
  watch: {
    visible() {
      if (this.visible) {
        this.init();
      }
    },
  },
  created() {
  },
  beforeDestroy() {
  },
  async mounted() {

  },

  methods: {

    async init() {
      this.inited = false

      //弹出pane，显示节点交互列表
      let res = (await this.$http.post("/downloadTask/peerInteraction", {
        taskId: this.downloadTaskId,
        ip: this.ip,
        port: this.port
      })).data;
      console.log("showInteractionLog", res)
      this.interactionLogList = res;
      this.inited = true

    },
    // 新增：获取Peers列表数据
    byteAmountToPretty,
    updateVisible() {
      this.$store.dispatch("downloadTaskPeerDetail/hide")
      // 重置状态，避免下次打开残留数据
      this.activeTab = 'basic';
      this.peersList = [];
    },


  }
}
</script>

<style lang="scss" scoped>

.matched-movie-item {
  cursor: pointer;

  &:hover {
    background-color: #cecece;
  }
}

</style>
