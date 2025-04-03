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
      <el-input v-model="url" size="mini" placeholder="" style="width: 100px;margin-left: 5px"></el-input>
      <el-button @click="download1">下载</el-button>
    </template>
    <template v-else>
      <!-- 选择     -->
      <el-tree
          :data="fileData"
          show-checkbox
          node-key="id"
          :default-checked-keys="defaultCheckedKeys"
          default-expand-all
          @check-change="checkChange"
          :props="defaultProps">
      </el-tree>
      <el-button @click="download2">下载</el-button>
    </template>

    <!--    <span slot="footer" class="dialog-footer">-->
    <!--      <el-button @click="updateVisible(false)">取消</el-button>-->
    <!--      <el-button type="primary" @click="save" :loading="saveLoading">保存修改</el-button>-->
    <!--    </span>-->
  </el-dialog>
</template>

<script>

import {byteAmountToPretty} from "../../../utils/FunUtils";

export default {
  name: 'DownloadTaskAdd',
  components: {},
  props: {},
  data() {
    return {
      inited: false,
      url: "",
      saveLoading: false,
      downloadTaskFileList: [],
      defaultCheckedKeys: [],
      checkedFile: [],
      /**
       * 状态 1 输入阶段  2 选择文件阶段
       */
      status: 1,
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
    async download2() {
      //具体下载
      console.log("准备下载", this.checkedFile);
      // await this.$http.post("/downloadTask/add", {url: this.url, fileList: this.checkedFile})
      // this.$store.dispatch("downloadTaskAdd/hide")
    },
    async download1() {

      //获取种子信息
      let res = (await this.$http.post("/downloadTask/info", {url: this.url})).data;
      console.log("res is ", res)
      this.defaultCheckedKeys = res.fileList.map(item => item.path)
      this.checkedFile = res.fileList.map(item => item.path)
      this.status = 2
      this.fileData = res.fileTree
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
