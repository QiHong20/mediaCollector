<template>
  <div class="cartoon-detail-box">

    <el-row>
      <el-col :span="6" style="padding: 10px">
        <el-image :src="cartoonDetail.coverUrl">
          <div slot="placeholder" class="image-slot">
            加载中<span class="dot">...</span>
          </div>
          <div slot="error" class="image-slot">
            <i class="el-icon-picture-outline"></i>
          </div>
        </el-image>
      </el-col>
      <el-col :span="18" style="padding: 10px">
        <div>{{ cartoonDetail.title }}</div>
      </el-col>
    </el-row>

  </div>
</template>

<script>

export default {
  name: 'cartoon-detail',
  components: {},
  props: {},
  data() {
    return {
      cartoonId: null,
      cartoonDetail: {
        pageList: []
      },
      pageList: [],
      viewerDialog: false,
      viewerUuid: null
    }
  },
  computed: {
  },
  created() {
    console.debug(this.$route);
    if (this.$route.query.matchId) {
      this.matchId = this.$route.query.matchId
    }
    if (this.$route.query.scraperType) {
      this.scraperType = parseInt(this.$route.query.scraperType)
    }
  },
  watch: {
    libraryId() {
      this.init()
    },
    $route() {
      this.cartoonId = this.$route.query.cartoonId ? parseInt(this.$route.query.cartoonId) : null;
      this.init()
    },

  },

  mounted() {
    this.init()
  },
  methods: {
    deleteItem(index) {
      this.cartoonDetail.pageList.splice(index, 1);
    },
    showCartoon(cartoonPage) {
      this.pageList = this.cartoonDetail.pageList;
      this.viewerUuid = cartoonPage.uuid;
      this.viewerDialog = true
    },
    showChildCartoon(cartoon) {
      this.$http.post('/cartoon/info/' + cartoon.id, {}).then(res => {
        console.debug(res);
        this.pageList = this.sort(res.data.pageList, 2);
        this.viewerDialog = true
      })

    },
    /**
     * 1 字典序
     * 2 通过正则获取猜测
     * @param list 列表
     * @param type
     */
    sort(list, type) {

      let target = list.sort((a, b) => {
        if (type === 1) {
          return a.fileName > b.fileName ? 1 : -1;
        } else if (type === 2) {
          //智能排序
          let regExp = /^.*?(\d+)\.(jpg|webp|png|jpeg)/;
          let aString = a.fileName.toLocaleLowerCase();
          aString = aString.replaceAll("\(", "")
          aString = aString.replaceAll("\)", "")
          let aa = regExp.exec(aString)


          let bString = b.fileName.toLocaleLowerCase();
          bString = bString.replaceAll("\(", "")
          bString = bString.replaceAll("\)", "")
          let bb = regExp.exec(bString)
          if (!aa) {
            return -1;
          }
          if (!bb) {
            return 1;
          }
          return parseInt(aa[1]) - parseInt(bb[1])
        }
      })

      console.debug(target.map(v => v.fileName));
      return target;
    },
    showCartoonDetail(cartoon) {
      this.$router.push({
        path: "/main/cartoonDetail",
        query: {
          cartoonId: cartoon.id
        }
      });
    },
    init() {
      this.$http.post('/cartoon/online/info', {
        matchedId: this.matchId,
        scraperType: this.scraperType
      }).then(res => {
        console.debug(res);
        this.cartoonDetail = res.data
      })


    },
  }
}

</script>

<style lang="scss">




</style>
