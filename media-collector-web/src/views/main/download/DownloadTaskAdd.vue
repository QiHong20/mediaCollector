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

    <el-form ref="form" label-width="80px">
      <el-form-item label="下载方式">
        <el-radio-group v-model="downloadType">
          <el-radio :label="1">磁力链接</el-radio>
          <el-radio :label="2">种子文件</el-radio>
        </el-radio-group>
      </el-form-item>
      <el-form-item label="磁力链接" v-if="downloadType===1">
        <el-input v-model="magnetUrl"></el-input>
        <el-button @click="showInfo" size="mini" style="margin-top: 5px;margin-left: 5px;margin-right: 5px "
                   :loading="checkLoading">
          查看文件信息
        </el-button>
      </el-form-item>
      <el-form-item v-if="downloadType===2">
        <div style="flex-grow: 0;margin-bottom: 50px">
          <el-upload
              class="upload-file"
              drag
              multiple
              :show-file-list="false"
              action="''"
              :http-request="downloadTorrent">
            <i class="el-icon-upload"></i>
            <div class="el-upload__text">将种子文件拖到此处，或<em>点击上传</em></div>
          </el-upload>
        </div>

      </el-form-item>
      <el-form-item v-if="checkedFile.length>0" label="已选文件">
        <div>
          {{ checkedFile.length }}个文件
          <el-button @click="selectFileDialog=true"
                     size="mini"
          >重新选择
          </el-button>
        </div>

      </el-form-item>
      <el-form-item label="所属库">
        <el-select placeholder="请选择所属库" v-model="libraryId">
          <el-option v-for="item in libraryList" :key="item.id" :label="item.name" :value="item.id"></el-option>
        </el-select>
      </el-form-item>
      <el-form-item label="下载地址">
        <el-input v-model="downloadPath" placeholder="请输入内容" style="width:100%">
          <el-button slot="append" icon="el-icon-edit" @click="editDirectory"></el-button>
        </el-input>
      </el-form-item>

      <el-form-item>

        <el-button @click="download"
                   style="margin-top: 5px;margin-left: 5px;margin-right: 5px "
        >
          立即下载
        </el-button>

      </el-form-item>


    </el-form>

    <file-select :visible.sync="selectFileDialog"
                 :file-data="fileData"
                 :default-checked-keys="checkedFile"
                 :download-task-info="downloadTaskInfo"
                 @done="chooseFileList"></file-select>
    <file-explorer :visible.sync="fileExplorerDialog" :path="downloadPath"
                   @done="chooseDownloadPath"></file-explorer>
  </el-dialog>
</template>

<script>

import {byteAmountToPretty} from "@/utils/FunUtils";
import FileExplorer from "@/views/main/component/FileExplorer.vue";
import FileSelect from "@/views/main/component/FileSelect.vue";

export default {
  name: 'DownloadTaskAdd',
  components: {FileExplorer, FileSelect},
  props: {},
  data() {
    return {
      inited: false,
      checkLoading: false,
      downloadLoading: false,
      downloadType: 1,
      magnetUrl: "",
      downloadPath: "",
      saveLoading: false,
      base64: null,
      libraryId: null,
      downloadTaskFileList: [],
      fileExplorerDialog: false,
      selectFileDialog: false,
      checkedFile: [],
      originFileList: [],
      libraryList: [],

      downloadTaskInfo: Object.assign({}, {name: null, totalSize: 0}),
      fileData: [],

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

    chooseDownloadPath(filePath) {
      this.downloadPath = filePath;
    },
    chooseFileList(fileList) {
      console.log("chooseFileList ", fileList)
      this.checkedFile = fileList.map(v => v)
    },
    editDirectory() {
      this.fileExplorerDialog = true
    },

    async downloadTorrent(option) {
      // 用户上传torrent，转成base64,调用downloadTask/info

      this.magnetUrl = null;
      let file = option.file
      // file 转成base64
      this.base64 = await new Promise((resolve, reject) => {
        const reader = new FileReader();
        reader.onload = () => {
          // 提取纯 base64 字符串（去掉 data:...;base64, 前缀）
          const result = reader.result.split(',')[1];
          resolve(result);
        };
        reader.onerror = () => reject(new Error('文件读取失败'));
        reader.readAsDataURL(file);
      });

      let res = (await this.$http.post("/downloadTask/info", {torrentData: this.base64})).data;
      console.log("res is ", res)
      this.checkedFile = res.fileList.map(item => item.path)
      this.originFileList = res.fileList
      this.downloadTaskInfo = Object.assign(this.downloadTaskInfo, res)
      this.fileData = res.fileTree
      this.selectFileDialog = true;
      this.checkLoading = false


    },
    async showInfo() {
      this.checkLoading = true
      //获取种子信息
      try {
        let res = (await this.$http.post("/downloadTask/info", {magnetUrl: this.magnetUrl})).data;
        console.log("res is ", res)
        this.originFileList = res.fileList
        this.checkedFile = res.fileList.map(item => item.path)
        this.downloadTaskInfo = Object.assign(this.downloadTaskInfo, res)
        this.fileData = res.fileTree
        this.selectFileDialog = true;
      } finally {
        this.checkLoading = false
      }

    },


    async download() {
      this.downloadLoading = true;
      try {
        if (!this.libraryId) {
          this.$message.error("请选择所属库");
          return;
        }
        if (!this.downloadPath) {
          this.$message.error("请选择下载路径");
          return;
        }

        //具体下载
        console.log("准备下载", this.checkedFile, this.originFileList);
        let fileList = this.checkedFile.map(v => {
          return this.originFileList[this.originFileList.findIndex(item => item.path === v)].index
        })
        console.log("准备下载2", fileList);

        await this.$http.post("/downloadTask/add", {
          magnetUrl: this.downloadType === 1 ? this.magnetUrl : null,
          torrentData: this.downloadType === 2 ? this.base64 : null,
          fileList: fileList.length > 0 ? fileList : null,
          libraryId: this.libraryId,
          downloadPath: this.downloadPath
        })
        this.$store.dispatch("downloadTaskAdd/hide")
        this.$emit("add")
      } finally {
        this.downloadLoading = false;
      }


    },

    byteAmountToPretty,

    async init() {
      this.inited = false
      this.checkedFile = []
      this.libraryId = null;
      this.downloadPath = null
      this.downloadType = 1
      let res = await this.$http.get("/library/list");
      console.debug(res);
      this.libraryList.splice(0, 999);
      this.libraryList = this.libraryList.concat(res.data);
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
