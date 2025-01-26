<template>
  <div class="online-cartoon-box entity-box" ref="onlineBox">
    <div class="header">

      <div class="query-online-cartoon-operate">
        <el-input v-model="where.title" style="width: 200px"></el-input>

        <el-select v-model="where.scraperType" placeholder="请选择">
          <el-option
              v-for="item in scraperTypeOptionList"
              :key="item.name"
              :label="item.name"
              :value="item.type">
          </el-option>
        </el-select>
        <el-button @click="initSearch" :loading="searchLoading">搜索</el-button>
        <el-button @click="directDownload">直接下载</el-button>
      </div>
    </div>

    <custom-virtual-scroller
        class="scroller"
        :items="cartoonList"
        remark="在线搜索"
        :poster-rate="150"
        :viewRef="$refs.onlineBox"
        item-key="id"
    >
      <template #mask="{status:{item,active}}">
        <online-cartoon-item :cartoon="item"
                             :active="active"
                             :poster-lazy="false"
                             :library-id="libraryId"
                             :cover-image-paint-handle-fun="paintFunHandle"></online-cartoon-item>
      </template>

    </custom-virtual-scroller>
  </div>
</template>

<script>
import OnlineCartoonItem from "./OnlineCartoonItem"
import generateHandle from "@/utils/ImagePaint";
import CustomVirtualScroller from "@/views/main/component/CustomVirtualScroller.vue";

export default {
  name: 'OnlineCartoonTab',
  components: {CustomVirtualScroller, OnlineCartoonItem},
  props: {
    libraryId: Number
  },
  watch: {
    libraryId() {
      console.debug("movie watch libraryId", this.libraryId, this.nowLibraryId, this._inactive)
      if (this.nowLibraryId !== this.libraryId && !this._inactive) {
        this.init()
      }
    },
  },
  computed: {
    isSmallScreen() {
      return this.$store.state.screen.isSmallScreen;
    },
  },
  data() {
    return {
      nowLibraryId: null,
      cartoonList: [],
      loadingNext: false,
      loadingFinish: false,
      selectedCartoonList: [],
      selectedCartoonIdList: [],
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
        pageSize: 20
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
    if (this.nowLibraryId !== this.libraryId) {
      this.init();
    }

  },
  deactivated() {
    console.debug("deactivated", this)

  },
  mounted() {
    this.init()
  },
  methods: {
    directDownload() {
      this.$http.post("/cartoon/online/download", {
        "matchedId": this.where.title,
        "scraperType": this.where.scraperType,
        "libraryId": this.libraryId
      });
    },
    isDestroyed() {
      return this._isDestroyed;
    },
    async getScraperType() {
      let scraperTypeList = await this.$http.get("/cartoon/online/scraperList");
      this.scraperTypeOptionList = scraperTypeList.data
      this.where.scraperType = this.scraperTypeOptionList[0].type
    },
    load() {
      if (this.loadingNext || this.loadingFinish || !this.where.scraperType) {
        return;
      }
      this.loadingNext = true;
      this.where.page = this.where.page + 1;
      this.getCartoonList().then(() => {
        this.loadingNext = false;
        console.debug('load');
      });


    },
    getCartoonList() {
      this.searchLoading = true;
      return this.$http.post('/cartoon/online/search', Object.assign({'libraryId': this.libraryId}, this.where))
          .then(result => {
            if (result.data.data.length <= 0) {
              this.loadingFinish = true;
            }
            this.totalCartoonAmount = result.data.total
            result.data.data.forEach((v, index) => {
              this.cartoonList.push(Object.assign({id: index}, {selected: false}, v))
            });
          }).finally(() => {
            this.searchLoading = false;

          })


    },
    async initSearch() {
      this.loadingNext = true;
      this.loadingFinish = false;
      this.where.page = 1;
      this.cartoonList.splice(0, 9999999)
      await this.getCartoonList();

      this.loadingNext = false;
    },
    async init() {
      this.nowLibraryId = this.libraryId;
      await this.getScraperType();
    },
  }
}

</script>

<style lang="scss" scoped>
.online-cartoon-box {
  display: flex;
  flex-direction: column;
  overflow-y: hidden;

  .header {
    display: flex;

    position: relative;
    //height: 40px;

    .query-online-cartoon-operate {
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
