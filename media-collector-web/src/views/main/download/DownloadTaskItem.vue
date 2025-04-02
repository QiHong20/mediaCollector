<template>
  <div class="download-task-item"
       @contextmenu.prevent="contextMenu"
       v-loading="loading">
    <div style="display: flex;flex-direction: row;width: 100%;height:100%">
      <span>BT</span>
      <div style="display: flex;flex-direction: column;flex-grow: 1;">
        <div style="display: flex;flex-direction: row">
          <span style="color: #ffffff;font-size: 16pt;flex-grow: 1;">{{ downloadTaskData.name }}</span>
          <span>播放</span>
          <span>暂停</span>
        </div>
        <div style="display: flex;flex-direction: row;flex-grow: 1;">
          <span style="color: #bfbfbf;font-size: 10pt">（已下载{{
              downloadTaskData.completeFileCount
            }}/{{ downloadTaskData.needDownloadFileCount }}）</span>
          <span style="color: #bfbfbf;font-size: 10pt">{{
              byteAmountToPretty(downloadTaskData.downloaded)
            }}/ {{ byteAmountToPretty(downloadTaskData.needDownloadFileSize) }}</span>
          <span style="color: #ffffff;flex-grow: 1;font-size: 10pt;text-align: right">{{
              byteAmountToPretty(downloadTaskData.downloadSpeed)
            }}/s</span>

        </div>

      </div>

    </div>

  </div>
</template>

<script>
import '@/styles/MovieItem.scss'
import {byteAmountToPretty, DEFAULT_DOWNLOAD_TASK} from "@/utils/FunUtils";

export default {
  name: 'download-task-item',
  components: {},
  props: {
    downloadTask: Object,
  },
  data() {
    return {
      downloadTaskData: Object.assign({}, DEFAULT_DOWNLOAD_TASK),
      loading: false,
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
    this.$pageEvent.$off("refreshInfo", this.refreshEventFun);
  },
  mounted() {
    this.$pageEvent.$on("refreshInfo", this.refreshEventFun)
    this.downloadTaskData = Object.assign(this.downloadTaskData, this.downloadTask)
  },
  methods: {
    byteAmountToPretty,
    refreshEventFun(item) {
      if (item.subEvent !== 'downloadTask') {
        return;
      }
      if (item.payload !== this.downloadTask.id) {
        return;
      }
      console.info("refreshInfo On ", item);
      this.refresh();
    },
    async play() {
      // this.$playerEvent.$emit("play", {movieId: this.downloadTask.id})
    },

    async refresh() {
      this.loading = true;
      let result = await this.$http.post('/movie/info/' + this.downloadTask.id, {})

      if (result.data) {
        this.downloadTaskData = Object.assign(this.downloadTaskData, result.data);
        this.$emit("update:movie", result.data)
      }
      this.loading = false;
    },

    movieClickHandle(movie) {
      if (this.preventClickEvent) {
        return;
      }
      if (!this.isSelectMode) {
        if (this.routeMode === 'push') {
          this.$router.push({
            path: "/main/movieDetail",
            query: {
              movieId: movie.id
            }
          });
        } else {
          this.$router.replace({
            path: "/main/movieDetail",
            query: {
              movieId: movie.id
            }
          });
        }
      } else {
        this.selectItem();
      }

    },

    getViewedMenu(movie) {

      let viewedMenu = [];
      if (movie.viewed === 1) {
        viewedMenu.push({
          label: "标记为未播放",
          onClick: async () => {
            this.loading = true
            await this.unViewedMovie()
            this.loading = false
          }
        })
      }
      return viewedMenu;
    },
    async contextMenu(event) {
      let data = this.downloadTaskData
      console.info("event is ", event);
      if (this.loading) {
        return;
      }
      this.loading = true


      let viewedMenu = this.getViewedMenu(data)
      let collectionMenu = await this.getCollectionMenu(data)
      this.loading = false
      this.$contextmenu({
        event, // 鼠标事件信息
        customClass: "context-menu-container", // 自定义菜单 class
        zIndex: 3, // 菜单样式 z-index
        minWidth: 20, // 主菜单最小宽度
        items: [
          {
            label: "匹配",
            divided: false,
            onClick: () => {
              this.$store.dispatch("movieMatch/show", {movieId: this.movie.id, title: this.downloadTaskData.title})
            }
          },
          ...viewedMenu,
          {
            label: "分离",
            divided: false,
            onClick: () => {
              this.$http.post("/movie/operate/detach/" + this.movie.id);
            }
          },
          {
            label: "删除",
            divided: false,
            onClick: () => {

              this.$confirm('是否确认删除影片, 是否继续?', '提示', {
                confirmButtonText: '确定',
                cancelButtonText: '取消',
                type: 'warning'
              }).then(() => {
                this.$http.post("/movie/delete/" + this.movie.id);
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
