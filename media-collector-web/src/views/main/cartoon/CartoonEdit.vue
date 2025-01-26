<template>
  <el-dialog
      :append-to-body="true"
      :modal-append-to-body="true"
      :visible="visible"
      :title="'漫画信息'"
      :width="isSmallScreen?'95%':'70%'"
      @update:visible="updateVisible"
  >
    <div v-loading="!inited" style="height: 400px;overflow-y: auto">
      <el-tabs :tab-position="isSmallScreen?'top':'left'" v-model="tab" type="card" @tab-click="handleClick"
               v-if="inited">
        <el-tab-pane label="常规" name="common">
          <div>标题</div>
          <div>
            <el-input v-model="cartoonInfo.title"></el-input>
          </div>

        </el-tab-pane>

        <el-tab-pane label="作者" name="tag">
          <tag-tab :value.sync="tagInfo" v-if="tab==='tag'"
                   :show-cartoon-tag="true"
                   :show-collection="true"
                   :show-author="true"
                   :is-movie="false"></tag-tab>
        </el-tab-pane>
        <el-tab-pane label="文件" name="file" v-if="!cartoonIdList||cartoonIdList.length === 1">
          <cartoon-file-tab v-if="tab==='file'" :cartoon-id="cartoonInfo.id"
                            :file-list="cartoonInfo.pageList"></cartoon-file-tab>
        </el-tab-pane>
        <el-tab-pane label="信息" name="info">

          <div>文件夹</div>
          <div>
            <el-input v-model="cartoonInfo.newParentFilePath" placeholder="请输入内容" style="width:100%">
              <el-button slot="append" icon="el-icon-edit" @click="editDirectory"></el-button>
            </el-input>
          </div>


        </el-tab-pane>
      </el-tabs>


    </div>

    <span slot="footer" class="dialog-footer">
      <el-button @click="updateVisible(false)">取消</el-button>
      <el-button type="primary" @click="save" :loading="saveLoading">保存修改</el-button>
    </span>
    <file-explorer :visible.sync="fileExplorerDialog" :path="cartoonInfo.newParentFilePath"
                   @done="addFilePathHandle"></file-explorer>

  </el-dialog>
</template>

<script>
import FileExplorer from "../component/FileExplorer";
import TagTab from "@/views/main/component/editTabs/TagTab";
import CartoonFileTab from "@/views/main/component/editTabs/CartoonFileTab";

export default {
  name: 'CartoonEdit',
  components: {FileExplorer, CartoonFileTab, TagTab},
  props: {
  },
  data() {
    return {
      inited: false,
      fileExplorerDialog: false,
      tab: "common",
      saveLoading: false,
      cartoonInfo: {newParentFilePath: null},
      tagInfo: {tags: [], genres: [], collections: []}


    };
  },
  computed: {
    isSmallScreen() {
      return this.$store.state.screen.isSmallScreen;
    },
    // 弹窗是否打开
    visible() {
      return this.$store.state.cartoonEdit.visible
    },
    cartoonId() {
      return this.$store.state.cartoonEdit.cartoonId
    },
    cartoonIdList() {
      return this.$store.state.cartoonEdit.cartoonIdList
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
    tagsChange(tags) {
      this.tagInfo.tags = tags
    },
    authorsChange(authors) {
      this.tagInfo.authors = authors
    },
    editDirectory() {
      this.fileExplorerDialog = true
    },
    addFilePathHandle(filePath) {
      this.cartoonInfo.newParentFilePath = filePath;
    },
    save() {
      this.saveLoading = true
      let idList = [];
      if (this.cartoonId) {
        idList.push(this.cartoonId);
      } else {
        idList = this.cartoonIdList;
      }
      this.$http.post("/cartoon/update", Object.assign(this.cartoonInfo, {
        idList,
        tagList: this.tagInfo.tags,
        authorList: this.tagInfo.authors,
        collectionList: this.tagInfo.collections
      })).then(res => {
        console.debug(res);
        this.updateVisible(false);
      }).finally(() => {
        this.saveLoading = false
      })


    },

    handleClick() {

    },
    async init() {
      this.inited = false
      let cartoonInfoResult
      if (this.cartoonId) {
        cartoonInfoResult = await this.$http.post("/cartoon/info/" + this.cartoonId, {needInfo: true});
      } else if (this.cartoonIdList.length === 1) {
        cartoonInfoResult = await this.$http.post("/cartoon/info/" + this.cartoonIdList[0], {needInfo: true});
      } else if (this.cartoonIdList.length > 1) {
        cartoonInfoResult = await this.$http.post("/cartoon/mixInfo", {cartoonIdList: this.cartoonIdList});
      }

      this.inited = true;
      console.debug("========================", cartoonInfoResult)
      this.cartoonInfo = cartoonInfoResult.data;
      this.tagInfo.tags = this.cartoonInfo.tagList.map(v => v.tag);
      this.tagInfo.collections = this.cartoonInfo.collections.map(v => v.itemLabel);
      this.tagInfo.authors = this.cartoonInfo.authorList.map(v => v.name);
    },
    updateVisible(value) {
      this.$store.dispatch("cartoonEdit/hide")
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
