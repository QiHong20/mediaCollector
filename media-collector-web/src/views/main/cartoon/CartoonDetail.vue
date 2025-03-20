<template>
  <div class="cartoon-detail-box detail-box"
       ref="detailBox"
       :style="{padding:isSmallScreen?'5px 5px -5px 5px':'20px 20px -20px 20px'}" v-loading.body="!inited">
    <header-container></header-container>
    <div class="content">
      <cartoon-info ref="cartoon"
                    :data="cartoonDetail"
                    :key="cartoonDetail.id+cartoonDetail.updateTime"
                    v-if="cartoonDetail.id&&inited"></cartoon-info>
      <transition name="el-fade-in">
        <div v-show="showRelationAuthor&&inited&&sameAuthorCartoonList.cartoonList.length>0" class="info-item">
          <div class="title">更多{{ sameAuthorCartoonList.authorName }}</div>
          <custom-virtual-scroller
              class="scroller"
              :items="sameAuthorCartoonList.cartoonList"
              :direction="'horizontal'"
              remark="更多"
              :poster-rate="posterRate"
              :viewRef="$refs.detailBox"
              item-key="id"
          >
            <template #mask="{status:{item,imgWidth,active}}">
              <cartoon-item :cartoon="item"
                            :key="item.id"
                            :show-play-btn="!isTouchMode"
                            :show-select-btn="false"
                            :active="active"
                            :show-edit-btn="!isTouchMode"
                            route-mode="replace"
                            :img-width="imgWidth"
                            :cover-image-paint-handle-fun="paintFunHandle"></cartoon-item>
            </template>

          </custom-virtual-scroller>

        </div>
      </transition>
      <transition name="el-fade-in">
        <div v-show="showRelation&&inited&&relationCartoonList.length>0" class="info-item">
          <div class="title">相似类型漫画</div>
          <custom-virtual-scroller
              class="scroller"
              :items="relationCartoonList"
              :direction="'horizontal'"
              remark="相似类型漫画"
              :poster-rate="posterRate"
              :viewRef="$refs.detailBox"
              item-key="id"
          >
            <template #mask="{status:{item,imgWidth,active}}">
              <cartoon-item :cartoon="item"
                            :key="item.id"
                            :img-width="imgWidth"
                            :active="active"
                            :show-play-btn="!isTouchMode"
                            :show-select-btn="false"
                            :show-edit-btn="!isTouchMode"
                            route-mode="replace"
                            :cover-image-paint-handle-fun="paintFunHandle"></cartoon-item>
            </template>

          </custom-virtual-scroller>
        </div>
      </transition>
      <transition name="el-fade-in">
        <div v-show="showRelationName&&inited&&relationNameCartoonList.length>0" class="info-item">
          <div class="title">相似名称漫画</div>
          <custom-virtual-scroller
              class="scroller"
              :items="relationNameCartoonList"
              :direction="'horizontal'"
              remark="相似名称漫画"
              :poster-rate="posterRate"
              :viewRef="$refs.detailBox"
              item-key="id"
          >
            <template #mask="{status:{item,imgWidth,active}}">
              <cartoon-item :cartoon="item"
                            :key="item.id"
                            :active="active"
                            :show-play-btn="!isTouchMode"
                            :show-select-btn="false"
                            :img-width="imgWidth"
                            :show-edit-btn="!isTouchMode"
                            route-mode="replace"
                            :cover-image-paint-handle-fun="paintFunHandle"></cartoon-item>
            </template>

          </custom-virtual-scroller>
        </div>
      </transition>
      <multiple-select-header :library-id="cartoonDetail.libraryId" :entity-list="pageList"/>
      <div class="info-item">
        <button @click="cancelJmttReCompose" v-if="cartoonDetail.jmttId&&cartoonDetail.jmttId<268850">取消分割</button>
      </div>
      <div style="overflow: visible" v-if="cartoonDetail.type===1||cartoonDetail.type===3" class="info-item">
        <custom-virtual-scroller
            class="scroller"
            :items="pageList"
            remark="漫画页"
            :is-full="false"
            :view-size="(screenHeight-100)+'px'"
            :poster-rate="posterRate"
            :viewRef="$refs.detailBox"
            item-key="id"
        >
          <template #mask="{status:{item,index,imgWidth,active}}">
            <cartoon-page-item :key="item.id"
                               :cartoon-page.sync="pageList[index]"
                               :active="active"
                               :show-select-btn="true"
                               :poster-lazy="false"
                               :img-width="imgWidth"/>
          </template>

        </custom-virtual-scroller>
      </div>
      <div style="overflow: visible" v-if="cartoonDetail.type===2" class="info-item">
        <draggable v-model="episodeList" @end="dragEnd" :disabled="draggableDisabled">
          <transition-group>
            <el-col v-for="(cartoon,index) in episodeList" :key="cartoon.id"
                    style="padding-right: 3px;padding-left:3px;box-sizing: border-box"
                    :xs="isSmallScreen?12:8" :sm="5" :md="5" :lg="4" :xl="3"
                    @click="showChildCartoon(cartoon)"
            >

              <cartoon-item :cartoon="cartoon"
                            :selected="cartoon.selected"
                            :show-title="true"
                            :cover-image-paint-handle-fun="paintFunHandle"
                            @onDelete="deleteItem(index)"></cartoon-item>
            </el-col>
          </transition-group>
        </draggable>

      </div>
    </div>
  </div>
