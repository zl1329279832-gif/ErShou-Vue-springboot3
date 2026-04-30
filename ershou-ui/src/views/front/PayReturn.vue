<template>
  <div class="front-page pay-return-page">
    <section class="front-card result-card">
      <div class="result-icon">✓</div>
      <div class="hero-badge">支付结果</div>
      <h1>已从支付宝沙箱同步跳转返回</h1>
      <p>最终支付结果以服务端异步通知为准，请到我的订单查看最新状态。</p>
      <div class="actions">
        <el-button type="primary" class="primary-btn" @click="$router.push('/front/orders')">我的订单</el-button>
        <el-button class="ghost-btn" @click="$router.push('/front/home')">返回首页</el-button>
      </div>
    </section>
  </div>
</template>

<script>
export default {
  name: 'FrontPayReturn'
}
</script>

<style scoped>
.front-page {
  color: #172b4d;
}

.front-card {
  border-radius: 28px;
  background:
    linear-gradient(145deg, rgba(255, 255, 255, 0.92), rgba(238, 255, 248, 0.76)),
    url("../../assets/images/login-background.jpg") center/cover;
  background-blend-mode: screen;
  border: 1px solid rgba(255, 255, 255, 0.8);
  box-shadow: 0 24px 70px rgba(43, 84, 121, 0.14);
}

.result-card {
  max-width: 680px;
  margin: 60px auto;
  padding: 46px;
  text-align: center;
}

.result-icon {
  width: 72px;
  height: 72px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  border-radius: 24px;
  color: #fff;
  font-size: 36px;
  font-weight: 800;
  background: linear-gradient(135deg, #18b885, #4d8bff);
  box-shadow: 0 14px 28px rgba(24, 184, 133, 0.22);
}

.hero-badge {
  display: inline-flex;
  margin-top: 22px;
  padding: 8px 14px;
  border-radius: 999px;
  color: #119f73;
  font-size: 13px;
  font-weight: 800;
  background: rgba(24, 184, 133, 0.1);
}

h1 {
  margin: 18px 0 12px;
}

p {
  margin: 0;
  color: #557077;
}

.actions {
  display: flex;
  justify-content: center;
  gap: 10px;
  margin-top: 28px;
}

.primary-btn {
  border: none;
  border-radius: 14px;
  font-weight: 700;
  background: linear-gradient(135deg, #18b885, #4d8bff);
}

.ghost-btn {
  border-radius: 14px;
  color: #2f78ff;
  border-color: rgba(47, 120, 255, 0.22);
  background: rgba(255, 255, 255, 0.72);
}
</style>
