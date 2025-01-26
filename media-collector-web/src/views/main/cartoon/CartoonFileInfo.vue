<template>
  <el-dialog
      :append-to-body="true"
      :modal-append-to-body="true"
      :visible="visible"
      :title="'漫画文件信息'"
      width="70%"
      @update:visible="updateVisible"
  >
    <div v-loading="!inited" style="height: 400px;overflow-y: scroll">

      <el-col :span="24">
        <el-descriptions :title="cartoonFileInfo.title" border>
          <el-descriptions-item label="文件大小">{{ cartoonFileInfo.prettyFileSize }}</el-descriptions-item>
        </el-descriptions>
      </el-col>

      <template v-for="(item) in cartoonFileInfo.pageList">
        <el-col :span="24">
          <el-descriptions :title="item.filePath" border>
            <el-descriptions-item label="宽">{{ item.width }}</el-descriptions-item>
            <el-descriptions-item label="高">{{ item.height }}</el-descriptions-item>
            <el-descriptions-item label="文件大小">{{ item.prettyFileSize }}</el-descriptions-item>
          </el-descriptions>
        </el-col>
      </template>

    </div>

  </el-dialog>
</template>

<script>

export default {
  name: 'CartoonFileInfo',
  components: {},
  props: {},
  data() {
    return {
      inited: false,
      activeNames: 0,
      cartoonFileInfo: {}
    }
  },
  computed: {
    // 弹窗是否打开
    visible() {
      return this.$store.state.cartoonFileInfo.visible
    },
    cartoonId() {
      return this.$store.state.cartoonFileInfo.cartoonId
    },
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

    async init() {
      //获取句子详情
      this.inited = false
      let cartoonFileInfoResult = await this.$http.post("/cartoon/file/info/" + this.cartoonId);
      this.inited = true
      console.debug("========================", cartoonFileInfoResult)
      this.cartoonFileInfo = Object.assign(this.cartoonFileInfo, cartoonFileInfoResult.data)

    },
    updateVisible() {
      this.$store.dispatch("cartoonFileInfo/hide");
    },


  }
}
</script>

<style lang="scss" scoped>


.info-key, .info-value {
  display: inline-flex;
}

.matched-cartoon-item {
  cursor: pointer;

  &:hover {
    background-color: #cecece;
  }
}

</style>
