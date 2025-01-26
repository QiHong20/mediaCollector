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
            <el-input v-model="movieInfo.title"></el-input>
          </div>
          <div>原始名称</div>
          <div>
            <el-input v-model="movieInfo.originalTitle"></el-input>
          </div>
          <div>大纲</div>
          <div>
            <el-input v-model="movieInfo.plot" type="textarea" :autosize="{minRows: 2, maxRows: 10}"></el-input>
          </div>
          <div>总览</div>
          <div>
            <el-input v-model="movieInfo.outline" type="textarea" :autosize="{minRows: 2, maxRows: 10}"></el-input>
          </div>


        </el-tab-pane>

        <el-tab-pane label="标签" name="tag">
          <tag-tab :value.sync="tagInfo" v-if="tab==='tag'"
                   :show-studio="true"
                   :show-producer="true"
                   :show-collection="true"
                   :show-genre="true"
                   :show-movie-tag="true"></tag-tab>
        </el-tab-pane>
        <el-tab-pane label="文件" name="file" v-if="movieIdList.length === 0">
          <file-tab :movie-id="movieInfo.id" :key="movieInfo.id"
                    v-if="tab==='file'"></file-tab>
        </el-tab-pane>
        <el-tab-pane label="信息" name="info">
          <div>文件夹</div>
          <div>
            <el-input v-model="movieInfo.newParentFilePath" placeholder="请输入内容" style="width:100%">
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
    <file-explorer :visible.sync="fileExplorerDialog" :path="movieInfo.newParentFilePath"
                   @done="addFilePathHandle"></file-explorer>
  </el-dialog>
</template>

<script>
import TagTab from "@/views/main/component/editTabs/TagTab";
import FileTab from "@/views/main/component/editTabs/FileTab";
import FileExplorer from "@/views/main/component/FileExplorer";
import {DEFAULT_MOVIE_DETAIL} from "@/utils/FunUtils";

export default {
  name: 'MovieEdit',
  components: {TagTab, FileTab, FileExplorer},
  props: {},
  data() {
    return {
      inited: false,
      tab: "common",
      saveLoading: false,
      fileExplorerDialog: false,
      movieInfo: Object.assign({}, DEFAULT_MOVIE_DETAIL),
      tagInfo: {tags: [], genres: [], collections: []}
    };
  },
  computed: {
    // 弹窗是否打开
    visible() {
      return this.$store.state.movieEdit.visible
    },
    movieId() {
      return this.$store.state.movieEdit.movieId
    },
    movieIdList() {
      return this.$store.state.movieEdit.movieIdList
    },
    isSmallScreen() {
      return this.$store.state.screen.isSmallScreen;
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
      this.movieInfo.newParentFilePath = filePath;
    },
    handleClick() {

    },
    save() {
      this.saveLoading = true
      let idList = [];
      if (this.movieId) {
        idList.push(this.movieId);
      } else {
        idList = this.movieIdList;
      }
      console.debug("tagInfo", this.tagInfo)
      this.$http.post("/movie/update", {
        idList,
        title: this.movieInfo.title,
        originalTitle: this.movieInfo.originalTitle,
        plot: this.movieInfo.plot,
        outline: this.movieInfo.outline,
        newParentFilePath: this.movieInfo.newParentFilePath,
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
      let movieInfoResult
      if (this.movieId) {
        movieInfoResult = await this.$http.post("/movie/info/" + this.movieId, {needInfo: true});
      } else if (this.movieIdList.length === 1) {
        movieInfoResult = await this.$http.post("/movie/info/" + this.movieIdList[0], {needInfo: true});
      } else if (this.movieIdList.length > 1) {
        movieInfoResult = await this.$http.post("/movie/mixInfo", {movieIdList: this.movieIdList});
      }


      this.inited = true;
      console.debug("========================", movieInfoResult)
      this.movieInfo = Object.assign({}, DEFAULT_MOVIE_DETAIL, movieInfoResult.data);
      this.tagInfo.tags = this.movieInfo.tags.map(v => v.itemLabel);
      this.tagInfo.genres = this.movieInfo.genres.map(v => v.itemLabel);
      this.tagInfo.collections = this.movieInfo.collections.map(v => v.itemLabel);
      this.tagInfo.studios = this.movieInfo.studio.map(v => v.itemLabel);
      this.tagInfo.producers = this.movieInfo.producer.map(v => v.itemLabel);
      console.debug("tagInfo", this.tagInfo)
    },
    updateVisible(value) {
      this.$store.dispatch("movieEdit/hide")
    },


  }
}
</script>

<style lang="scss" scoped>

.matched-movie-item {
  cursor: pointer;

  &:hover {
    background-color: #cecece;
  }
}

</style>
