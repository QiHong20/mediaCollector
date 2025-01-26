<template>
  <div class="collection-box entity-box" ref="collectionBox">


    <complex-query
        :libraryId="libraryId"
        :key="libraryId"
        :type="'collection'"
        :show-keyword="true"
        :search-url="'/collection/list'">
      <template #tool="{data:{isLoading,where}}">
        <el-button size="mini" style="margin-left: 5px" @click="add" >添加
        </el-button>
      </template>


      <template #list="{data:{data,isLoading,where}}">
        <el-empty :description="'没有数据...'" v-if="data.length<=0&&!isLoading">
        </el-empty>
        <app-loading v-if="isLoading"></app-loading>
        <!--        <el-button size="mini" style="" @click="add">添加-->
        <!--        </el-button>-->
        <custom-virtual-scroller
            class="scroller"
            :key="libraryId"
            :items="data"
            v-if="!isLoading"
            remark="集合"
            :poster-rate="posterRate"
            :remark-line-amount="(where.orderType!=='title')?2:1"
            :size-property="SizeEnum.collectionLine"
            :viewRef="$refs.collectionBox"
            item-key="id"
        >

          <template #mask="{status:{item,index,imgWidth,active}}">
            <collection-item
                :cover-image-paint-handle-fun="paintFunHandle"
                :collection.sync="data[index]"
                :active="active"
                :poster-lazy="false"
                :poster-delay-init="500"
                :show-second-desc="where.orderType!=='title'"
                :second-desc-property="where.orderType"
                :key="item.id"
                :img-width="imgWidth"
                :height-rate="posterRate"></collection-item>
          </template>

        </custom-virtual-scroller>
      </template>
    </complex-query>
  </div>
</template>

<script>
import CollectionItem from "./CollectionItem"
import generateHandle from "@/utils/ImagePaint";
import CustomVirtualScroller from "@/views/main/component/CustomVirtualScroller.vue";
import {debounce} from "throttle-debounce";
import {SizeEnum} from "@/utils/RenderUtils";
import ComplexQuery from "@/views/main/component/ComplexQuery.vue";
import AppLoading from "@/views/main/AppLoading.vue";
import ActorItem from "@/views/main/component/ActorItem.vue";
import MovieItem from "@/views/main/movie/MovieItem.vue";

export default {
  name: 'CollectionTab',
  components: { AppLoading, ComplexQuery, CustomVirtualScroller, CollectionItem},
  props: {
    libraryId: Number
  },
  computed: {
    SizeEnum() {
      return SizeEnum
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
  },
  watch: {
    libraryId() {
      console.debug("watch libraryId", this.libraryId)
      this.init()
    },
  },
  activated() {
    console.debug("activated")
    // if (this.nowLibraryId !== this.libraryId) {
    //   this.init();
    // }

  },
  deactivated() {
    console.debug("deactivated", this)

  },
  data() {
    return {
      scroll: 0, // 缓存当前滚动条的位置
      collectionList: [],
      orderList: [
        {itemLabel: "名称", asc: true, itemId: "name"},
        {itemLabel: "数量", asc: true, itemId: "movieAmount"},
        {itemLabel: "用户评分", asc: false, itemId: "userRate"},
        {itemLabel: "添加时间", asc: true, itemId: "createTime"}
      ],
      collectionOriginList: [],
      where: {
        name: null,
        orderType: "userRate",
        asc: false,
        type: 0,
      },
      queryChange: debounce(700, () => {
        this.search();
      }, {atBegin: false}),
      page: 1,
      paintFunHandle: generateHandle(2, this.isDestroyed),
    }
  },
  mounted() {
    this.init()
  },
  methods: {

    add() {
      this.$store.dispatch("collectionEdit/show", {doneFun: () => this.init()})
    },

    orderChange() {
      console.debug(this.where.orderType);
      let orderItem = this.orderList[this.orderList.findIndex(v => v.itemId === this.where.orderType)];
      orderItem.asc = !orderItem.asc;
      this.where.asc = orderItem.asc;
      this.queryChange();
    },
    search() {
      console.log("where", this.where)
      this.collectionList.splice(0, 99999)
      this.collectionOriginList
          .filter(v => {
            if (!this.where.name) {
              return true
            }
            return v.name.indexOf(this.where.name) >= 0;
          })
          .filter(v => {
            if (!this.where.type) {
              return true
            }
            return v.type === this.where.type
          })
          .sort((a, b) => {
            if (typeof a[this.where.orderType] === 'string') {
              if (this.where.asc) {
                return a[this.where.orderType].localeCompare(b[this.where.orderType]);
              } else {
                return b[this.where.orderType].localeCompare(a[this.where.orderType]);
              }
            }
            if (this.where.asc) {
              return a[this.where.orderType] - b[this.where.orderType];
            } else {
              return b[this.where.orderType] - a[this.where.orderType];
            }


          })
          .forEach(v => {
            this.collectionList.push(v)
          })
      console.log("search", this.collectionOriginList, this.collectionList);
    },
    async getCollectionList() {
      this.collectionOriginList.splice(0, 9999999)
      this.collectionList.splice(0, 9999999)
      if (!this.libraryId) {
        return
      }
      let result = await this.$http.post('/collection/list', {
        libraryId: this.libraryId,
        pageSize: 9999,
        page: this.page
      });
      result.data.data.forEach(v => {
        this.collectionOriginList.push(v)
      });
      this.search();
    },
    async init() {
      await this.getCollectionList();
    },
  }
}

</script>

<style lang="scss" scoped>
.collection-box {

  display: flex;
  flex-direction: column;
  flex-grow: 1;
  overflow-y: hidden;

}

</style>
