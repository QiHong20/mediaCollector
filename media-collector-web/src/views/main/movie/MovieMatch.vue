<template>
  <el-dialog
      :append-to-body="true"
      :modal-append-to-body="true"
      :visible="visible"
      :close-on-click-modal="false"
      custom-class="movie-match"
      :width="isSmallScreen?'95%':'70%'"
      @update:visible="updateVisible"
  >

    <!--    <span slot="title" class="title">-->
    <!--      123-->
    <!--    </span>-->
    <!--    <div v-loading="infoLoading">-->

    <!--    </div>-->
    <span slot="title">
      <div class="title">{{ `修复匹配 (${title})` }}</div>
      <div class="title-file-path" v-for="item in movieData.movieFiles.filter(v=>v.type===0)" :key="item.id">
        {{ item.filePath }}
      </div>

  </span>
    <div v-loading="!inited">
      <el-link @click="searchOptionClick" type="primary">搜索选项</el-link>


      <div style="height: 400px;overflow-y: scroll">
        <div v-show="type===1">
          <el-form :model="form" :rules="rules" ref="form">
            <el-col :xs="24" :sm="16" :md="16" :lg="16" :xl="16" style="padding: 10px">
              <el-form-item label="标题">
                <el-input type="textarea" autosize v-model="form.title" autocomplete="off"
                          style="width: 100%"></el-input>
              </el-form-item>
            </el-col>
            <el-col :xs="24" :sm="16" :md="16" :lg="16" :xl="16" style="padding: 10px">
              <el-form-item label="来源">
                <el-select v-model="form.scraperType" placeholder="请选择">
                  <el-option
                      v-for="item in scraperTypeOptionList"
                      :key="item.name"
                      :label="item.name"
                      :value="item.type">
                  </el-option>
                </el-select>
              </el-form-item>
            </el-col>
          </el-form>

        </div>

        <div v-show="type===2">
          <el-row v-for="item in searchMovieList" :key="item.matchId+item.url" class="matched-movie-item"
                  @click.native="bind(item)">

            <el-col :span="20">
              <div> {{ item.title }}</div>
              <div> {{ item.overview }}</div>
            </el-col>

            <el-col :span="4">
              <div v-if="item.year">{{ item.year }}</div>
              <cover-image :src="item.posterUrl"></cover-image>
            </el-col>
          </el-row>

        </div>
      </div>
    </div>

    <span slot="footer" class="dialog-footer">
    <el-button @click="updateVisible(false)">取 消</el-button>
    <el-button type="primary" :disabled="type===2" @click="search">搜索</el-button>
  </span>
  </el-dialog>
</template>

<script>
import CoverImage from "../component/CoverImage"

export default {
  name: 'MovieMatch',
  components: {CoverImage},
  props: {},
  data() {
    return {
      inited: false,
      type: 2,
      form: {
        title: null,
        scraperType: null
      },
      rules: {
        pass: [
          {required: true, message: '请输入活动名称', trigger: 'blur'},
        ],
      },
      movieData: {id: -1, movieFiles: []},
      scraperTypeOptionList: [],

    }
  },

  watch: {
    async visible(newV, oldV) {
      console.log(this.visible, newV, oldV)
      if (this.visible) {
        console.debug(this.list)
        if (!this.inited) {
          await this.init();
        }
        if (!this.movieData || this.movieData.id !== this.movieId) {
          this.initMovieInfo();
        }
      }
    },
  },
  computed: {
    isSmallScreen() {
      return this.$store.state.screen.isSmallScreen;
    },
    // 弹窗是否打开
    visible() {
      return this.$store.state.movieMatch.visible
    },
    title() {
      return this.$store.state.movieMatch.title
    },
    scraperType() {
      return this.$store.state.movieMatch.scraperType
    },
    movieId() {
      return this.$store.state.movieMatch.movieId
    },
    searchMovieList() {
      return this.$store.state.movieMatch.resultList
    },

  },
  created() {
  },
  mounted() {

  },
  methods: {
    searchOptionClick() {
      if (this.type === 1) {
        this.type = 2;
      } else {
        this.type = 1;
      }
    },
    search() {
      if (this.type === 1) {
        this.type = 2;
      }
      this.searchData();
    },
    initMovieInfo() {
      console.log(this.movieId);
      this.$http.post('/movie/info/' + this.movieId, {needInfo: true}).then(res => {
        this.movieData = res.data
      })
      console.debug(this.movie);
      this.form.title = this.title;
      this.form.scraperType = this.scraperType ? this.scraperType : this.scraperTypeOptionList[0].type
    },
    async searchData() {
      let result = await this.$http.post("/movie/match/search", {
        title: this.form.title, scraperType: this.form.scraperType
      })
      this.$store.commit("movieMatch/replaceResultList", result.data.data)
      console.debug(result);

    },
    async bind(item) {
      console.debug(item)
      this.inited = false;
      let data = {
        id: this.movieId,
        matchId: item.matchId,
        scraperType: this.form.scraperType
      }
      data.attach = JSON.stringify(item)
      //绑定
      await this.$http.post("/movie/match/bind", data);
      this.$store.dispatch("movieMatch/hide")

      this.inited = true;

    },
    async init() {
      //获取句子详情
      this.inited = false
      let scraperTypeList = await this.$http.get("/movie/match/scraperList");
      this.scraperTypeOptionList = scraperTypeList.data

      this.inited = true

    },
    updateVisible(value) {
      this.$store.dispatch("movieMatch/hide");
    },


  }
}
</script>

<style lang="scss" scoped>
@import '@/styles/Var.scss';

.play-audio-icon {
  font-size: 22px;
}

.matched-movie-item {
  cursor: pointer;

  &:hover {
    background-color: #cecece;
    color: #000;
  }
}

.movie-match {
  .title {
    font-size: 14pt;
    color: $labelColor;
  }

  .title-file-path {
    font-size: 8pt;
    color: #c4c4c4;
  }
}

</style>
