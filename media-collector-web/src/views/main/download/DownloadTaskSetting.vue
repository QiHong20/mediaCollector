<template>
  <el-dialog
      :append-to-body="true"
      :modal-append-to-body="true"
      :visible="visible"
      :title="'下载设置'"
      :width="isSmallScreen?'95%':'70%'"
      @update:visible="updateVisible"
  >
    <div v-loading="!inited" style="height: 400px;overflow-y: auto">
      <el-tabs :tab-position="isSmallScreen?'top':'left'" v-model="tab" type="card" @tab-click="handleClick"
               v-if="inited">
        <el-tab-pane label="基本下载配置" name="basic">
          <el-form label-width="150px">
            <el-form-item label="下载路径">
              <!--              <el-input v-model="settingInfo.downloadPath"></el-input>-->
              <div @click="choiceFilePath('downloadPath')">
                <el-input size="mini" v-model="settingInfo.downloadPath" placeholder="请输入内容"
                          style="width: 100%">
                </el-input>
              </div>
            </el-form-item>


            <el-form-item label="最大下载速度 (kB/s)">
              <el-input v-model="settingInfo.maxDownloadSpeed"></el-input>
            </el-form-item>
            <el-form-item label="最大上传速度 (kB/s)">
              <el-input v-model="settingInfo.maxUploadSpeed"></el-input>
            </el-form-item>
            <!--下载方式，，是否启用upnp端口映射            -->
            <el-form-item label="下载方式">
              <el-radio-group v-model="settingInfo.downloadType">
                <el-radio label="UTP">UTP</el-radio>
                <el-radio label="TCP">TCP</el-radio>
                <el-radio label="UTP_TCP">UTP_TCP</el-radio>
              </el-radio-group>
            </el-form-item>
            <!--            是否加密 允许加密，禁止加密，强制加密-->
            <el-form-item label="是否加密">
              <el-radio-group v-model="settingInfo.encryptType">
                <el-radio label="ALLOW">允许加密</el-radio>
                <el-radio label="DENY">禁止加密</el-radio>
                <el-radio label="FORCE">强制加密</el-radio>
              </el-radio-group>
            </el-form-item>

            <el-form-item label="同时下载任务数">
              <el-input v-model="settingInfo.maxConcurrentDownloads"></el-input>
            </el-form-item>
            <el-form-item label="下载完成后是否做种">
              <el-switch
                  v-model="settingInfo.needSeeds"
                  :active-value="true"
                  :inactive-value="false">
              </el-switch>
            </el-form-item>
          </el-form>
        </el-tab-pane>

        <!--        <el-tab-pane label="连接设置" name="connect">-->
        <!--          <el-form label-width="150px">-->
        <!--            <el-form-item label="监听端口范围">-->
        <!--              <el-input v-model="settingInfo.portRange"></el-input>-->
        <!--            </el-form-item>-->
        <!--            <el-form-item label="代理设置">-->
        <!--              <el-input v-model="settingInfo.proxy"></el-input>-->
        <!--            </el-form-item>-->
        <!--            <el-form-item label="连接超时时间 (秒)">-->
        <!--              <el-input v-model="settingInfo.connectionTimeout"></el-input>-->
        <!--            </el-form-item>-->
        <!--            <el-form-item label="最大连接数">-->
        <!--              <el-input v-model="settingInfo.maxConnections"></el-input>-->
        <!--            </el-form-item>-->
        <!--          </el-form>-->
        <!--        </el-tab-pane>-->

        <!--        <el-tab-pane label="高级BT设置" name="adv">-->
        <!--          <el-form label-width="150px">-->
        <!--            <el-form-item label="DHT开关">-->
        <!--              <el-switch v-model="settingInfo.dhtEnabled"></el-switch>-->
        <!--            </el-form-item>-->
        <!--            <el-form-item label="PeX开关">-->
        <!--              <el-switch v-model="settingInfo.pexEnabled"></el-switch>-->
        <!--            </el-form-item>-->
        <!--            <el-form-item label="LSD开关">-->
        <!--              <el-switch v-model="settingInfo.lsdEnabled"></el-switch>-->
        <!--            </el-form-item>-->
        <!--            <el-form-item label="加密模式">-->
        <!--              <el-select v-model="settingInfo.encryptionMode">-->
        <!--                <el-option label="强制加密" value="forced"></el-option>-->
        <!--                <el-option label="优先加密" value="preferred"></el-option>-->
        <!--                <el-option label="关闭加密" value="disabled"></el-option>-->
        <!--              </el-select>-->
        <!--            </el-form-item>-->
        <!--            <el-form-item label="上传槽位">-->
        <!--              <el-input v-model="settingInfo.uploadSlots"></el-input>-->
        <!--            </el-form-item>-->
        <!--            <el-form-item label="种子分享率限制">-->
        <!--              <el-input v-model="settingInfo.seedRatioLimit"></el-input>-->
        <!--            </el-form-item>-->
        <!--          </el-form>-->
        <!--        </el-tab-pane>-->

        <!--        <el-tab-pane label="磁盘I/O设置" name="disk">-->
        <!--          <el-form label-width="150px">-->
        <!--            <el-form-item label="磁盘缓存大小 (MB)">-->
        <!--              <el-input v-model="settingInfo.diskCacheSize"></el-input>-->
        <!--            </el-form-item>-->
        <!--            <el-form-item label="文件预分配">-->
        <!--              <el-switch v-model="settingInfo.fileAllocation"></el-switch>-->
        <!--            </el-form-item>-->
        <!--            <el-form-item label="文件优先级">-->
        <!--              <el-input v-model="settingInfo.filePriority"></el-input>-->
        <!--            </el-form-item>-->
        <!--          </el-form>-->
        <!--        </el-tab-pane>-->

        <!--        <el-tab-pane label="调度设置" name="scheduler">-->
        <!--          <el-form label-width="150px">-->
        <!--            <el-form-item label="下载完成后的操作">-->
        <!--              <el-select v-model="settingInfo.postDownloadAction">-->
        <!--                <el-option label="无操作" value="none"></el-option>-->
        <!--                <el-option label="关机" value="shutdown"></el-option>-->
        <!--                <el-option label="休眠" value="suspend"></el-option>-->
        <!--                <el-option label="运行脚本" value="runScript"></el-option>-->
        <!--              </el-select>-->
        <!--            </el-form-item>-->
        <!--            <el-form-item label="计划任务">-->
        <!--              <el-input v-model="settingInfo.scheduledTasks"></el-input>-->
        <!--            </el-form-item>-->
        <!--            <el-form-item label="自动删除种子">-->
        <!--              <el-switch v-model="settingInfo.autoDeleteSeed"></el-switch>-->
        <!--            </el-form-item>-->
        <!--          </el-form>-->
        <!--        </el-tab-pane>-->
      </el-tabs>
    </div>

    <span slot="footer" class="dialog-footer">
      <el-button @click="updateVisible(false)">取消</el-button>
      <el-button type="primary" @click="save" :loading="saveLoading">保存修改</el-button>
    </span>
    <file-explorer :visible.sync="fileExplorerDialog" :path="currentFilePath" @done="addFilePathHandle"></file-explorer>
  </el-dialog>
