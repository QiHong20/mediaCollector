<template>

  <div v-loading="!inited" style="height: 305px;box-sizing: border-box;overflow-y:auto;padding: 5px">
    <el-upload
        class="upload-file"
        drag
        multiple
        action="''"
        :http-request="fileUploadRequest">
      <i class="el-icon-upload"></i>
      <div class="el-upload__text">将文件拖到此处，或<em>点击上传</em></div>
    </el-upload>
  </div>
</template>

<script>

import generateHandle from "@/utils/ImagePaint";

export default {
  name: 'LibraryFileTab',
  components: {},
  props: {
    libraryId: Number,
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
    this.inited=true
  },
  computed: {
    isSmallScreen() {
      return this.$store.state.screen.isSmallScreen;
    },
  },
  methods: {
    fileUploadRequest(option) {
      let param = new FormData()
      param.append('file', option.file)
      param.append('fileName', option.file.name)
      param.append('libraryId', this.libraryId)
      // param.append("需要接受的数据名", "数据"); // 添加form表单中其他数据
      this.$http
          .post("library/file/upload", param, {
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
            console.debug("上传成功",res)
            option.onSuccess();
          })
          .catch((error) => {
            console.debug("error is", error)
            this.$message.error(error)
            option.onError();
          })
          .finally(() => {
            //TODO 关闭loading
          });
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
    height: auto;
  }
}

.upload-file {
  height: 75px;
}
</style>
