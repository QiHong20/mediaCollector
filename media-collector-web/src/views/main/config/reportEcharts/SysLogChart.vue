<template>
  <div v-loading="!sysLogList" class="log-box">
    <div v-for="log in sysLogList" :key="log">
      {{ log }}
    </div>
  </div>
</template>

<script>

export default {
  name: 'SysLogChart',
  data() {
    return {
      loading: false,
      chartData: [],
      subscribeObj: null
    }
  },
  watch: {},
  async mounted() {
    console.log("订阅日志消息：")
    this.subscribeObj = await this.$store.dispatch("websocket/subscribe", {topic: "/topic/log"})
    console.log("this.subscribeObj", this.subscribeObj)
  },
  destroyed() {
    // this.$store.dispatch("websocket/unsubscribe", "/topic/log")
    this.subscribeObj?.unsubscribe()
    this.$store.dispatch("systemLog/clear")

  },
  async created() {
    this.loading = true;
    // await this.initLog(true)
    this.loading = false;
    // this.refreshInterval = setInterval(() => {
    //   this.initLog(false)
    // }, 5000);
  },


  methods: {
    // async initLog(needLog) {
    //   let res = await this.$http.post('/monitor/log', {needLog})
    //   if (needLog) {
    //     console.debug(res);
    //   }
    // },

  },
  computed: {
    sysLogList() {
      return this.$store.state.systemLog.sysLogList
    },
  },
}
</script>

<style lang="scss" scoped>
.log-box {
  box-sizing: border-box;
  padding-bottom: 50px;
  color: #b6b6b6;
  height: 100%;
  overflow-y: auto;
}
</style>