</template>

<script>
import FileExplorer from "@/views/main/component/FileExplorer.vue";
import {Message} from "element-ui";

export default {
  name: 'DownloadTaskSetting',
  components: {FileExplorer},
  props: {},
  data() {
    return {
      inited: false,
      tab: "basic", // 修改默认tab为"basic"
      saveLoading: false,
      fileExplorerDialog: false,
      settingInfo: {
        //下载地址
        downloadPath: '',
        //最大下载速度
        maxDownloadSpeed: -1,
        //最大上传速度
        maxUploadSpeed: -1,
        //最大同时下载任务数
        maxConcurrentDownloads: '',
        needSeeds: false,
        //监听端口范围
        portRange: '',
        proxy: '',
        connectionTimeout: '',
        maxConnections: '',
        dhtEnabled: false,
        pexEnabled: false,
        lsdEnabled: false,
        encryptionMode: 'preferred',
        uploadSlots: '',
        seedRatioLimit: '',
        diskCacheSize: '',
        fileAllocation: false,
        filePriority: '',
        postDownloadAction: 'none',
        scheduledTasks: '',
        autoDeleteSeed: false,
      },
      currentFilePath: null,
    };
  },
  computed: {
    // 弹窗是否打开
    visible() {
      return this.$store.state.downloadTaskSetting.visible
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
  mounted() {
  },
  methods: {
    choiceFilePath(type, filePath) {
      this.type = type;
      this.currentFilePath = filePath;
      this.fileExplorerDialog = true
    },
    addFilePathHandle(filePath) {
      this.settingInfo.downloadPath = filePath;
      console.debug(this.settingInfo);
    },
    handleClick() {

    },
    async save() {
      this.saveLoading = true
      // await this.$refs.form.validate();
      await this.$http.post('/config/download_task/config', Object.assign({}, this.settingInfo));
      Message.success("修改成功")
      // 保存设置信息的逻辑
      this.saveLoading = false

    },
    async init() {
      let res = await this.$http.get('/config/download_task/config');
      if (res.data) {
        this.form = Object.assign(this.settingInfo, JSON.parse(res.data));
      }
      // 初始化设置信息的逻辑
      this.inited = true;

    },
    updateVisible(value) {
      this.$store.dispatch("downloadTaskSetting/hide")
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
