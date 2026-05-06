<template>
  <div class="front-layout">
    <header class="front-header">
      <div class="header-inner">
        <div class="brand" @click="$router.push('/front/home')">
          <span class="brand-mark">二</span>
          <div>
            <div class="brand-title">校园二手交易平台</div>
            <div class="brand-subtitle">Campus Market</div>
          </div>
        </div>
        <nav class="nav">
          <router-link to="/front/home">首页</router-link>
          <router-link v-if="token" to="/front/publish">发布闲置</router-link>
          <router-link v-if="token" to="/front/my-goods">我的发布</router-link>
          <router-link v-if="token" to="/front/favorites">我的收藏</router-link>
          <router-link v-if="token" to="/front/orders">我的订单</router-link>
          <router-link v-if="token" to="/front/chat">我的消息</router-link>
          <router-link v-if="token && isAdmin" to="/">管理后台</router-link>
          <router-link v-if="!token" class="login-link" to="/login">登录</router-link>
          <router-link v-if="!token" class="register-link" to="/register">注册</router-link>
          <el-button v-else class="logout-btn" type="text" @click="logout">退出</el-button>
        </nav>
      </div>
    </header>
    <main class="front-main">
      <router-view />
    </main>
  </div>
</template>

<script>
import { getToken } from '@/utils/auth'
import { isSuperAdmin } from '@/utils/roleAccess'

export default {
  name: 'FrontLayout',
  computed: {
    token() {
      return getToken()
    },
    isAdmin() {
      const roles = this.$store.getters.roles || []
      return isSuperAdmin(roles)
    }
  },
  methods: {
    logout() {
      this.$store.dispatch('LogOut').then(() => {
        this.$router.push('/login')
      })
    }
  }
}
</script>

<style scoped>
.front-layout {
  min-height: 100vh;
  background:
    radial-gradient(circle at 10% 6%, rgba(63, 198, 165, 0.18), transparent 28%),
    radial-gradient(circle at 88% 4%, rgba(77, 139, 255, 0.16), transparent 26%),
    linear-gradient(135deg, #f4fbf8 0%, #eef5ff 48%, #fff8ed 100%);
}

.front-header {
  position: sticky;
  top: 0;
  z-index: 20;
  background: rgba(255, 255, 255, 0.82);
  border-bottom: 1px solid rgba(223, 236, 238, 0.9);
  backdrop-filter: blur(16px);
}

.header-inner {
  max-width: 1180px;
  height: 72px;
  margin: 0 auto;
  padding: 0 20px;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.brand {
  display: flex;
  align-items: center;
  gap: 12px;
  cursor: pointer;
  color: #172b4d;
}

.brand-mark {
  width: 42px;
  height: 42px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  border-radius: 15px;
  color: #fff;
  font-size: 20px;
  font-weight: 800;
  background: linear-gradient(135deg, #18b885, #4d8bff);
  box-shadow: 0 12px 26px rgba(24, 184, 133, 0.22);
}

.brand-title {
  font-size: 18px;
  font-weight: 800;
  line-height: 1.1;
}

.brand-subtitle {
  margin-top: 3px;
  color: #8aa1a8;
  font-size: 12px;
  letter-spacing: 0.08em;
}

.nav {
  display: flex;
  align-items: center;
  gap: 8px;
}

.nav a,
.logout-btn {
  padding: 9px 13px;
  border-radius: 999px;
  color: #5f7380;
  text-decoration: none;
  font-weight: 600;
  transition: all 0.2s ease;
}

.nav a:hover,
.nav a.router-link-active {
  color: #119f73;
  background: rgba(24, 184, 133, 0.1);
}

.register-link {
  color: #fff !important;
  background: linear-gradient(135deg, #18b885, #4d8bff) !important;
  box-shadow: 0 10px 22px rgba(47, 120, 255, 0.18);
}

.login-link {
  color: #2f78ff !important;
}

.logout-btn {
  border: none;
}

.front-main {
  max-width: 1180px;
  margin: 0 auto;
  padding: 24px 20px 48px;
}

@media (max-width: 860px) {
  .header-inner {
    height: auto;
    min-height: 72px;
    align-items: flex-start;
    flex-direction: column;
    gap: 12px;
    padding: 14px 16px;
  }

  .nav {
    width: 100%;
    overflow-x: auto;
    padding-bottom: 4px;
  }

  .front-main {
    padding: 16px 14px 36px;
  }
}
</style>
