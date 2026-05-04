<template>
  <div class="welcome-container">
    <div class="welcome-card fade-in-up">
      <div class="welcome-box">
        <div class="icon-wrapper fade-in-up delay-1">
          <i class="el-icon-data-analysis"></i>
        </div>

        <h1 class="welcome-title fade-in-up delay-1">欢迎使用 智慧餐饮管理系统</h1>
        <p class="welcome-desc fade-in-up delay-2">
          安全 · 高效 · 智能 · 稳定，一站式餐饮数字化运营管理平台
        </p>

        <div class="split-line fade-in-up delay-2"></div>

        <div class="info-grid fade-in-up delay-3">
          <div class="info-card">
            <i class="el-icon-user class-icon"></i>
            <div class="info-content">
              <span class="label">当前账号</span>
              <span class="value">{{ username }}</span>
            </div>
          </div>

          <div class="info-card">
            <i class="el-icon-time class-icon"></i>
            <div class="info-content">
              <span class="label">登录时间</span>
              <span class="value">{{ nowTime }}</span>
            </div>
          </div>

          <div class="info-card">
            <i class="el-icon-cpu class-icon"></i>
            <div class="info-content">
              <span class="label">系统版本</span>
              <span class="value">V1.0 专属版</span>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: "Dashboard",
  data() {
    return {
      username: "",
      nowTime: ""
    };
  },
  mounted() {
    // 获取当前登录用户名（若依全局用户信息）
    this.username = this.$store.state.user.name || "管理员";
    // 获取当前时间
    this.setTime();
    this.timer = setInterval(() => {
      this.setTime();
    }, 1000);
  },
  beforeDestroy() {
    clearInterval(this.timer);
  },
  methods: {
    setTime() {
      const date = new Date();
      const y = date.getFullYear();
      const m = this.addZero(date.getMonth() + 1);
      const d = this.addZero(date.getDate());
      const h = this.addZero(date.getHours());
      const min = this.addZero(date.getMinutes());
      const s = this.addZero(date.getSeconds());
      this.nowTime = `${y}-${m}-${d} ${h}:${min}:${s}`;
    },
    addZero(num) {
      return num < 10 ? "0" + num : num;
    }
  }
};
</script>

<style scoped>
/* ---------------- 基础动画 ---------------- */
@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(20px);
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
.delay-1 { animation-delay: 0.1s; }
.delay-2 { animation-delay: 0.2s; }
.delay-3 { animation-delay: 0.3s; }

/* ---------------- 容器与卡片 ---------------- */
.welcome-container {
  width: 100%;
  height: calc(100vh - 92px);
  background-color: #f4f5f7; /* 更柔和的后台底色 */
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20px;
  box-sizing: border-box;
}

.welcome-card {
  width: 100%;
  max-width: 800px;
  background: #ffffff;
  padding: 60px 40px;
  border-radius: 24px;
  box-shadow: 0 12px 32px rgba(0, 0, 0, 0.04); /* 极度柔和的高级阴影 */
  transition: transform 0.3s ease;
}

.welcome-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 16px 40px rgba(0, 0, 0, 0.08);
}

.welcome-box {
  text-align: center;
}

/* ---------------- 图标与标题区 ---------------- */
.icon-wrapper {
  width: 88px;
  height: 88px;
  margin: 0 auto 24px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(16, 185, 129, 0.1); /* 智慧绿浅色底 */
  border-radius: 50%;
  color: #10b981; /* 智慧绿 */
  font-size: 42px;
  transition: all 0.3s ease;
}

.icon-wrapper:hover {
  background: #10b981;
  color: #ffffff;
  transform: scale(1.05);
  box-shadow: 0 8px 20px rgba(16, 185, 129, 0.3);
}

.welcome-title {
  font-size: 32px;
  color: #1d2129;
  margin: 0 0 16px 0;
  font-weight: 600;
  letter-spacing: 1px;
}

.welcome-desc {
  font-size: 16px;
  color: #86909c;
  margin-bottom: 36px;
  letter-spacing: 2px;
}

.split-line {
  width: 60px;
  height: 4px;
  background: #2c9678; /* 智慧绿 */
  margin: 0 auto 40px;
  border-radius: 2px;
  opacity: 0.8;
}

/* ---------------- 底部信息卡片组 ---------------- */
.info-grid {
  display: flex;
  justify-content: center;
  gap: 24px;
  flex-wrap: wrap;
}

.info-card {
  display: flex;
  align-items: center;
  background: #f8f9fa; /* 浅灰卡片底色 */
  padding: 16px 24px;
  border-radius: 12px;
  min-width: 200px;
  border: 1px solid transparent;
  transition: all 0.3s ease;
}

.info-card:hover {
  background: #ffffff;
  border-color: rgba(16, 185, 129, 0.3);
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.05);
}

.class-icon {
  font-size: 28px;
  color: #2c9678;
  margin-right: 16px;
  padding: 10px;
  background: rgba(16, 185, 129, 0.08);
  border-radius: 8px;
}

.info-content {
  display: flex;
  flex-direction: column;
  text-align: left;
}

.info-content .label {
  font-size: 13px;
  color: #86909c;
  margin-bottom: 4px;
}

.info-content .value {
  font-size: 15px;
  color: #1d2129;
  font-weight: 600;
  font-family: monospace; /* 让时间和英文显示更工整 */
}
</style>
