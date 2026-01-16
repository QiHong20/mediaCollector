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

        <!-- 标签页2：Peers 列表（新增核心逻辑） -->
        <el-tab-pane label="Peers 节点" name="peers">
          <!-- 加载状态 -->
          <el-skeleton v-if="peersLoading" :rows="8" animated/>

          <!-- Peers 列表 -->
          <template v-else>
            <div style="padding: 8px 0;">
              <!--              手动添加节点输入框-->
              <el-input placeholder="请输入peer地址" v-model="peerIpPort">
                <el-button slot="append" icon="el-icon-search" @click="addPeer"> 连接</el-button>

              </el-input>
              <!-- 空状态 -->
              <el-empty v-if="peersList.length<=0" description="暂无Peers节点数据"/>

              <!-- 列表展示 -->
              <el-table
                  v-else
                  :data="peersList"
                  border
                  :loading="peersLoading"
                  style="width: 100%;"
                  :max-height="isSmallScreen ? 300 : 400"
              >
                <el-table-column prop="ip" label="节点IP" min-width="120"/>
                <el-table-column prop="port" label="端口" width="60"/>

                <el-table-column prop="state" label="状态" width="80">
                  <template #default="scope">
                    <el-tag v-if="scope.row.state==='CONNECTED'">已连接</el-tag>
                    <el-tag v-else>断开连接</el-tag>
                  </template>
                </el-table-column>

                <el-table-column prop="role" label="角色" width="80">
                </el-table-column>
                <el-table-column prop="progress" label="操作" width="105">
                  <template #default="scope">
                    <el-button slot="reference" size="mini" @click="showInteractionLog(scope.row)">交互记录</el-button>
                  </template>
                </el-table-column>
                <el-table-column prop="connectionMode" label="连接模式" width="80">
                  <template #default="scope">
                    <el-tag v-if="scope.row.connectionMode==='UTP'" type="success">UTP</el-tag>
                    <el-tag v-if="scope.row.connectionMode==='TCP'" type="warn">TCP</el-tag>
                    <el-tag v-if="scope.row.encrypted" type="error">E</el-tag>
                  </template>
                </el-table-column>

                <el-table-column prop="connectionMode" label="Peer状态" width="120">
                  <template #default="scope">
                    <template v-if="scope.row.peerSessionStatus">
                      <el-tag v-if="scope.row.peerSessionStatus.isChoked" type="success">choked</el-tag>
                      <el-tag v-else type="warn">unchoke</el-tag>
                      <el-tag v-if="scope.row.peerSessionStatus.isInterested" type="success">interested</el-tag>
                      <el-tag v-else type="warn">not interested</el-tag>
                    </template>
                  </template>
                </el-table-column>

                <el-table-column prop="connectionMode" label="本地状态" width="120">
                  <template #default="scope">

                    <template v-if="scope.row.mySessionStatus">
                      <el-tag v-if="scope.row.mySessionStatus.isChoked" type="success">choked</el-tag>
                      <el-tag v-else type="warn">unchoke</el-tag>
                      <el-tag v-if="scope.row.mySessionStatus.isInterested" type="success">interested</el-tag>
                      <el-tag v-else type="warn">not interested</el-tag>
                    </template>

                  </template>
                </el-table-column>
                <el-table-column prop="requestingPieceCount" label="请求中数量" width="60"/>

                <el-table-column prop="peerShareRatio" label="分享率" width="100">
                  <template #default="scope">
                    {{ scope.row.peerShareRatio.toFixed(2) }}
                  </template>
                </el-table-column>
                <el-table-column prop="download" label="已下载" width="100">
                  <template #default="scope">
                    {{ byteAmountToPretty(scope.row.download) }}
                  </template>
                </el-table-column>
                <el-table-column prop="upload" label="已上传" width="100">
                  <template #default="scope">
                    {{ byteAmountToPretty(scope.row.upload) }}
                  </template>
                </el-table-column>
                <el-table-column prop="downloadSpeed" label="下载速度" width="100">
                  <template #default="scope">
                    {{ byteAmountToPretty(scope.row.downloadSpeed) + '/s' }}
                  </template>
                </el-table-column>
                <el-table-column prop="uploadSpeed" label="上传速度" width="100">
                  <template #default="scope">
                    {{ byteAmountToPretty(scope.row.uploadSpeed) + '/s' }}
                  </template>
                </el-table-column>
                <el-table-column prop="progress" label="进度" width="100">
                  <template #default="scope">
                    <el-progress :percentage="Math.floor(scope.row.progress*100)" :stroke-width="8"/>
                  </template>
                </el-table-column>
                <el-table-column prop="name" label="客户端" width="120"/>
                <el-table-column prop="source" label="来源" width="60"/>
                <el-table-column prop="country" label="节点地区" width="100"/>

              </el-table>
            </div>
          </template>
        </el-tab-pane>


        <el-tab-pane label="所有Peers 节点" name="allPeers">
          <!-- 加载状态 -->
          <el-skeleton v-if="peersLoading" :rows="8" animated/>

          <!-- Peers 列表 -->
          <template v-else>
            <div style="padding: 8px 0;">
              <!-- 空状态 -->
              <el-empty v-if="peersList.length<=0" description="暂无Peers节点数据"/>

              <!-- 列表展示 -->
              <el-table
                  v-else
                  :data="peersList"
                  border
                  :loading="peersLoading"
                  style="width: 100%;"
                  :max-height="isSmallScreen ? 300 : 400"
              >
                <el-table-column prop="ip" label="节点IP" min-width="120"/>
                <el-table-column prop="port" label="端口" width="60"/>

                <el-table-column prop="state" label="状态" width="80">
                  <template #default="scope">
                    <el-tag v-if="scope.row.state==='CONNECTED'">已连接</el-tag>
                    <el-tag v-else>断开连接</el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="progress" label="进度" width="120">
                  <template #default="scope">
                    <el-button slot="reference" @click="showInteractionLog(scope.row)">交互记录</el-button>
                  </template>
                </el-table-column>
                <el-table-column prop="connectionMode" label="连接模式" width="80">
                  <template #default="scope">
                    <el-tag v-if="scope.row.connectionMode==='UTP'" type="success">UTP</el-tag>
                    <el-tag v-if="scope.row.connectionMode==='TCP'" type="warn">TCP</el-tag>
                    <el-tag v-if="scope.row.encrypted" type="error">E</el-tag>
                  </template>
                </el-table-column>

                <el-table-column prop="connectionMode" label="Peer状态" width="120">
                  <template #default="scope">
                    <template v-if="scope.row.peerSessionStatus">
                      <el-tag v-if="scope.row.peerSessionStatus.isChoked" type="success">choked</el-tag>
                      <el-tag v-else type="warn">unchoke</el-tag>
                      <el-tag v-if="scope.row.peerSessionStatus.isInterested" type="success">interested</el-tag>
                      <el-tag v-else type="warn">not interested</el-tag>
                    </template>
                  </template>
                </el-table-column>

                <el-table-column prop="connectionMode" label="本地状态" width="120">
                  <template #default="scope">

                    <template v-if="scope.row.mySessionStatus">
                      <el-tag v-if="scope.row.mySessionStatus.isChoked" type="success">choked</el-tag>
                      <el-tag v-else type="warn">unchoke</el-tag>
                      <el-tag v-if="scope.row.mySessionStatus.isInterested" type="success">interested</el-tag>
                      <el-tag v-else type="warn">not interested</el-tag>
                    </template>

                  </template>
                </el-table-column>
                <el-table-column prop="requestingPieceCount" label="请求中数量" width="60"/>

                <el-table-column prop="download" label="已下载" width="100">
                  <template #default="scope">
                    {{ byteAmountToPretty(scope.row.download) }}
                  </template>
                </el-table-column>
                <el-table-column prop="upload" label="已上传" width="100">
                  <template #default="scope">
                    {{ byteAmountToPretty(scope.row.upload) }}
                  </template>
                </el-table-column>
                <el-table-column prop="downloadSpeed" label="下载速度" width="100">
                  <template #default="scope">
                    {{ byteAmountToPretty(scope.row.downloadSpeed) + '/s' }}
                  </template>
                </el-table-column>
                <el-table-column prop="uploadSpeed" label="上传速度" width="100">
                  <template #default="scope">
                    {{ byteAmountToPretty(scope.row.uploadSpeed) + '/s' }}
                  </template>
                </el-table-column>
                <el-table-column prop="progress" label="进度" width="100">
                  <template #default="scope">
                    <el-progress :percentage="Math.floor(scope.row.progress*100)" :stroke-width="8"/>
                  </template>
                </el-table-column>
                <el-table-column prop="name" label="客户端" width="120"/>
                <el-table-column prop="source" label="来源" width="60"/>
                <el-table-column prop="country" label="节点地区" width="100"/>

              </el-table>
            </div>
          </template>
        </el-tab-pane>
      </el-tabs>
    </div>
  </el-dialog>
