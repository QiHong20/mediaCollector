<template>
  <div class="download-task-item"
       @contextmenu.prevent="contextMenu"
       v-loading="loading">
    <div
        style="display: flex;flex-direction: column;width: 100%;height:100%;row-gap: 10px;box-sizing: border-box;padding: 10px">
      <div
          style="display: flex;flex-direction: row;width: 100%;height:100%;column-gap: 10px;box-sizing: border-box;align-content: center;">

        <span class="download-icon">BT</span>
        <div style="display: flex;flex-direction: row;flex-grow: 1;" @click="showDetail">
          <div class='download-task-title' style="display: flex;flex-direction: column;flex-grow: 1;row-gap: 10px;">
            <span style="color: #ffffff;font-size: 18pt;flex-grow: 1;
            width: 100%;  overflow: hidden;text-overflow: ellipsis;">{{
                downloadTaskData.name
              }}</span>
            <template v-if="downloadTaskData.torrentState==='CHECKING_FILES'">
                <span style="color: #979797;font-size: 8pt;flex-grow: 1;">检查文件中:{{
                    getCheckFileProgress()
                  }}%</span>
            </template>
            <template v-else-if="downloadTaskData.torrentState==='DOWNLOADING'">
              <span style="color: #979797;font-size: 8pt;flex-grow: 1;">正在下载</span>
            </template>
            <template v-else-if="downloadTaskData.torrentState==='SEEDING'">
              <span style="color: #979797;font-size: 8pt;flex-grow: 1;">正在做种</span>
            </template>
            <div style="display: flex;flex-direction: row;flex-grow: 1;align-items: center;">
          <span style="color: #bfbfbf;font-size: 10pt">(已下载{{
              downloadTaskData.completeFileCount
            }}/{{ downloadTaskData.needDownloadFileCount }})</span>
              <span style="color: #bfbfbf;font-size: 10pt">{{
                  byteAmountToPretty(downloadTaskData.downloaded)
                }}/ {{ byteAmountToPretty(downloadTaskData.needDownloadFileSize) }}</span>
              <div v-if="downloadTaskData.torrentState==='DOWNLOADING'||downloadTaskData.torrentState==='SEEDING'"
                   style="color: #3498db">
                <i class="el-icon-caret-bottom "></i>
                <span style="font-size: 8pt">
                {{ downloadTaskData.connections }}
              </span>

              </div>
              <div v-if="downloadTaskData.torrentState==='DOWNLOADING'||downloadTaskData.torrentState==='SEEDING'"
                   style="color: #e67e22">
                <i class="el-icon-caret-top "></i>
                <span style="font-size: 8pt">
              {{ downloadTaskData.seeds }}
                </span>
              </div>
            </div>
          </div>
          <div class='download-task-item-right-box'
               style="display: flex;flex-direction: column;justify-content: space-around">
            <div class='btn-group' style="display: flex;flex-direction: row;justify-content: right">
              <i class="el-icon-video-play download-operate-icon" @click.stop="play"></i>
              <i class="el-icon-download download-operate-icon" @click.stop="resume"
                 v-if="downloadTaskData.torrentState==='PAUSED'&&downloadTaskData.finished!==1"></i>
              <i class="el-icon-video-pause download-operate-icon" @click.stop="pause"
                 v-if="downloadTaskData.torrentState==='DOWNLOADING'&&downloadTaskData.finished!==1"></i>
            </div>
            <!--下载速度-->
            <div v-if="downloadTaskData.torrentState==='DOWNLOADING'" style="color: #3498db;width: 75px;text-align:right;">
              <i class="el-icon-caret-bottom "></i>
              <span style="color: #ffffff;flex-grow: 1;font-size: 8pt;text-align: right;">{{
                  byteAmountToPretty(downloadTaskData.downloadSpeed)
                }}/s</span>
            </div>
            <!--上传速度-->
            <div style="color: #e67e22;width: 75px;text-align:right;"
                 v-if="downloadTaskData.torrentState==='DOWNLOADING'||downloadTaskData.torrentState==='SEEDING'">
              <i class="el-icon-caret-top "></i>
              <span style="color: #ffffff;flex-grow: 1;font-size: 8pt;text-align: right;">{{
                  byteAmountToPretty(downloadTaskData.uploadSpeed)
                }}/s</span>
            </div>
          </div>
        </div>
      </div>
      <div style="position: relative">
        <div class="entity-progress-box">
          <div class="entity-progress" :style="{width:downloadTaskData.progress*100+'%'}"></div>
        </div>
      </div>
      <file-explorer :visible.sync="fileExplorerDialog" :path="downloadTaskData.downloadPath"
                     @done="chooseMovePath"></file-explorer>
    </div>
  </div>
</template>

