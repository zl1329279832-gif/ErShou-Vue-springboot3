<template>
  <div class="auth-page register">
    <div class="auth-shell">
      <section class="brand-panel">
        <div class="brand-badge">加入校园循环生活</div>
        <h1>注册账号，开始发布你的第一件闲置</h1>
        <p class="brand-desc">
          一个账号即可浏览商品、收藏心仪好物、发布闲置并跟踪订单，让校园里的每一件物品都更有价值。
        </p>
        <div class="process-list">
          <div class="process-item">
            <span>01</span>
            <strong>创建账号</strong>
            <p>填写账号与密码，通过验证码后即可注册。</p>
          </div>
          <div class="process-item">
            <span>02</span>
            <strong>浏览与发布</strong>
            <p>进入二手首页，发现好物或发布闲置。</p>
          </div>
          <div class="process-item">
            <span>03</span>
            <strong>安全交易</strong>
            <p>后台审核、订单支付与状态流转清晰可见。</p>
          </div>
        </div>
      </section>

      <section class="form-panel">
        <el-form ref="registerForm" :model="registerForm" :rules="registerRules" class="auth-form">
          <div class="form-header">
            <span class="eyebrow">Create account</span>
            <h2>{{ title }}</h2>
            <p>注册后默认成为校园二手普通用户</p>
          </div>

          <el-form-item prop="username">
            <el-input v-model="registerForm.username" type="text" auto-complete="off" placeholder="请输入账号">
              <svg-icon slot="prefix" icon-class="user" class="el-input__icon input-icon" />
            </el-input>
          </el-form-item>

          <el-form-item prop="password" :rules="registerPwdValidator">
            <el-input
              v-model="registerForm.password"
              type="password"
              auto-complete="off"
              placeholder="请输入密码"
              show-password
              @keyup.enter.native="handleRegister"
            >
              <svg-icon slot="prefix" icon-class="password" class="el-input__icon input-icon" />
            </el-input>
          </el-form-item>

          <el-form-item prop="confirmPassword">
            <el-input
              v-model="registerForm.confirmPassword"
              type="password"
              auto-complete="off"
              placeholder="请再次输入密码"
              show-password
              @keyup.enter.native="handleRegister"
            >
              <svg-icon slot="prefix" icon-class="password" class="el-input__icon input-icon" />
            </el-input>
          </el-form-item>

          <el-form-item prop="code" v-if="captchaEnabled">
            <div class="captcha-row">
              <el-input
                v-model="registerForm.code"
                auto-complete="off"
                placeholder="验证码"
                @keyup.enter.native="handleRegister"
              >
                <svg-icon slot="prefix" icon-class="validCode" class="el-input__icon input-icon" />
              </el-input>
              <button class="code-button" type="button" @click="getCode">
                <img :src="codeUrl" class="register-code-img" alt="验证码" />
              </button>
            </div>
          </el-form-item>

          <el-button class="submit-btn" :loading="loading" type="primary" @click.native.prevent="handleRegister">
            <span v-if="!loading">创建账号</span>
            <span v-else>正在注册...</span>
          </el-button>

          <div class="switch-entry">
            <span>已有账号？</span>
            <router-link class="text-link strong" to="/login">返回登录</router-link>
          </div>
          <div class="home-entry">
            <router-link class="text-link" to="/front/home">先进入校园二手首页</router-link>
          </div>
        </el-form>
      </section>
    </div>

    <div class="el-register-footer">
      <span>{{ footerContent }}</span>
    </div>
  </div>
</template>

<script>
import { getCodeImg, register } from "@/api/login"
import passwordRule from "@/utils/passwordRule"
import defaultSettings from '@/settings'

