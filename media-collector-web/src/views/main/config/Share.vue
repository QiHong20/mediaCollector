<template>
  <div class="config-box" :class="{'is-small-screen':isSmallScreen}">
    <el-tabs :tab-position="'top'" v-model="tab" type="card">
      <el-tab-pane label="webdav" name="index">
        <el-form ref="form" :model="form" :rules="rules" label-width="120px">
          <el-form-item label="是否启用" prop="enabled">
            <el-switch
                v-model="form.enabled">
            </el-switch>
          </el-form-item>
          <el-form-item label="密码鉴权" prop="userAuth">
            <el-switch
                v-model="form.userAuth">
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
import {awaitTime, byteAmountToPretty} from "@/utils/FunUtils";
import {Message} from "element-ui";

const DEFAULT_FORM = {
  enabled: true,
  userAuth: true,
}
export default {
  name: 'BaiduConfig',
  components: {},
  props: {},
  watch: {},
  data() {
    return {
      form: Object.assign({}, DEFAULT_FORM),
      activeNames: null,
      movieScraperList: [],
      cartoonScraperList: [],
      libraryId: null,
      rules: {
        enabled: [
          {required: true, message: '请选择', trigger: 'blur'}
        ],
        userAuth: [
          {required: true, message: '请选择', trigger: 'blur'}
        ],
      },
      userInfo: {baiduName: null, netdiskName: null},
      netdiskInfo: {total: 0, used: 0},
      isBinded: false,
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
      let res = await this.$http.get('/config/share/webdav');
      if (res.data) {
        this.form = Object.assign(this.form, JSON.parse(res.data));
      }

    },
    async onSubmit() {
      await this.$refs.form.validate();
      await this.$http.post(`/config/share/webdav`, Object.assign({}, this.form));
      Message.success("修改成功")
    },
    byteAmountToPretty,


  }
}

</script>

<style lang="scss" scoped>


</style>
