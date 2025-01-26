<template>
  <el-dialog
      :append-to-body="true"
      :modal-append-to-body="true"
      :visible="visible"
      :title="'电视剧集信息'"
      :width="isSmallScreen?'95%':'70%'"
      @update:visible="updateVisible"
  >
    <div v-loading="!inited" style="height: 400px;overflow-y: auto">
      <el-tabs :tab-position="isSmallScreen?'top':'left'" v-model="tab" type="card" @tab-click="handleClick"
               v-if="inited">
        <el-tab-pane label="常规" name="common">
          <div>名称</div>
          <div>
            <el-input v-model="tvEpisodeInfo.title"></el-input>
          </div>
          <div>原始名称</div>
          <div>
            <el-input v-model="tvEpisodeInfo.originalTitle"></el-input>
          </div>
          <div>总览</div>
          <div>
            <el-input v-model="tvEpisodeInfo.plot" type="textarea" :autosize="{minRows: 4, maxRows: 10}"></el-input>
          </div>

        </el-tab-pane>

        <!--        <el-tab-pane label="标签" name="tag">-->
        <!--          <tag-tab :value.sync="tagInfo" v-if="tab==='tag'"-->
        <!--                   :show-studio="true"-->
        <!--                   :show-producer="true"-->
        <!--                   :show-collection="true"-->
        <!--                   :show-genre="true"-->
        <!--                   :show-tvEpisode-tag="true"></tag-tab>-->
        <!--        </el-tab-pane>-->
        <el-tab-pane label="文件" name="file" v-if="tvEpisodeIdList.length === 0">
          <file-tab :tv-episode-id="tvEpisodeInfo.id" :key="tvEpisodeInfo.id"
                    v-if="tab==='file'"></file-tab>
        </el-tab-pane>
        <!--        <el-tab-pane label="信息" name="info">-->
        <!--          <div>文件夹</div>-->
        <!--          <div>-->
        <!--            <el-input v-model="tvEpisodeInfo.newParentFilePath" placeholder="请输入内容" style="width:100%">-->
        <!--              <el-button slot="append" icon="el-icon-edit" @click="editDirectory"></el-button>-->
        <!--            </el-input>-->
        <!--          </div>-->
        <!--        </el-tab-pane>-->
      </el-tabs>
    </div>

    <span slot="footer" class="dialog-footer">
      <el-button @click="updateVisible(false)">取消</el-button>
      <el-button type="primary" @click="save" :loading="saveLoading">保存修改</el-button>
    </span>
  </el-dialog>
</template>

<script>
import TagTab from "@/views/main/component/editTabs/TagTab";
import FileTab from "@/views/main/component/editTabs/FileTab";
import FileExplorer from "@/views/main/component/FileExplorer";
import {DEFAULT_TV_EPISODE_DETAIL} from "@/utils/FunUtils";

export default {
  name: 'TvEpisodeEdit',
  components: {TagTab, FileTab, FileExplorer},
  props: {},
  data() {
    return {
      inited: false,
      tab: "common",
      saveLoading: false,
      fileExplorerDialog: false,
      tvEpisodeInfo: Object.assign({}, DEFAULT_TV_EPISODE_DETAIL),
      tagInfo: {tags: [], genres: [], collections: []}
    };
  },
  computed: {
    // 弹窗是否打开
    visible() {
      return this.$store.state.tvEpisodeEdit.visible
    },
    tvEpisodeId() {
      return this.$store.state.tvEpisodeEdit.tvEpisodeId
    },
    tvEpisodeIdList() {
      return this.$store.state.tvEpisodeEdit.tvEpisodeIdList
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
    addFilePathHandle(filePath) {
      this.tvEpisodeInfo.newParentFilePath = filePath;
    },
    handleClick() {

    },
    save() {
      this.saveLoading = true
      let idList = [];
      if (this.tvEpisodeId) {
        idList.push(this.tvEpisodeId);
      } else {
        idList = this.tvEpisodeIdList;
      }
      console.debug("tagInfo", this.tagInfo)
      this.$http.post("/tv/episode/update", {
        idList,
        title: this.tvEpisodeInfo.title,
        originalTitle: this.tvEpisodeInfo.originalTitle,
        plot: this.tvEpisodeInfo.plot,
      }).then(res => {
        console.debug(res);
        this.updateVisible(false);
      }).finally(() => {
        this.saveLoading = false
      })


    },
    async init() {
      this.inited = false
      let tvEpisodeInfoResult
      if (this.tvEpisodeId) {
        tvEpisodeInfoResult = await this.$http.post("/tv/episode/info/" + this.tvEpisodeId, {needInfo: true});
      } else if (this.tvEpisodeIdList.length === 1) {
        tvEpisodeInfoResult = await this.$http.post("/tv/episode/info/" + this.tvEpisodeIdList[0], {needInfo: true});
      } else if (this.tvEpisodeIdList.length > 1) {
        tvEpisodeInfoResult = await this.$http.post("/tv/episode/mixInfo", {tvEpisodeIdList: this.tvEpisodeIdList});
      }


      this.inited = true;
      console.debug("========================", tvEpisodeInfoResult)
      this.tvEpisodeInfo = Object.assign({}, DEFAULT_TV_EPISODE_DETAIL, tvEpisodeInfoResult.data);
    },
    updateVisible(value) {
      this.$store.dispatch("tvEpisodeEdit/hide")
    },


  }
}
</script>

<style lang="scss" scoped>

.matched-tvEpisode-item {
  cursor: pointer;

  &:hover {
    background-color: #cecece;
  }
}

</style>
