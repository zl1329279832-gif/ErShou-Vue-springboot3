<template>
  <div class="auth-page login">
    <div class="auth-shell">
      <section class="brand-panel">
        <div class="brand-badge">校园二手交易平台</div>
        <h1>让闲置在校园里重新流动</h1>
        <p class="brand-desc">
          发布闲置、收藏好物、订单支付与后台审核一站式完成，帮同学们更安心地买卖二手物品。
        </p>
        <div class="feature-grid">
          <div class="feature-card">
            <strong>安全交易</strong>
            <span>审核上架，订单闭环</span>
          </div>
          <div class="feature-card">
            <strong>校园互助</strong>
            <span>同校用户高效流转</span>
          </div>
          <div class="feature-card">
            <strong>快速发布</strong>
            <span>图文描述轻松上新</span>
          </div>
        </div>
      </section>

      <section class="form-panel">
        <el-form ref="loginForm" :model="loginForm" :rules="loginRules" class="auth-form">
          <div class="form-header">
            <span class="eyebrow">Welcome back</span>
            <h2>{{ title }}</h2>
            <p>登录后进入校园二手交易与后台管理空间</p>
          </div>

          <el-form-item prop="username">
            <el-input v-model="loginForm.username" type="text" auto-complete="off" placeholder="请输入账号">
              <svg-icon slot="prefix" icon-class="user" class="el-input__icon input-icon" />
            </el-input>
          </el-form-item>

          <el-form-item prop="password">
            <el-input
              v-model="loginForm.password"
              type="password"
              auto-complete="off"
              placeholder="请输入密码"
              show-password
              @keyup.enter.native="handleLogin"
            >
              <svg-icon slot="prefix" icon-class="password" class="el-input__icon input-icon" />
            </el-input>
          </el-form-item>

          <el-form-item prop="code" v-if="captchaEnabled">
            <div class="captcha-row">
              <el-input
                v-model="loginForm.code"
                auto-complete="off"
                placeholder="验证码"
                @keyup.enter.native="handleLogin"
              >
                <svg-icon slot="prefix" icon-class="validCode" class="el-input__icon input-icon" />
              </el-input>
              <button class="code-button" type="button" @click="getCode">
                <img :src="codeUrl" class="login-code-img" alt="验证码" />
              </button>
            </div>
          </el-form-item>

          <div class="form-options">
            <el-checkbox v-model="loginForm.rememberMe">记住密码</el-checkbox>
            <router-link class="text-link" to="/front/home">先逛逛首页</router-link>
          </div>

          <el-button class="submit-btn" :loading="loading" type="primary" @click.native.prevent="handleLogin">
            <span v-if="!loading">登录账号</span>
            <span v-else>正在登录...</span>
          </el-button>

          <div class="switch-entry">
            <span>还没有账号？</span>
            <router-link class="text-link strong" to="/register">立即注册</router-link>
          </div>
        </el-form>
      </section>
    </div>

    <div class="el-login-footer">
      <span>{{ footerContent }}</span>
    </div>
  </div>
</template>

<script>
import { getCodeImg } from "@/api/login"
import Cookies from "js-cookie"
import { encrypt, decrypt } from '@/utils/jsencrypt'
import defaultSettings from '@/settings'
import { normalizeRoleRedirect } from '@/utils/roleAccess'