</template>

<script>

import {byteAmountToPretty} from "@/utils/FunUtils";

export default {
  name: 'DownloadTaskDetail',
  components: {},
  props: {},
  data() {
    return {
      inited: false,
      checkLoading: false,
      downloadLoading: false,
      saveLoading: false,
      downloadTaskFileList: [],
      interactionLogList: [],
      defaultCheckedKeys: [],
      checkedFile: [],

      downloadTaskInfo: Object.assign({}, {taskName: null, totalSize: 0}),
      // 新增：Tab 标签页相关
      activeTab: 'basic', // 默认选中基本信息标签
      // 新增：Peers 相关
      peersLoading: false,
      peerIpPort: null,
      peersList: [] // Peers 列表数据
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
        this.$pageEvent.$on("downloadTaskPeer", this.downloadTaskPeerUpdate)
        this.init();
      } else {
        console.debug("卸载监听")
        this.$pageEvent.$off("downloadTaskPeer", this.downloadTaskPeerUpdate);

      }
    },

    async activeTab(newVal, oldVal) {
      if (newVal === 'peers') {
        this.inited = false

        //获取下载任务文件信息
        let res = (await this.$http.post("/downloadTask/taskInfo", {
          taskId: this.downloadTaskId, needPeers: true
        })).data;
        console.log("res is ", res)
        this.downloadTaskFileList = res.fileList
        this.infoHash = res.infoHash;
        // 格式化数据（适配表格展示）
        this.peersList = res.peerList
        this.inited = true
      } else if (newVal === 'allPeers') {
        this.inited = false

        //获取下载任务文件信息
        let res = (await this.$http.post("/downloadTask/taskInfo", {
          taskId: this.downloadTaskId, needAllPeers: true
        })).data;
        console.log("res is ", res)
        this.downloadTaskFileList = res.fileList
        this.infoHash = res.infoHash;
        // 格式化数据（适配表格展示）
        this.peersList = res.peerList
        this.inited = true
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
      // console.log("downloadTaskPeer is ", item)
      if (item.infoHash !== this.infoHash) {
        return;
      }

      let peer = this.peersList.find(v => v.ip === item.ip && v.port === item.port);

      if (!peer) {
        this.peersList.push(item)
      } else {
        Object.assign(peer, item);
      }

    },
    async init() {
      this.inited = false

      //获取下载任务文件信息
      let res = (await this.$http.post("/downloadTask/taskInfo", {
        taskId: this.downloadTaskId
      })).data;
      console.log("res is ", res)
      this.downloadTaskFileList = res.fileList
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
