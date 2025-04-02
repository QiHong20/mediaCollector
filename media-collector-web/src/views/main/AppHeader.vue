<template>
  <div :class="{'is-small-screen':isSmallScreen}" class="application-header">
    <div style="display: flex;">
      <el-button size="medium" type="text" icon="el-icon-s-fold" @click="drawerToggle"
                 style="font-size: 18pt">
      </el-button>
      <app-search></app-search>

    </div>

    <div style="display: flex;" class="right-box">
      <el-popover
          placement="bottom"
          :width="isSmallScreen?'100%':400"
          v-if="!isSmallScreen&&taskAmount>0"
          trigger="click">
        <template v-if="taskAmount>0">
          <div v-for="taskGroup in taskGroupList" :key="taskGroup.taskGroupName" class="task-box">
            <template v-if="taskGroup.taskList.length>0">
              {{ taskGroup.taskGroupName }}
              <div v-for="(task) in taskGroup.taskList" :key="task.name">
                <template v-if="task.progressDetail">
                  {{ task.taskName }}:{{ task.progressDetail }}
                </template>
                <template v-else>
                  {{ task.taskName }}
                </template>
                <el-progress :percentage="task.progress*100" :format="formatProgress"></el-progress>
              </div>
            </template>
          </div>
        </template>
        <el-button icon="el-icon-loading"
                   slot="reference"
                   style="background: #33333300;border: none;color: red;padding-left: 2px;padding-right: 2px"
                   circle></el-button>
      </el-popover>
      <template v-if="messageList.length>0">
        <el-dropdown trigger="click" @command="handleMessageCommand" class="user-dropdown" placement="bottom-start">
      <span class="el-dropdown-link">
        <i class="el-icon-bell"></i>
      </span>
          <el-dropdown-menu slot="dropdown">
            <template v-for="(item,index) in messageList">
              <el-dropdown-item :command="item.messageId" :key="item.messageId">
                <template v-if="item.subEvent==='matchMovie'">
                  <div style="display: flex;">
                    <div @click="handleMessage(item,index)">
                      <div>{{ item.messageTitle }}</div>
                      <div>{{ item.messageRemark }}</div>
                    </div>
                    <el-button @click="removeMatchList(item,index)"> 取消</el-button>
                  </div>
                </template>
              </el-dropdown-item>

            </template>

          </el-dropdown-menu>
        </el-dropdown>
      </template>

      <el-button icon="el-icon-download" style="background: #33333300;border: none;padding-left: 2px;padding-right: 2px "
                 @click.stop="downloadTaskPage"
                 circle></el-button>
      <el-button icon="el-icon-full-screen" style="background: #33333300;border: none;padding-left: 2px;padding-right: 2px "
                 @click.stop="fullScreen"
                 circle></el-button>
      <el-button icon="el-icon-setting" style="background: #33333300;border: none; padding-left: 2px;padding-right: 2px"
                 @click="showConfigPage"
                 circle></el-button>

      <el-dropdown trigger="click" @command="handleUserCommand" class="user-dropdown" placement="bottom-start">
      <span class="el-dropdown-link">
        <cover-image :height-rate="100" :show-border="true" style="width: 40px" border-radius="50%" :text-placeholder-font-size="13" :text-placeholder="usernameFirst"></cover-image>
        <i class="el-icon-arrow-down el-icon--right" v-if="!isSmallScreen"></i>
      </span>
        <el-dropdown-menu slot="dropdown">
          <el-dropdown-item class="user-head-box" command="profile">
            <cover-image :height-rate="100" :text-placeholder-font-size="68" border-radius="50%" :text-placeholder="usernameFirst">
            </cover-image>
          </el-dropdown-item>
          <!--          <el-dropdown-item divided>
                      切换用户
                    </el-dropdown-item>-->
          <el-dropdown-item command="logout">
            登出
          </el-dropdown-item>
        </el-dropdown-menu>
      </el-dropdown>

    </div>

  </div>
</template>

<script>


import CoverImage from "@/views/main/component/CoverImage.vue";
import AppSearch from "@/views/main/AppSearch.vue";
import store from "@/store";

export default {
  name: 'AppHeader',
  components: {AppSearch, CoverImage},
  data() {
    return {
      tab: null,
      matchMovieId: null,
      matchMovieList: [],
      matchMovieTitle: null,
      matchMovieScraperType: null,
    }
  },
  beforeDestroy() {
  },
  mounted() {
  },
  created() {
  },
  watch: {},
  computed: {
    isSmallScreen() {
      return this.$store.state.screen.isSmallScreen;
    },
    innerWidth() {
      return this.$store.state.screen.innerWidth;
    },
    taskGroupList() {
      return this.$store.state.systemTask.taskGroupList
    },
    taskAmount() {
      return this.$store.state.systemTask.taskAmount
    },
    currTaskName() {
      return this.$store.state.systemTask.currTaskName
    },
    currTaskProgress() {
      return this.$store.state.systemTask.currTaskProgress
    },
    messageList() {
      return this.$store.state.message.messageList
    },
    username() {
      return this.$store.state.user.username
    },
    usernameFirst() {
      if (!this.username) {
        return "";
      }
      return this.username[0];
    },
  },
  methods: {
    handleUserCommand(command) {
      console.log(command)
      switch (command) {
        case "profile":
          this.$router.push({
            path: "/main/profile",
          });
          break;
        case "logout":
          store.dispatch("user/setToken", "");
          (this.$http.get('/user/info'))
          break;
      }

    },
    handleMessageCommand(command) {
      console.log(command)
    },
    handleMessage(item, index) {
      console.log(item, index)
      let data = item.payload;
      switch (item.subEvent) {
        case "matchMovie":
          this.$store.dispatch("movieMatch/show", {
            movieId: data.movieId,
            scraperType: data.type,
            title: data.title,
            resultList: data.list,
            messageId: item.messageId,
            needNext: true
          })
          break;
      }
    },
    removeMatchList(item) {
      console.log("cancel", item)
      this.$store.commit("message/deleteMessage", item.messageId, {root: true})

    },
    drawerToggle() {
      console.log("AppHeader==========drawerToggle", this.$store.state.app.isCollapse, this.$store.state.screen.isSmallScreen)
      this.$store.commit("app/drawerToggle");
    },
    downloadTaskPage() {
      //跳转下载页面
      this.$router.push({
        path: "/main/download",
        query: {}
      });
    },
    fullScreen() {
      if (this.isFullScreen && document.fullscreenElement) {
        this.isFullScreen = false;
        document.exitFullscreen();
      } else {
        this.isFullScreen = true;
        document.body.requestFullscreen();
      }

    },
    showConfigPage() {
      this.$router.push({
        path: "/config",
      });
    },
    formatProgress() {
      return "";
    },
  }
}
</script>
<style lang="scss" scoped>

</style>

