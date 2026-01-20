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
          <vxe-table
              border
              :loading="loading"
              show-overflow
              show-header-overflow
              :row-style="rowStyle"
              show-footer-overflow
              height="600"
              :cell-style="cellStyle"
              :column-config="{resizable: true}"
              :scroll-y="{ enabled: true, gt: 0 }"
              :virtual-y-config="{enabled: true, gt: 0}"
              :data="interactionLogList">
            <vxe-column title="index" field="index" width="70" sortable></vxe-column>
            <vxe-column title="类型" field="messageType" width="150" sortable></vxe-column>
            <vxe-column field="connectionMode" title="连接模式" :formatter="formatterConnectMode"
                        width="70"></vxe-column>
            <vxe-column title="详情" field="desc" sortable>
              <template #default="scope">
                {{ scope.row.incoming ? '入站' : '出站' }}: {{ scope.row.desc }}
              </template>
            </vxe-column>
            <vxe-column field="timestamp" title="时间" width="200" sortable></vxe-column>
            <vxe-column field="requestingPieceCount" title="请求中数量" width="150"
                        sortable></vxe-column>
          </vxe-table>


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
      loading: false,
      downloadTaskInfo: Object.assign({}, {name: null, totalSize: 0}),
      // 新增：Tab 标签页相关
      activeTab: 'basic', // 默认选中基本信息标签
      // 新增：Peers 相关
      peersLoading: false,
      rowStyle: {
        backgroundColor: '#6e6e6e',
        color: '#ffffff'
      },
      cellStyle: {
        backgroundColor: '#6e6e6e',
      },
      peersList: [], // Peers 列表数据,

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
    formatterConnectMode(item) {
      let str = ""
      // return JSON.stringify(item.row)
      if (item.row.connectionMode === 'UTP') {
        str += "UTP"
      }
      if (item.row.connectionMode === 'TCP') {
        str += "TCP"
      }
      if (item.row.encrypted) {
        str += " E"
      }
      return str;
    },
    async init() {
      this.inited = false
      this.loading = true;
      //弹出pane，显示节点交互列表
      let res = (await this.$http.post("/downloadTask/peerInteraction", {
        taskId: this.downloadTaskId,
        ip: this.ip,
        port: this.port
      })).data;
      console.log("showInteractionLog", res)
      this.interactionLogList = res.map((v, index) => {
        v.index = index
        return v;
      });
      this.inited = true
      this.loading = false;

    },
    // 新增：获取Peers列表数据
    byteAmountToPretty,
    updateVisible() {
      this.$store.dispatch("downloadTaskPeerDetail/hide")
      // 重置状态，避免下次打开残留数据
      this.activeTab = 'basic';
      this.interactionLogList = [];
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
