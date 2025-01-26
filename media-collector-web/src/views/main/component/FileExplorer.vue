<template>
  <el-dialog
      :append-to-body="true"
      :modal-append-to-body="true"
      :visible="visible"
      :title="'选择文件夹'"
      :width="isSmallScreen?'95%':'70%'"
      @update:visible="updateVisible"
  >
    <div v-loading="!inited" style="height: 400px;overflow-y: scroll">
      <div>
        <el-input v-model="filePath" placeholder="请输入内容" style="width: 300px">
        </el-input>
      </div>
      <el-row>
        <el-col     :xs="4" :sm="6" :md="10" :lg="11" :xl="11">
          <template v-for="(file,index) in rootList">
            <div class="directory" @click="explorer(file);currRoot=index" :class="{active:currRoot===index}">
              {{ file.filePath }}
            </div>
          </template>
        </el-col>
        <el-col     :xs="20" :sm="18" :md="12" :lg="13" :xl="13">
          <div v-if="parentFilePath" class="directory" @click="explorer({filePath:parentFilePath})">返回</div>
          <template v-for="file in currFileList">
            <div class="directory" @click="explorer(file)">
              {{ file.filePath }}
            </div>
          </template>
        </el-col>
      </el-row>

    </div>

    <span slot="footer" class="dialog-footer">
    <el-button @click="updateVisible(false)">取消</el-button>
    <el-button type="primary" @click="save">确定</el-button>
  </span>
  </el-dialog>
</template>

<script>

export default {
  name: 'FileExplorer',
  components: {},
  props: {
    // 弹窗是否打开
    visible: Boolean,
    path: String,
  },
  data() {
    return {
      filePath: null,
      inited: false,
      rootList: [],
      currFileList: [],
      parentFilePath: null,
      currRoot: null,
    }
  },

  watch: {
    visible() {
      if (this.visible) {
        if (this.path) {
          this.filePath = this.path;
        } else {
          this.filePath = null;
        }
        this.init();
      }
    },
  },
  computed: {
    isSmallScreen() {
      return this.$store.state.screen.isSmallScreen;
    },
  },
  created() {
  },
  mounted() {
  },
  methods: {
    save() {
      this.$emit("done", this.filePath);
      this.updateVisible(false);
    },
    async init() {
      this.inited = false
      let fileRootListResult = await this.$http.get("/fileExplorer/root");


      this.inited = true
      console.debug("========================", fileRootListResult)

      this.rootList = fileRootListResult.data;
      if (this.filePath) {
        this.explorer({filePath: this.filePath});
      } else {
        this.explorer(this.rootList[0]);
      }

    },
    updateVisible(value) {
      this.$emit("update:visible", value);
    },

    async explorer(file) {
      this.filePath = file.filePath
      let childFileList = await this.$http.post("/fileExplorer/explorer", {filePath: file.filePath});
      this.currFileList = childFileList.data.fileList.sort((a, b) => a.filePath.localeCompare(b.filePath) );
      this.parentFilePath = childFileList.data.parentFilePath;


    },


  }
}
</script>

<style lang="scss" scoped>

@function dp($_dp) {
  @return (calc(72 / 160)) * $_dp + pt;
}

.directory {
  min-height: dp(40);
  padding: 5px;
  cursor: pointer;

  &:hover {
    background: #dedede;
  }

  &.active {
    background: #dedede;
  }
}

</style>