</template>

<script>
import CartoonItem from "./CartoonItem"
import draggable from 'vuedraggable'

import {debounce} from 'throttle-debounce';
import generateHandle from "@/utils/ImagePaint";
import {awaitTime, DEFAULT_CARTOON_DETAIL, graceReplaceList} from "@/utils/FunUtils";
import CartoonInfo from "@/views/main/component/CartoonInfo";
import CustomVirtualScroller from "@/views/main/component/CustomVirtualScroller.vue";
import CartoonPageItem from "@/views/main/cartoon/CartoonPageItem.vue";
import MultipleSelectHeader from "@/views/main/component/MultipleSelectHeader.vue";
import {getImageWidth} from "@/utils/RenderUtils";
import HeaderContainer from "@/views/main/component/HeaderContainer.vue";

export default {
  name: 'cartoon-detail',
  components: {
    HeaderContainer,
    MultipleSelectHeader,
    CartoonPageItem,
    CustomVirtualScroller,
    CartoonInfo,
    CartoonItem,
    draggable,
  },
  props: {
    previewImgWidth: {
      type: Number,
      default: 180,
    }
  },
  data() {
    return {
      inited: false,
      cartoonId: null,
      cartoonDetail: Object.assign({}, DEFAULT_CARTOON_DETAIL),
      pageList: [],
      episodeList: [],
      previewSizeRateList: [],
      relationCartoonList: [],
      relationNameCartoonList: [],
      showRelation: false,
      showRelationName: false,
      showRelationAuthor: false,
      isFirst: true,
      showPage: false,
      showEpisode: false,
      sameAuthorCartoonList: {authorName: null, authorId: null, cartoonList: []},
      handleEpisodeSort: debounce(2000, () => {
        this.updateEpisodeSort();
      }, {atBegin: false}),
      paintFunHandleLow: generateHandle(1, this.isDestroyed),
      paintFunHandle: generateHandle(2, this.isDestroyed),

    }
  },
  computed: {
    posterRate() {
      if (this.$store.state.app.currentLibrary) {
        return this.$store.state.app.currentLibrary.posterRate;
      }
      return undefined;
    },

    screenHeight() {
      return this.$store.state.screen.screenHeight;
    },
    isSmallScreen() {
      return this.$store.state.screen.isSmallScreen
    },
    isTouchMode() {
      return this.$store.state.screen.isTouchMode
    },
    tagSize() {
      return this.$store.state.screen.isTouchMode ? "mini" : "small"
    },

    draggableDisabled() {
      // return false;
      // if (!this.sortDisabled) {
      //   return false;
      // }
      return this.$store.state.screen.isTouchMode;
    },


  },
  created() {
    console.debug(this.$route);
    if (this.$route.query.cartoonId) {
      this.cartoonId = parseInt(this.$route.query.cartoonId);
    }
  },
  watch: {
    libraryId() {
      this.init()
    },
    $route() {
      this.cartoonId = this.$route.query.cartoonId ? parseInt(this.$route.query.cartoonId) : null;
      this.init()
    },

  },
  beforeDestroy() {
    console.debug("卸载监听")
    this.$pageEvent.$off("refreshInfo", this.refreshEventFun);
  },
  mounted() {
    this.$pageEvent.$on("refreshInfo", this.refreshEventFun)
    this.init()
  },
  methods: {
    getImageWidth,
    refreshEventFun(item) {
      if (item.subEvent !== 'cartoon') {
        return;
      }
      if (item.payload !== this.cartoonId) {
        return;
      }
      console.debug("refreshDetailInfo On ", item);
      this.init();
    },

    showChildCartoon(cartoon) {
      console.debug("showChildCartoon");
      this.$refs.cartoon.showChildCartoon(cartoon);
    },
    isDestroyed() {
      return this._isDestroyed;
    },
    async cancelJmttReCompose() {
      await this.$http.post('/cartoon/operate/cancelJmttCompose/' + this.cartoonId)
      this.init();
    },
    previewRealSize(data) {
      // console.debug(data);
      this.previewSizeRateList.push(Math.floor(data.height / data.width * 100))
    },
    updatePageFileName(cartoonPage) {
      this.$http.post('/cartoonPage/updateFileName', {id: cartoonPage.id, fileName: cartoonPage.fileName})
      cartoonPage.edit = false;
    },
    updateEpisodeSort() {
      // console.debug(this.episodeList)
      let sortData = [];
      let sort = 1;
      for (let episode of this.episodeList) {
        sortData.push({id: episode.id, episode: sort++})
      }
      this.$http.post('/cartoon/episode/sort', sortData)
    },
    dragEnd(/*event*/) {
      // console.debug("dragEnd", event)
      this.handleEpisodeSort()
    },

    deleteItem(index) {
      this.pageList.splice(index, 1);
    },


    async getRelationCartoonList(cartoonId) {
      if (this.isDestroyed()) return Promise.reject();
      if (cartoonId !== this.cartoonId) return Promise.reject();

      // let res = await this.$http.post('/cartoon/list/relation/' + cartoonId)
      await graceReplaceList(this.relationCartoonList, this.cartoonDetail.relationList, true)
      // await awaitTime(100);
      this.showRelation = true;
    },
    async getRelationNameCartoonList(cartoonId) {
      if (this.isDestroyed()) return Promise.resolve();
      if (cartoonId !== this.cartoonId) return Promise.reject();

      // let res = await this.$http.post('/cartoon/list/sameName/' + cartoonId)
      await graceReplaceList(this.relationNameCartoonList, this.cartoonDetail.sameNameList, true)
      // await awaitTime(100);
      this.showRelationName = true;
    },
    async getSameAuthorCartoonList(cartoonId) {
      if (this.isDestroyed()) return Promise.resolve();
      if (cartoonId !== this.cartoonId) return Promise.reject();
      // let res = await this.$http.post('/cartoon/list/sameAuthor/' + cartoonId)
      this.sameAuthorCartoonList.authorId = this.cartoonDetail.sameAuthorList.authorId
      this.sameAuthorCartoonList.authorName = this.cartoonDetail.sameAuthorList.authorName
      console.debug("this.cartoonDetail.sameAuthorList", this.cartoonDetail.sameAuthorList);
      await graceReplaceList(this.sameAuthorCartoonList.cartoonList, this.cartoonDetail.sameAuthorList.cartoonList, true)
      // await awaitTime(100);
      this.showRelationAuthor = true;
    },


    async init() {
      this.inited = false
      await awaitTime(0);
      await this.initData();
      await this.initDetail(this.cartoonId);

    },
    async initData() {
      this.showRelationAuthor = false;
      this.showRelation = false;
      this.showRelationName = false;
      this.showPage = false;
      this.showEpisode = false;
    },
    async initDetail(cartoonId) {


      let res = await this.$http.post('/cartoon/info/' + cartoonId, {
        needInfo: true,
        needPreview: true,
        needRelation: true
      })
      this.cartoonDetail = Object.assign(this.cartoonDetail, DEFAULT_CARTOON_DETAIL, res.data)
      this.$store.dispatch('background/changeBackground', `/resource/cartoon/${this.cartoonDetail.id}/cover/byte?${this.cartoonDetail.coverVersion !== 1 ? 'version=' + this.cartoonDetail.coverVersion : ''}`);

      await this.getSameAuthorCartoonList(cartoonId)
      await this.getRelationCartoonList(cartoonId)
      await this.getRelationNameCartoonList(cartoonId)
      if (this.cartoonDetail.type === 1 || this.cartoonDetail.type === 3) {
        let pageList = this.cartoonDetail.pageList.map(v => Object.assign({edit: false}, v));
        await graceReplaceList(this.pageList, pageList, true,)
        // await awaitTime(100);
        this.showPage = true;
      } else {
        await graceReplaceList(this.episodeList, this.cartoonDetail.episodeList, true)
        // await awaitTime(100);
        this.showEpisode = true;
      }
      this.$refs.detailBox.scrollTop = 0
      this.inited = true;
    },
  }
}

</script>

<style lang="scss">
@import '@/styles/Var.scss';

.cartoon-detail-box {
  height: 100%;
  width: 100%;
  display: flex;
  flex-direction: column;

  .title {
    color: $labelColor;
    padding: 5px;
  }
}


</style>
