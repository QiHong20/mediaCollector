<template>
  <div class="favorite-cartoon-page-box entity-box" ref="favoriteBox">
    <complex-query
        :libraryId="libraryId"
        :key="libraryId"
        :type="'favoriteCartoonPage'"
        :search-url=" '/cartoonPage/favorite/list'">
      <template #list="{data:{data,isLoading}}">
        <el-empty :description="'没有数据...'" v-if="data.length<=0&&!isLoading">
        </el-empty>
        <app-loading v-if="isLoading"></app-loading>
        <custom-virtual-scroller
            class="scroller"
            :items="data"
            v-show="!isLoading"
            remark="影片首页"
            :poster-rate="150"
            :viewRef="$refs.favoriteBox"
            item-key="id"
        >
          <template #mask="{status:{item,index,imgWidth,active}}">
            <cartoon-page-item
                :cartoon-page.sync="data[index]"
                :key="item.id"
                :prevent-click-event="true"
                :show-select-btn="false"
                :active="active"
                :poster-lazy="false"
                @click.native="showCartoon(item)"
                :img-width="imgWidth"/>
          </template>

        </custom-virtual-scroller>
      </template>
    </complex-query>

  </div>
</template>

<script>
import generateHandle from "@/utils/ImagePaint";
import CoverImage from "@/views/main/component/CoverImage";
import CustomVirtualScroller from "@/views/main/component/CustomVirtualScroller.vue";
import CartoonPageItem from "@/views/main/cartoon/CartoonPageItem.vue";
import ComplexQuery from "@/views/main/component/ComplexQuery.vue";
import AppLoading from "@/views/main/AppLoading.vue";

export default {
  name: 'FavoriteCartoonTab',
  components: {AppLoading, ComplexQuery, CartoonPageItem, CustomVirtualScroller, CoverImage},
  props: {
    libraryId: Number
  },
  watch: {},
  computed: {
    isSmallScreen() {
      return this.$store.state.screen.isSmallScreen;
    },
  },
  data() {
    return {
      cartoonPageList: [],
      loadingNext: false,
      loadingFinish: false,
      totalCartoonAmount: 0,
      tagOptions: [],
      genreOptions: [],
      movieEditDialog: false,
      searchLoading: false,
      scraperTypeOptionList: [],
      where: {
        scraperType: null,
        title: null,
        page: 1,
        pageSize: 999999
      },
      /**
       * 同时请求三个，因为浏览器对于同一域名最多访问6个，而图片加载可能阻塞导致后续全部阻塞
       * https://blog.csdn.net/abu935009066/article/details/116913383
       */
      paintFunHandle: generateHandle(3, this.isDestroyed),


    };
  },
  activated() {
    console.debug("activated")

  },
  deactivated() {
    console.debug("deactivated", this)

  },
  mounted() {
    this.init()
  },
  methods: {
    showCartoon(cartoonPage) {
      this.$router.push({
        path: "/main/cartoonDetail",
        query: {
          cartoonId: cartoonPage.cartoonId
        }
      });
    },
    isDestroyed() {
      return this._isDestroyed;
    },

    async init() {
    },
  }
}

</script>

<style lang="scss" scoped>


.favorite-cartoon-page-box {

  .header {
    display: flex;

    position: relative;
    //height: 40px;

    .query-favorite-cartoon-page-operate {
      //position: absolute;
      width: 100%;
      margin-left: 50px;
      padding-right: 50px;
      margin-bottom: 10px;
    }

    .multiple-online-cartoon-operate {
      //position: absolute;
      width: 100%;
      padding-left: 50px;
      padding-right: 50px;
      display: flex;

      .edit {
        font-size: 18pt;
      }
    }
  }


}


</style>
