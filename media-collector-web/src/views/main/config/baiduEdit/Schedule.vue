<template>
  <div v-loading="loading">

    <el-form ref="form" :model="form" :rules="rules" label-width="80px">
      <el-form-item label="是否启用" prop="scheduleEnable">
        <el-switch
            v-model="form.scheduleEnable">
        </el-switch>
      </el-form-item>
      <el-form-item label="星期一" prop="day1">
        <el-input v-model="form.scheduleConfig.day1" placeholder="请填写同步时间,如1-2,21-22表示 1点到2点,21点到22点开启同步任务"></el-input>
      </el-form-item>
      <el-form-item label="星期二" prop="day2">
        <el-input v-model="form.scheduleConfig.day2" placeholder="请填写同步时间,如1-2,21-22表示 1点到2点,21点到22点开启同步任务"></el-input>
      </el-form-item>
      <el-form-item label="星期三" prop="day3">
        <el-input v-model="form.scheduleConfig.day3" placeholder="请填写同步时间,如1-2,21-22表示 1点到2点,21点到22点开启同步任务"></el-input>
      </el-form-item>
      <el-form-item label="星期四" prop="day4">
        <el-input v-model="form.scheduleConfig.day4" placeholder="请填写同步时间,如1-2,21-22表示 1点到2点,21点到22点开启同步任务"></el-input>
      </el-form-item>
      <el-form-item label="星期五" prop="day5">
        <el-input v-model="form.scheduleConfig.day5" placeholder="请填写同步时间,如1-2,21-22表示 1点到2点,21点到22点开启同步任务"></el-input>
      </el-form-item>
      <el-form-item label="星期六" prop="day6">
        <el-input v-model="form.scheduleConfig.day6" placeholder="请填写同步时间,如1-2,21-22表示 1点到2点,21点到22点开启同步任务"></el-input>
      </el-form-item>
      <el-form-item label="星期日" prop="day7">
        <el-input v-model="form.scheduleConfig.day7" placeholder="请填写同步时间,如1-2,21-22表示 1点到2点,21点到22点开启同步任务"></el-input>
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


export default {
  name: 'BaiduScheduleConfig',
  data() {
    return {
      loading: false,
      chartData: [],
      form: {
        scheduleEnable: false,
        scheduleConfig: {
          day1: "",
          day2: "",
          day3: "",
          day4: "",
          day5: "",
          day6: "",
          day7: ""
        },

      },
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
    async init() {
      let res = await this.$http.get('/config/baiduyun/schedule');
      if (res.data) {
        this.form = Object.assign(this.form, JSON.parse(res.data));
      }
       this.$http.get('/baiduyun/taskInfo');
    },
    async onSubmit() {
      await this.$refs.form.validate();
      await this.$http.post('/config/baiduyun/schedule', Object.assign({}, this.form));
      Message.success("修改成功")
    },
  }
}
</script>

<style>

</style>
