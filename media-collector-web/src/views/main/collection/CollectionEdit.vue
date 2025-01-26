<template>
  <el-dialog
      :append-to-body="true"
      :modal-append-to-body="true"
      :visible="visible"
      :title="isEdit?'合集信息':'添加合集'"
      :width="isSmallScreen?'95%':'70%'"
      @update:visible="updateVisible"
  >
    <div v-loading="!inited" style="height: 400px;overflow-y: auto">
      <el-tabs :tab-position="isSmallScreen?'top':'left'" v-model="tab" type="card" @tab-click="handleClick"
               v-if="inited">
        <el-tab-pane label="常规" name="common">
          <div>名称</div>
          <div>
            <el-input v-model="collectionInfo.name"></el-input>
          </div>

          <div>总览</div>
          <div>
            <el-input v-model="collectionInfo.plot" type="textarea" :autosize="{minRows: 4, maxRows: 10}"></el-input>
          </div>

        </el-tab-pane>

        <el-tab-pane label="智能收录" name="collect">
          <optional-complex-query v-if="tab==='collect'"
                                  :collection-id="collectionId"
                                  :data="collectionInfo.rule"
                                  :library-id="currentLibrary.id"
                                  @change="updateRule"/>
        </el-tab-pane>

        <!--        <el-tab-pane label="标签" name="tag">
                  <tag-tab :value.sync="tagInfo" v-if="tab==='tag'"
                           :show-studio="true"
                           :show-producer="true"
                           :show-collection="true"
                           :show-genre="true"
                           :show-collection-tag="true"></tag-tab>
                </el-tab-pane>-->

        <!--        <el-tab-pane label="信息" name="info">
                  <div>文件夹</div>
                  <div>
                    <el-input v-model="collectionInfo.newParentFilePath" placeholder="请输入内容" style="width:100%">
                      <el-button slot="append" icon="el-icon-edit" @click="editDirectory"></el-button>
                    </el-input>
                  </div>
                </el-tab-pane>-->
      </el-tabs>
    </div>

    <span slot="footer" class="dialog-footer">
      <el-button @click="updateVisible(false)">取消</el-button>
      <el-button type="primary" @click="save" :loading="saveLoading">保存修改</el-button>
    </span>
    <!--    <file-explorer :visible.sync="fileExplorerDialog" :path="collectionInfo.newParentFilePath"
                       @done="addFilePathHandle"></file-explorer>-->
  </el-dialog>
</template>

<script>
import {DEFAULT_COLLECTION_DETAIL} from "@/utils/FunUtils";
import OptionalComplexQuery from "@/views/main/component/OptionalComplexQuery.vue";

export default {
  name: 'MovieEdit',
  components: {
    OptionalComplexQuery
    /*TagTab, FileExplorer*/
  },
  props: {},
  data() {
    return {
      inited: false,
      isEdit: true,
      tab: "common",
      saveLoading: false,
      fileExplorerDialog: false,
      collectionInfo: Object.assign({}, DEFAULT_COLLECTION_DETAIL),
      collectionRuleData: {},
      tagInfo: {tags: [], genres: [], collections: []}
    };
  },
  computed: {
    isSmallScreen() {
      return this.$store.state.screen.isSmallScreen;
    },
    // 弹窗是否打开
    visible() {
      return this.$store.state.collectionEdit.visible
    },
    collectionId() {
      return this.$store.state.collectionEdit.collectionId
    },
    currentLibrary() {
      return this.$store.state.app.currentLibrary
    },
    isTouchMode() {
      return this.$store.state.screen.isTouchMode
    },
  },
  watch: {
    visible() {
      if (this.visible) {
        console.log("this.currentLibrary", this.currentLibrary)
        this.init();
      }
    },
  },
  created() {
  },
  mounted() {
  },
  methods: {
    updateRule(collectionRule) {
      console.log("updateRule==========", collectionRule);
      Object.assign(this.collectionInfo.rule, JSON.parse(JSON.stringify(collectionRule)));
      // this.collectionRuleData = Object.assign(this.collectionRuleData, collectionRule);
      // this.$http.post('/collection/rule/edit', {
      //   collectionId: this.collectionId,
      //   data: collectionRule
      // }).then(res => {
      //   console.info(res);
      // })
    },
    editDirectory() {
      this.fileExplorerDialog = true
    },
    tagsChange(tags) {
      this.tagInfo.tags = tags
    },
    genresChange(genres) {
      this.tagInfo.genres = genres
    },
    collectionsChange(collections) {
      this.tagInfo.collections = collections
    },
    addFilePathHandle(filePath) {
      this.collectionInfo.newParentFilePath = filePath;
    },
    handleClick(a, b, c) {
      console.log(a, b, c)
    },
    async save() {
      this.saveLoading = true
      try {
        console.log("this.collectionInfo", this.collectionInfo)
        if (this.isEdit) {
          console.debug("tagInfo", this.tagInfo)
          await this.$http.post("/collection/update", {
            id: this.collectionId,
            ...this.collectionInfo
          })
        } else {
          //添加
          await this.$http.post("/collection/add", {
            ...this.collectionInfo,
            libraryId: this.currentLibrary.id,

          });
          this.$emit("done")
          this.$store.dispatch("collectionEdit/done")
        }
      } finally {
        this.saveLoading = false
        this.updateVisible(false);
      }
    },
    async init() {
      this.inited = false
      this.isEdit = true
      let collectionInfoResult
      if (this.collectionId) {
        collectionInfoResult = await this.$http.get("/collection/info/" + this.collectionId, {needInfo: true});
      } else {
        //新建
        this.inited = true;
        this.isEdit = false;
        this.collectionInfo = Object.assign(this.collectionInfo, JSON.parse(JSON.stringify(DEFAULT_COLLECTION_DETAIL)));
        return;
      }
      this.inited = true;
      console.info("========================", collectionInfoResult)
      this.collectionInfo = Object.assign(this.collectionInfo, JSON.parse(JSON.stringify(DEFAULT_COLLECTION_DETAIL)), collectionInfoResult.data);

      // this.$http.get('/collection/rule/' + this.collectionId).then(res => {
      //   console.info(res);
      //   this.collectionRuleData = Object.assign(this.collectionRuleData, res.data);
      // })
    },
    updateVisible() {
      this.$store.dispatch("collectionEdit/hide");
    },


  }
}
</script>

<style lang="scss" scoped>

.matched-collection-item {
  cursor: pointer;

  &:hover {
    background-color: #cecece;
  }
}

</style>
