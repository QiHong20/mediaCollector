<template>
  <el-dialog
      :append-to-body="true"
      :modal-append-to-body="true"
      :close-on-click-modal="false"
      :visible="visible"
      :title="'修复匹配'"
      :width="isSmallScreen?'100%':'70%'"
      @update:visible="updateVisible"
  >

    <!--    <span slot="title" class="title">-->
    <!--      123-->
    <!--    </span>-->
    <!--    <div v-loading="infoLoading">-->

    <!--    </div>-->
    <div v-loading="!inited" style="height: 60vh;overflow-y: auto">
      <el-link @click="showSearchOption=!showSearchOption" type="primary">搜索选项</el-link>


      <div>
        <div v-if="showSearchOption" class="search-box">
          <el-form :model="form" :rules="rules" ref="form">
            <el-col :xs="24" :sm="16" :md="16" :lg="16" :xl="16" style="padding: 10px">
              <el-form-item label="标题">
                <el-input type="textarea" autosize v-model="form.title" autocomplete="off"
                          style="width: 100%"></el-input>
              </el-form-item>
            </el-col>
            <el-col :xs="24" :sm="8" :md="8" :lg="8" :xl="8" style="padding: 10px">
              <el-col :span="24" style="padding: 10px">
                <el-form-item label="来源">
                  <el-select v-model="form.scraperType" placeholder="请选择" style="width: 100%">
                    <el-option
                        v-for="item in scraperTypeOptionList"
                        :key="item.name"
                        :label="item.name"
                        :value="item.type">
                    </el-option>
                  </el-select>

                </el-form-item>
              </el-col>

              <el-col :span="24" style="padding: 10px">
                <el-form-item>
                  <el-button type="primary" @click="search" :loading="searchLoading">搜索</el-button>
                </el-form-item>
              </el-col>
            </el-col>

          </el-form>

        </div>

        <div>
          <el-row v-for="item in searchCartoonList" :key="item.matchId" class="matched-cartoon-item"
                  @click.native="bind(item)">

            <el-col :span="18">
              <div> {{ item.title }}</div>
              <div> {{ item.desc }}</div>
            </el-col>

            <el-col :span="6">
              <cover-image :src="item.coverUrl"></cover-image>
            </el-col>
          </el-row>

        </div>
      </div>
    </div>

    <!--    <span slot="footer" class="dialog-footer">-->
    <!--    <el-button @click="updateVisible(false)">取 消</el-button>-->
    <!--    <el-button type="primary" :disabled="type===2" @click="search">搜索</el-button>-->
    <!--  </span>-->
  </el-dialog>
</template>

<script>
import CoverImage from "../component/CoverImage";

export default {
  name: 'CartoonMatch',
  components: {CoverImage},
  props: {
    // 弹窗是否打开
    visible: Boolean,
    // 修改回显的数据
    cartoon: Object,
  },
  data() {
    return {
      inited: false,
      showSearchOption: true,
      searchLoading: false,
      form: {
        title: null,
        scraperType: null
      },
      rules: {
        pass: [
          {required: true, message: '请输入活动名称', trigger: 'blur'},
        ],
      },
      scraperTypeOptionList: [],
      searchCartoonList: []

    }
  },
  computed: {
    isSmallScreen() {
      return this.$store.state.screen.isSmallScreen;
    },
  },
  watch: {
    visible() {
      if (this.visible) {
        if (!this.inited) {
          this.init();
        }
      }
    },
  },
  created() {
  },
  mounted() {
  },
  methods: {
    search() {
      if (this.type === 1) {
        this.type = 2;
      }
      this.searchData();
    },
    async searchData() {
      this.searchLoading = true
      this.$http
          .post("/cartoon/online/search", {
            title: this.form.title, scraperType: this.form.scraperType
          })
          .then(result => {
            this.searchCartoonList = result.data.data
            this.showSearchOption = false
          })
          .finally(() => {
            this.searchLoading = false
          })


    },
    async bind(item) {
      console.debug(item)
      this.inited = false;
      await this.$http.post("/cartoon/online/bind", {
        "id": this.cartoon.id, "matchedId": item.matchId,
        "scraperType": this.form.scraperType
      })
      this.inited = true
      this.updateVisible(false)
    },
    async init() {
      //获取句子详情
      this.inited = false
      let scraperTypeList = await this.$http.get("/cartoon/online/scraperList");
      this.scraperTypeOptionList = scraperTypeList.data
      console.debug(this.cartoon);
      this.form.title = this.cartoon.title;
      if (!this.form.scraperType) {
        this.form.scraperType = this.cartoon.scraperType ? this.cartoon.scraperType : this.scraperTypeOptionList[this.scraperTypeOptionList.length - 1]?.type;
      }

      // this.searchData()
      this.inited = true

    },
    updateVisible(value) {
      this.$emit("update:visible", value);
    },


  }
}
</script>

<style lang="scss" scoped>
.play-audio-icon {
  font-size: 22px;
}

.matched-cartoon-item {
  cursor: pointer;

  &:hover {
    background-color: #cecece;
  }
}

.search-box {
  position: absolute;
  z-index: 999999;
  right: 0;
  left: 0;
  padding: 5px;
  //background: #ffffffbd;
}

</style>