export default {
  name: "Login",
  data() {
    return {
      title: process.env.VUE_APP_TITLE,
      footerContent: defaultSettings.footerContent,
      codeUrl: "",
      loginForm: {
        username: "",
        password: "",
        rememberMe: false,
        code: "",
        uuid: ""
      },
      loginRules: {
        username: [
          { required: true, trigger: "blur", message: "请输入您的账号" }
        ],
        password: [
          { required: true, trigger: "blur", message: "请输入您的密码" }
        ],
        code: [{ required: true, trigger: "change", message: "请输入验证码" }]
      },
      loading: false,
      captchaEnabled: true,
      register: true,
      redirect: undefined
    }
  },
  watch: {
    $route: {
      handler: function(route) {
        this.redirect = route.query && route.query.redirect
      },
      immediate: true
    }
  },
  created() {
    this.getCode()
    this.getCookie()
  },
  methods: {
    getCode() {
      getCodeImg().then(res => {
        this.captchaEnabled = res.captchaEnabled === undefined ? true : res.captchaEnabled
        if (this.captchaEnabled) {
          this.codeUrl = "data:image/gif;base64," + res.img
          this.loginForm.uuid = res.uuid
        }
      })
    },
    getCookie() {
      const username = Cookies.get("username")
      const password = Cookies.get("password")
      const rememberMe = Cookies.get('rememberMe')
      this.loginForm = {
        ...this.loginForm,
        username: username === undefined ? this.loginForm.username : username,
        password: password === undefined ? this.loginForm.password : decrypt(password),
        rememberMe: rememberMe === undefined ? false : Boolean(rememberMe)
      }
    },
    handleLogin() {
      this.$refs.loginForm.validate(valid => {
        if (valid) {
          this.loading = true
          if (this.loginForm.rememberMe) {
            Cookies.set("username", this.loginForm.username, { expires: 30 })
            Cookies.set("password", encrypt(this.loginForm.password), { expires: 30 })
            Cookies.set('rememberMe', this.loginForm.rememberMe, { expires: 30 })
          } else {
            Cookies.remove("username")
            Cookies.remove("password")
            Cookies.remove('rememberMe')
          }
          this.$store.dispatch("Login", this.loginForm).then(() => {
            return this.$store.dispatch("GetInfo")
          }).then(() => {
            return this.$store.dispatch("GenerateRoutes")
          }).then((accessRoutes) => {
            this.$router.addRoutes(accessRoutes)
            const roles = this.$store.getters.roles || []
            const path = normalizeRoleRedirect(this.redirect, roles)
            this.loading = false
            this.$router.push({ path }).catch(() => {})
          }).catch(() => {
            this.loading = false
            if (this.captchaEnabled) {
              this.getCode()
            }
          })
        }
      })
    }
  }
}
</script>

<style rel="stylesheet/scss" lang="scss" scoped>
.auth-page {
  position: relative;
  min-height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 48px 24px;
  overflow: hidden;
  background:
    radial-gradient(circle at 12% 18%, rgba(63, 198, 165, 0.26), transparent 30%),
    radial-gradient(circle at 82% 12%, rgba(77, 139, 255, 0.22), transparent 28%),
    linear-gradient(135deg, #f4fbf8 0%, #eef5ff 48%, #fff8ed 100%);
}

.auth-page::before,
.auth-page::after {
  content: "";
  position: absolute;
  border-radius: 999px;
  filter: blur(2px);
  opacity: 0.7;
}

.auth-page::before {
  width: 320px;
  height: 320px;
  right: -90px;
  bottom: 60px;
  background: rgba(255, 188, 87, 0.22);
}

.auth-page::after {
  width: 220px;
  height: 220px;
  left: -70px;
  top: 84px;
  background: rgba(44, 196, 146, 0.18);
}

.auth-shell {
  position: relative;
  z-index: 1;
  width: min(1080px, 100%);
  display: grid;
  grid-template-columns: minmax(0, 1.08fr) 420px;
  gap: 28px;
  align-items: stretch;
}

.brand-panel,
.form-panel {
  border: 1px solid rgba(255, 255, 255, 0.72);
  box-shadow: 0 24px 70px rgba(43, 84, 121, 0.16);
  backdrop-filter: blur(18px);
}

.brand-panel {
  min-height: 560px;
  padding: 58px;
  border-radius: 32px;
  color: #183b43;
  background:
    linear-gradient(145deg, rgba(255, 255, 255, 0.86), rgba(238, 255, 248, 0.72)),
    url("../assets/images/login-background.jpg") center/cover;
  background-blend-mode: screen;
}

.brand-badge {
  display: inline-flex;
  align-items: center;
  padding: 9px 16px;
  border-radius: 999px;
  color: #0f8f69;
  font-weight: 700;
  background: rgba(24, 190, 138, 0.12);
  border: 1px solid rgba(24, 190, 138, 0.2);
}

.brand-panel h1 {
  max-width: 520px;
  margin: 34px 0 18px;
  font-size: 46px;
  line-height: 1.14;
  letter-spacing: -1px;
}

.brand-desc {
  max-width: 560px;
  margin: 0;
  color: #557077;
  font-size: 16px;
  line-height: 1.9;
}

.feature-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 14px;
  margin-top: 78px;
}

