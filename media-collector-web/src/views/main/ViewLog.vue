<template>
  <div class="main-box" style="overflow: auto">
    <header-container>
    </header-container>
    <div style="flex-grow: 1;overflow:auto;padding: 20px">
      <vxe-grid ref="table" v-bind="gridOptions"></vxe-grid>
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
        // height: 530,
        rowId: 'id',
        pagerConfig: {
          // 默认每页大小
          pageSize: 99999999
        },
        checkboxConfig: {
          // 设置复选框支持分页勾选，需要设置 rowId 行数据主键
          reserve: true
        },
        proxyConfig: {
          seq: false, // 启用动态序号代理（分页之后索引自动计算为当前页的起始序号）
          props: {
            // 自定义响应结果读取的字段，例如返回结果为：{result: [], page: {total: 10}}
            result: 'data.data',
            total: 'data.total'
          },
          ajax: {
            // 接收 Promise
            query: ({page}) => {
              return this.$http.post("/viewLog/page", {
                page: 1, pageSize: 99999999,
                movieId: this.movieId,
                tvId: this.tvId,
                cartoonId: this.cartoonId,
                tvSeasonId: this.tvSeasonId,
                tvEpisodeId: this.tvEpisodeId,
                movieFileId: this.movieFileId,
              })
            }
          }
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
          // {field: 'remotePath', title: '远程路径', showOverflow: "tooltip"},
          // {field: 'fileSize', title: '文件大小', formatter: ({cellValue}) => byteAmountToPretty(cellValue), width: 100},
          // {field: 'type', title: '操作类型', formatter: ({cellValue}) => cellValue === 1 ? "新增" : "移动", width: 60},
          // {field: 'createTime', title: '操作时间', width: 150}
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
    init() {

    },
    search(type) {
      this.type = type;
    },
  }
}

</script>

<style lang="scss">

</style>
