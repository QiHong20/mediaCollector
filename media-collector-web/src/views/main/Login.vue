<template>
  <div>
    <el-dialog
        :destroy-on-close="true"
        :lock-scroll="false"
        :show-close="false"
        :title="type===1?'登录':'注册'"
        :visible="visible"
        custom-class="ele-dialog-form"
        :width="isSmallScreen?'95%':'70%'"
        @update:visible="updateVisible"
    >
      <div v-show="type===1">
        <el-form ref="form" :inline="false" :model="loginForm" label-width="0px" size="mini">
          <el-form-item label="">
            <el-input v-model="loginForm.username" name="username" placeholder="请输入用户名"></el-input>
          </el-form-item>
          <el-form-item label="">
            <el-input v-model="loginForm.password" name="password" placeholder="请输入密码" show-password></el-input>
          </el-form-item>
          <el-form-item>
            <el-button :loading="loginForm.loading" type="primary" @click="login">登录</el-button>
            <el-button :loading="loginForm.loading" type="warning" @click="type=2">注册</el-button>
          </el-form-item>
        </el-form>
      </div>
      <div v-show="type===2">
        <el-form ref="registerForm" :inline="false" :model="registerForm" :rules="registerRules" label-width="0px" size="mini">

          <el-form-item label="" prop="username">
            <el-input v-model="registerForm.username" placeholder="请输入用户名"></el-input>
          </el-form-item>
          <el-form-item label="" prop="password">
            <el-input v-model="registerForm.password" placeholder="请输入密码" show-password></el-input>
          </el-form-item>
          <el-form-item label="" prop="email">
            <el-input v-model="registerForm.email" placeholder="请输入邮箱"></el-input>
          </el-form-item>
          <el-form-item label="" prop="vcode">
            <el-input v-model="registerForm.vcode" placeholder="请输入验证码">
              <el-button slot="append" :loading="vcodeLoading" icon="el-icon-search" @click="sendVCode">发送验证码
              </el-button>
            </el-input>
          </el-form-item>
          <el-form-item>
            <el-button :loading="registerLoading" type="primary" @click="register">注册
            </el-button>
            <el-button :loading="loginForm.loading" type="" @click="type=1">返回</el-button>
          </el-form-item>
        </el-form>
      </div>
    </el-dialog>
  </div>

</template>

<script>


export default {
  name: 'Login',
  props: {
    // 弹窗是否打开
    visible: Boolean,
  },
  computed: {
    isSmallScreen() {
      return this.$store.state.screen.isSmallScreen;
    },
  },
  data() {
    return {
      type: 1,
      registerRules: {
        username: [{required: true, message: "请输入用户名", trigger: "blur"}],
        password: [{required: true, message: "请输入密码", trigger: "blur"}],
        email: [{required: true, message: "请输入邮箱", trigger: "blur"}],
        vcode: [{required: true, message: "请输入验证码", trigger: "blur"}],
      },
      loginForm: {
        username: null,
        password: null,
        loading: false
      },
      registerForm: {
        username: null,
        password: null,
        email: null,
        vcode: null,
        loading: false
      },
      vcodeLoading: false,
      registerLoading: false,

    }
  },
  methods: {
    async login() {
      // console.debug(this.$background)

      let res = await this.$http.post('/login', Object.assign({}, this.loginForm))
      console.debug("login res", res);
      this.$store.dispatch("user/setUser", res.data);
      this.$store.dispatch("app/getDomainList");
      this.$store.dispatch("websocket/websocket");
      // this.updateVisible(false);
      this.$emit("done")
    },
    async register() {
      this.$refs["registerForm"].validate(async (valid) => {
        if (valid) {
          this.registerLoading = true;
          // this.$background.register(Object.assign({}, this.registerForm))
          //     .then(res => {
          //       this.$message.success("注册成功");
          //       this.type = 1;
          //     })
          //     .finally(() => {
          //       this.registerLoading = false;
          //     })
        } else {
          return false;
        }
      });
    },
    async sendVCode() {
      if (!this.registerForm.email) {
        this.$message.error("请输入邮箱");
        return;
      }
      this.vcodeLoading = true;
      // let res = await this.$background.sendVCode({type: 1, email: this.registerForm.email})
      // console.debug("sendVCode res", res);
      // this.vcodeLoading = false;
    },
    /* 更新visible */
    updateVisible(value) {
      this.$emit("update:visible", value);
    },
  },
  mounted() {

  },

}
</script>

<style>

</style>
