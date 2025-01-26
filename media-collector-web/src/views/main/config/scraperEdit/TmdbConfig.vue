<template>
  <div v-loading="loading">
    <el-form ref="form" :model="form" :rules="rules" label-width="80px">

      <el-form-item label="apiKey" prop="apiKey">
        <el-input v-model="form.apiKey" placeholder="请填写tmdb api key"></el-input>
      </el-form-item>
      <el-form-item label="lang" prop="lang">
        <el-select v-model="form.lang" placeholder="请选择语言">
          <el-option label="中文" value="zh"></el-option>
          <el-option label="英文" value="en"></el-option>
        </el-select>
      </el-form-item>
      <el-form-item label="是否使用代理" prop="useProxy">
        <el-switch
            v-model="form.useProxy">
        </el-switch>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="onSubmit">确认</el-button>
        <el-button>取消</el-button>
      </el-form-item>
    </el-form>
  </div>
</template>

<script>

import {Message} from "element-ui";

const DEFAULT_FORM = {apiKey: null, lang: null, useProxy: false}

export default {
  name: 'TmdbConfig',
  data() {
    return {
      loading: false,
      chartData: [],
      form: Object.assign({}, DEFAULT_FORM),
      rules: {
        lang: [
          {required: true, message: '请选择语言', trigger: 'blur'}
        ],
        apikey: [
          {required: true, message: '请填写apiKey', trigger: 'blur'}
        ],
      }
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
    async init() {
      let res = await this.$http.get('/config/system_scraper/tmdb');
      if (res.data) {
        this.form = Object.assign(this.form, JSON.parse(res.data));
      }

    },
    async onSubmit() {
      await this.$refs.form.validate();
      await this.$http.post('/config/system_scraper/tmdb', Object.assign({}, this.form));
      Message.success("修改成功")
    },
  }
}
</script>

<style>

</style>
