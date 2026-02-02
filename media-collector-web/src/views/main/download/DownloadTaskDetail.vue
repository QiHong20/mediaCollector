<template>
  <el-dialog
      :append-to-body="true"
      :modal-append-to-body="true"
      :visible="visible"
      title="任务详情"
      :show-close="true"
      :width="isSmallScreen?'95%':'70%'"
      @update:visible="updateVisible"
  >

    <div style="display: flex;flex-direction: column">
      <!-- 新增 Tab 标签页 -->
      <el-tabs v-model="activeTab" type="card" :stretch="isSmallScreen">
        <!-- 标签页1：任务基本信息（原有逻辑） -->
        <el-tab-pane label="基本信息" name="basic">
          <div style="display: flex;flex-direction: column;gap: 16px;padding: 8px 0;">
            <!-- 任务名称 -->
            <el-row :gutter="16">
              <el-col :span="6" style="font-weight: 500;">任务名称：</el-col>
              <el-col :span="18">{{ downloadTaskInfo.taskName }}</el-col>
            </el-row>
            <!-- 任务总大小 -->
            <el-row :gutter="16">
              <el-col :span="6" style="font-weight: 500;">总大小：</el-col>
              <el-col :span="18">{{ byteAmountToPretty(downloadTaskInfo.totalSize) }}</el-col>
            </el-row>

            <!-- 下载大小 -->
            <el-row :gutter="16">
              <el-col :span="6" style="font-weight: 500;">已下载：</el-col>
              <el-col :span="18">{{ byteAmountToPretty(downloadTaskInfo.totalDownload) }}</el-col>
            </el-row>
            <!-- 上传大小 -->
            <el-row :gutter="16">
              <el-col :span="6" style="font-weight: 500;">已上传：</el-col>
              <el-col :span="18">{{ byteAmountToPretty(downloadTaskInfo.totalUpload) }}</el-col>
            </el-row>
            <!-- 分享率 -->
            <el-row :gutter="16">
              <el-col :span="6" style="font-weight: 500;">分享率：</el-col>
              <el-col :span="18">{{
                  downloadTaskInfo.shareRatio ? (downloadTaskInfo.shareRatio).toFixed(2) : '0.00'
                }}
              </el-col>
            </el-row>


            <el-row>
              <vxe-table
                  border
                  :loading="peersLoading"
                  show-overflow
                  show-header-overflow
                  :row-style="rowStyle"
                  show-footer-overflow
                  height="600"
                  :cell-style="cellStyle"
                  :column-config="{resizable: true}"
                  :data="fileList">
                <vxe-column field="index" title="index" width="60"></vxe-column>
                <vxe-column field="fileName" title="文件名称"></vxe-column>
                <vxe-column field="filePath" title="文件路径"></vxe-column>
                <vxe-column field="fileSize" title="文件大小" width="100">
                  <template #default="scope">
                    {{ byteAmountToPretty(scope.row.fileSize) }}
                  </template>
                </vxe-column>
                <vxe-column field="progress" title="进度" width="100">
                  <template #default="scope">
                    {{ (scope.row.progress * 100).toFixed(2) }}%
                  </template>
                </vxe-column>
              </vxe-table>
            </el-row>

            <!--              &lt;!&ndash; 文件列表（可选，保留原有文件列表逻辑） &ndash;&gt;-->
            <!--              <el-row v-if="downloadTaskFileList.length">-->
            <!--                <el-col :span="24">-->
            <!--                  <div style="font-weight: 500;margin-bottom: 8px;">文件列表：</div>-->
            <!--                  <el-tree-->
            <!--                      :data="fileData"-->
            <!--                      :props="defaultProps"-->
            <!--                      :show-checkbox="true"-->
            <!--                      :default-checked-keys="defaultCheckedKeys"-->
            <!--                      @check="checkChange"-->
            <!--                      node-key="id"-->
            <!--                      style="max-height: 300px;overflow-y: auto;"-->
            <!--                  ></el-tree>-->
            <!--                </el-col>-->
            <!--              </el-row>-->
          </div>
        </el-tab-pane>
        <el-tab-pane label="节点来源" name="source">

          <el-tabs v-model="sourceTab" type="card" :stretch="isSmallScreen" v-if="activeTab==='source'">
            <!-- 标签页1：任务基本信息（原有逻辑） -->
            <el-tab-pane label="DHT" name="dht">
              <vxe-table
                  border
                  :loading="sourceLoading"
                  show-overflow
                  show-header-overflow
                  :row-style="rowStyle"
                  show-footer-overflow
                  height="600"
                  :cell-style="cellStyle"
                  :column-config="{resizable: true}"
                  :data="dhtList">
                <vxe-column field="ip" title="ip"></vxe-column>
                <vxe-column field="port" title="端口"></vxe-column>
                <vxe-column field="peerAmount" title="节点数量"></vxe-column>
                <vxe-column field="lastAnnounceTime" title="上一次宣告时间"></vxe-column>
              </vxe-table>
            </el-tab-pane>
            <el-tab-pane label="Tracker" name="tracker">
            </el-tab-pane>

          </el-tabs>
        </el-tab-pane>
        <el-tab-pane label="下载情况" name="downloadStatus">
          <download-task-piece
              :info-hash="downloadTaskInfo.infoHash"
              :piece-count="downloadTaskInfo.pieceAmount"
              :download-done-pieces="downloadTaskInfo.downloadDonePieces"
              :downloading-pieces="downloadTaskInfo.downloadingPieces"
              v-if="downloadTaskInfo.pieceAmount&&activeTab==='downloadStatus'"></download-task-piece>
        </el-tab-pane>
        <el-tab-pane label="Peers 节点" name="peers">
          <div style="padding: 8px 0;">
            <!--              手动添加节点输入框-->
            <el-input placeholder="请输入peer地址" v-model="peerIpPort">
              <el-button slot="append" icon="el-icon-search" @click="addPeer"> 连接</el-button>

            </el-input>

            <!-- 列表展示 -->
            <peer-table :peers-loading="peersLoading" :peers-list="peersList" :download-task-id="this.downloadTaskId"/>
          </div>
        </el-tab-pane>

        <el-tab-pane label="所有Peers 节点" name="allPeers">
          <!-- 空状态 -->
          <peer-table :peers-loading="allPeersLoading" :peers-list="allPeersList"
                      :download-task-id="this.downloadTaskId"/>
        </el-tab-pane>

      </el-tabs>
    </div>
  </el-dialog>
