<template>
  <div v-loading="loading">
    <el-form ref="form" :model="form" :rules="rules" label-width="80px">
      <el-form-item label="加密密码" prop="encodePwd">
        <el-input v-model="form.encodePwd" placeholder="请填写加密密码"></el-input>
      </el-form-item>
      <el-form-item label="appId" prop="appId">
        <el-input v-model="form.appId" placeholder="请填写appId"></el-input>
      </el-form-item>
      <el-form-item label="appKey" prop="appKey">
        <el-input v-model="form.appKey" placeholder="请填写appKey"></el-input>
      </el-form-item>
      <el-form-item label="appSecret" prop="appSecret">
        <el-input v-model="form.appSecret" placeholder="请填写appSecret"></el-input>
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

const DEFAULT_FORM = {
  appId: null,
  appSecret: null,
  appKey: null,
  encodePwd: null,
}

export default {
  name: 'BaiduyunConfig',
  data() {
    return {
      form: Object.assign({}, DEFAULT_FORM),
      loading: false,
      chartData: [],
      libraryList: [],
      rules: {
        appSecret: [
          {required: true, message: '请填写appSecret', trigger: 'blur'}
        ],
        appId: [
          {required: true, message: '请填写appId', trigger: 'blur'}
        ],
        appKey: [
          {required: true, message: '请填写appKey', trigger: 'blur'}
        ],
        encodePwd: [
          {required: true, message: '请填写加密密码', trigger: 'blur'}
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
      let res = await this.$http.get('/config/baiduyun/config');
      if (res.data) {
        this.form = Object.assign(this.form, JSON.parse(res.data));
      }

    },
    async onSubmit() {
      await this.$refs.form.validate();
      await this.$http.post(`/config/baiduyun/config`, Object.assign({}, this.form));
      Message.success("修改成功")
    },

  }
}
</script>

<style lang="scss">
.text {
  color: #ffffff;

}
</style>
