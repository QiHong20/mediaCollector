<template>
  <el-dialog
      :append-to-body="true"
      :modal-append-to-body="true"
      :visible="visible"
      :title="'演员信息'"
      :width="isSmallScreen?'95%':'70%'"
      @update:visible="updateVisible"
  >
    <div v-loading="!inited" style="height: 400px;overflow-y: auto">
      <el-tabs :tab-position="isSmallScreen?'top':'left'" v-model="tab" type="card" @tab-click="handleClick"
               v-if="inited">
        <el-tab-pane label="常规" name="common">
          <div>名称</div>
          <div>
            <el-input v-model="actorInfo.name"></el-input>
          </div>
          <div>原始名称</div>
          <div>
            <el-input v-model="actorInfo.originalName"></el-input>
          </div>
          <div>总览</div>
          <div>
            <el-input v-model="actorInfo.plot" type="textarea" :autosize="{minRows: 2, maxRows: 10}"></el-input>
          </div>
        </el-tab-pane>
        <el-tab-pane label="头像" name="file">
          <actor-images-tab :actor-id="actorId" v-if="tab==='file'"></actor-images-tab>
        </el-tab-pane>
      </el-tabs>
    </div>

    <span slot="footer" class="dialog-footer">
      <el-button @click="updateVisible(false)">取消</el-button>
      <el-button type="primary" @click="save" :loading="saveLoading">保存修改</el-button>
    </span>
  </el-dialog>
</template>

<script>
import {DEFAULT_ACTOR_DETAIL} from "@/utils/FunUtils";
import ActorImagesTab from "@/views/main/library/editTabs/ActorImagesTab.vue";

export default {
  name: 'ActorEdit',
  components: {ActorImagesTab},
  props: {},
  data() {
    return {
      inited: false,
      tab: "common",
      saveLoading: false,
      fileExplorerDialog: false,
      actorInfo: Object.assign({}, DEFAULT_ACTOR_DETAIL),
      tagInfo: {tags: [], genres: [], collections: []}
    };
  },
  computed: {
    // 弹窗是否打开
    visible() {
      return this.$store.state.actorEdit.visible
    },
    actorId() {
      return this.$store.state.actorEdit.actorId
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

  methods: {

    handleClick() {

    },
    save() {
      this.saveLoading = true
      console.debug("tagInfo", this.tagInfo)
      this.$http.post("/actor/update", {
        id: this.actorId,
        name: this.actorInfo.name,
        originalName: this.actorInfo.originalName,
        plot: this.actorInfo.plot,
      }).then(res => {
        console.debug(res);
        this.updateVisible(false);
      }).finally(() => {
        this.saveLoading = false
      })


    },
    async init() {
      this.inited = false
      this.tab = 'common'
      let actorInfoResult
      if (this.actorId) {
        actorInfoResult = await this.$http.post("/actor/info/" + this.actorId, {needInfo: true});
      }
      this.inited = true;
      console.debug("========================", actorInfoResult)
      this.actorInfo = Object.assign({}, DEFAULT_ACTOR_DETAIL, actorInfoResult.data);
    },
    updateVisible(value) {
      this.$store.dispatch("actorEdit/hide")
    },


  }
}
</script>

<style lang="scss" scoped>

.matched-actor-item {
  cursor: pointer;

  &:hover {
    background-color: #cecece;
  }
}

</style>
