<template>
  <div class="config-box" :class="{'is-small-screen':isSmallScreen}">
    <el-form ref="form" :model="form" :rules="rules" label-width="80px">
      <el-collapse v-model="activeNames">
        <template v-for="(proxy,index) in form.proxies">
          <el-collapse-item :key="index" :name="index">
            <template slot="title">
              {{ proxy.name }}
              <div style="flex-grow: 1;text-align: right">
                <el-button size="mini" icon="el-icon-paperclip" @click="deleteProxy(index)">删除</el-button>
              </div>
            </template>
            <el-form-item label="代理名称" :prop="`proxies[${index}].name`" :rules="rules.name">
              <el-input v-model="proxy.name"></el-input>
            </el-form-item>
            <el-form-item label="是否禁用" :prop="`proxies[${index}].disable`" :rules="rules.disable">
              <el-switch
                  v-model="proxy.disable">
              </el-switch>
            </el-form-item>
            <el-form-item label="代理类型" :prop="`proxies[${index}].proxyType`" :rules="rules.proxyType">
              <el-select v-model="proxy.proxyType" placeholder="请选择代理类型">
                <el-option label="无" :value="0"></el-option>
                <el-option label="http" :value="1"></el-option>
                <el-option label="socks" :value="2"></el-option>
              </el-select>
            </el-form-item>
            <el-form-item label="主机" v-if="proxy.proxyType!==0" :prop="`proxies[${index}].host`" :rules="rules.host">
              <el-input v-model="proxy.host"></el-input>
            </el-form-item>
            <el-form-item label="端口" v-if="proxy.proxyType!==0" :prop="`proxies[${index}].port`" :rules="rules.port">
              <el-input v-model="proxy.port"></el-input>
            </el-form-item>
            <el-form-item label="用户名" v-if="proxy.proxyType!==0">
              <el-input v-model="proxy.username"></el-input>
            </el-form-item>
            <el-form-item label="密码" v-if="proxy.proxyType!==0">
              <el-input v-model="proxy.password"></el-input>
            </el-form-item>
          </el-collapse-item>
        </template>
      </el-collapse>
      <el-form-item>
        <el-button type="warning" @click="addProxy">新增</el-button>
        <el-button type="primary" @click="onSubmit">确认</el-button>
        <el-button>取消</el-button>
      </el-form-item>
    </el-form>
  </div>
</template>

<script>
import {Message} from "element-ui";


const DEFAULT_PROXY = {
  name: "新的代理",
  proxyType: 0,
  host: null,
  port: null,
  disable: false,
  username: null,
  password: null,
}
const DEFAULT_FORM = {
  proxies: [],
}
export default {
  name: 'ProxyConfig',
  components: {},
  props: {},
  watch: {},
  data() {
    return {
      activeNames: null,
      movieList: [],
      libraryId: null,
      pageType: 2,
      form: Object.assign({}, DEFAULT_FORM),
      rules: {
        proxyType: [
          {required: true, message: '请选择代理类型', trigger: 'blur'}
        ],
        host: [
          {required: true, message: '请填写主机地址', trigger: 'blur'}
        ],
        name: [
          {required: true, message: '请填写代理名称', trigger: 'blur'}
        ],
        port: [
          {required: true, message: '请填写端口', trigger: 'blur'}
        ],

      }
    }
  },
  created() {
  },
  mounted() {
    this.init()
  },
  computed: {
    isSmallScreen() {
      return this.$store.state.screen.isSmallScreen
    },
  },
  methods: {
    addProxy() {
      this.form.proxies.push(Object.assign({}, DEFAULT_PROXY));
    },
    deleteProxy(index) {
      this.form.proxies.splice(index,1)
    },
    async init() {
      let res = await this.$http.get('/config/system_proxy/config');
      this.form = Object.assign(this.form, JSON.parse(res.data));
      if (this.form.proxies.length <= 0) {
        this.form.proxies.push(Object.assign({}, DEFAULT_PROXY))
      }
    },
    async onSubmit() {
      await this.$refs.form.validate();
      await this.$http.post('/config/system_proxy/config', Object.assign({}, this.form));
      Message.success("修改成功")
    },
    // open(link) {
    //   this.$electron.shell.openExternal(link)
    // }
  }
}

</script>

<style lang="scss" scoped>


</style>
