<template>
  <div class="register-container">
    <div class="register-left">
      <div class="left-overlay"></div>
      <div class="left-content">
        <h1 class="fade-in-up">智慧餐饮</h1>
        <p class="fade-in-up delay-1">深耕智慧餐饮建设，打造数字化就餐新体验</p>
      </div>
    </div>

    <div class="register-right">
      <div class="register-form-wrapper fade-in-up delay-2">
        <div class="logo-box">
          <h2 class="register-title">账号注册</h2>
          <p class="register-desc">欢迎加入智慧餐饮管理系统</p>
        </div>

        <el-form ref="registerForm" :model="registerForm" :rules="registerRules" class="register-form">
          <el-form-item prop="username">
            <el-input v-model="registerForm.username" type="text" auto-complete="off" placeholder="请输入注册账号">
              <svg-icon slot="prefix" icon-class="user" class="el-input__icon input-icon" />
            </el-input>
          </el-form-item>

          <el-form-item prop="password">
            <el-input
              v-model="registerForm.password"
              type="password"
              auto-complete="off"
              placeholder="请输入密码"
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
              placeholder="请再次确认密码"
              @keyup.enter.native="handleRegister"
            >
              <svg-icon slot="prefix" icon-class="password" class="el-input__icon input-icon" />
            </el-input>
          </el-form-item>

          <el-form-item prop="code" v-if="captchaEnabled">
            <div class="code-row">
              <el-input
                v-model="registerForm.code"
                auto-complete="off"
                placeholder="请输入验证码"
                @keyup.enter.native="handleRegister"
              >
                <svg-icon slot="prefix" icon-class="validCode" class="el-input__icon input-icon" />
              </el-input>
              <div class="code-img-wrapper" @click="getCode">
                <img :src="codeUrl" class="code-img" alt="验证码" />
              </div>
            </div>
          </el-form-item>

          <el-form-item style="width:100%; margin-top: 24px;">
            <el-button
              :loading="loading"
              type="primary"
              class="register-btn"
              @click.native.prevent="handleRegister"
            >
              <span v-if="!loading">注 册</span>
              <span v-else>注 册 中...</span>
            </el-button>
          </el-form-item>

          <div class="form-actions">
            <span class="action-text">已有账号？</span>
            <router-link to="/login" class="back-login-link">
              返回登录
            </router-link>
          </div>
        </el-form>

        <div class="register-footer">
          <span>{{ footerContent }}</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { getCodeImg, register } from "@/api/login";
import defaultSettings from '@/settings'

export default {
  name: "Register",
  data() {
    const equalToPassword = (rule, value, callback) => {
      if (this.registerForm.password !== value) {
        callback(new Error("两次输入的密码不一致"));
      } else {
        callback();
      }
    };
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
      registerRules: {
        username: [
          { required: true, trigger: "blur", message: "请输入您的账号" },
          { min: 2, max: 20, message: '用户账号长度必须介于 2 和 20 之间', trigger: 'blur' }
        ],
        password: [
          { required: true, trigger: "blur", message: "请输入您的密码" },
          { min: 5, max: 20, message: '用户密码长度必须介于 5 和 20 之间', trigger: 'blur' }
        ],
        confirmPassword: [
          { required: true, trigger: "blur", message: "请再次输入您的密码" },
          { required: true, validator: equalToPassword, trigger: "blur" }
        ],
        code: [{ required: true, trigger: "change", message: "请输入验证码" }]
      },
      loading: false,
      captchaEnabled: true
    };
  },
  created() {
    this.getCode();
  },
  methods: {
    getCode() {
      getCodeImg().then(res => {
        this.captchaEnabled = res.captchaEnabled === undefined ? true : res.captchaEnabled;
        if (this.captchaEnabled) {
          this.codeUrl = "data:image/gif;base64," + res.img;
          this.registerForm.uuid = res.uuid;
        }
      });
    },
    handleRegister() {
      this.$refs.registerForm.validate(valid => {
        if (valid) {
          this.loading = true;
          register(this.registerForm).then(res => {
            const username = this.registerForm.username;
            // 提示信息色彩同步为 Element 成功绿，不再使用硬编码的红字
            this.$alert("恭喜你，您的账号 " + username + " 注册成功！", '系统提示', {
              dangerouslyUseHTMLString: true,
              type: 'success'
            }).then(() => {
              this.$router.push("/login");
            }).catch(() => {});
          }).catch(() => {
            this.loading = false;
            if (this.captchaEnabled) {
              this.getCode();
            }
          });
        }
      });
    }
  }
};
</script>

<style rel="stylesheet/scss" lang="scss" scoped>
/* 同步登录页动画 */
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
.delay-1 { animation-delay: 0.15s; }
.delay-2 { animation-delay: 0.3s; }

.register-container {
  width: 100vw;
  height: 100vh;
  display: flex;
  margin: 0;
  padding: 0;
  overflow: hidden;
  background-color: #ffffff; /* 统一白色基调 */
}

/* ---------------- 左侧区样式（完全同步登录） ---------------- */
.register-left {
  width: 55%;
  height: 100%;
  background: url("../assets/images/login-background.jpg") center center no-repeat;
  background-size: cover;
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;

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

/* ---------------- 右侧表单区样式（完全同步登录） ---------------- */
.register-right {
  width: 45%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #ffffff;
}

.register-form-wrapper {
  width: 100%;
  max-width: 420px;
  padding: 40px;
}

.logo-box {
  margin-bottom: 48px;

  .register-title {
    font-size: 32px;
    font-weight: 600;
    color: #1d2129; /* 现代深灰 */
    margin: 0 0 12px 0;
    letter-spacing: 1px;
  }
  .register-desc {
    font-size: 15px;
    color: #86909c; /* 辅助灰 */
    margin: 0;
  }
}

/* 深度重写 Element UI 控件质感 */
::v-deep .register-form {
  .el-form-item {
    margin-bottom: 24px;
  }

  .el-input__inner {
    height: 52px;
    line-height: 52px;
    border-radius: 8px;
    background-color: #f2f3f5; /* 输入框浅灰背景 */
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
      border-color: #409eff;
      box-shadow: 0 0 0 4px rgba(64, 158, 255, 0.1); /* 主色调光晕 */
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

  /* 聚焦时图标变蓝 */
  .el-input.is-active .input-icon,
  .el-input__inner:focus + .el-input__prefix .input-icon {
    color: #409eff;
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
      border-color: #409eff;
    }
  }

  .code-img {
    width: 100%;
    height: 100%;
    object-fit: cover;
    display: block;
  }
}

.register-btn {
  width: 100%;
  height: 52px;
  font-size: 16px;
  font-weight: 500;
  border-radius: 8px;
  background: #2c9678; /* 主色蓝 */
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

.form-actions {
  display: flex;
  align-items: center;
  justify-content: center;
  margin-top: 16px;
  gap: 8px;

  .action-text {
    color: #86909c;
    font-size: 14px;
  }

  .back-login-link {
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

.register-footer {
  text-align: center;
  margin-top: 40px;
  font-size: 13px;
  color: #c9cdd4; /* 页脚淡灰 */
  letter-spacing: 1px;
}
</style>
