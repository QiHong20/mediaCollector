<template>
  <el-dialog
      :append-to-body="true"
      :modal-append-to-body="true"
      :visible="visible"
      :title="'影片信息'"
      :width="isSmallScreen?'95%':'70%'"
      @update:visible="updateVisible"
  >
    <div v-loading="!inited" style="height: 400px;overflow-y: auto">
      <el-tabs :tab-position="isSmallScreen?'top':'left'" v-model="tab" type="card" @tab-click="handleClick"
               v-if="inited">
        <el-tab-pane label="常规" name="common">
          <div>名称</div>
          <div>
            <el-input v-model="tvInfo.title"></el-input>
          </div>
          <div>原始名称</div>
          <div>
            <el-input v-model="tvInfo.originalTitle"></el-input>
          </div>
          <div>总览</div>
          <div>
            <el-input v-model="tvInfo.plot" type="textarea" :autosize="{minRows: 4, maxRows: 10}"></el-input>
          </div>

        </el-tab-pane>

        <el-tab-pane label="标签" name="tag">
          <tag-tab :value.sync="tagInfo"
                   v-if="tab==='tag'"
                   :show-collection="true"
                   :show-studio="true"
                   :show-producer="true"
                   :show-genre="true"
                   :show-tv-tag="true"></tag-tab>
        </el-tab-pane>
        <el-tab-pane label="文件" name="file" v-if="!tvIdList||tvIdList.length === 1">
          <file-tab :tv-id="tvInfo.id" :key="tvInfo.id" v-if="tab==='file'"></file-tab>
        </el-tab-pane>
        <el-tab-pane label="信息" name="info">
          <div>文件夹</div>
          <div>
            <el-input v-model="tvInfo.newParentFilePath" placeholder="请输入内容" style="width:100%">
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
    <file-explorer :visible.sync="fileExplorerDialog" :path="tvInfo.newParentFilePath"
                   @done="addFilePathHandle"></file-explorer>
  </el-dialog>
</template>

<script>
import TagTab from "@/views/main/component/editTabs/TagTab";
import FileTab from "@/views/main/component/editTabs/FileTab";
import FileExplorer from "@/views/main/component/FileExplorer";
import {DEFAULT_MOVIE_DETAIL} from "@/utils/FunUtils";

export default {
  name: 'TvEdit',
  components: {TagTab, FileTab, FileExplorer},
  props: {

  },
  data() {
    return {
      inited: false,
      tab: "common",
      saveLoading: false,
      fileExplorerDialog: false,
      tvInfo: Object.assign({}, DEFAULT_MOVIE_DETAIL),
      tagInfo: {tags: [], genres: [], collections: []}
    };
  },
  computed: {
    isSmallScreen() {
      return this.$store.state.screen.isSmallScreen;
    },
    visible() {
      return this.$store.state.tvEdit.visible
    },
    tvId() {
      return this.$store.state.tvEdit.tvId
    },
    tvIdList() {
      return this.$store.state.tvEdit.tvIdList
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
      this.tvInfo.newParentFilePath = filePath;
    },
    handleClick() {

    },
    save() {
      this.saveLoading = true
      let idList = [];
      if (this.tvId) {
        idList.push(this.tvId);
      } else {
        idList = this.tvIdList;
      }
      console.debug("tagInfo", this.tagInfo)
      this.$http.post("/tv/update", {
        idList,
        title: this.tvInfo.title,
        originalTitle: this.tvInfo.originalTitle,
        plot: this.tvInfo.plot,
        newParentFilePath: this.tvInfo.newParentFilePath,
        tagList: this.tagInfo.tags,
        genreList: this.tagInfo.genres,
        producerList: this.tagInfo.producers,
        studioList: this.tagInfo.studios,
        collectionList: this.tagInfo.collections
      }).then(res => {
        console.debug(res);
        this.updateVisible(false);
      }).finally(() => {
        this.saveLoading = false
      })


    },
    async init() {
      this.inited = false
      let tvInfoResult
      if (this.tvId) {
        tvInfoResult = await this.$http.post("/tv/info/" + this.tvId, {needInfo: true});
      } else if (this.tvIdList.length === 1) {
        tvInfoResult = await this.$http.post("/tv/info/" + this.tvIdList[0], {needInfo: true});
      } else if (this.tvIdList.length > 1) {
        tvInfoResult = await this.$http.post("/tv/mixInfo", {tvIdList: this.tvIdList});
      }


      this.inited = true;
      console.debug("========================", tvInfoResult)
      this.tvInfo = Object.assign({}, DEFAULT_MOVIE_DETAIL, tvInfoResult.data);
      this.tagInfo.tags = this.tvInfo.tags.map(v => v.itemLabel);
      this.tagInfo.genres = this.tvInfo.genres.map(v => v.itemLabel);
      this.tagInfo.studios = this.tvInfo.studio.map(v => v.itemLabel);
      this.tagInfo.producers = this.tvInfo.producer.map(v => v.itemLabel);
      this.tagInfo.collections = this.tvInfo.collections.map(v => v.itemLabel);
      console.debug("tagInfo", this.tagInfo)
    },
    updateVisible(value) {
      this.$store.dispatch("tvEdit/hide");
    },


  }
}
</script>

<style lang="scss" scoped>

.matched-tv-item {
  cursor: pointer;

  &:hover {
    background-color: #cecece;
  }
}

</style>
