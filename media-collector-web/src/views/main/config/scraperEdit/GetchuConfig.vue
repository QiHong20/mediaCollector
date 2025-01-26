<template>
  <div v-loading="loading">
    <el-form ref="form" :model="form" :rules="rules" label-width="80px">

      <el-form-item label="url" prop="url">
        <el-input v-model="form.url" placeholder="请填写getchu主页"></el-input>
      </el-form-item>
      <el-form-item label="cookie" prop="cookie">
        <el-input v-model="form.cookie" placeholder="请填写getchu cookie"></el-input>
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

const DEFAULT_FORM = {url: null,cookie:null}

export default {
  name: 'GetchuConfig',
  data() {
    return {
      loading: false,
      chartData: [],
      form: Object.assign({}, DEFAULT_FORM),
      rules: {

        url: [
          {required: true, message: '请填写请填写getchu主页', trigger: 'blur'}
        ],
        cookie: [
          {required: true, message: '请填写请填写getchu cookie', trigger: 'blur'}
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
      let res = await this.$http.get('/config/system_scraper/getchu');
      if (res.data) {
        this.form = Object.assign(this.form, JSON.parse(res.data));
      }

    },
    async onSubmit() {
      await this.$refs.form.validate();
      await this.$http.post('/config/system_scraper/getchu', Object.assign({}, this.form));
      Message.success("修改成功")
    },
  }
}
</script>

<style>

</style>
