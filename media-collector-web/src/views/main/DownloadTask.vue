<template>
  <div class="main-box" style="overflow: auto;padding: 30px">
    <el-input v-model="where.keyword" size="mini" placeholder="" style="width: 100px;margin-left: 5px" @input="search"></el-input>
    <el-button @click="download">下载</el-button>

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
              :download-task="item"></download-task-item>
        </template>

      </custom-virtual-scroller>
    </div>
    <download-task-file-select/>
    <download-task-add/>
  </div>
</template>

<script>
import CustomVirtualScroller from "@/views/main/component/CustomVirtualScroller.vue";
import {SizeEnum} from "@/utils/RenderUtils";
import generateHandle from "@/utils/ImagePaint";
import DownloadTaskItem from "@/views/main/download/DownloadTaskItem.vue";
import DownloadTaskFileSelect from "@/views/main/download/DownloadTaskFileSelect.vue";
import DownloadTaskAdd from "@/views/main/download/DownloadTaskAdd.vue";

export default {
  name: 'DownloadTask',
  components: {
    DownloadTaskAdd,
    DownloadTaskFileSelect,
    DownloadTaskItem,
    CustomVirtualScroller,
  },
  props: {},
  computed: {
    SizeEnum() {
      return SizeEnum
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

    search() {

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
      let userInfoData = (await this.$http.get('/user/info')).data
      Object.assign(this.userInfo, userInfoData);

      let downloadTaskList = (await this.$http.post('/downloadTask/list', {})).data
      this.downloadTaskList.splice(0, 99999);
      downloadTaskList.forEach(v => this.downloadTaskList.push(v));
    },
  }
}

</script>

<style lang="scss">

</style>
