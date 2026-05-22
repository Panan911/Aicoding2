<template>
  <div id="app">
    <el-container style="height: 100vh">
      <!-- 侧边栏 -->
      <el-aside width="200px" style="background-color: #304156; position: relative" overflow-y="hidden">
        <div class="logo">
          <span>一线体验官</span>
        </div>
        <el-menu
          :default-active="activeMenu"
          background-color="#304156"
          text-color="#bfcbd9"
          active-text-color="#409EFF"
          router
        >

          <!-- 需求管理（新） -->
          <el-menu-item index="/requirement">
            <i class="el-icon-document-copy"></i>
            <span>需求管理</span>
          </el-menu-item>

          <!-- 用户管理（仅系统管理员） -->
          <el-menu-item index="/user-management" v-if="currentUserRole === 'SYSTEM_ADMIN'">
            <i class="el-icon-setting"></i>
            <span>用户管理</span>
          </el-menu-item>

          <!-- 智能分单 -->
          <el-submenu index="smart">
            <template slot="title">
              <i class="el-icon-magic-stick"></i>
              <span>智能分单</span>
            </template>
            <el-menu-item index="/smart-recommend">
              <i class="el-icon-s-custom"></i>
              <span>智能推荐</span>
            </el-menu-item>
            <el-menu-item index="/vector-search">
              <i class="el-icon-search"></i>
              <span>向量搜索</span>
            </el-menu-item>
          </el-submenu>

          <!-- 数据看板 -->
          <el-submenu index="dashboard">
            <template slot="title">
              <i class="el-icon-data-board"></i>
              <span>数据看板</span>
            </template>
            <el-menu-item index="/dashboard">
              <i class="el-icon-s-marketing"></i>
              <span>月度看板</span>
            </el-menu-item>
          </el-submenu>

          <!-- 数据管理 -->
          <el-submenu index="data">
            <template slot="title">
              <i class="el-icon-s-management"></i>
              <span>数据管理</span>
            </template>
            <el-menu-item index="/workorder">
              <i class="el-icon-document"></i>
              <span>需求提单</span>
            </el-menu-item>
            <el-menu-item index="/review">
              <i class="el-icon-edit-outline"></i>
              <span>评审统计</span>
            </el-menu-item>
            <el-menu-item index="/training">
              <i class="el-icon-s-cooperation"></i>
              <span>转培上报</span>
            </el-menu-item>
            <el-menu-item index="/experimenter">
              <i class="el-icon-user"></i>
              <span>体验官管理</span>
            </el-menu-item>
          </el-submenu>

          <!-- 模型设置 -->
          <el-submenu index="model">
            <template slot="title">
              <i class="el-icon-setting"></i>
              <span>模型设置</span>
            </template>
            <el-menu-item index="/model-config">
              <i class="el-icon-connection"></i>
              <span>大模型设置</span>
            </el-menu-item>
            <el-menu-item index="/embedding-config">
              <i class="el-icon-share"></i>
              <span>向量化模型</span>
            </el-menu-item>
            <el-menu-item index="/agent-config">
              <i class="el-icon-cpu"></i>
              <span>智能体参数</span>
            </el-menu-item>
          </el-submenu>
        </el-menu>

        <!-- 底部用户信息 -->
        <div class="sidebar-footer">
          <div class="user-info" v-if="currentUser">
            <span class="user-name">{{ currentUser.realName }}</span>
            <el-button type="text" class="logout-btn" @click="handleLogout">退出</el-button>
          </div>
        </div>
      </el-aside>

      <!-- 主内容区 -->
      <el-container>
        <el-main class="app-main">
          <router-view />
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script>
export default {
  name: 'App',
  data() {
    return {
      currentUser: null,
      currentUserRole: ''
    }
  },
  computed: {
    activeMenu() {
      return this.$route.path
    }
  },
  created() {
    this.loadUserInfo()
  },
  watch: {
    '$route'() {
      this.loadUserInfo()
    }
  },
  methods: {
    loadUserInfo() {
      try {
        const userInfoStr = localStorage.getItem('user_info')
        if (userInfoStr) {
          this.currentUser = JSON.parse(userInfoStr)
          this.currentUserRole = this.currentUser.role || ''
        } else {
          this.currentUser = null
          this.currentUserRole = ''
        }
      } catch (e) {
        this.currentUser = null
        this.currentUserRole = ''
      }
    },
    handleLogout() {
      localStorage.removeItem('user_info')
      this.currentUser = null
      this.currentUserRole = ''
      this.$router.push('/login')
    }
  }
}
</script>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

#app {
  font-family: 'Microsoft YaHei', 'Helvetica Neue', Helvetica, Arial, sans-serif;
}

.logo {
  height: 60px;
  line-height: 60px;
  text-align: center;
  color: #fff;
  font-size: 18px;
  font-weight: bold;
  background-color: #263445;
}

.el-menu {
  border-right: none !important;
}

.el-aside {
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.el-aside .el-menu {
  flex: 1;
  overflow-y: auto;
}

.el-menu-item {
  text-align: left;
}

.el-menu-item i {
  margin-right: 10px;
}

.el-submenu__title i {
  margin-right: 10px;
}

.el-submenu .el-menu-item {
  padding-left: 50px !important;
  min-width: auto;
}

.sidebar-footer {
  position: absolute;
  bottom: 0;
  width: 100%;
  border-top: 1px solid #1f2d3d;
  padding: 10px 0;
}

.user-info {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 15px;
  color: #bfcbd9;
  font-size: 13px;
}

.user-name {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  max-width: 120px;
}

.logout-btn {
  color: #bfcbd9 !important;
  font-size: 12px;
}

.logout-btn:hover {
  color: #409EFF !important;
}
</style>
