<template>
  <div class="container-box">
    <div class="query-box">
      <el-dropdown trigger="click"
                   :hide-on-click="false"
                   style="margin-right:10px "
                   class="query-dropdown"
                   ref="propertyDropdown"
                   :disabled="propertyMeta.property1.length<=1"
                   placement="bottom-start">
      <span class="el-dropdown-link">
             <i class="el-icon-close clear-property" @click.stop="clearProperty" v-if="where.queryProperty2Value"></i>
        {{
          where.queryProperty1Name ? where.queryProperty1Name : ''
        }}{{
          where.queryProperty1Name && where.queryProperty2Name ? ',' : ''
        }}{{
          where.queryProperty2Name ? where.queryProperty2Name : ''
        }}<i class="el-icon-arrow-down el-icon--right"></i>
      </span>
        <el-dropdown-menu slot="dropdown" class="query-dropdown"
                          :class="{'is-filter':queryPropertyStatus===2,'is-index':queryPropertyStatus===1}">
          <template v-if="queryPropertyStatus===1">
            <el-dropdown-item @click.native="handleProperty1Command(property)" :key="property.property"
                              v-for="property in propertyMeta.property1">
              <div class="query-dropdown-item" :class="{selected:where.queryProperty1===property.property}">
                {{ property.name }}
              </div>
            </el-dropdown-item>
            <el-dropdown-item :divided="index===0" @click.native="handleQueryModeCommand(property)" :key="property.property"
                              v-for="(property , index) in propertyMeta.queryMode">
              <div class="query-dropdown-item" :class="{selected:where.queryMode===property.property}">
                {{ property.name }}
              </div>
            </el-dropdown-item>
            <el-dropdown-item :divided="index===0" @click.native="handleProperty2Command(property)"
                              :key="property.property" v-for="(property , index) in propertyMeta.property2">
              <div class="query-dropdown-item" :class="{selected:where.queryProperty2===property.property}">
                {{ property.name }}
              </div>
            </el-dropdown-item>
          </template>

          <template v-if="queryPropertyStatus===2">
            <div class="query-container">
              <div>
                <div>
                  <el-button type="text" icon="el-icon-back" circle @click="queryPropertyStatus=1"></el-button>
                  <span style="color:#adadad">
                {{ queryPropertyConfig.name }}
                </span>
                </div>
                <div style="padding-left: 15px;padding-right: 10px">
                  <!--              <div v-if="queryPropertyConfig.queryKey" style="padding-left: 15px;padding-right: 10px">-->
                  <el-input size="medium" v-model="queryProperty2Filter"
                            :placeholder="'筛选'+queryPropertyConfig.name"></el-input>
                </div>
              </div>
              <div class="item-container">
                <el-dropdown-item :divided="index===0"
                                  @click.native="addProperty2ValueCommandQuery(item)"
                                  :key="item.itemId"
                                  v-show="!queryProperty2Filter||item.itemLabel.indexOf(queryProperty2Filter)>=0"
                                  v-for="(item , index) in propertyMeta.property2Item">
                  <div class="query-dropdown-item" :class="{selected:where.queryProperty2Value==item.itemId}">
                    {{ item.itemLabel }}
                  </div>
                </el-dropdown-item>
              </div>
            </div>
          </template>
        </el-dropdown-menu>
      </el-dropdown>
      <el-dropdown trigger="click" v-show="orderList.length>0" @command="handleSortCommand" class="query-dropdown" placement="bottom-start">
      <span class="el-dropdown-link">
        {{ where.orderTypeName }}<i class="el-icon-arrow-down el-icon--right"></i>
      </span>
        <el-dropdown-menu slot="dropdown">
          <template v-for="order in orderList">
            <el-dropdown-item :command="order.itemId" :key="order.itemId">
              <div class="query-dropdown-item" :class="{selected:where.orderType===order.itemId}">
                <span style="">{{ order.itemLabel }}</span>
                <template v-if="where.orderType===order.itemId">
                        <span style="float: right;  font-size: 13px" v-if="order.asc">
                            <i class="el-icon-top"></i>
                        </span>
                  <span style="float: right;  font-size: 13px" v-else>
                         <i class="el-icon-bottom"></i>
                        </span>
                </template>
              </div>
            </el-dropdown-item>
          </template>
        </el-dropdown-menu>
      </el-dropdown>
      <el-input v-model="where.keyword" size="mini" v-if="showKeyword" placeholder="" style="width: 100px;margin-left: 5px" @input="search"></el-input>
      <slot name="tool" v-bind:data="{isLoading:isLoading,where:where}"></slot>
      <span class="movie-amount">{{ totalAmount }}</span>
    </div>
    <div class="entity-grid-box">
      <slot name="list" v-bind:data="{data:data,isLoading:isLoading,where:where}"></slot>
    </div>
  </div>
