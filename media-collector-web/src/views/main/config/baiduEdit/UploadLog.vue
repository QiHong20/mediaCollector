<template>
  <div v-loading="loading">
    <el-form :inline="true" :model="where" class="demo-form-inline">
      <el-form-item label="活动区域">
        <el-select v-model="where.libraryId">
          <el-option v-for="item in libraryOptions" :label="item.name" :value="item.id" :key="item.id"></el-option>
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="search">查询</el-button>
      </el-form-item>
    </el-form>
    <vxe-grid ref="table" v-bind="gridOptions"></vxe-grid>
  </div>
</template>

<script>
import {byteAmountToPretty} from "@/utils/FunUtils";

export default {
  name: 'UploadLog',
  data() {
    return {
      loading: false,
      where: {},
      libraryOptions: [],
      gridOptions: {
        border: true,
        resizable: true,
        // height: 530,
        rowId: 'id',
        pagerConfig: {
          // 默认每页大小
          pageSize: 10
        },
        checkboxConfig: {
          // 设置复选框支持分页勾选，需要设置 rowId 行数据主键
          reserve: true
        },
        proxyConfig: {
          seq: false, // 启用动态序号代理（分页之后索引自动计算为当前页的起始序号）
          props: {
            // 自定义响应结果读取的字段，例如返回结果为：{result: [], page: {total: 10}}
            result: 'data.records',
            total: 'data.total'
          },
          ajax: {
            // 接收 Promise
            query: ({page}) => {
              return this.$http.post("/baiduyun/log/list", {
                pageSize: page.pageSize,
                page: page.currentPage, ...this.where
              })
            }
          }
        },
        columns: [

          {field: 'localPath', title: '本地路径', showOverflow: "tooltip"},
          {field: 'oldRemotePath', title: '原远程路径', showOverflow: "tooltip"},
          {field: 'remotePath', title: '远程路径', showOverflow: "tooltip"},
          {field: 'fileSize', title: '文件大小', formatter: ({cellValue}) => byteAmountToPretty(cellValue), width: 100},
          {field: 'type', title: '操作类型', formatter: ({cellValue}) => cellValue === 1 ? "新增" : "移动", width: 60},
          {field: 'createTime', title: '操作时间', width: 150}
        ]
      }
    }
  },
  async mounted() {
    // this.checkChartData()
    let res = await this.$http.get('/baiduyun/library/list');
    this.libraryOptions = res.data;
  },
  async created() {
    this.loading = true;
    this.loading = false;

  },
  destroyed() {

  },
  methods: {
    search() {
      this.$refs.table.commitProxy("reload");
    },
  },
  computed: {},
}
</script>

<style>

</style>
