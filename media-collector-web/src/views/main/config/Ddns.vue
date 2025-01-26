<template>
  <div class="config-box" :class="{'is-small-screen':isSmallScreen}">
    <el-tabs :tab-position="'top'" v-model="tab" type="card">
      <el-tab-pane label="总览" name="index">
        <el-form ref="form" :model="form" :rules="rules" label-width="80px">
          <el-form-item label="domain" prop="apiKey">
            <el-input v-model="form.domain" placeholder="请填写域名"></el-input>
          </el-form-item>
          <el-form-item label="appKey" prop="appKey">
            <el-input v-model="form.appKey" placeholder="请填写appKey"></el-input>
          </el-form-item>
          <el-form-item label="appSecret" prop="appSecret">
            <el-input v-model="form.appSecret" placeholder="请填写appSecret"></el-input>
          </el-form-item>
          <el-form-item label="serviceType" prop="serviceType">
            <el-select v-model="form.serviceType" placeholder="请选择类型">
              <el-option label="阿里云" :value="1"></el-option>
            </el-select>
          </el-form-item>
          <el-form-item label="是否禁用" prop="disabled">
            <el-switch
                v-model="form.disabled">
            </el-switch>
          </el-form-item>
          <el-form-item label="是否ipv6" prop="isIpv6">
            <el-switch
                v-model="form.isIpv6">
            </el-switch>
          </el-form-item>
          <el-form-item label="资源分发加速" prop="lanResourceAcceleration">
            <el-switch
                v-model="form.lanResourceAcceleration">
            </el-switch>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="onSubmit">确认</el-button>
            <el-button>取消</el-button>
          </el-form-item>
        </el-form>
      </el-tab-pane>

    </el-tabs>
  </div>
</template>

<script>
import {awaitTime} from "@/utils/FunUtils";
import {Message} from "element-ui";


const DEFAULT_FORM = {
  domain: null,
  appKey: null,
  appSecret: null,
  serviceType: null,
  disabled: false,
  isIpv6: false,
  lanResourceAcceleration: false
}


export default {
  name: 'BaiduConfig',
  components: {},
  props: {},
  watch: {},
  data() {
    return {
      activeNames: null,
      form: Object.assign({}, DEFAULT_FORM),
      movieScraperList: [],
      libraryId: null,
      tab: "index",
    }
  },
  created() {
  },
  async mounted() {
    while (true) {
      if (!this.$store.state.user.token) {
        await awaitTime(1000);
      } else {
        this.init();
        break;
      }
    }

  },
  computed: {
    isSmallScreen() {
      return this.$store.state.screen.isSmallScreen
    },
  },
  methods: {
    async init() {
      let res = await this.$http.get('/config/system_ddns/config');
      if (res.data) {
        this.form = Object.assign(this.form, JSON.parse(res.data));
      }

    },
    async onSubmit() {
      await this.$refs.form.validate();
      await this.$http.post('/config/system_ddns/config', Object.assign({}, this.form));
      Message.success("修改成功")
    },


  }
}

</script>

<style lang="scss" scoped>


</style>
