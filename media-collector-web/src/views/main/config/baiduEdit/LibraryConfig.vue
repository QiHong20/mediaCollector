<template>
  <div v-loading="loading">
    <el-row>
      <el-col :span="16">
        <span class="text">名称</span>
      </el-col>
      <el-col :span="4"><span class="text">是否备份</span></el-col>
      <el-col :span="4"><span class="text">是否加密</span></el-col>
    </el-row>
    <el-divider></el-divider>
    <template v-for="library in libraryList">
      <el-row :key="library.id">
        <el-col :span="16">
          <span class="text">{{ library.name }}</span>
          <span  style="font-size: 6pt;color: #b7b7b7"> （备份进度：剩余:{{ library.uploadedAmount }}/{{ library.totalAmount }} ,已上传:{{ byteAmountToPretty(library.uploadedSize) }}/{{ byteAmountToPretty(library.totalSize) }}）</span>
        </el-col>
        <el-col :span="4">
          <el-switch
              v-model="library.needUploadBd"
              :active-value="1"
              @change="updateLibraryBaiduConfig(library)"
              :inactive-value="0">
          </el-switch>
        </el-col>
        <el-col :span="4">
          <el-switch
              v-model="library.uploadEncrypt"
              :active-value="1"
              @change="updateLibraryBaiduConfig(library)"
              :inactive-value="0">
          </el-switch>
        </el-col>
      </el-row>
      <el-divider></el-divider>
    </template>
  </div>
</template>

<script>

import {byteAmountToPretty} from "@/utils/FunUtils";

export default {
  name: 'BaiduLibraryConfig',
  data() {
    return {
      loading: false,
      chartData: [],
      libraryList: [],
      rules: {}
    }
  },
  mounted() {
    this.init()
  },
  created() {

  },
  destroyed() {
  },
  methods: {
    byteAmountToPretty,
    async init() {
      let res = await this.$http.get('/baiduyun/library/list');
      if (res.data) {
        this.libraryList = res.data;
      }

    },
    updateLibraryBaiduConfig(library) {
       this.$http.post('/baiduyun/updateLibrary',library);
    },

  }
}
</script>

<style lang="scss">
.text {
  color: #ffffff;

}
</style>
