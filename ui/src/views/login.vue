<template>
  <div class="login-container">
    <div class="login-left">
      <div class="left-overlay"></div>
      <div class="left-content">
        <h1 class="fade-in-up">智慧餐饮</h1>
        <p class="fade-in-up delay-1">深耕智慧餐饮建设，打造数字化就餐新体验</p>
      </div>
    </div>

    <div class="login-right">
      <div class="login-form-wrapper fade-in-up delay-2">
        <div class="logo-box">
          <h2 class="login-title">欢迎回来</h2>
          <p class="login-desc">登录您的智慧餐饮管理系统</p>
        </div>

        <el-form ref="loginForm" :model="loginForm" :rules="loginRules" class="login-form">
          <el-form-item prop="username">
            <el-input
              v-model="loginForm.username"
              type="text"
              auto-complete="off"
              placeholder="请输入账号"
            >
              <svg-icon slot="prefix" icon-class="user" class="el-input__icon input-icon"/>
            </el-input>
          </el-form-item>

          <el-form-item prop="password">
            <el-input
              v-model="loginForm.password"
              type="password"
              auto-complete="off"
              placeholder="请输入密码"
              @keyup.enter.native="handleLogin"
            >
              <svg-icon slot="prefix" icon-class="password" class="el-input__icon input-icon"/>
            </el-input>
          </el-form-item>

          <el-form-item prop="code" v-if="captchaEnabled">
            <div class="code-row">
              <el-input
                v-model="loginForm.code"
                auto-complete="off"
                placeholder="请输入验证码"
                @keyup.enter.native="handleLogin"
              >
                <svg-icon slot="prefix" icon-class="validCode" class="el-input__icon input-icon"/>
              </el-input>
              <div class="code-img-wrapper" @click="getCode">
                <img :src="codeUrl" class="code-img" alt="验证码"/>
              </div>
            </div>
          </el-form-item>

          <div class="form-actions">
            <el-checkbox v-model="loginForm.rememberMe" class="remember-me">记住密码</el-checkbox>
            <router-link v-if="register" to="/register" class="register-link">
              注册新账号
            </router-link>
          </div>

          <el-form-item style="width:100%; margin-top: 24px;">
            <el-button
              :loading="loading"
              type="primary"
              class="login-btn"
              @click.native.prevent="handleLogin"
            >
              <span v-if="!loading">登 录</span>
              <span v-else>登 录 中...</span>
            </el-button>
          </el-form-item>
        </el-form>

        <div class="login-footer">
          <span>{{ footerContent }}</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import {getCodeImg} from "@/api/login"
import Cookies from "js-cookie"
import {encrypt, decrypt} from '@/utils/jsencrypt'
import defaultSettings from '@/settings'

