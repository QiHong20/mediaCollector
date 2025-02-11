<template>

  <div v-loading="!inited" style="height: 400px;box-sizing: border-box;overflow-y:auto;padding: 5px;display: flex;flex-direction: column">
    <div style="flex-grow: 0;margin-bottom: 10px">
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
    <div ref="actorImages" style="flex-grow: 1;overflow: hidden">
      <custom-virtual-scroller
          class="scroller"
          :items="actorImagesList"
          remark="头像结果"
          :grid-mode="true"
          :remark-line-amount="0"
          :poster-rate="150"
          :viewRef="$refs.actorImages"
          :size-property="SizeEnum.actorImagesLine"
          item-key="id"
      >
        <template #mask="{status:{item,imgWidth,active}}">
          <cover-image
              v-if="active&&item.id"
              :src="`/api/resource/actorImage/${item.id}/thumb/byte?width=${imgWidth}`"
              :lazy="true"
              :delay-init="500"
              :border-color="'#ff6200'"
              :show-border="!!item.selected"
              :text-placeholder-font-size="40"
              @contextmenu.native.prevent="imageContextMenu(item)"
              :paint-fun-handle="paintFunHandle">
          </cover-image>
        </template>
      </custom-virtual-scroller>
    </div>
  </div>
</template>

<script>

import generateHandle from "@/utils/ImagePaint";
import CustomVirtualScroller from "@/views/main/component/CustomVirtualScroller.vue";
import SearchItem from "@/views/main/component/SearchItem.vue";
import {SizeEnum} from "@/utils/RenderUtils";
import CoverImage from "@/views/main/component/CoverImage.vue";

export default {
  name: 'ActorImagesTab',
  components: {CoverImage, SearchItem, CustomVirtualScroller},
  props: {
    actorId: Number,
  },
  data() {
    return {
      inited: false,
      actorImagesList: [],
      showType: 1,
      paintFunHandle: generateHandle(3, this.isDestroyed),
    };
  },

  watch: {},
  created() {
  },
  beforeDestroy() {
    console.debug("卸载监听")
    this.$pageEvent.$off("refreshInfo", this.refreshEventFun);
  },
  mounted() {
    this.$pageEvent.$on("refreshInfo", this.refreshEventFun)
    this.init();
  },
  computed: {
    SizeEnum() {
      return SizeEnum
    },
    isSmallScreen() {
      return this.$store.state.screen.isSmallScreen;
    },
  },
  methods: {
    imageContextMenu(item) {
      this.$contextmenu({
        event, // 鼠标事件信息
        customClass: "context-menu-container", // 自定义菜单 class
        zIndex: 3008, // 菜单样式 z-index
        minWidth: 20, // 主菜单最小宽度
        items: [
          {
            label: "设为头像",
            divided: false,
            onClick: () => {
              this.$http.post("/actor/headImage/update", {id: this.actorId, imageId: item.id});
            }
          },
          {
            label: "删除",
            divided: false,
            onClick: () => {

              this.$confirm('是否确认删除该, 是否继续?', '提示', {
                confirmButtonText: '确定',
                cancelButtonText: '取消',
                type: 'warning'
              }).then(() => {
                this.$http.post("/actor/headImage/delete/" + this.item.id);
              }).catch(() => {

              });
            }
          },
        ]
      });
      return false;
    },
    refreshEventFun(item) {
      if (item.subEvent !== 'actorImages') {
        return;
      }
      if (item.payload !== this.actorId) {
        return;
      }
      console.debug("refreshInfo On ", item);
      this.init();
    },
    async init() {
      //获取头像
      let res = await this.$http.post(`/actor/images/${this.actorId}`)
      this.actorImagesList = res.data;
      this.inited = true
    },
    fileUploadRequest(option) {
      let param = new FormData()
      param.append('file', option.file)
      param.append('fileName', option.file.name)
      param.append('actorId', this.actorId)
      // param.append("需要接受的数据名", "数据"); // 添加form表单中其他数据
      this.$http
          .post("actor/headImg/upload", param, {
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
            console.debug("上传成功", res)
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
