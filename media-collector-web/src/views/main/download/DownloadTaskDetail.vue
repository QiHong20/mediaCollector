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
          <template v-if="status===1">
            <div style="display: flex;flex-direction: column;gap: 16px;padding: 8px 0;">
              <!-- 任务名称 -->
              <el-row :gutter="16">
                <el-col :span="6" style="font-weight: 500;">任务名称：</el-col>
                <el-col :span="18">{{ downloadTaskInfo.name || '未命名' }}</el-col>
              </el-row>
              <!-- 任务总大小 -->
              <el-row :gutter="16">
                <el-col :span="6" style="font-weight: 500;">总大小：</el-col>
                <el-col :span="18">{{ byteAmountToPretty(downloadTaskInfo.totalSize) }}</el-col>
              </el-row>
              <!-- 文件列表（可选，保留原有文件列表逻辑） -->
              <el-row v-if="downloadTaskFileList.length">
                <el-col :span="24">
                  <div style="font-weight: 500;margin-bottom: 8px;">文件列表：</div>
                  <el-tree
                      :data="fileData"
                      :props="defaultProps"
                      :show-checkbox="true"
                      :default-checked-keys="defaultCheckedKeys"
                      @check="checkChange"
                      node-key="id"
                      style="max-height: 300px;overflow-y: auto;"
                  ></el-tree>
                </el-col>
              </el-row>
            </div>
          </template>
        </el-tab-pane>

        <!-- 标签页2：Peers 列表（新增核心逻辑） -->
        <el-tab-pane label="Peers 节点" name="peers">
          <!-- 加载状态 -->
          <el-skeleton v-if="peersLoading" :rows="8" animated/>

          <!-- Peers 列表 -->
          <template v-else>
            <div style="padding: 8px 0;">
              <!-- 空状态 -->
              <el-empty v-if="!peersList.length" description="暂无Peers节点数据"/>

              <!-- 列表展示 -->
              <el-table
                  :data="peersList"
                  border
                  stripe
                  :loading="peersLoading"
                  style="width: 100%;"
                  :max-height="isSmallScreen ? 300 : 400"
              >
                <el-table-column prop="ip" label="节点IP" min-width="120"/>
                <el-table-column prop="port" label="端口" width="80"/>
                <el-table-column prop="status" label="状态" width="100">
                  <template #default="scope">
                    <el-tag :type="scope.row.status === 'connected' ? 'success' : 'warning'">
                      {{ scope.row.status === 'connected' ? '已连接' : '连接中' }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="downloadSpeed" label="下载速度" width="120">
                  <template #default="scope">
                    {{ byteAmountToPretty(scope.row.downloadSpeed) + '/s' }}
                  </template>
                </el-table-column>
                <el-table-column prop="uploadSpeed" label="上传速度" width="120">
                  <template #default="scope">
                    {{ byteAmountToPretty(scope.row.uploadSpeed) + '/s' }}
                  </template>
                </el-table-column>
                <el-table-column prop="progress" label="进度" width="120">
                  <template #default="scope">
                    <el-progress :percentage="scope.row.progress" :stroke-width="8"/>
                  </template>
                </el-table-column>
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
        this.init();
      }
    },
    // 新增：切换到Peers标签时自动加载数据
    activeTab(newVal) {
      if (newVal === 'peers' && this.visible) {
        this.getPeersList();
      }
    }
  },
  created() {
  },
  mounted() {
  },
  methods: {
    async init() {
      this.inited = false

      //获取下载任务文件信息
      let res = (await this.$http.post("/downloadTask/taskInfo", {taskId: this.downloadTaskId})).data;
      console.log("res is ", res)
      this.downloadTaskFileList = res.fileList
      this.inited = true

    },
    // 新增：获取Peers列表数据
    async getPeersList() {
      try {
        this.peersLoading = true;
        // 调用后端接口获取指定任务的Peers列表
        const res = (await this.$http.post("/downloadTask/peersList", {
          taskId: this.downloadTaskId
        })).data;
        // 格式化数据（适配表格展示）
        this.peersList = res.list.map(item => ({
          ip: item.ip,
          port: item.port,
          status: item.connected ? 'connected' : 'connecting',
          downloadSpeed: item.downloadSpeed || 0,
          uploadSpeed: item.uploadSpeed || 0,
          progress: Math.round((item.downloaded / item.total) * 100) || 0,
          country: item.country || '未知'
        }));
      } catch (e) {
        console.error("获取Peers列表失败：", e);
        this.$message.error("获取节点列表失败");
      } finally {
        this.peersLoading = false;
      }
    },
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
