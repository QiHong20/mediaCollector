<template>
  <div v-loading="loading">
    <el-form :inline="true" :model="where" class="demo-form-inline">
      <el-form-item label="库名称">
        <el-select v-model="where.libraryId">
          <el-option v-for="item in libraryOptions" :label="item.name" :value="item.id" :key="item.id"></el-option>
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="search">查询</el-button>
      </el-form-item>
    </el-form>
    <vxe-grid ref="table" v-bind="gridOptions" @page-change="pageChangeEvent"></vxe-grid>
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
        stripe: true,
        loading: false,
        resizable: true,
        // height: 530,
        rowId: 'id',
        pagerConfig: {
          // 默认每页大小
          pageSize: 10,
          total: 0,
          currentPage: 1,
        },
        checkboxConfig: {
          // 设置复选框支持分页勾选，需要设置 rowId 行数据主键
          reserve: true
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
    this.loadList();
  },
  async created() {

  },

  destroyed() {
  },
  methods: {
    async loadList() {
      this.gridOptions.loading = true;
      let data = (await this.$http.post("/baiduyun/log/list", {
        pageSize: this.gridOptions.pagerConfig.pageSize,
        page: this.gridOptions.pagerConfig.currentPage, ...this.where
      })).data
      console.log("data", data);
      this.gridOptions.data = data.records;
      this.gridOptions.pagerConfig.total = data.total;
      this.gridOptions.loading = false;
    },
    pageChangeEvent(page) {
      console.log("page", page);
      this.gridOptions.pagerConfig.currentPage = page.currentPage;
      this.loadList()
    },
    search() {
      this.loadList()
    },
  },
  computed: {},
}
</script>

<style>

</style>