export default {
  name: "Register",
  mixins: [passwordRule],
  data() {
    return {
      title: process.env.VUE_APP_TITLE,
      footerContent: defaultSettings.footerContent,
      codeUrl: "",
      registerForm: {
        username: "",
        password: "",
        confirmPassword: "",
        code: "",
        uuid: ""
      },
      loading: false,
      captchaEnabled: true
    }
  },
  computed: {
    registerRules() {
      return {
        username: [
          { required: true, trigger: "blur", message: "请输入您的账号" },
          { min: 2, max: 20, message: "用户账号长度必须介于 2 和 20 之间", trigger: "blur" }
        ],
        confirmPassword: [
          { required: true, message: "请再次输入您的密码", trigger: "blur" },
          {
            validator: (rule, value, callback) => {
              if (this.registerForm.password !== value) {
                callback(new Error("两次输入的密码不一致"))
              } else {
                callback()
              }
            },
            trigger: "blur"
          }
        ],
        code: [{ required: true, trigger: "change", message: "请输入验证码" }]
      }
    }
  },
  created() {
    this.getCode()
  },
  methods: {
    getCode() {
      getCodeImg().then(res => {
        this.captchaEnabled = res.captchaEnabled === undefined ? true : res.captchaEnabled
        if (this.captchaEnabled) {
          this.codeUrl = "data:image/gif;base64," + res.img
          this.registerForm.uuid = res.uuid
        }
      })
    },
    handleRegister() {
      this.$refs.registerForm.validate(valid => {
        if (valid) {
          this.loading = true
          register(this.registerForm).then(() => {
            const username = this.registerForm.username
            this.$alert("恭喜你，账号 " + username + " 注册成功！现在可以登录并进入校园二手首页。", "注册成功", {
              type: "success",
              confirmButtonText: "去登录"
            }).then(() => {
              this.$router.push("/login")
            }).catch(() => {})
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
    radial-gradient(circle at 14% 18%, rgba(77, 139, 255, 0.2), transparent 28%),
    radial-gradient(circle at 78% 16%, rgba(63, 198, 165, 0.25), transparent 30%),
    linear-gradient(135deg, #f7fbff 0%, #f1fff7 48%, #fff7ec 100%);
}

.auth-page::before,
.auth-page::after {
  content: "";
  position: absolute;
  border-radius: 999px;
  opacity: 0.7;
}

.auth-page::before {
  width: 320px;
  height: 320px;
  right: -96px;
  bottom: 70px;
  background: rgba(255, 188, 87, 0.24);
}

.auth-page::after {
  width: 230px;
  height: 230px;
  left: -80px;
  top: 86px;
  background: rgba(43, 154, 255, 0.14);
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
  min-height: 590px;
  padding: 56px;
  border-radius: 32px;
  color: #183b43;
  background:
    linear-gradient(145deg, rgba(255, 255, 255, 0.88), rgba(238, 255, 248, 0.72)),
    url("../assets/images/login-background.jpg") center/cover;
  background-blend-mode: screen;
}

.brand-badge {
  display: inline-flex;
  align-items: center;
  padding: 9px 16px;
  border-radius: 999px;
  color: #2f78ff;
  font-weight: 700;
  background: rgba(47, 120, 255, 0.1);
  border: 1px solid rgba(47, 120, 255, 0.18);
}

.brand-panel h1 {
  max-width: 560px;
  margin: 34px 0 18px;
  font-size: 44px;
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

.process-list {
  display: grid;
  gap: 14px;
  margin-top: 54px;
}

.process-item {
  display: grid;
  grid-template-columns: 48px 1fr;
  column-gap: 16px;
  padding: 18px;
  border-radius: 20px;
  background: rgba(255, 255, 255, 0.72);
  border: 1px solid rgba(255, 255, 255, 0.8);
}

.process-item span {
  grid-row: span 2;
  width: 42px;
  height: 42px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  border-radius: 14px;
  color: #fff;
  font-weight: 700;
  background: linear-gradient(135deg, #18b885, #4d8bff);
}

.process-item strong {
  color: #172b4d;
}

.process-item p {
  margin: 6px 0 0;
  color: #6b7d86;
  font-size: 13px;
}

.form-panel {
  border-radius: 28px;
  background: rgba(255, 255, 255, 0.88);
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

.register-code-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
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

.switch-entry,
.home-entry {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  color: #7a8a96;
}

.switch-entry {
  margin-top: 20px;
}

.home-entry {
  margin-top: 10px;
}

.text-link {
  color: #119f73;
  font-weight: 600;
}

.text-link.strong {
  color: #2f78ff;
}

.el-register-footer {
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
}
</style>