export default {
  name: "Login",
  data() {
    return {
      title: process.env.VUE_APP_TITLE,
      footerContent: defaultSettings.footerContent,
      codeUrl: "",
      loginForm: {
        username: "admin",
        password: "admin123",
        rememberMe: false,
        code: "",
        uuid: ""
      },
      loginRules: {
        username: [{required: true, trigger: "blur", message: "请输入您的账号"}],
        password: [{required: true, trigger: "blur", message: "请输入您的密码"}],
        code: [{required: true, trigger: "change", message: "请输入验证码"}]
      },
      loading: false,
      captchaEnabled: true,
      register: true,
      redirect: undefined
    }
  },
  watch: {
    $route: {
      handler: function (route) {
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
            Cookies.set("username", this.loginForm.username, {expires: 30})
            Cookies.set("password", encrypt(this.loginForm.password), {expires: 30})
            Cookies.set('rememberMe', this.loginForm.rememberMe, {expires: 30})
          } else {
            Cookies.remove("username")
            Cookies.remove("password")
            Cookies.remove('rememberMe')
          }
          this.$store.dispatch("Login", this.loginForm).then(() => {
            this.$router.push({path: this.redirect || "/"}).catch(() => {
            })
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
/* 定义基础动画 */
@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(30px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.fade-in-up {
  animation: fadeInUp 0.8s cubic-bezier(0.2, 0.8, 0.2, 1) forwards;
  opacity: 0;
}

.delay-1 {
  animation-delay: 0.15s;
}

.delay-2 {
  animation-delay: 0.3s;
}

.login-container {
  width: 100vw;
  height: 100vh;
  display: flex;
  margin: 0;
  padding: 0;
  overflow: hidden;
  background-color: #ffffff;
}

/* ---------------- 左侧视觉区 ---------------- */
.login-left {
  width: 55%; /* 微调比例，让右侧呼吸感更强 */
  height: 100%;
  background: url("../assets/images/login-background.jpg") center center no-repeat;
  background-size: cover;
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;

  /* 使用渐变遮罩替代纯色，提升层次感 */
  .left-overlay {
    position: absolute;
    inset: 0;
    background: linear-gradient(135deg, rgba(0, 0, 0, 0.6) 0%, rgba(0, 0, 0, 0.2) 100%);
  }

  .left-content {
    position: relative;
    z-index: 2;
    text-align: center;
    color: #fff;
    transform: translateY(-10%);

    h1 {
      font-size: 56px;
      margin-bottom: 24px;
      font-weight: 500;
      letter-spacing: 6px;
      text-shadow: 0 8px 20px rgba(0, 0, 0, 0.2);
    }

    p {
      font-size: 20px;
      opacity: 0.9;
      font-weight: 300;
      letter-spacing: 3px;
      text-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
    }
  }
}

/* ---------------- 右侧表单区 ---------------- */
.login-right {
  width: 45%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #ffffff;
}

/* 移除突兀的阴影卡片，采用大白底融入式设计 */
.login-form-wrapper {
  width: 100%;
  max-width: 420px;
  padding: 40px;
}

.logo-box {
  margin-bottom: 48px;

  .login-title {
    font-size: 32px;
    font-weight: 600;
    color: #1d2129; /* 更现代的深灰色 */
    margin: 0 0 12px 0;
    letter-spacing: 1px;
  }

  .login-desc {
    font-size: 15px;
    color: #86909c;
    margin: 0;
  }
}

/* 深度重写 Element UI 输入框样式，打造高级质感 */
::v-deep .login-form {
  .el-form-item {
    margin-bottom: 24px;
  }

  .el-input__inner {
    height: 52px;
    line-height: 52px;
    border-radius: 8px;
    background-color: #f2f3f5;
    border: 1px solid transparent;
    color: #1d2129;
    font-size: 15px;
    padding-left: 40px;
    transition: all 0.3s cubic-bezier(0.2, 0.8, 0.2, 1);

    &::placeholder {
      color: #86909c;
    }

    &:focus {
      background-color: #ffffff;
      border-color: #2c9678;
      box-shadow: 0 0 0 4px rgba(64, 158, 255, 0.1);
    }
  }

  .el-input__prefix {
    left: 12px;
    display: flex;
    align-items: center;
  }

  .input-icon {
    font-size: 18px;
    color: #86909c;
    transition: color 0.3s;
  }

  /* 输入框聚焦时，图标颜色联动变化 */
  .el-input.is-active .input-icon,
  .el-input__inner:focus + .el-input__prefix .input-icon {
    color: #2c9678;
  }
}

.code-row {
  display: flex;
  align-items: center;
  gap: 16px;

  .code-img-wrapper {
    width: 130px;
    height: 52px;
    border-radius: 8px;
    overflow: hidden;
    cursor: pointer;
    background: #f2f3f5;
    flex-shrink: 0;
    border: 1px solid transparent;
    transition: border-color 0.3s;

    &:hover {
      border-color: #2c9678;
    }
  }

  .code-img {
    width: 100%;
    height: 100%;
    object-fit: cover;
    display: block;
  }
}

.form-actions {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: -8px;

  .remember-me {
    ::v-deep .el-checkbox__label {
      color: #4e5969;
    }
  }

  .register-link {
    color: #2c9678;
    font-size: 14px;
    text-decoration: none;
    font-weight: 500;
    transition: color 0.3s;

    &:hover {
      color: #2c9678;
    }
  }
}

.login-btn {
  width: 100%;
  height: 52px;
  font-size: 16px;
  font-weight: 500;
  border-radius: 8px;
  background: #2c9678;
  border: none;
  letter-spacing: 2px;
  transition: all 0.3s cubic-bezier(0.2, 0.8, 0.2, 1);

  &:hover {
    background: #2c9678;
    transform: translateY(-2px);
    box-shadow: 0 8px 20px rgba(64, 158, 255, 0.3);
  }

  &:active {
    transform: translateY(0);
  }
}

.login-footer {
  text-align: center;
  margin-top: 40px;
  font-size: 13px;
  color: #c9cdd4;
  letter-spacing: 1px;
}
</style>
