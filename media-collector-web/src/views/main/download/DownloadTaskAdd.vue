<template>
  <el-dialog
      :append-to-body="true"
      :modal-append-to-body="true"
      :visible="visible"
      title="添加下载任务"
      :show-close="true"
      :width="isSmallScreen?'95%':'70%'"
      @update:visible="updateVisible"
  >

    <template v-if="status===1">
      <div style="display: flex;flex-direction: column">
        <el-row>
          <el-input type="textarea" :autosize="{ minRows: 5, maxRows: 12}"
                    v-model="url" size="mini" placeholder="" style="margin-left: 5px"></el-input>
        </el-row>
        <el-row>
          <el-button @click="download1" style="width: 100%;margin-top: 50px;margin-left: 5px;margin-right: 5px " :loading="checkLoading">
            立即下载
          </el-button>
        </el-row>
      </div>
    </template>
    <template v-else>
      <!-- 选择     -->
      <div style="display: flex;flex-direction: column">
        <el-row>
          <div style="display: flex;flex-direction: row;column-gap: 15px">
            <div style="padding: 15px;" class="download-icon">BT</div>
            <div style="display: flex;flex-direction: column;justify-content: space-between">
              <div style="font-size: 18pt">{{ downloadTaskInfo.name }}</div>
              <div style="color:#8a8a8a">{{ byteAmountToPretty(downloadTaskInfo.totalSize) }}</div>
            </div>
          </div>
        </el-row>
        <el-row style="margin-top: 15px">
          <el-tree
              :data="fileData"
              show-checkbox
              node-key="id"
              :default-checked-keys="defaultCheckedKeys"
              default-expand-all
              @check-change="checkChange"
              :props="defaultProps">
             <span class="custom-tree-node" style="width: 100%" slot-scope="{ node, data }">
               <div style="display: flex;flex-direction: row;justify-content: space-between">
                  <span>{{ data.path }}</span>
                  <span v-if="data.isFile">{{ byteAmountToPretty(data.fileSize) }}</span>
                </div>
              </span>
          </el-tree>
        </el-row>
        <el-row>
          <el-button @click="download2" style="width: 100%;margin-top: 50px;margin-left: 5px;margin-right: 5px " :loading="downloadLoading">
            下载
          </el-button>
        </el-row>
      </div>
    </template>


  </el-dialog>
</template>

<script>

import {byteAmountToPretty} from "@/utils/FunUtils";

export default {
  name: 'DownloadTaskAdd',
  components: {},
  props: {},
  data() {
    return {
      inited: false,
      checkLoading: false,
      downloadLoading: false,
      url: "",
      saveLoading: false,
      downloadTaskFileList: [],
      defaultCheckedKeys: [],
      checkedFile: [],
      /**
       * 状态 1 输入阶段  2 选择文件阶段
       */
      status: 1,
      downloadTaskInfo: Object.assign({}, {name: null, totalSize: 0}),
      fileData: [],
      defaultProps: {
        children: 'children',
        label: 'path'
      }
    };
  },
  computed: {
    // 弹窗是否打开
    visible() {
      return this.$store.state.downloadTaskAdd.visible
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
    checkChange(item, isChecked) {
      if (!item.isFile) {
        return;
      }
      if (isChecked) {
        let indexOf = this.checkedFile.indexOf(item.id)
        if (indexOf < 0) {
          this.checkedFile.push(item.id);
        }
      } else {
        let splice = this.checkedFile.indexOf(item.id)
        if (splice >= 0) {
          this.checkedFile.splice(splice, 1);
        }
      }
    },
    async download1() {
      this.checkLoading = true
      //获取种子信息
      let res = (await this.$http.post("/downloadTask/info", {url: this.url})).data;
      console.log("res is ", res)
      this.defaultCheckedKeys = res.fileList.map(item => item.path)
      this.checkedFile = res.fileList.map(item => item.path)
      this.downloadTaskInfo = Object.assign(this.downloadTaskInfo, res)
      this.status = 2
      this.fileData = res.fileTree
      this.checkLoading = false

    },

    async download2() {
      this.downloadLoading = true;
      //具体下载
      console.log("准备下载", this.checkedFile);
      await this.$http.post("/downloadTask/add", {url: this.url, fileList: this.checkedFile})
      this.$store.dispatch("downloadTaskAdd/hide")
      this.downloadLoading = false;

    },

    byteAmountToPretty,

    async init() {
      this.inited = false
      this.status = 1;
      this.defaultCheckedKeys = []
      this.checkedFile = []
      // //获取下载任务文件信息
      // let res = (await this.$http.post("/downloadTask/taskInfo", {taskId: this.downloadTaskId})).data;
      // console.log("res is ", res)
      // this.downloadTaskFileList = res.fileList
      this.inited = true

    },
    updateVisible() {
      this.$store.dispatch("downloadTaskAdd/hide")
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
