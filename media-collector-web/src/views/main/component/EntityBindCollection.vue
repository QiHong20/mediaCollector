<template>
  <el-dialog
      :append-to-body="true"
      :modal-append-to-body="true"
      :visible="visible"
      :title="'添加到收藏集'"
      :width="isSmallScreen?'95%':'400px'"
      @update:visible="updateVisible"
  >
    <div v-loading="!inited||loading" class="bind-collection-container" style="">
      <div class="filter-collection" style="flex-grow: 0">
        <el-input placeholder="搜索收藏集" v-model="filterName" style="width: 100%">
        </el-input>
      </div>
      <div class="collection-box" style="">
        <div v-for="item in collectionList.filter(v=>v.name.indexOf(filterName)>=0)" class="collection-bind-item"
             @click="bind(item.id)">
          <div class="collection-header">
            <cover-image
                :src="`/api/resource/collection/${item.id}/poster/byte?width=240${item.posterVersion!==1?'&version='+item.posterVersion:''}`"
                :height-rate="100"
                :show-border="true"
                style="width: 40px"
                :border-radius="'5px'"
                :text-placeholder-font-size="13"
                :text-placeholder="item.name[0]"
            >

            </cover-image>
          </div>
          <div class="collection-name"> {{ item.name }}</div>


        </div>

      </div>
      <span slot="footer" class="dialog-footer" style="flex-grow: 0">
        <el-input placeholder="请输入内容" v-model="newCollection" style="width: 100%">
      <el-button slot="append" icon="el-icon-search" @click="createAndBind" :loading="creating">创建</el-button>
        </el-input>
    </span>
    </div>
  </el-dialog>
</template>

<script>

import CoverImage from "@/views/main/component/CoverImage.vue";

export default {
  name: 'EntityBindCollection',
  components: {CoverImage},
  props: {},
  data() {
    return {
      inited: false,
      loading: false,
      saveLoading: false,
      newCollection: '',
      filterName: '',
      creating: false,
      collectionList: [],

    };
  },
  computed: {
    // 弹窗是否打开
    visible() {
      return this.$store.state.entityBindCollection.visible
    },
    entityIdList() {
      return this.$store.state.entityBindCollection.entityIdList
    },
    libraryId() {
      return this.$store.state.entityBindCollection.libraryId
    },
    isSmallScreen() {
      return this.$store.state.screen.isSmallScreen;
    },
  },
  watch: {
    visible() {
      if (this.visible) {
        this.init();
      }
    },
  },
  created() {
  },
  mounted() {
  },
  methods: {

    async bind(itemId) {
      this.loading = true;
      try {
        await this.$http.post("/collection/bindCollection", {
          entityIdList: this.entityIdList,
          collectionId: itemId,
        });
        this.updateVisible(false);
      } finally {
        this.loading = false;
      }
    },
    async createAndBind() {
      try {
        this.creating = true;
        let collectionId = (await this.$http.post("/collection/add", {
          libraryId: this.libraryId,
          name: this.newCollection,
        })).data;
        await this.bind(collectionId);
      } finally {
        this.creating = false;

      }
    },
    async init() {

      this.inited = false
      let data = (await this.$http.post(`/collection/list`, {libraryId: this.libraryId, pageSize: 999999})).data.data;
      this.collectionList.splice(0, 999);
      data.forEach(v => this.collectionList.push(v));
      this.inited = true
    },
    updateVisible(value) {
      this.$store.dispatch("entityBindCollection/hide")
    },


  }
}
</script>

<style lang="scss">


</style>
