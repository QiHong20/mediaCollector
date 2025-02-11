<template>
  <div
      class="detail-box"
      ref="collectionDetail"
      v-loading.body="!inited">
    <header-container></header-container>
    <div class="content">
      <collection-info
          ref="collection"
          :data="collectionDetail"
          :show-play-btn="!isTouchMode"
          @play="play"
          :height-rate="posterRate"
          :key="collectionDetail.id+collectionDetail.updateTime"
          v-if="collectionDetail.id&&inited"
      />
      <div class="info-item" ref="collectionInfo">

        <complex-query
            :libraryId="currentLibrary.id"
            :key="currentLibrary.id"
            :type="collectionType"
            :extra-where="{collectionId:collectionDetail.id}"
            :show-keyword="true"
            @searched="searched"
            :search-url="listUrl">
          <template #list="{data:{data,isLoading,where}}">
            <el-empty :description="'没有数据...'" v-if="data.length<=0&&!isLoading">
            </el-empty>
            <app-loading v-if="isLoading"></app-loading>
            <!--        <el-button size="mini" style="" @click="add">添加-->
            <!--        </el-button>-->
            <custom-virtual-scroller
                class="scroller"
                :items="data"
                remark="集合内容"
                :is-full="false"
                :remark-line-amount="(where.orderType!=='title'&&where.orderType!=='year')?3:2"
                :view-size="(screenHeight-100)+'px'"
                :poster-rate="posterRate"
                :viewRef="$refs.collectionInfo"
                item-key="id"
            >
              <template #mask="{status:{item,imgWidth,active}}">
                <template v-if="item.libraryType===1">
                  <movie-item
                      :movie="item"
                      :key="item.id"
                      :active="active"
                      :show-select-btn="true"
                      :poster-delay-init="500"
                      :show-second-desc="true"
                      :show-third-desc="where.orderType!=='title'&&where.orderType!=='year'"
                      :third-desc-property="where.orderType"
                      :show-edit-btn="!isTouchMode"
                      :show-play-btn="!isTouchMode"
                      @refresh="refresh(item)"
                      :img-width="imgWidth"
                      :height-rate="posterRate"
                      :cover-image-paint-handle-fun="paintFunHandle"></movie-item>
                </template>
                <template v-if="item.libraryType===2">
                  <cartoon-item
                      :cartoon="item"
                      :show-select-btn="true"
                      :active="active"
                      :show-play-btn="!isTouchMode"
                      :poster-delay-init="500"
                      @refresh="refresh(item)"
                      :show-second-desc="true"
                      :show-third-desc="where.orderType!=='title'&&where.orderType!=='year'"
                      :third-desc-property="where.orderType"
                      :show-edit-btn="!isTouchMode"
                      :img-width="imgWidth"
                      :height-rate="posterRate"
                      :cover-image-paint-handle-fun="paintFunHandle"></cartoon-item>
                </template>
                <template v-if="item.libraryType===3">
                  <tv-item
                      :tv="item"
                      :show-select-btn="true"
                      :active="active"
                      :show-play-btn="!isTouchMode"
                      :poster-delay-init="500"
                      :show-second-desc="true"
                      :show-third-desc="where.orderType!=='title'&&where.orderType!=='year'"
                      :third-desc-property="where.orderType"
                      @refresh="refresh(item)"
                      :show-edit-btn="!isTouchMode"
                      :img-width="imgWidth"
                      :height-rate="posterRate"
                      :cover-image-paint-handle-fun="paintFunHandle"></tv-item>
                </template>

              </template>

            </custom-virtual-scroller>
            <div style="position: absolute;   top: 10px;left: 0;right: 0;">
              <multiple-select-header :entity-list="data" :library-id="currentLibrary.id"/>
            </div>
          </template>

        </complex-query>


      </div>
    </div>
  </div>
</template>

<script>
import MovieItem from "../movie/MovieItem"
import generateHandle from "@/utils/ImagePaint";
import CustomVirtualScroller from "@/views/main/component/CustomVirtualScroller.vue";
import CartoonItem from "@/views/main/cartoon/CartoonItem.vue";
import MultipleSelectHeader from "@/views/main/component/MultipleSelectHeader.vue";
import CollectionInfo from "@/views/main/component/CollectionInfo.vue";
import HeaderContainer from "@/views/main/component/HeaderContainer.vue";
import TvItem from "@/views/main/tv/TvItem.vue";
import AppLoading from "@/views/main/AppLoading.vue";
import ComplexQuery from "@/views/main/component/ComplexQuery.vue";

export default {
  name: 'collection-detail',
  components: {
    ComplexQuery, AppLoading,
    TvItem,
    HeaderContainer,
    CollectionInfo,
    MultipleSelectHeader, CartoonItem, CustomVirtualScroller, MovieItem
  },
  props: {},
  data() {
    return {
      inited: false,
      collectionId: null,
      collectionDetail: {id: null},
      paintFunHandle: generateHandle(2, this.isDestroyed),
      listData: [],
    }
  },
  computed: {
    isSmallScreen() {
      return this.$store.state.screen.isSmallScreen
    },
    isTouchMode() {
      return this.$store.state.screen.isTouchMode
    },
    screenHeight() {
      return this.$store.state.screen.screenHeight;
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
    collectionType() {
      if (this.currentLibrary.type === 1) {
        return 'movie';
      }
      if (this.currentLibrary.type === 2) {
        return 'cartoon';
      }
      if (this.currentLibrary.type === 3) {
        return 'tv';
      }
    },
    listUrl() {
      if (this.currentLibrary.type === 1) {
        return '/movie/list'
      }
      if (this.currentLibrary.type === 2) {
        return '/cartoon/list'
      }
      if (this.currentLibrary.type === 3) {
        return '/tv/list'
      }
    },

  },
  created() {
    console.debug(this.$route);
    if (this.$route.query.collectionId) {
      this.collectionId = parseInt(this.$route.query.collectionId);
    }
  },
  watch: {
    libraryId() {
      this.init()
    },
    $route() {
      this.collectionId = this.$route.query.collectionId ? parseInt(this.$route.query.collectionId) : null;
      this.init()
    },

  },

  mounted() {
    this.init()
  },
  methods: {
    searched(data) {
      if (data) {
        this.listData = data;
      } else {
        this.listData = []
      }
    },
    play() {
      if (this.listData.length <= 0) {
        return;
      }

      if (this.listData[0].libraryType === 1) {
        this.$playerEvent.$emit("play", {
          movieId: this.listData[0].id, playList: this.listData.map(v => {
            return {
              movieId: v.id,
              title: v.title,
              movieFileId: 0
            }

          })
        })
      } else if (this.listData[0].libraryType === 2) {

      } else if (this.listData[0].libraryType === 3) {
        this.$playerEvent.$emit("play", {
          tvId: this.listData[0].id, playList: this.listData.map(v => {
            return {
              tvId: v.id,
              title: v.title
            }

          })
        })
      }


    },
    refresh(entity) {
      console.log("刷新父级数据")
    },
    load() {
      console.debug('load')
    },
    async init() {
      this.inited = false;
      let res = await this.$http.get('/collection/info/' + this.collectionId)
      this.collectionDetail = res.data
      this.inited = true
      this.$store.dispatch('background/changeBackground', `/api/resource/collection/${this.collectionDetail.id}/background/byte?${this.collectionDetail.backgroundVersion !== 1 ? '&version=' + this.collectionDetail.backgroundVersion : ''}`);
    },


  }
}

</script>

<style lang="scss">
.collection-title {
  padding: 10px;
  font-size: 20pt;


}

</style>
