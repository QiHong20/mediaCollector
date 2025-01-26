<template>
  <el-dialog
      :append-to-body="true"
      :modal-append-to-body="true"
      :visible="visible"
      :title="'添加库'"
      :width="isSmallScreen?'95%':'70%'"
      @update:visible="updateVisible"
  >
    <div v-loading="!inited" style="height: 400px;overflow-y: scroll">
      <el-tabs :tab-position="isSmallScreen?'top':'left'" v-model="tab" type="card" @tab-click="handleClick">
        <el-tab-pane label="常规" name="normal">
          <div>名称</div>
          <div>
            <el-input v-model="libraryInfo.name" style="width:200px"></el-input>
          </div>

          <div>库类型</div>
          <div>
            <el-select v-model="libraryInfo.type" :disabled="!!libraryId" placeholder="请选择">
              <el-option label="电影" :value="1"></el-option>
              <el-option label="漫画" :value="2"></el-option>
              <el-option label="电视剧" :value="3"></el-option>
              <!--              <el-option label="音乐" :value="4"></el-option>-->
            </el-select>
          </div>
          <div>
            <div>扫描的文件夹</div>
            <div v-for="(filePath,index) in libraryInfo.filePathList" :key="filePath">
              <el-input size="mini" v-model="libraryInfo.filePathList[index]" placeholder="请输入内容"
                        style="width: 100%">
                <el-button slot="append" size="mini" icon="el-icon-close" @click="removeFilePath(index)"></el-button>
              </el-input>
            </div>
            <el-button type="primary" size="mini" icon="el-icon-plus" @click="choiceFilePath('filePathList')">
              添加文件夹
            </el-button>
          </div>

          <!--          <div v-if="libraryInfo.type!==4">封面宽高</div>-->
          <!--          <div v-if="libraryInfo.type!==4">-->
          <!--            <el-input v-model="libraryInfo.posterRate"></el-input>-->
          <!--          </div>-->
          <!--          <div v-if="libraryInfo.type!==4">合集模式</div>-->
          <!--          <div>-->
          <!--            <el-select v-model="libraryInfo.collectionMode" placeholder="请选择" v-if="libraryInfo.type!==4">-->
          <!--              <el-option label="资料库中隐藏合集" :value="1"></el-option>-->
          <!--              <el-option label="资料库中显示合集,但不显示合集中的项" :value="2"></el-option>-->
          <!--              <el-option label="资料库中合集和项都显示" :value="3"></el-option>-->
          <!--            </el-select>-->
          <!--          </div>-->
        </el-tab-pane>
        <el-tab-pane label="上传" name="upload">
          <file-tab :library-id="libraryId"></file-tab>
        </el-tab-pane>
        <!--        <el-tab-pane label="文件夹" name="filePath">-->


        <!--          <div>-->
        <!--            <div>缓存文件夹</div>-->
        <!--            <el-input size="mini" v-model="libraryInfo.cacheFilePath" placeholder="请输入内容" style="width: 100%">-->
        <!--              <el-button slot="append" size="mini" icon="el-icon-paperclip" @click="choiceFilePath('cacheFilePath',libraryInfo.cacheFilePath)"></el-button>-->
        <!--            </el-input>-->
        <!--          </div>-->

        <!--          <div>-->
        <!--            <div>上传文件夹</div>-->
        <!--            <el-input size="mini" v-model="libraryInfo.uploadFilePath" placeholder="请输入内容" style="width: 100%">-->
        <!--              <el-button slot="append" size="mini" icon="el-icon-paperclip" @click="choiceFilePath('uploadFilePath',libraryInfo.uploadFilePath)"></el-button>-->
        <!--            </el-input>-->
        <!--          </div>-->
        <!--          <div>-->
        <!--            <div>下载文件夹</div>-->
        <!--            <el-input size="mini" v-model="libraryInfo.downloadFilePath" placeholder="请输入内容" style="width: 100%">-->
        <!--              <el-button slot="append" size="mini" icon="el-icon-paperclip" @click="choiceFilePath('downloadFilePath',libraryInfo.downloadFilePath)"></el-button>-->
        <!--            </el-input>-->
        <!--          </div>-->

        <!--        </el-tab-pane>-->
      </el-tabs>


    </div>

    <span slot="footer" class="dialog-footer">
    <el-button @click="updateVisible(false)">取消</el-button>
    <el-button type="primary" @click="save" :loading="saveLoading" v-if="libraryId">保存修改</el-button>
    <el-button type="primary" @click="save" :loading="saveLoading" v-else>确定</el-button>
    </span>
    <file-explorer :visible.sync="fileExplorerDialog" :path="currentFilePath" @done="addFilePathHandle"></file-explorer>
  </el-dialog>
</template>

<script>

import FileExplorer from "../component/FileExplorer";
import FileTab from "./editTabs/FileTab";
import {DEFAULT_LIBRARY_DETAIL} from "@/utils/FunUtils";

export default {
  name: 'LibraryEdit',
  components: {FileExplorer, FileTab},
  props: {
    // 弹窗是否打开
    visible: Boolean,
    // 修改回显的数据
    libraryId: Number,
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
      fileExplorerDialog: false,
      tab: "normal",
      saveLoading: false,
      type: null,
      currentFilePath: null,
      libraryInfo: Object.assign({}, DEFAULT_LIBRARY_DETAIL)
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
    addFilePathHandle(filePath) {

      if (this.type === "filePathList") {
        this.libraryInfo.filePathList.push(filePath);
      } else if (this.type === "cacheFilePath") {
        this.libraryInfo.cacheFilePath = filePath;
      } else if (this.type === "downloadFilePath") {
        this.libraryInfo.downloadFilePath = filePath;
      } else if (this.type === "uploadFilePath") {
        this.libraryInfo.uploadFilePath = filePath;
      }
      console.debug(this.libraryInfo);
    },
    choiceFilePath(type, filePath) {
      this.type = type;
      this.currentFilePath = filePath;
      this.fileExplorerDialog = true
    },
    async save() {
      try {
        this.saveLoading = true;
        if (this.libraryId) {
          await this.$http.post("/library/update", this.libraryInfo);
        } else {
          await this.$http.post("/library/add", this.libraryInfo);
        }
        this.saveLoading = false;
        this.updateVisible(false);
        this.$emit("done");
      } catch (e) {
        this.saveLoading = false;
      }
    },
    removeFilePath(index) {
      if (this.libraryInfo.filePathList.length <= 1) {
        return;
      }
      this.libraryInfo.filePathList.splice(index, 1);
    },
    handleClick() {

    },
    async init() {
      this.inited = false
      if (this.libraryId) {
        let libraryInfoResult = await this.$http.get("/library/info/" + this.libraryId);
        this.inited = true
        this.libraryInfo = Object.assign(this.libraryInfo, DEFAULT_LIBRARY_DETAIL, libraryInfoResult.data);
      } else {
        this.inited = true
        this.libraryInfo = Object.assign(this.libraryInfo, DEFAULT_LIBRARY_DETAIL);
      }

    },
    updateVisible(value) {
      this.$emit("update:visible", value);
    },


  }
}
</script>

<style lang="scss" scoped>

@function dp($_dp) {
  @return (calc(72 / 160)) * $_dp + pt;
}

.info-key {
  width: dp(200);
  //display: block;
}

.info-value {
  width: dp(200);
  //display: block;
}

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
