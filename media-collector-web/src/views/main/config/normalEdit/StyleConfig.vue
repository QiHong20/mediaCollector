<template>
  <div v-loading="loading">
    <el-form ref="form" :model="form" :rules="rules" label-width="90px">

      <el-form-item label="背景色" prop="background">
        <el-select v-model="form.background" placeholder="请选择">
          <el-option
              label="默认"
              value="default">
          </el-option>
        </el-select>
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
