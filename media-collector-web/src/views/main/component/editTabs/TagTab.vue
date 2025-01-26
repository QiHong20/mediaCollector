<template>

  <div v-loading="!inited">
    <property-editor v-if="showGenre" @change="updateTagInfo" property-name="类型" property-key="name" property-url="/library/genre/list" :value.sync="tagData.genres"></property-editor>
    <property-editor v-if="showAuthor" @change="updateTagInfo" property-name="作者" property-key="name" property-url="/cartoon/author/list" :value.sync="tagData.authors"></property-editor>
<!--    <property-editor v-if="showProducer" @change="updateTagInfo" property-name="制作人" property-key="name" property-url="/library/producer/list" :value.sync="tagData.producers"></property-editor>-->
    <property-editor v-if="showStudio" @change="updateTagInfo" property-name="制片公司" property-key="studio" property-url="/movie/studio/list" :value.sync="tagData.studios"></property-editor>
    <property-editor v-if="showCartoonTag" @change="updateTagInfo" property-name="标签" property-key="name" property-url="/cartoon/tag/list" :value.sync="tagData.tags"></property-editor>
    <property-editor v-if="showMovieTag" @change="updateTagInfo" property-name="标签" property-key="tag" property-url="/library/tag/list" :value.sync="tagData.tags"></property-editor>
    <property-editor v-if="showTvTag" @change="updateTagInfo" property-name="标签" property-key="tag" property-url="/library/tag/list" :value.sync="tagData.tags"></property-editor>
    <property-editor v-if="showCollection" @change="updateTagInfo" :query-extra-property="{libraryId}" property-name="收藏集" property-key="name" property-url="/collection/list" :value.sync="tagData.collections"></property-editor>
  </div>
</template>

<script>

import PropertyEditor from "@/views/main/component/editTabs/PropertyEditor";

export default {
  name: 'TagTab',
  components: {PropertyEditor},
  props: {
    value: Object,
    showAuthor: {
      type: Boolean,
      default: false
    },
    showGenre: {
      type: Boolean,
      default: false
    },
    showMovieTag: {
      type: Boolean,
      default: false
    },
    showTvTag: {
      type: Boolean,
      default: false
    },
    showStudio: {
      type: Boolean,
      default: false
    },
    showProducer: {
      type: Boolean,
      default: false
    },
    showCartoonTag: {
      type: Boolean,
      default: false
    },
    showCollection: {
      type: Boolean,
      default: false
    },
  },
  data() {
    return {
      inited: false,
      tagData: Object.assign({
        collections: [],
        tags: [],
        studios: [],
        producers: [],
        authors: [],
        genres: []
      }, this.value),
      saveLoading: false,
    };
  },

  computed: {
    libraryId() {
      if (this.$store.state.app.currentLibrary) {
        return this.$store.state.app.currentLibrary.id;
      }
      return null;
    },
  },
  watch: {},
  created() {
  },
  mounted() {
    this.init();
  },
  methods: {
    updateTagInfo() {
      console.debug("updateTagInfo ======================================",this.tagData)
      this.$emit("update:value", this.tagData);
    },
    init() {
      this.inited = false
      this.inited = true;
    },
    updateVisible(value) {
      this.$emit("update:visible", value);
    },
  }
}
</script>

<style lang="scss" scoped>

</style>
