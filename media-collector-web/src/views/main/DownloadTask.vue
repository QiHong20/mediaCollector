<template>
  <div class="main-box" style="overflow: auto;" :style="{padding: isSmallScreen?'0px':'30px'}">
    <el-row :style="{padding: isSmallScreen?'10px':'20px'}">
      <el-input v-model="where.keyword" size="mini" placeholder="" style="width: 100px;margin-left: 5px" @input="search"></el-input>
      <el-button icon="el-icon-plus" style="background: #33333300;border: none;padding-left: 2px;padding-right: 2px;margin-left: 10px "
                 @click.stop="download"
                 circle></el-button>
      <el-button icon="el-icon-s-tools" style="background: #33333300;border: none;padding-left: 2px;padding-right: 2px "
                 @click.stop="setting"
                 circle></el-button>
    </el-row>
    <div class="list-box" ref="detailBox">
      <custom-virtual-scroller
          class="scroller"
          :items="downloadTaskList"
          :size-property="SizeEnum.downloadTaskLine"
          remark="下载任务"
          :direct-line-height="100"
          :buffer="800"
          :viewRef="$refs.detailBox"
          item-key="id"
      >
        <template #mask="{status:{item}}">
          <download-task-item
              :key="item.infoHash"
              @delete="search"
              :download-task="item"></download-task-item>
        </template>

      </custom-virtual-scroller>
    </div>
    <download-task-file-select/>
    <download-task-add @add="search"/>
    <download-task-detail/>
    <download-task-peer-detail/>
    <download-task-setting/>
  </div>
</template>

<script>
import CustomVirtualScroller from "@/views/main/component/CustomVirtualScroller.vue";
import {SizeEnum} from "@/utils/RenderUtils";
import generateHandle from "@/utils/ImagePaint";
import DownloadTaskItem from "@/views/main/download/DownloadTaskItem.vue";
import DownloadTaskFileSelect from "@/views/main/download/DownloadTaskFileSelect.vue";
import DownloadTaskAdd from "@/views/main/download/DownloadTaskAdd.vue";
import DownloadTaskDetail from "@/views/main/download/DownloadTaskDetail.vue";
import DownloadTaskPeerDetail from "@/views/main/download/DownloadTaskPeerDetail.vue";
import DownloadTaskSetting from "@/views/main/download/DownloadTaskSetting.vue";

export default {
  name: 'DownloadTask',
  components: {
    DownloadTaskSetting,
    DownloadTaskAdd,
    DownloadTaskDetail,
    DownloadTaskFileSelect,
    DownloadTaskItem,
    CustomVirtualScroller,
    DownloadTaskPeerDetail,
  },
  props: {},
  computed: {
    SizeEnum() {
      return SizeEnum
    },
    isSmallScreen() {
      return this.$store.state.screen.isSmallScreen;
    },
    libraryId() {
      return this.$store.state.app.libraryId
    },
  },
  watch: {
    libraryId() {
      this.init()
    },
    $route() {
      if (this.$route.query.pageType && this.pageType !== parseInt(this.$route.query.pageType)) {
        this.pageType = parseInt(this.$route.query.pageType)
      }
    },
  },
  data() {
    return {
      where: {
        keyword: ""
      },
      heightRate: 50,
      downloadTaskList: [],
      paintFunHandle: generateHandle(3, this.isDestroyed),
      userEditVisible: false,
      userInfo: {
        username: null,
        createTime: null,
        userStatistics: {
          movieAmount: 0,
          tvAmount: 0,
          tvEpisodeAmount: 0,
          cartoonAmount: 0,

        }
      },

    }
  },
  created() {

  },
  beforeDestroy() {
    console.debug("卸载监听")
    this.$pageEvent.$off("refreshInfo", this.refreshEventFun);
  },
  mounted() {
    this.init()
    this.$pageEvent.$on("refreshInfo", this.refreshEventFun)
  },

  methods: {
    download() {
      this.$store.dispatch("downloadTaskAdd/show")
    },
    setting() {
      this.$store.dispatch("downloadTaskSetting/show")
    },

    async search() {
      let downloadTaskList = (await this.$http.post('/downloadTask/list', {})).data
      this.downloadTaskList.splice(0, 99999);
      downloadTaskList.forEach(v => this.downloadTaskList.push(v));
    },
    userEdit() {
      this.userEditVisible = true;
    },
    refreshEventFun(item) {
      if (item.subEvent !== 'userInfo') {
        return;
      }
      this.init();
    },
    isDestroyed() {
      return this._isDestroyed;
    },

    async init() {
      this.search()
    },
  }
}

</script>

<style lang="scss">

</style>
