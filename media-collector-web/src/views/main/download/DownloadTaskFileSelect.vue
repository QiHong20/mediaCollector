<template>
  <el-dialog
      :append-to-body="true"
      :modal-append-to-body="true"
      :visible="visible"
      :center="true"
      :show-close="false"
      :width="isSmallScreen?'95%':'70%'"
      @update:visible="updateVisible"
  >
    <div v-loading="!inited" style="max-height: 400px;overflow-y: auto;padding-bottom:30px ">
      <template v-for="item in downloadTaskFileList">
        <div :key="item.id" style="display: flex;flex-direction: row;    justify-content: space-between;">
          <div style="display: flex;flex-direction: column;  ">
            <div style="font-size: 16pt">{{ item.fileName }}</div>
            <div style="color: #a3a3a3">{{ byteAmountToPretty(item.downloaded) }}/{{
                byteAmountToPretty(item.fileSize)
              }}
            </div>
          </div>
          <div style="align-items: center;align-content: center;" @click="playFile(item)">
            <i class="el-icon-video-play download-operate-icon" style="font-size: 18pt"></i>
          </div>
        </div>
      </template>
    </div>

    <!--    <span slot="footer" class="dialog-footer">-->
    <!--      <el-button @click="updateVisible(false)">取消</el-button>-->
    <!--      <el-button type="primary" @click="save" :loading="saveLoading">保存修改</el-button>-->
    <!--    </span>-->
  </el-dialog>
</template>

<script>

import {byteAmountToPretty} from "../../../utils/FunUtils";

export default {
  name: 'DownloadTaskFileSelect',
  components: {},
  props: {},
  data() {
    return {
      inited: false,
      saveLoading: false,
      downloadTaskFileList: []
    };
  },
  computed: {
    // 弹窗是否打开
    visible() {
      return this.$store.state.downloadTaskFileSelect.visible
    },
    downloadTaskId() {
      return this.$store.state.downloadTaskFileSelect.downloadTaskId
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
    playFile(fileItem) {
      console.log("播放", fileItem)
      this.$store.dispatch("downloadTaskFileSelect/hide")
      //播放
      this.$playerEvent.$emit("play", {downloadTaskFileId: fileItem.id})


    },
    byteAmountToPretty,

    async init() {
      this.inited = false

      //获取下载任务文件信息
      let res = (await this.$http.post("/downloadTask/taskInfo", {taskId: this.downloadTaskId})).data;
      console.log("res is ", res)
      this.downloadTaskFileList = res.fileList
      this.inited = true

    },
    updateVisible() {
      this.$store.dispatch("downloadTaskFileSelect/hide")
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