.feature-card {
  min-height: 94px;
  padding: 18px;
  border-radius: 20px;
  background: rgba(255, 255, 255, 0.72);
  border: 1px solid rgba(255, 255, 255, 0.8);
}

.feature-card strong {
  display: block;
  color: #172b4d;
  margin-bottom: 8px;
}

.feature-card span {
  color: #6b7d86;
  font-size: 13px;
}

.form-panel {
  border-radius: 28px;
  background: rgba(255, 255, 255, 0.86);
}

.auth-form {
  padding: 38px 34px 30px;
}

.form-header {
  margin-bottom: 28px;
}

.eyebrow {
  color: #18a779;
  font-size: 13px;
  font-weight: 700;
  letter-spacing: 0.08em;
  text-transform: uppercase;
}

.form-header h2 {
  margin: 8px 0 8px;
  color: #172b4d;
  font-size: 26px;
}

.form-header p {
  margin: 0;
  color: #7a8a96;
  line-height: 1.7;
}

.auth-form ::v-deep .el-input__inner {
  height: 46px;
  border-radius: 14px;
  border-color: #e4edf0;
  background: rgba(248, 252, 251, 0.9);
}

.auth-form ::v-deep .el-input__inner:focus {
  border-color: #18b885;
  box-shadow: 0 0 0 3px rgba(24, 184, 133, 0.12);
}

.input-icon {
  height: 46px;
  width: 14px;
  margin-left: 6px;
  color: #8aa1a8;
}

.captcha-row {
  display: grid;
  grid-template-columns: 1fr 118px;
  gap: 10px;
}

.code-button {
  height: 46px;
  padding: 0;
  border: 1px solid #e4edf0;
  border-radius: 14px;
  background: #fff;
  overflow: hidden;
  cursor: pointer;
}

.login-code-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.form-options {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin: 2px 0 22px;
}

.submit-btn {
  width: 100%;
  height: 46px;
  border: none;
  border-radius: 14px;
  font-size: 16px;
  font-weight: 700;
  background: linear-gradient(135deg, #18b885, #4d8bff);
  box-shadow: 0 14px 28px rgba(24, 184, 133, 0.22);
}

.switch-entry {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  margin-top: 20px;
  color: #7a8a96;
}

.text-link {
  color: #119f73;
  font-weight: 600;
}

.text-link.strong {
  color: #2f78ff;
}

.el-login-footer {
  position: fixed;
  z-index: 2;
  bottom: 16px;
  width: 100%;
  text-align: center;
  color: rgba(40, 69, 78, 0.65);
  font-family: Arial;
  font-size: 12px;
  letter-spacing: 1px;
}

@media (max-width: 900px) {
  .auth-page {
    align-items: flex-start;
    padding: 24px 16px 70px;
  }

  .auth-shell {
    grid-template-columns: 1fr;
  }

  .brand-panel {
    min-height: auto;
    padding: 32px;
  }

  .brand-panel h1 {
    font-size: 34px;
  }

  .feature-grid {
    grid-template-columns: 1fr;
    margin-top: 28px;
  }
}
</style>
