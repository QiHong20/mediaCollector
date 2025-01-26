<template>
  <div class="actor-box entity-box" ref="actorBox">

    <complex-query
        :libraryId="libraryId"
        :key="libraryId"
        :show-keyword="true"
        :type="'actor'"
        :search-url="'/library/actor/page'">
      <template #list="{data:{data,isLoading,where}}">
        <el-empty :description="'没有数据...'" v-if="data.length<=0&&!isLoading">
        </el-empty>
        <app-loading v-if="isLoading"></app-loading>
        <custom-virtual-scroller
            class="scroller"
            :items="data"
            remark="演员首页"
            v-show="!isLoading"
            :poster-rate="150"
            :remark-line-amount="(where.orderType!=='name')?2:1"
            :key="libraryId"
            :buffer-height="innerHeight"
            :viewRef="$refs.actorBox"
            item-key="id"
        >
          <template #mask="{status:{item,imgWidth,active}}">
            <actor-item :actor="item"
                        :key="item.id"
                        :img-width="imgWidth"
                        :active="active"
                        :poster-delay-init="500"
                        :library-id="libraryId"
                        :show-second-desc="where.orderType!=='name'"
                        :second-desc-property="where.orderType"
                        :is-tv="isTv"
                        :poster-lazy="false"
                        :is-circular="false"
                        :cover-image-paint-handle-fun="paintFunHandle"></actor-item>
          </template>

        </custom-virtual-scroller>
      </template>


    </complex-query>


  </div>
</template>

<script>
import ComplexQuery from "../component/ComplexQuery.vue"
import ActorItem from "../component/ActorItem"
import generateHandle from "@/utils/ImagePaint";
import CustomVirtualScroller from "@/views/main/component/CustomVirtualScroller.vue";
import AppLoading from "@/views/main/AppLoading.vue";
import MovieItem from "@/views/main/movie/MovieItem.vue";
import CartoonItem from "@/views/main/cartoon/CartoonItem.vue";

export default {
  name: 'ActorTab',
  components: {CartoonItem, MovieItem, AppLoading, CustomVirtualScroller, ActorItem, ComplexQuery},
  props: {
    libraryId: Number,
    isTv: Boolean
  },
  data() {
    return {
      paintFunHandle: generateHandle(2, this.isDestroyed),
      directoryPaintFunHandle: generateHandle(1, this.isDestroyed),
    };
  },
  computed: {

    isSmallScreen() {
      return this.$store.state.screen.isSmallScreen;
    },
    innerHeight() {
      return this.$store.state.screen.innerHeight;
    },
  },
  watch: {
    libraryId() {
      this.init()
    },
  },
  activated() {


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
