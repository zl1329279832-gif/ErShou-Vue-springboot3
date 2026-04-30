<template>
  <div class="front-layout">
    <header class="front-header">
      <div class="logo" @click="$router.push('/front/home')">校园二手</div>
      <nav class="nav">
        <router-link to="/front/home">首页</router-link>
        <router-link v-if="token" to="/front/publish">发布</router-link>
        <router-link v-if="token" to="/front/favorites">收藏</router-link>
        <router-link v-if="token" to="/front/orders">订单</router-link>
        <router-link v-if="token && isAdmin" to="/">管理后台</router-link>
        <router-link v-if="!token" to="/login">登录</router-link>
        <el-button v-else type="text" @click="logout">退出</el-button>
      </nav>
    </header>
    <main class="front-main">
      <router-view />
    </main>
  </div>
</template>

<script>
import { getToken } from '@/utils/auth'

export default {
  name: 'FrontLayout',
  computed: {
    token() {
      return getToken()
    },
    isAdmin() {
      const roles = this.$store.getters.roles || []
      return roles.includes('admin')
    }
  },
  methods: {
    logout() {
      this.$store.dispatch('LogOut').then(() => {
        this.$router.push('/front/home')
      })
    }
  }
}
</script>

<style scoped>
.front-layout { min-height: 100vh; background: #f5f6f7; }
.front-header {
  display: flex; align-items: center; justify-content: space-between;
  padding: 0 24px; height: 56px; background: #fff; box-shadow: 0 1px 4px rgba(0,0,0,.08);
}
.logo { font-weight: 600; cursor: pointer; color: #409EFF; }
.nav a, .nav .el-button { margin-left: 16px; color: #606266; text-decoration: none; }
.nav a.router-link-active { color: #409EFF; font-weight: 600; }
.front-main { max-width: 1100px; margin: 16px auto; padding: 0 16px; }
</style>