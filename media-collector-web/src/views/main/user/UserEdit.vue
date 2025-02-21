<template>
  <el-dialog
      :append-to-body="true"
      :modal-append-to-body="true"
      :visible="visible"
      :title="'用户修改'"
      :width="isSmallScreen?'95%':'70%'"
      @update:visible="updateVisible"
  >
    <div v-loading="!inited" style="height: 400px;overflow-y: scroll">
      <el-form ref="form" :model="form" label-width="80px">
        <el-form-item label="用户名">
          <el-input v-model="form.username" style="width: 240px"></el-input>
        </el-form-item>
        <el-form-item label="密码">
          <el-input  type="password" v-model="form.password" style="width: 240px"></el-input>
        </el-form-item>

      </el-form>
    </div>

    <span slot="footer" class="dialog-footer">
    <el-button @click="updateVisible(false)">取消</el-button>
    <el-button type="primary" @click="save" :loading="saveLoading">保存修改</el-button>
    </span>
  </el-dialog>
</template>

<script>
export default {
  name: 'UserEdit',
  components: {},
  props: {
    // 弹窗是否打开
    visible: Boolean,
  },
  computed: {
    isSmallScreen() {
      if (!this.$store) {
        return true;
      }
      return this.$store.state.screen.isSmallScreen;
    },
  },
  data() {
    return {
      inited: false,
      tab: "normal",
      form: {
        username: null,
        password: null,
      },
      saveLoading: false,
    };
  },

  watch: {
    visible() {
      if (this.visible) {
        this.init();
      }
    },
  },
  created() {
  },
  mounted() {
  },
  methods: {
    async save() {
      try {
        this.saveLoading = true;
        await this.$http.post("/user/edit", this.form);

        this.saveLoading = false;
        this.updateVisible(false);
        this.$emit("done");
      } catch (e) {
        this.saveLoading = false;
      }
    },
    updateVisible(value) {
      this.$emit("update:visible", value);
    },
    async init() {
      let userInfoData = (await this.$http.get('/user/info')).data
      Object.assign(this.form, userInfoData);
      this.inited = true;
    },
  }
}
</script>

<style lang="scss" scoped>


.info-key, .info-value {
  display: inline-flex;
}

.matched-movie-item {
  cursor: pointer;

  &:hover {
    background-color: #cecece;
  }
}

</style>
