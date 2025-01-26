<template>
  <div v-loading="loading">
    <el-form ref="form" :model="form" :rules="rules" label-width="90px">

      <el-form-item label="host" prop="host">
        <el-input v-model="form.host" placeholder="请填写host"></el-input>
      </el-form-item>
      <el-form-item label="port" prop="port">
        <el-input v-model="form.port" placeholder="请填写端口"></el-input>
      </el-form-item>
      <el-form-item label="用户名" prop="username">
        <el-input v-model="form.username" placeholder="请填写用户名"></el-input>
      </el-form-item>
      <el-form-item label="授权码" prop="password">
        <el-input v-model="form.password" placeholder="请填写授权码"></el-input>
      </el-form-item>
      <el-form-item label="默认接收者" prop="receivers">
        <el-input v-model="form.receivers" placeholder="请填写默认接收者"></el-input>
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

const DEFAULT_FORM = {host: null, username: null, password: null, port: null, receivers: null}

export default {
  name: 'EmailConfig',
  data() {
    return {
      loading: false,
      chartData: [],
      form: Object.assign({}, DEFAULT_FORM),
      rules: {
        host: [
          {required: true, message: '请填写host', trigger: 'blur'}
        ],
        port: [
          {required: true, message: '请填写端口', trigger: 'blur'}
        ],
        username: [
          {required: true, message: '请填写用户名', trigger: 'blur'}
        ],
        password: [
          {required: true, message: '请填写授权码', trigger: 'blur'}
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
      let res = await this.$http.get('/config/system_email');
      if (res.data) {
        Object.assign(this.form, res.data);
      }

    },
    async onSubmit() {
      await this.$refs.form.validate();
      await this.$http.post('/config/system_email', Object.assign({}, this.form));
      Message.success("修改成功")
    },
  }
}
</script>

<style>

</style>
