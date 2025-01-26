<template>
  <div v-loading="loading">
    <el-form ref="form" :model="form" :rules="rules" label-width="80px">

      <template v-for="(url,index) in form.urlList">
        <el-form-item :key="index" :label="'url-'+index" :prop="`urlList[${index}]`" :rules="rules.urlList">

          <el-input v-model="form.urlList[index]" placeholder="请填写禁漫天堂主页">
            <el-button icon="el-icon-delete" slot="append" @click="remove(index)"></el-button>
          </el-input>
        </el-form-item>
      </template>
      <el-form-item label="cookie" prop="cookie">
        <el-input v-model="form.cookie" placeholder="请填写禁漫天堂 cookie"></el-input>
      </el-form-item>
      <el-form-item>
        <el-button type="warning" @click="addUrl">新增url</el-button>
        <el-button type="primary" @click="onSubmit">确认</el-button>
        <el-button>取消</el-button>
      </el-form-item>
    </el-form>
  </div>
</template>

<script>

import {Message} from "element-ui";

const DEFAULT_FORM = {urlList: [], cookie: null}

export default {
  name: 'JmttConfig',
  data() {
    return {
      loading: false,
      chartData: [],
      form: Object.assign({}, DEFAULT_FORM),
      rules: {
        urlList: [
          {required: true, message: '请填写请填写禁漫天堂主页', trigger: 'blur'}
        ],
        cookie: [
          {required: true, message: '请填写请填写禁漫天堂 cookie', trigger: 'blur'}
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
    remove(index) {
      if (this.form.urlList.length <= 1) {
        return;
      }
      this.form.urlList.splice(index, 1);
    },
    addUrl() {
      this.form.urlList.push("");
    },
    async init() {
      this.form.urlList.splice(0, 999);
      let res = await this.$http.get('/config/system_scraper/jmtt');
      if (res.data) {
        this.form = Object.assign(this.form, JSON.parse(res.data));
      } else {
        this.form = Object.assign({}, this.form, JSON.parse(res.data));
        this.form.urlList.push("");
      }

    },
    async onSubmit() {
      await this.$refs.form.validate();
      await this.$http.post('/config/system_scraper/jmtt', Object.assign({}, this.form));
      Message.success("修改成功")
    },
  }
}
</script>

<style>

</style>
