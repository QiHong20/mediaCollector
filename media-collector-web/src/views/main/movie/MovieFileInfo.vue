<template>
  <el-dialog
      :append-to-body="true"
      :modal-append-to-body="true"
      :visible="visible"
      :title="'文件信息'"
      :width="isSmallScreen?'95%':'70%'"
      @update:visible="updateVisible"
  >
    <div v-loading="!inited" style="height: 400px;overflow-y: auto">
      <el-collapse v-model="activeNames">
        <template v-for="(item,index) in movieFileInfo.filter(v=>(tvSeasonId&&v.type===0)||(tvId&&v.type===0)||(movieId&&v.type===0)||(movieFileId&&(v.type===15||v.type===16)))">
          <el-collapse-item :key="index" :name="index" :title="item.filePath">
            <el-col :span="24">
              <el-descriptions title="视频流" border>

                <el-descriptions-item label="播放时长">{{ item.duration }}</el-descriptions-item>
                <el-descriptions-item label="宽">{{ item.width }}</el-descriptions-item>
                <el-descriptions-item label="高">{{ item.height }}</el-descriptions-item>
                <el-descriptions-item label="文件大小">{{ item.prettyFileSize }}</el-descriptions-item>
                <el-descriptions-item label="编码">{{ item?.videoInfo?.codec }}</el-descriptions-item>
                <el-descriptions-item label="帧率">{{ item?.videoInfo?.frameRate }}</el-descriptions-item>
                <el-descriptions-item label="index">{{ item?.videoInfo?.index }}</el-descriptions-item>
                <el-descriptions-item label="pixFmt">{{ item?.videoInfo?.pixFmt }}</el-descriptions-item>
                <el-descriptions-item label="比特率">{{
                    byteAmountToPretty(item?.videoInfo?.bitRate * 1024)
                  }}
                </el-descriptions-item>
                <el-descriptions-item label="aspect">{{ item?.videoInfo?.aspect }}</el-descriptions-item>
                <el-descriptions-item label="bitsPerRaw">{{ item?.videoInfo?.bitsPerRaw }}</el-descriptions-item>

              </el-descriptions>
            </el-col>
            <el-col :span="24">
              <div v-for="audio in item.audioInfoList" :key="audio.index">
                <el-descriptions title="音频流" border>
                  <el-descriptions-item label="index">{{ audio.index }}</el-descriptions-item>
                  <el-descriptions-item label="比特率">{{ audio.bitRate }}</el-descriptions-item>
                  <el-descriptions-item label="编码">{{ audio.codec }}</el-descriptions-item>
                  <el-descriptions-item label="语言">{{ audio.language }}</el-descriptions-item>
                  <el-descriptions-item label="channels">{{ audio.channels }}</el-descriptions-item>
                </el-descriptions>

              </div>


            </el-col>
            <el-col :span="24">
              <el-descriptions title="metadata" border>
                <el-descriptions-item label="title">{{ item?.videoInfo?.title }}</el-descriptions-item>
                <el-descriptions-item label="artist">{{ item?.videoInfo?.artist }}</el-descriptions-item>
                <el-descriptions-item label="genre">{{ item?.videoInfo?.genre }}</el-descriptions-item>
                <el-descriptions-item label="comment">{{ item?.videoInfo?.comment }}</el-descriptions-item>
              </el-descriptions>

            </el-col>
          </el-collapse-item>
        </template>


      </el-collapse>
    </div>


  </el-dialog>
</template>

<script>

import {byteAmountToPretty} from "@/utils/FunUtils";

export default {
  name: 'MovieMatch',
  components: {},
  props: {

  },
  data() {
    return {
      inited: false,
      activeNames: 0,
      movieFileInfo: []
    }
  },

  watch: {
    visible() {
      if (this.visible) {
        this.init();
      }
    },
  },
  computed: {
    isSmallScreen() {
      return this.$store.state.screen.isSmallScreen;
    },
    // 弹窗是否打开
    visible() {
      return this.$store.state.movieFileInfo.visible
    },
    movieId() {
      return this.$store.state.movieFileInfo.movieId
    },
    tvId() {
      return this.$store.state.movieFileInfo.tvId
    },
    tvSeasonId() {
      return this.$store.state.movieFileInfo.tvSeasonId
    },
    movieFileId() {
      return this.$store.state.movieFileInfo.movieFileId
    },

  },
  created() {
  },
  mounted() {
  },
  methods: {
    byteAmountToPretty,

    async init() {
      //获取句子详情
      this.inited = false

      if (this.movieId) {
        let movieFileInfoResult = await this.$http.post("/movie/file/info/movie/" + this.movieId);
        this.inited = true
        console.debug("========================", movieFileInfoResult)
        this.movieFileInfo = movieFileInfoResult.data;
      } else if (this.tvId) {
        let movieFileInfoResult = await this.$http.post("movie/file/info/tv/" + this.tvId);
        this.inited = true
        console.debug("========================", movieFileInfoResult)
        this.movieFileInfo = movieFileInfoResult.data;
      } else if (this.tvSeasonId) {
        let movieFileInfoResult = await this.$http.post("movie/file/info/tvSeason/" + this.tvSeasonId);
        this.inited = true
        console.debug("========================", movieFileInfoResult)
        this.movieFileInfo = movieFileInfoResult.data;
      } else if (this.movieFileId) {
        let movieFileInfoResult = await this.$http.post("movie/file/info/movie/file/" + this.movieFileId);
        this.inited = true
        console.debug("========================", movieFileInfoResult)
        this.movieFileInfo = movieFileInfoResult.data;
      }


    },
    updateVisible(value) {
      this.$store.dispatch("movieFileInfo/hide")
    },


  }
}
</script>

<style lang="scss" scoped>

.info-key, .info-value {
}

.matched-movie-item {
  cursor: pointer;

  &:hover {
    background-color: #cecece;
  }
}

</style>
