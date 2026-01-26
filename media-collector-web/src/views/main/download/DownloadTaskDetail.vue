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
                <vxe-column field="index" title="index"></vxe-column>
                <vxe-column field="fileName" title="文件名称"></vxe-column>
                <vxe-column field="size" title="文件路径"></vxe-column>
                <vxe-column field="fileSize" title="文件大小">
                  <template #default="scope">
                    {{ byteAmountToPretty(scope.row.fileSize) }}
                  </template>
                </vxe-column>
                <vxe-column field="date" title="下载速度"></vxe-column>
                <vxe-column field="date" title="进度"></vxe-column>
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
                :data="peersList">
              <vxe-column title="节点IP" field="ip" width="70" sortable></vxe-column>
              <vxe-column title="端口" field="port" width="70" sortable></vxe-column>
              <vxe-column title="客户端" field="name" width="70" sortable></vxe-column>
              <vxe-column title="来源" field="source" width="70" sortable
                          :filters="sourceOptions"
                          :filter-multiple="true"></vxe-column>
              <vxe-column field="state" title="状态" width="70" sortable></vxe-column>
              <vxe-column field="role" title="角色" width="70"
                          sortable
                          :filters="roleOptions"
                          :filter-multiple="true"
              ></vxe-column>
              <vxe-column field="progress" title="进度" :formatter="formatterProgress" width="70" sortable></vxe-column>
              <vxe-column field="connectionMode" title="连接模式" :formatter="formatterConnectMode"
                          width="70"></vxe-column>
              <vxe-column field="connectionMode" title="Peer状态" :formatter="formatterPeerState"
                          width="220">
                <template #default="scope">
                  <template v-if="scope.row.peerSessionStatus">
                    <el-tag v-if="scope.row.peerSessionStatus.isChoked" type="success">choked</el-tag>
                    <el-tag v-else type="warn">unchoke</el-tag>
                    <el-tag v-if="scope.row.peerSessionStatus.isInterested" type="success">interested</el-tag>
                    <el-tag v-else type="warn">not interested</el-tag>
                  </template>
                </template>
              </vxe-column>
              <vxe-column field="connectionMode" title="本地状态" :formatter="formatterLocalState"
                          width="220">
                <template #default="scope">
                  <template v-if="scope.row.mySessionStatus">
                    <el-tag v-if="scope.row.mySessionStatus.isChoked" type="success">choked</el-tag>
                    <el-tag v-else type="warn">unchoke</el-tag>
                    <el-tag v-if="scope.row.mySessionStatus.isInterested" type="success">interested</el-tag>
                    <el-tag v-else type="warn">not interested</el-tag>
                  </template>

                </template>
              </vxe-column>

              <vxe-column field="requestingPieceCount" sortable title="请求中数量" width="70"></vxe-column>
              <vxe-column title="已下载" field="download" width="100" sortable>
                <template #default="scope">
                  {{ byteAmountToPretty(scope.row.download) }}
                </template>
              </vxe-column>
              <vxe-column title="已上传" field="upload" width="100" sortable>
                <template #default="scope">
                  {{ byteAmountToPretty(scope.row.upload) }}
                </template>
              </vxe-column>
              <vxe-column title="下载速度" field="downloadSpeed" width="100" sortable>
                <template #default="scope">
                  {{ byteAmountToPretty(scope.row.downloadSpeed) + '/s' }}
                </template>
              </vxe-column>
              <vxe-column title="操作" fixed="right" width="200">
                <template #default="scope">
                  <vxe-button mode="text" style="color:#fff" @click="showInteractionLog(scope.row)">交互记录
                  </vxe-button>
                </template>
              </vxe-column>
            </vxe-table>
          </div>
        </el-tab-pane>

        <el-tab-pane label="所有Peers 节点" name="allPeers">
          <!-- 空状态 -->
          <vxe-table
              border
              :loading="allPeersLoading"
              show-overflow
              show-header-overflow
              :row-style="rowStyle"
              show-footer-overflow
              height="600"
              :cell-style="cellStyle"
              :column-config="{resizable: true}"
              :scroll-y="{ enabled: true, gt: 200 }"
              :virtual-y-config="{enabled: true, gt: 200}"
              :data="allPeersList">
            <vxe-column title="节点IP" field="ip" width="70" sortable></vxe-column>
            <vxe-column title="端口" field="port" width="70" sortable></vxe-column>
            <vxe-column title="客户端" field="name" width="70" sortable></vxe-column>
            <vxe-column title="来源" field="source" width="70" sortable
                        :filters="sourceOptions"
                        :filter-multiple="true"></vxe-column>
            <vxe-column field="state" title="状态" width="70" sortable></vxe-column>
            <vxe-column field="role" title="角色" width="70"
                        sortable
                        :filters="roleOptions"
                        :filter-multiple="true"></vxe-column>
            <vxe-column field="progress" title="进度" :formatter="formatterProgress" width="70" sortable></vxe-column>
            <vxe-column field="connectionMode" title="连接模式" :formatter="formatterConnectMode"
                        width="70"></vxe-column>
            <vxe-column field="connectionMode" title="Peer状态" :formatter="formatterPeerState"
                        width="220">
              <template #default="scope">
                <template v-if="scope.row.peerSessionStatus">
                  <el-tag v-if="scope.row.peerSessionStatus.isChoked" type="success">choked</el-tag>
                  <el-tag v-else type="warn">unchoke</el-tag>
                  <el-tag v-if="scope.row.peerSessionStatus.isInterested" type="success">interested</el-tag>
                  <el-tag v-else type="warn">not interested</el-tag>
                </template>
              </template>
            </vxe-column>
            <vxe-column field="connectionMode" title="本地状态" :formatter="formatterLocalState"
                        width="220">
              <template #default="scope">
                <template v-if="scope.row.mySessionStatus">
                  <el-tag v-if="scope.row.mySessionStatus.isChoked" type="success">choked</el-tag>
                  <el-tag v-else type="warn">unchoke</el-tag>
                  <el-tag v-if="scope.row.mySessionStatus.isInterested" type="success">interested</el-tag>
                  <el-tag v-else type="warn">not interested</el-tag>
                </template>

              </template>
            </vxe-column>

            <vxe-column field="requestingPieceCount" sortable title="请求中数量" width="70"></vxe-column>
            <vxe-column title="已下载" field="download" width="100" sortable>
              <template #default="scope">
                {{ byteAmountToPretty(scope.row.download) }}
              </template>
            </vxe-column>
            <vxe-column title="已上传" field="upload" width="100" sortable>
              <template #default="scope">
                {{ byteAmountToPretty(scope.row.upload) }}
              </template>
            </vxe-column>
            <vxe-column title="下载速度" field="downloadSpeed" width="100" sortable>
              <template #default="scope">
                {{ byteAmountToPretty(scope.row.downloadSpeed) + '/s' }}
              </template>
            </vxe-column>
            <vxe-column title="操作" fixed="right" width="200">
              <template #default="scope">
                <vxe-button mode="text" style="color:#fff" @click="showInteractionLog(scope.row)">交互记录</vxe-button>
              </template>
            </vxe-column>
          </vxe-table>
        </el-tab-pane>

      </el-tabs>
    </div>
  </el-dialog>
