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
        <el-col v-for="(movie) in movieList"
                :key="movieList.length+'-'+movie.id"
                :xs="isSmallScreen?12:8"
                :sm="4" :md="4"
                :lg="3"
                :xl="2"
                class="list-complete-item">
          <movie-item :movie="movie"
                      :show-edit-btn="false"
                      :show-play-btn="false"
                      :show-title="true"
                      :show-select-btn="false"
                      :prevent-click-event="true"
                      @click.native.stop="confirm(movie)"
                      ref="itemListRef"
                      :cover-image-paint-handle-fun="paintFunHandle"></movie-item>
        </el-col>
      </el-row>
    </div>


  </el-dialog>
</template>

<script>

import generateHandle from "@/utils/ImagePaint";
import MovieItem from "./MovieItem"

export default {
  name: 'MovieMerge',
  components: {MovieItem},
  props: {
    // 弹窗是否打开
    visible: Boolean,
    movieList: Array,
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
    async confirm(movie) {
      console.debug("confirm");
      this.inited = false
      await this.$http.post("/movie/operate/merge", {movieList: this.movieList.map(v => v.id), mainMovieId: movie.id})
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


.matched-movie-item {
  cursor: pointer;

  &:hover {
    background-color: #cecece;
  }
}

</style>