<script>
import '@/styles/MovieItem.scss'
import {byteAmountToPretty, DEFAULT_DOWNLOAD_TASK} from "@/utils/FunUtils";
import FileExplorer from "@/views/main/component/FileExplorer.vue";

export default {
  name: 'download-task-item',
  components: {FileExplorer},
  props: {
    downloadTask: Object,
  },
  data() {
    return {
      downloadTaskData: Object.assign({}, DEFAULT_DOWNLOAD_TASK),
      loading: false,
      fileExplorerDialog: false,

    }
  },
  computed: {
    isSmallScreen() {
      return this.$store.state.screen.isSmallScreen;
    },
  },
  watch: {
    downloadTask() {
      this.downloadTaskData = Object.assign(this.downloadTaskData, DEFAULT_DOWNLOAD_TASK, this.downloadTask)
    },
  },

  created() {

  },
  beforeDestroy() {
    console.debug("卸载监听")
    this.$pageEvent.$off("downloadTask", this.downloadTaskUpdate);
  },
  mounted() {
    this.$pageEvent.$on("downloadTask", this.downloadTaskUpdate)
    this.downloadTaskData = Object.assign(this.downloadTaskData, this.downloadTask)
  },
  methods: {
    getCheckFileProgress() {
      return (this.downloadTaskData.checkFileProgress * 100).toFixed(2);
    },
    byteAmountToPretty,
    downloadTaskUpdate(item) {
      if (item.subEvent !== 'status') {
        return;
      }
      let payload = item.payload;
      if (payload.infoHash !== this.downloadTaskData.infoHash) {
        return;
      }

      this.downloadTaskData = Object.assign(this.downloadTaskData, payload);
      this.$emit("update:downloadTask", payload)
    },

    async play() {
      this.$store.dispatch("downloadTaskFileSelect/show", {downloadTaskId: this.downloadTaskData.id})
    },
    async showDetail() {
      this.$store.dispatch("downloadTaskDetail/show", {
        infoHash: this.downloadTaskData.infoHash,
        downloadTaskId: this.downloadTaskData.id
      })
    },
    async pause() {
      this.$http.post("/downloadTask/pause", {taskId: this.downloadTaskData.id});

    },
    async resume() {
      console.log("resume", this.downloadTaskData)
      this.$http.post("/downloadTask/resume", {taskId: this.downloadTaskData.id});
    },
    chooseMovePath(path) {
      console.log("chooseMovePath", path)
      this.$http.post("/downloadTask/hardLink", {
        taskId: this.downloadTaskData.id,
        path: path
      });
    },
    async contextMenu(event) {
      console.info("event is ", event);
      if (this.loading) {
        return;
      }

      let arr = [{
        label: "硬链接至其他位置",
        divided: false,
        onClick: () => {
          this.fileExplorerDialog = true
        }
      }]
      if (this.downloadTaskData.torrentState === 'SEEDING') {
        arr.push({
          label: "停止做种",
          divided: false,
          onClick: async () => {
            await this.$http.post("/downloadTask/stopSeeds", {
              taskId: this.downloadTaskData.id
            });
          }
        })
      }
      if (this.downloadTaskData.torrentState === 'FINISHED' || this.downloadTaskData.torrentState === 'STOPPED') {
        arr.push({
          label: "开始做种",
          divided: false,
          onClick: async () => {
            await this.$http.post("/downloadTask/startSeeds", {
              taskId: this.downloadTaskData.id
            });
          }
        })
      }

      this.loading = false
      this.$contextmenu({
        event, // 鼠标事件信息
        customClass: "context-menu-container", // 自定义菜单 class
        zIndex: 3, // 菜单样式 z-index
        minWidth: 20, // 主菜单最小宽度
        items: [
          ...arr,

          {
            label: "强制检查文件",
            divided: false,
            onClick: async () => {
              await this.$http.post("/downloadTask/checkFile", {
                taskId: this.downloadTaskData.id
              });
              this.$emit("checkFile")
            }
          },
          {
            label: "复制磁力链接",
            divided: false,
            onClick: async () => {
              navigator.clipboard.writeText(`magnet:?xt=urn:btih:${this.downloadTaskData.infoHash}`)
                  .then(function () {
                    console.log('文本已成功复制到剪贴板');
                  }).catch(function (err) {
                console.error('复制失败: ', err);
              });

            }
          },
          {
            label: "删除",
            divided: false,
            onClick: () => {
              this.$confirm('确认删除, 是否继续?', '提示', {
                confirmButtonText: '确定',
                cancelButtonText: '取消',
                type: 'warning'
              }).then(async () => {
                await this.$http.post("/downloadTask/delete", {
                  taskId: this.downloadTaskData.id,
                  needDeleteFiles: true
                });
                this.$emit("delete")
              }).catch(() => {

              });
            }
          },


        ]
      });
      return false;
    },


  }
}

</script>

<style lang="scss">
</style>
