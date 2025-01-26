<template>
  <div class="main-box">
    <div class="config-box entity-box" :class="{'is-small-screen':isSmallScreen}">
      <el-button @click="add" type="success">添加库</el-button>
      <el-row>
        <el-col :span="12">
          <span class="text">名称</span>
        </el-col>

        <el-col :span="8">
          <span class="text">类型</span>
        </el-col>
        <el-col :span="4"><span class="text">操作</span></el-col>
      </el-row>
      <el-divider></el-divider>
      <template v-for="library in libraryList">
        <el-row :key="library.id">
          <el-col :span="12">
            <span class="text">{{ library.name }}</span>
            <span style="font-size: 6pt;color: #b7b7b7"> （占用空间：{{ byteAmountToPretty(library.totalSize) }}）</span>
          </el-col>
          <el-col :span="8">
            <span class="text">{{ library.typeName }}</span>
          </el-col>
          <el-col :span="4">
            <el-button @click="edit(library)">修改</el-button>
          </el-col>
        </el-row>
        <el-divider :key="library.id"></el-divider>

      </template>
      <library-edit :visible.sync="editDialog" :library-id="currentLibraryId" @done="init"></library-edit>
    </div>
  </div>
</template>

<script>
import {awaitTime, byteAmountToPretty} from "@/utils/FunUtils";
import LibraryEdit from '@/views/main/library/LibraryEdit'

export default {
  name: 'LibraryConfig',
  components: {LibraryEdit},
  props: {},
  watch: {},
  data() {
    return {
      libraryList: [],
      libraryId: null,
      currentLibraryId: null,
      editDialog: false,

    }
  },
  created() {
  },
  async mounted() {
    while (true) {
      if (!this.$store.state.user.token) {
        await awaitTime(1000);
      } else {
        this.init();
        break;
      }
    }

  },
  computed: {
    isSmallScreen() {
      return this.$store.state.screen.isSmallScreen
    },
  },
  methods: {
    add() {
      this.currentLibraryId = null;
      this.editDialog = true;
    },
    edit(library) {
      this.currentLibraryId = library.id;
      this.editDialog = true;
    },
    byteAmountToPretty,
    async init() {
      this.initInfo();
    },
    async initInfo() {
      let res = await this.$http.get("/library/list");
      console.debug(res);
      this.libraryList.splice(0, 999);
      this.libraryList = this.libraryList.concat(res.data);
    },
  }
}

</script>

<style lang="scss" scoped>


</style>
