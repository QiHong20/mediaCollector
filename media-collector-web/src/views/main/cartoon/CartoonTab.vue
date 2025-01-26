<template>
  <div class="cartoon-box entity-box" ref="cartoonBox">
    <complex-query :libraryId="libraryId"
                   :type="'cartoon'"
                   :show-keyword="true"
                   :search-url="'/cartoon/list'"
                   :key="libraryId">
      <template #list="{data:{data,isLoading,where}}">

        <el-empty :description="'没有数据...'" v-if="data.length<=0&&!isLoading">
        </el-empty>
        <app-loading v-if="isLoading"></app-loading>

        <custom-virtual-scroller
            class="scroller"
            :items="data"
            remark="漫画首页"
            v-show="!isLoading"
            :key="libraryId"
            :poster-rate="posterRate"
            :remark-line-amount="(where.orderType!=='title'&&where.orderType!=='year')?3:2"
            :buffer-height="1000"
            :viewRef="$refs.cartoonBox"
            item-key="id"
        >
          <template #mask="{status:{item,index,imgWidth,active}}">

            <template v-if="item.isCollections">
              <collection-item :cover-image-paint-handle-fun="paintFunHandle"
                               :collection.sync="data[index]"
                               :key="item.id"
                               :img-width="imgWidth"
                               :poster-lazy="false"
                               :active="active"
                               :height-rate="posterRate"></collection-item>
            </template>
            <template v-else>
              <cartoon-item :cartoon.sync="data[index]"
                            :show-play-btn="!isTouchMode"
                            :show-select-btn="!isTouchMode"
                            :poster-lazy="false"
                            :key="item.id"
                            :poster-delay-init="500"
                            :show-second-desc="true"
                            :show-third-desc="where.orderType!=='title'&&where.orderType!=='year'"
                            :third-desc-property="where.orderType"
                            :active="active"
                            :img-width="imgWidth"
                            :show-edit-btn="!isTouchMode"
                            :cover-image-paint-handle-fun="paintFunHandle"></cartoon-item>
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
import CartoonItem from "./CartoonItem"
import ComplexQuery from "../component/ComplexQuery.vue"
import generateHandle from "@/utils/ImagePaint";
import CustomVirtualScroller from "@/views/main/component/CustomVirtualScroller.vue";
import CollectionItem from "@/views/main/collection/CollectionItem.vue";
import MultipleSelectHeader from "@/views/main/component/MultipleSelectHeader.vue";
import AppLoading from "@/views/main/AppLoading.vue";
import TvItem from "@/views/main/tv/TvItem.vue";
import MovieItem from "@/views/main/movie/MovieItem.vue";

export default {
  name: 'CartoonTab',
  components: {
    MovieItem,
    TvItem,
    AppLoading,
    MultipleSelectHeader,
    CollectionItem, CustomVirtualScroller, CartoonItem, ComplexQuery,
  },
  props: {
    libraryId: Number
  },
  computed: {
    isTouchMode() {
      return this.$store.state.screen.isTouchMode;
    },
    isSmallScreen() {
      return this.$store.state.screen.isSmallScreen;
    },
    posterRate() {
      if (this.$store.state.app.currentLibrary) {
        return this.$store.state.app.currentLibrary.posterRate;
      }
      return undefined;
    },
    currentLibrary() {
      return this.$store.state.app.currentLibrary;
    },
  },

  data() {
    return {
      movieEditDialog: false,
      paintFunHandle: generateHandle(3, this.isDestroyed),
    };
  },
  activated() {
    console.debug("activated")
    // this.init();

  },
  deactivated() {
    console.debug("deactivated", this)

  },
  mounted() {
    console.info("cartoon tab mounted", this.libraryId)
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