</template>

<script>

import {byteAmountToPretty} from "@/utils/FunUtils";
import DownloadTaskPiece from "@/views/main/component/DownloadTaskPiece.vue";

export default {
  name: 'DownloadTaskDetail',
  components: {DownloadTaskPiece},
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
      sourceOptions: [
        {label: 'PEX', value: 'PEX'},
        {label: 'DHT', value: 'DHT'},
        {label: 'LSD', value: 'LSD'},
        {label: 'INCOME', value: 'INCOME'},
        {label: 'LOCAL_CACHE', value: 'LOCAL_CACHE'},
        {label: 'TRACKER', value: 'TRACKER'},
      ],
      roleOptions: [
        {label: 'CLIENT', value: 'CLIENT'},
        {label: 'SERVER', value: 'SERVER'},
      ],
      downloadTaskInfo: Object.assign({}, {taskName: null, totalSize: 0}),
      // 新增：Tab 标签页相关
      activeTab: 'basic', // 默认选中基本信息标签
      // 新增：Peers 相关
      peersLoading: false,
      allPeersLoading: false,
      peerIpPort: null,
      rowStyle: {
        backgroundColor: '#6e6e6e',
        color: '#ffffff'
      },
      cellStyle: {
        backgroundColor: '#6e6e6e',
      },

      peersList: [], // Peers 列表数据
      fileList: [],
      allPeersList: [] // Peers 列表数据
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

    isSmallScreen() {
      return this.$store.state.screen.isSmallScreen;
    },
  },
  watch: {
    visible() {
      if (this.visible) {
        this.$pageEvent.$on("downloadTask", this.downloadTaskPeerUpdate)
        this.init();
      } else {
        console.debug("卸载监听")
        this.$pageEvent.$off("downloadTask", this.downloadTaskPeerUpdate);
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
        this.infoHash = res.infoHash;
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
        this.infoHash = res.infoHash;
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
  },
  mounted() {
  },

  methods: {
    formatterProgress(item) {
      return (item.row.progress * 100).toFixed(2) + "%";
    },
    formatterPeerState() {

    },
    formatterLocalState() {

    },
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
    addPeer() {
      this.$http.post("/downloadTask/connectPeer", {
        taskId: this.downloadTaskId, ipPort: this.peerIpPort
      });
    },
    async showInteractionLog(item) {
      console.log("showInteractionLog", item)
      this.$store.dispatch("downloadTaskPeerDetail/show", {
        downloadTaskId: this.downloadTaskId, ip: item.ip, port:
        item.port
      })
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
      this.infoHash = res.infoHash;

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