</template>

<script>

import {byteAmountToPretty} from "@/utils/FunUtils";
import DownloadTaskPiece from "@/views/main/component/DownloadTaskPiece.vue";
import PeerTable from "@/views/main/component/PeerTable.vue";

export default {
  name: 'DownloadTaskDetail',
  components: {PeerTable, DownloadTaskPiece},
  props: {},
  data() {
    return {
      inited: false,
      checkLoading: false,
      downloadLoading: false,
      saveLoading: false,
      interactionLogList: [],
      defaultCheckedKeys: [],
      checkedFile: [],

      downloadTaskInfo: Object.assign({}, {taskName: null, totalSize: 0}),
      // 新增：Tab 标签页相关
      activeTab: 'basic', // 默认选中基本信息标签
      sourceTab: 'dht', // 默认选中基本信息标签
      // 新增：Peers 相关
      peersLoading: false,
      allPeersLoading: false,
      peerIpPort: null,
      subscribeObj: null,


      peersList: [], // Peers 列表数据
      fileList: [],
      allPeersList: [], // Peers 列表数据
      rowStyle: {
        backgroundColor: '#6e6e6e',
        color: '#ffffff'
      },
      cellStyle: {
        backgroundColor: '#6e6e6e',
      },
      dhtList: [],
      sourceLoading: false,
      trackerList: []
    };
  },
  computed: {
    // 弹窗是否打开
    visible() {
      return this.$store.state.downloadTaskDetail.visible
    },
    downloadTaskId() {
      return this.$store.state.downloadTaskDetail.downloadTaskId
    },
    infoHash() {
      return this.$store.state.downloadTaskDetail.infoHash
    },

    isSmallScreen() {
      return this.$store.state.screen.isSmallScreen;
    },
  },
  watch: {
    async visible() {
      if (this.visible) {
        console.log("订阅任务详情消息：")
        this.subscribeObj = await this.$store.dispatch("websocket/subscribe",
            {topic: "/topic/downloadTaskDetail:" + this.infoHash})
        console.log("this.subscribeObj", this.subscribeObj)
        this.$pageEvent.$on("downloadTask", this.downloadTaskPeerUpdate)
        this.init();
      } else {
        console.debug("卸载监听")
        this.$pageEvent.$off("downloadTask", this.downloadTaskPeerUpdate);
        console.log("取消订阅任务详情消息：")
        this.subscribeObj?.unsubscribe()
      }
    },
    async sourceTab(newVal, oldVal) {
      if (newVal === 'dht') {
        this.sourceLoading = true;
        let res = (await this.$http.post("/downloadTask/dhtList", {
          taskId: this.downloadTaskId
        })).data;
        this.dhtList = res;
        this.sourceLoading = false
      } else if (newVal === 'tracker') {
        this.sourceLoading = true;
        let res = (await this.$http.post("/downloadTask/trackerList", {
          taskId: this.downloadTaskId
        })).data;
        this.trackerList = res;
        this.sourceLoading = false
      }
    },

    async activeTab(newVal, oldVal) {

      if (newVal === 'peers') {
        this.inited = false
        this.peersLoading = true

        //获取下载任务文件信息
        let res = (await this.$http.post("/downloadTask/taskInfo", {
          taskId: this.downloadTaskId, needPeers: true
        })).data;
        console.log("res is ", res)
        // 格式化数据（适配表格展示）
        this.peersList = res.peerList
        this.fileList = res.fileList
        this.inited = true
        this.peersLoading = false
      } else if (newVal === 'allPeers') {
        this.inited = false

        this.allPeersLoading = true
        //获取下载任务文件信息
        let res = (await this.$http.post("/downloadTask/taskInfo", {
          taskId: this.downloadTaskId, needAllPeers: true
        })).data;
        console.log("taskInfo res is ", res)
        this.fileList = res.fileList
        // 格式化数据（适配表格展示）
        this.allPeersList = res.peerList
        this.inited = true
        this.allPeersLoading = false
      } else {
        this.init();
      }
    },
  },
  created() {
  },
  beforeDestroy() {

    console.log("取消订阅任务详情消息：")
    this.subscribeObj?.unsubscribe()

  },
  async mounted() {

  },

  methods: {

    addPeer() {
      this.$http.post("/downloadTask/connectPeer", {
        taskId: this.downloadTaskId, ipPort: this.peerIpPort
      });
    },

    downloadTaskPeerUpdate(item) {
      if (item.subEvent !== 'peerStatus') {
        return;
      }
      let payload = item.payload;
      if (this.activeTab !== 'peers') {
        return;
      }
      // console.log("downloadTaskPeer is ", payload)
      if (payload.infoHash !== this.infoHash) {
        return;
      }

      let peer = this.peersList.find(v => v.ip === payload.ip && v.port === payload.port);

      if (!peer) {
        this.peersList.push(payload)
      } else {
        Object.assign(peer, payload);
      }

    },
    async init() {
      if (this.downloadTaskId == null) {
        return;
      }
      this.inited = false;

      //获取下载任务文件信息
      let res = (await this.$http.post("/downloadTask/taskInfo", {
        taskId: this.downloadTaskId
      })).data;
      console.log("res is ", res)
      this.fileList = res.fileList

      this.downloadTaskInfo = Object.assign(this.downloadTaskInfo, res)
      this.inited = true

    },
    // 新增：获取Peers列表数据
    byteAmountToPretty,
    updateVisible() {
      this.$store.dispatch("downloadTaskDetail/hide")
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
