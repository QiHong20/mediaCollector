<template>
  <el-dialog
      :append-to-body="true"
      :modal-append-to-body="true"
      :visible="visible"
      :title="'合并影片'"
      :width="isSmallScreen?'95%':'70%'"
      @update:visible="updateVisible"
  >
    <div v-loading="!inited" style="height: 400px;overflow-y: auto">
      <h2>请选择主体</h2>
      <el-row :gutter="isSmallScreen?2:5" style="padding: 5px">
        <el-col v-for="(tv) in tvList"
                :key="tvList.length+'-'+tv.id"
                :xs="isSmallScreen?12:8"
                :sm="4" :md="4"
                :lg="3"
                :xl="2"
                class="list-complete-item">
          <tv-item :tv="tv"
                   :show-edit-btn="false"
                   :show-play-btn="false"
                   :show-title="true"
                   :show-select-btn="false"
                   :prevent-click-event="true"
                   @click.native.stop="confirm(tv)"
                   ref="itemListRef"
                   :cover-image-paint-handle-fun="paintFunHandle"></tv-item>
        </el-col>
      </el-row>
    </div>


  </el-dialog>
</template>

<script>

import generateHandle from "@/utils/ImagePaint";
import TvItem from "./TvItem"

export default {
  name: 'TvMerge',
  components: {TvItem},
  props: {
    // 弹窗是否打开
    visible: Boolean,
    tvList: Array,
  },
  data() {
    return {
      inited: false,
      paintFunHandle: generateHandle(2, this.isDestroyed),
    }
  },
  computed: {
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
    async confirm(tv) {
      console.debug("confirm");
      this.inited = false
      await this.$http.post("/tv/operate/merge", {tvList: this.tvList.map(v => v.id), mainTvId: tv.id})
      this.inited = true
      this.updateVisible(false);
      this.$emit("done");
    },
    async init() {
      //获取句子详情
      this.inited = false
      this.inited = true

    },
    updateVisible(value) {
      this.$emit("update:visible", value);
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
