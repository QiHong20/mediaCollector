<template>

  <div v-loading="!inited" style="box-sizing: border-box;overflow-y:auto;padding: 5px">
    <el-upload
        class="upload-file"
        drag
        multiple
        action="''"
        :http-request="fileUploadRequest">
      <i class="el-icon-upload"></i>
      <div class="el-upload__text">将文件拖到此处，或<em>点击上传</em></div>
    </el-upload>
    <div style="height: 305px;overflow-y: auto;margin-top: 5px;padding: 2px">
      <div style="font-size: 15pt;display: flex;">
        <span>文件</span>
        <span style="flex-grow: 1;text-align: right">  <i class="el-icon-s-order" @click.stop="showType=1"></i><i class="el-icon-s-grid" @click.stop="showType=2"></i></span>
      </div>

      <el-row :gutter="5">
        <el-col v-for="item in movieFileList.filter(v=>v.fileName&&isBelong(v))" :key="item.id" :xs="showType===1?24:isSmallScreen?12:8" :sm="showType===1?24:4" :md="showType===1?24:4" :lg="showType===1?24:3" :xl="showType===1?24:2">
          <movie-file-item :movie-file="item" :cover-image-paint-handle-fun="paintFunHandle" :movie-id="movieId" :tv-id="tvId" :tv-season-id="tvSeasonId" :tv-episode-id="tvEpisodeId" :show-type="showType" @changeType="initFile" @unbind="initFile"></movie-file-item>
        </el-col>
      </el-row>
      <div style="font-size: 15pt;padding-top: 20px" v-show="movieFileList.filter(v=>v.fileName&&isNotBelong(v)).length>0">
        未绑定文件
      </div>
      <el-row :gutter="5">
        <el-col v-for="item in movieFileList.filter(v=>v.fileName&&isNotBelong(v))" :key="item.id" :xs="showType===1?24:isSmallScreen?12:8" :sm="showType===1?24:4" :md="showType===1?24:4" :lg="showType===1?24:3" :xl="showType===1?24:2">
          <movie-file-item :movie-file="item" :cover-image-paint-handle-fun="paintFunHandle" :movie-id="movieId" :tv-id="tvId" :tv-season-id="tvSeasonId" :tv-episode-id="tvEpisodeId" :show-type="showType" @changeType="initFile" @binded="initFile"></movie-file-item>
        </el-col>
      </el-row>
      <div style="font-size: 15pt;padding-top: 20px" v-show="movieFileList.filter(v=>v.fileName&&!isBelong(v)&&!isNotBelong(v)).length>0">
        其他文件
      </div>
      <el-row :gutter="5">
        <el-col v-for="item in movieFileList.filter(v=>v.fileName&&!isBelong(v)&&!isNotBelong(v))" :key="item.id" :xs="showType===1?24:isSmallScreen?12:8" :sm="showType===1?24:4" :md="showType===1?24:4" :lg="showType===1?24:3" :xl="showType===1?24:2">
          <movie-file-item :movie-file="item" :cover-image-paint-handle-fun="paintFunHandle" :movie-id="movieId" :tv-id="tvId" :tv-season-id="tvSeasonId" :tv-episode-id="tvEpisodeId" :show-type="showType" @changeType="initFile" @binded="initFile"></movie-file-item>
        </el-col>
      </el-row>
    </div>

  </div>
</template>

<script>

import {graceReplaceList} from "@/utils/FunUtils";
import MovieFileItem from "@/views/main/movie/MovieFileItem"
import generateHandle from "@/utils/ImagePaint";

export default {
  name: 'MovieEditFileTab',
  components: {MovieFileItem},
  props: {
    movieId: Number,
    tvId: Number,
    tvSeasonId: Number,
    tvEpisodeId: Number,
  },
  data() {
    return {
      inited: false,
      movieFileList: [],
      showType: 1,
      paintFunHandle: generateHandle(3, this.isDestroyed),
    };
  },

  watch: {},
  created() {
  },
  mounted() {
    this.initFile()
  },
  computed: {
    isSmallScreen() {
      return this.$store.state.screen.isSmallScreen;
    },
  },
  methods: {
    isBelong(v) {
      if (this.movieId) {
        return this.movieId === v.movieId;
      }

      if (this.tvEpisodeId) {
        return this.tvEpisodeId === v.tvEpisodeId;
      }
      if (this.tvSeasonId) {
        return this.tvSeasonId === v.tvSeasonId;
      }
      if (this.tvId) {
        return this.tvId === v.tvId;
      }
      return false;

    },
    isNotBelong(v) {
      if (this.tvEpisodeId) {
        return !v.tvEpisodeId
      }
      if (this.tvId) {
        return !v.tvId
      }
      if (this.tvSeasonId) {
        return !v.tvSeasonId
      }
      if (this.movieId) {
        return !v.movieId
      }
    },
    fileUploadRequest(option) {
      let param = new FormData()
      param.append('file', option.file)
      param.append('fileName', option.file.name)
      param.append('movieId', this.movieId)
      param.append('tvId', this.tvId)
      param.append('tvSeasonId', this.tvSeasonId)
      param.append('tvEpisodeId', this.tvEpisodeId)
      // param.append("需要接受的数据名", "数据"); // 添加form表单中其他数据
      this.$http.post("movie/file/upload",
          param, {
            headers: {'Content-Type': 'multipart/form-data'},
            onUploadProgress: function (progressEvent) { //原生获取上传进度的事件
              console.debug(progressEvent);
              if (progressEvent.lengthComputable) {
                //属性lengthComputable主要表明总共需要完成的工作量和已经完成的工作是否可以被测量
                //如果lengthComputable为false，就获取不到progressEvent.total和progressEvent.loaded
                progressEvent.percent = progressEvent.loaded / progressEvent.total * 100;
                option.onProgress(progressEvent)
              }
            }
          })
          .then((res) => {
            console.debug(res)
            option.onSuccess();
            this.initFile();
          })
          .catch(() => {
            option.onError();
          })
          .finally(() => {
            //TODO 关闭loading
          });
    },

    async initFile() {
      this.inited = false
      let movieFileListRes
      if (this.movieId) {
        movieFileListRes = await this.$http.post(`/movie/file/directory/movie/${this.movieId}`);
      } else if (this.tvId) {
        movieFileListRes = await this.$http.post(`/movie/file/tv/${this.tvId}`);
      } else if (this.tvEpisodeId) {
        movieFileListRes = await this.$http.post(`/movie/file/directory/tvEpisode/${this.tvEpisodeId}`);
      } else {
        return;
      }


      graceReplaceList(this.movieFileList, movieFileListRes.data, true);
      this.inited = true
    },
  }
}
</script>

<style lang="scss">
.type-name {

}

.file-box {
  display: flex;
  flex-wrap: wrap;
  flex-direction: row;

  .file-title {
    flex: 1;
  }
}

.upload-file {
  height: 75px;
}
</style>
