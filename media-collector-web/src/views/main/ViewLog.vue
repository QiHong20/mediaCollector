<template>
  <div class="main-box" style="overflow: auto">
    <header-container>
    </header-container>
    <div style="flex-grow: 1;overflow:auto;padding: 20px">
      <vxe-grid ref="table" v-bind="gridOptions" @page-change="pageChangeEvent"></vxe-grid>
    </div>
  </div>
</template>

<script>
import HeaderContainer from "@/views/main/component/HeaderContainer.vue";
import AppLoading from "@/views/main/AppLoading.vue";
import {secondToTimePretty} from "@/utils/FunUtils";

export default {
  name: 'ViewLog',
  components: {AppLoading, HeaderContainer},
  props: {},
  computed: {
    movieId() {
      return this.$route.query.movieId;
    },
    tvId() {
      return this.$route.query.tvId;
    },
    cartoonId() {
      return this.$route.query.cartoonId;
    },
    tvSeasonId() {
      return this.$route.query.tvSeasonId;
    },
    tvEpisodeId() {
      return this.$route.query.tvEpisodeId;
    },
    movieFileId() {
      return this.$route.query.movieFileId;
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
      gridOptions: {
        border: true,
        resizable: true,
        loading: false,
        // height: 530,
        rowId: 'id',
        checkboxConfig: {
          // 设置复选框支持分页勾选，需要设置 rowId 行数据主键
          reserve: true
        },
        pagerConfig: {
          // 默认每页大小
          pageSize: 99999999,
          total: 0,
          currentPage: 1,
        },
        columns: [
          {field: 'username', title: '用户', showOverflow: "tooltip"},
          {field: 'startTime', title: '观看开始时间', showOverflow: "tooltip"},
          {field: 'endTime', title: '观看结束时间', showOverflow: "tooltip"},
          {field: 'platform', title: '平台', showOverflow: "tooltip"},
          {field: 'deviceName', title: '设备', showOverflow: "tooltip"},
          {field: 'os', title: '系统', showOverflow: "tooltip"},
          {
            field: 'viewedSeconds',
            title: '观看时长',
            showOverflow: "tooltip",
            formatter: ({cellValue}) => secondToTimePretty(cellValue)
          },
        ]
      }
    }
  },
  created() {
    console.debug(this.$route);
    if (this.$route.query.pageType) {
      this.pageType = parseInt(this.$route.query.pageType);
    }
  },
  mounted() {
    this.init()
  },
  methods: {
    async loadList() {
      this.gridOptions.loading = true;
      let data = (await this.$http.post("/viewLog/page", {
        page: 1, pageSize: 99999999,
        movieId: this.movieId,
        tvId: this.tvId,
        cartoonId: this.cartoonId,
        tvSeasonId: this.tvSeasonId,
        tvEpisodeId: this.tvEpisodeId,
        movieFileId: this.movieFileId,
      })).data
      console.log("======list", data);
      this.gridOptions.data = data.data;
      // this.gridOptions.data = [{username: "admin", startTime: "2023-08-01 00:00:00", endTime: "2023-08-01 00:01:00", platform: "PC", deviceName: "Windows", os: "Windows 10", viewedSeconds: 60}]
      this.gridOptions.pagerConfig.total = data.total;
      this.gridOptions.loading = false;
    },
    pageChangeEvent(page) {
      console.log("page", page);
      this.gridOptions.pagerConfig.currentPage = page.currentPage;
      this.loadList()
    },
    init() {
      this.loadList();
    },
    search(type) {
      this.type = type;
    },
  }
}

</script>

<style lang="scss">

</style>