</template>

<script>
import '@/styles/ComplexQuery.scss'

import {debounce} from "throttle-debounce";

const DEFAULT_WHERE = {
  newParentFilePath: "",
  newParentFilePathRecursive: "",
  mode: "电影",
  title: null,
  page: 1,
  queryMode: "1",
  queryProperty1: 'all',
  queryProperty2: null,
  queryProperty2Value: null,
  queryProperty1Name: '全部',
  keyword: '',
  queryProperty2Name: null,
  orderType: "",
  orderTypeName: "",
  asc: false,
  pageSize: 999999
}

const DEFAULT_QUERY_PROPERTY_CONFIG = {
  name: null,
  property: null,
  queryUrl: null,
  queryKey: null
}
export default {
  name: 'ComplexQuery',
  components: {},
  props: {
    libraryId: Number,
    extraWhere: Object,
    showKeyword: {type: Boolean, default: false},
    searchUrl: String,
    //类型 movie tv cartoon collection
    type: String
  },
  data() {
    return {
      inited: false,
      isLoading: true,
      data: [],
      orderList: [],
      //2 子项
      queryPropertyStatus: 1,
      queryProperty2Filter: null,
      queryPropertyConfig: Object.assign({}, DEFAULT_QUERY_PROPERTY_CONFIG),
      propertyMeta: {property1: [], queryMode: [], property2: [], property2Item: []},
      showComplexQuery: false,
      searchDebounce: debounce(700, () => {
        this._search();
      }, {atBegin: false}),
      modeList: ["文件夹", "电影"],
      totalAmount: 0,
      where: Object.assign({}, DEFAULT_WHERE, this.extraWhere),
      filePath: null,
      advancedInit: 0,
      axiosAbortController: new AbortController(),

    }
  },

  watch: {
    async $route() {
      console.log("complexQuery router", this.$route.query);
      this.checkRoute();

    },
  },
  computed: {
    activeLibraryId() {
      return this.$store.state.app.libraryId
    },

    movieLibraryId() {
      return this.$store.state.app.movieLibraryId
    },

    cartoonLibraryId() {
      return this.$store.state.app.cartoonLibraryId
    },

    tvLibraryId() {
      return this.$store.state.app.tvLibraryId
    },


  },
  created() {
  },
  destroyed() {
    this.axiosAbortController.abort();

  },
  beforeDestroy() {
    this.$pageEvent.$off("addEntity", this.addEntityEventFun);
    this.$pageEvent.$off("deleteEntity", this.deleteEntityEventFun);
  },
  mounted() {
    console.log("complexQuery mounted", this.libraryId);
    this.$pageEvent.$on("addEntity", this.addEntityEventFun)
    this.$pageEvent.$on("deleteEntity", this.deleteEntityEventFun)
    this.init();
  },
  methods: {
    addEntityEventFun(item) {
      if (item.subEvent !== this.type) {
        return;
      }
      console.log("addEntityEventFun", item)
      this.data.unshift(item.payload)
      this.totalAmount = this.totalAmount + 1
    },
    deleteEntityEventFun(item) {
      if (item.subEvent !== this.type) {
        return;
      }
      console.log("deleteEntityEventFun", item)
      let index = this.data.findIndex(v => v.id === item.payload)
      if (index >= 0) {
        this.data.splice(index, 1)
        this.totalAmount = this.totalAmount - 1
      }

    },
    async checkRoute() {
      if (this.activeLibraryId !== this.libraryId) {
        return;
      }
      console.log("处理this.$route.query", this.$route, this.libraryId, this.type);
      console.log(`tvLIbraryId is ${this.tvLibraryId} movieLibraryId is ${this.movieLibraryId} cartoonLibrary id ${this.cartoonLibraryId}`);
      if (this.$route.query.queryProperty2 && this.$route.query.queryProperty2 !== this.where.queryProperty2) {
        this.data.splice(0, 999999);
        // this.$emit("newData", this.data)
        if (this.propertyMeta.property2.length <= 0) {
          await this.getQueryMeta();
        }
        let find = this.propertyMeta.property2.find(v => v.property === this.$route.query.queryProperty2);
        if (find) {

          await this.handleProperty2Command(find);
        } else {
          console.error("未找到", this.libraryId, this.propertyMeta, this.$route.query.queryProperty2);
        }
      }
      if (this.$route.query.queryProperty2Value && this.$route.query.queryProperty2Value != this.where.queryProperty2Value) {
        await this.handleProperty2ValueCommand({
          itemId: this.$route.query.queryProperty2Value,
          itemLabel: this.$route.query.queryProperty2ValueName
        })
      }
    },
    initQueryProperty1() {
      if (this.propertyMeta.property1.filter(v => v.property === 'all').length > 0) {
        this.where.queryProperty1 = "all";
        this.where.queryProperty1Name = "全部"
      } else {
        this.where.queryProperty1 = this.propertyMeta.property1[0].property
        this.where.queryProperty1Name = this.propertyMeta.property1[0].name
      }
    },

    clearProperty() {

      this.initQueryProperty1()
      this.where.queryProperty2 = null
      this.where.queryProperty2Name = null
      this.where.queryProperty2Value = null

      const currentQuery = this.$route.query;

      // 创建一个新的query对象，如果有冲突，新的会替换旧的
      const newQuery = {
        ...currentQuery
      };

      delete newQuery.queryProperty2Value
      delete newQuery.queryProperty2ValueName
      delete newQuery.queryProperty2
      // 使用`this.$router.push`来更新路由，并添加query参数
      this.$router.push({query: newQuery});
      this.search()
    },
    handleSortCommand(orderItemId) {
      console.log(orderItemId)
      console.debug(this.where.orderType);
      let orderItem = this.orderList[this.orderList.findIndex(v => v.itemId === orderItemId)];
      if (orderItem) {
        orderItem.asc = !orderItem.asc;
        this.where.asc = orderItem.asc;
        this.where.orderType = orderItemId
        this.where.orderTypeName = orderItem.itemLabel
      }
      this.setDefaultQuery({sort: orderItemId});
      this.search();
    },
    handleProperty1Command(property) {
      console.log(property)
      if (property.property === 'all') {
        this.where.queryProperty2 = null
        this.where.queryProperty2Name = null
        this.where.queryProperty2Value = null
      }
      if (this.where.queryProperty1 === property.property) {
        this.where.queryProperty1 = "all"
        this.where.queryProperty1Name = "全部"
      } else {
        this.where.queryProperty1Name = property.name
        this.where.queryProperty1 = property.property
      }
      this.$refs.propertyDropdown.hide();
      this.setDefaultQuery({
        queryProperty1: this.where.queryProperty1,
        queryProperty1Name: this.where.queryProperty1Name
      });
      this.search()
    },
    handleQueryModeCommand(property) {
      console.log(property)
      this.where.queryMode = property.property
      this.$refs.propertyDropdown.hide();
      this.setDefaultQuery({
        queryMode: this.where.queryMode,
      });
      this.search()
    },
    async addProperty2ValueCommandQuery(item) {
      const currentQuery = this.$route.query;

      // 创建一个新的query对象，如果有冲突，新的会替换旧的
      const newQuery = {
        ...currentQuery, ...{
          queryProperty2Value: item.itemId,
          queryProperty2ValueName: item.itemLabel,
          queryProperty2: this.where.queryProperty2,
        }
      };

      // 使用`this.$router.push`来更新路由，并添加query参数
      this.$router.push({query: newQuery});
    },
    async handleProperty2Command(property) {
      console.log(property)
      this.queryProperty2Filter = null;
      //切换搜索界面
      //查询子项数据
      let result = await this.$http.post(property.queryUrl, {
        libraryId: this.libraryId
      }, {signal: this.axiosAbortController.signal})
      this.propertyMeta.property2Item = result.data;
      this.queryPropertyStatus = 2;
      this.queryPropertyConfig = Object.assign(this.queryPropertyConfig, DEFAULT_QUERY_PROPERTY_CONFIG, property)
    },
    async handleProperty2ValueCommand(item) {
      if (this.where.queryProperty1 === 'all') {
        this.where.queryProperty1 = null
        this.where.queryProperty1Name = null
      }
      if (this.where.queryProperty2Value === item.itemId) {
        this.where.queryProperty2Name = null
        this.where.queryProperty2 = null
        this.where.queryProperty2Value = null
        if (!this.where.property1) {
          this.where.queryProperty1 = "all"
          this.where.queryProperty1Name = "全部"
        }
      } else {
        this.where.queryProperty2Name = item.itemLabel;
        this.where.queryProperty2 = this.queryPropertyConfig.property
        this.where.queryProperty2Value = item.itemId
      }
      this.setDefaultQuery({
        queryProperty2: this.where.queryProperty2,
        queryProperty2Value: this.where.queryProperty2Value,
        queryProperty2Name: this.where.queryProperty2Name
      });

      this.$refs.propertyDropdown.hide();
      this.searchDebounce()
    },
    async init() {
      if (!this.libraryId) {
        console.error("没有LibraryId");
        return;
      }
      this.advancedInit = 0;
      this.where = Object.assign(this.where, DEFAULT_WHERE, this.extraWhere);
      await this.getQueryMeta();
      this.checkRoute();
      this.searchDebounce();
    },
    async search() {
      this.isLoading = true
      this.where.page = 1
      this.data.splice(0, 999999);
      // this.$emit("newData", this.data)
      this.searchDebounce();
    },
    async _search() {
      if (!this.libraryId) {
        return;
      }
      this.isLoading = true
      //查询所有数据
      let result = (await this.$http.post(this.searchUrl, Object.assign({libraryId: this.libraryId}, this.where, this.extraWhere),
          {signal: this.axiosAbortController.signal})).data;
      console.debug("result is ", result);
      if (Object.hasOwn(result, "total")) {
        this.totalAmount = result.total;
        this.data = result.data
      } else {
        this.totalAmount = result.length;
        this.data = result
      }

      this.$emit("searched", this.data)
      this.isLoading = false;

    },
    async getQueryMeta() {
      if (!this.libraryId) {
        return;
      }
      let result = await this.$http.post("/library/queryMeta", {
        type: this.type,
        libraryId: this.libraryId
      }, {signal: this.axiosAbortController.signal})
      console.debug("queryMeta", result)
      this.orderList = result.data.orderList
      this.propertyMeta = Object.assign(this.propertyMeta, result.data.propertyQuery)
      this.initQueryProperty1();
      //初始化查询条件
      this.handleSortCommand(this.getDefaultQuery().sort)
    },
    setDefaultQuery(obj) {
      let data = Object.assign({}, this.getDefaultQuery(), obj)
      localStorage.setItem(`complex.query.default.${this.libraryId}.${this.type}`, JSON.stringify(data))
    },
    getDefaultQuery() {
      let defaultQuery = localStorage.getItem(`complex.query.default.${this.libraryId}.${this.type}`);
      return Object.assign({}, {
        sort: "createTime"
      }, defaultQuery ? JSON.parse(defaultQuery) : {})
    },
  }
}
</script>

<style lang="scss" scoped>

</style>
