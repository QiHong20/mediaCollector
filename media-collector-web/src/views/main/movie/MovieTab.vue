<template>
  <div class="movie-box entity-box" ref="viewBox">
    <complex-query :libraryId="libraryId"
                   :key="libraryId"
                   :type="'movie'"
                   :show-keyword="true"
                   :search-url="'/movie/list'">
      <template #list="{data:{data,isLoading,where}}">
        <el-empty :description="'没有数据...'" v-if="data.length<=0&&!isLoading">
        </el-empty>
        <app-loading v-if="isLoading"></app-loading>
        <custom-virtual-scroller
            class="scroller"
            :items="data"
            v-show="!isLoading"
            :remark="'影片首页:'+libraryId"
            :buffer-height="innerHeight/2"
            :key="libraryId"
            :remark-line-amount="(where.orderType!=='title'&&where.orderType!=='year')?3:2"
            :poster-rate="posterRate"
            :size-property="currentLibrary.posterRate>100?SizeEnum.movieLine:SizeEnum.movieWideLine"
            :viewRef="$refs.viewBox"
            item-key="id"
        >
          <template #mask="{status:{item,index,imgWidth,active}}">
            <template v-if="item.isFilePath">
              <directory-item :directory="item"
                              :file-path="item.filePath"
                              :library-id="libraryId"
                              :cover-image-paint-handle-fun="directoryPaintFunHandle"
              ></directory-item>
            </template>
            <template v-else-if="item.isCollections">
              <collection-item :cover-image-paint-handle-fun="paintFunHandle"
                               :collection.sync="data[index]"
                               :poster-lazy="false"
                               :img-width="imgWidth"
                               :height-rate="posterRate"></collection-item>
            </template>
            <template v-else>
              <movie-item
                  :movie.sync="data[index]"
                  :lazy-distance="2000"
                  :poster-lazy="false"
                  :active="active"
                  :poster-delay-init="500"
                  :key="item.id"
                  :show-second-desc="true"
                  :show-third-desc="where.orderType!=='title'&&where.orderType!=='year'"
                  :third-desc-property="where.orderType"
                  :show-play-btn="!isTouchMode"
                  :show-select-btn="!isTouchMode"
                  :show-edit-btn="!isTouchMode"
                  :cover-image-paint-handle-fun="paintFunHandle"
                  :height-rate="posterRate"
                  :img-width="imgWidth"></movie-item>
            </template>
          </template>
        </custom-virtual-scroller>
        <div style="position: absolute;   top: 15px;left: 0;right: 0;">
          <multiple-select-header :entity-list="data" :library-id="libraryId"/>
        </div>
      </template>
    </complex-query>
  </div>
</template>

<script>
import ComplexQuery from "../component/ComplexQuery.vue"
import generateHandle from "@/utils/ImagePaint";
import 'vue-virtual-scroller/dist/vue-virtual-scroller.css'
import MovieItem from "@/views/main/movie/MovieItem.vue";
import DirectoryItem from "@/views/main/movie/DirectoryItem.vue";
import CustomVirtualScroller from "@/views/main/component/CustomVirtualScroller.vue";
import CollectionItem from "@/views/main/collection/CollectionItem.vue";
import MultipleSelectHeader from "@/views/main/component/MultipleSelectHeader.vue";
import AppLoading from "@/views/main/AppLoading.vue";
import HeaderContainer from "@/views/main/component/HeaderContainer.vue";
import {SizeEnum} from "@/utils/RenderUtils";


export default {
  name: 'MovieTab',
  components: {
    AppLoading,
    MultipleSelectHeader,
    CollectionItem,
    CustomVirtualScroller,
    DirectoryItem,
    MovieItem,
    ComplexQuery,
  },
  props: {
    libraryId: Number
  },
  data() {
    return {
      paintFunHandle: generateHandle(3, this.isDestroyed),
      directoryPaintFunHandle: generateHandle(1, this.isDestroyed),
    };
  },
  computed: {
    SizeEnum() {
      return SizeEnum
    },
    innerHeight() {
      return this.$store.state.screen.innerHeight;
    },
    isSmallScreen() {
      return this.$store.state.screen.isSmallScreen;
    },
    isTouchMode() {
      return this.$store.state.screen.isTouchMode;
    },
    posterRate() {
      return this.$store.state.app.currentLibrary.posterRate;
    },
    currentLibrary() {
      return this.$store.state.app.currentLibrary;
    },
  },
  activated() {
    console.debug("activated")
    // this.init();
  },
  deactivated() {
    console.debug("deactivated", this)

  },
  mounted() {
    console.log("movieTab mounted", this.libraryId)
  },
  methods: {

    isDestroyed() {
      return this._isDestroyed;
    },


  }
}

</script>

<style lang="scss" scoped>
</style>
