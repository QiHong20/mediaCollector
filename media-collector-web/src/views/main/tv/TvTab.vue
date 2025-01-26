<template>
  <div class="tv-box entity-box" ref="tvBox">
    <complex-query :libraryId="libraryId"
                   ref="queryService"
                   :show-keyword="true"
                   :type="'tv'"
                   :key="libraryId"
                   :search-url="'/tv/list'">
      <template #list="{data:{data,isLoading,where}}">
        <el-empty :description="'没有数据...'" v-if="data.length<=0&&!isLoading">
        </el-empty>
        <app-loading v-if="isLoading"></app-loading>

        <custom-virtual-scroller
            class="scroller"
            :items="data"
            v-show="!isLoading"
            remark="电视剧首页"
            :key="libraryId"
            :remark-line-amount="(where.orderType!=='title'&&where.orderType!=='year')?3:2"
            :poster-rate="posterRate"
            :viewRef="$refs.tvBox"
            :size-property="SizeEnum.movieLine"
            item-key="id"
        >
          <template #mask="{status:{item,index,imgWidth,active}}">
            <template v-if="item.isFilePath">
              <directory-item :directory="item"
                              :active="active"
                              :file-path="item.filePath"
                              :library-id="libraryId"
                              :cover-image-paint-handle-fun="directoryPaintFunHandle"
                              @click="directoryClick(item)"></directory-item>
            </template>
            <template v-else>
              <tv-item :tv.sync="data[index]"
                       v-if="item.libraryId===libraryId"
                       ref="itemListRef"
                       :key="item.id"
                       :poster-lazy="false"
                       :active="active"
                       :poster-delay-init="500"
                       :height-rate="posterRate"
                       :show-play-btn="!isTouchMode"
                       :show-second-desc="true"
                       :show-third-desc="where.orderType!=='title'&&where.orderType!=='year'"
                       :third-desc-property="where.orderType"
                       :show-select-btn="!isTouchMode"
                       :show-edit-btn="!isTouchMode"
                       :img-width="imgWidth"
                       :cover-image-paint-handle-fun="paintFunHandle"></tv-item>
            </template>
          </template>

        </custom-virtual-scroller>

        <div style="position: absolute;   top: 0;left: 0;right: 0;">
          <multiple-select-header :library-id="libraryId" :entity-list="data"/>
        </div>
      </template>
    </complex-query>

  </div>


</template>

<script>
import TvItem from "./TvItem"
import DirectoryItem from "./DirectoryItem"
import ComplexQuery from "../component/ComplexQuery.vue"
import generateHandle from "@/utils/ImagePaint";
import CustomVirtualScroller from "@/views/main/component/CustomVirtualScroller.vue";
import {SizeEnum} from "@/utils/RenderUtils";
import MultipleSelectHeader from "@/views/main/component/MultipleSelectHeader.vue";
import AppLoading from "@/views/main/AppLoading.vue";
import CartoonItem from "@/views/main/cartoon/CartoonItem.vue";
import MovieItem from "@/views/main/movie/MovieItem.vue";

export default {
  name: 'TvTab',
  components: {
    MovieItem,
    CartoonItem,
    AppLoading,
    MultipleSelectHeader,
    CustomVirtualScroller, TvItem, DirectoryItem, ComplexQuery
  },
  props: {
    libraryId: Number
  },
  data() {
    return {
      paintFunHandle: generateHandle(2, this.isDestroyed),
      directoryPaintFunHandle: generateHandle(1, this.isDestroyed),
    };
  },
  computed: {
    SizeEnum() {
      return SizeEnum
    },
    posterRate() {
      if (this.$store.state.app.currentLibrary) {
        return this.$store.state.app.currentLibrary.posterRate;
      }
      return undefined;

    },
    isTouchMode() {
      return this.$store.state.screen.isTouchMode;
    },
    currentLibrary() {
      return this.$store.state.app.currentLibrary;
    },
    isSmallScreen() {
      return this.$store.state.screen.isSmallScreen;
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
