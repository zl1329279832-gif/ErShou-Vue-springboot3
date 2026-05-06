<template>
  <div class="front-page pay-return-page">
    <section class="front-card result-card">
      <div class="result-icon" :class="{ pending: checking, error: failed }">{{ resultIcon }}</div>
      <div class="hero-badge">支付结果</div>
      <h1>{{ title }}</h1>
      <p>{{ description }}</p>
      <div class="actions">
        <el-button type="primary" class="primary-btn" @click="$router.push('/front/orders')">我的订单</el-button>
        <el-button class="ghost-btn" @click="$router.push('/front/home')">返回首页</el-button>
      </div>
    </section>
  </div>
</template>

<script>
import { confirmAlipayReturn } from '@/api/ershou/pay'

export default {
  name: 'FrontPayReturn',
  data() {
    return {
      checking: false,
      failed: false
    }
  },
  computed: {
    resultIcon() {
      if (this.checking) return '...'
      return this.failed ? '!' : '✓'
    },
    title() {
      if (this.checking) return '正在确认支付结果'
      return this.failed ? '支付结果确认失败' : '支付成功，订单已更新'
    },
    description() {
      if (this.checking) return '正在根据支付宝同步返回参数确认订单状态，请稍候。'
      return this.failed ? '请稍后到我的订单查看结果，或联系管理员检查支付宝回调日志。' : '已完成同步确认，最终结果仍以支付宝异步通知为准。'
    }
  },
  created() {
    this.confirmReturn()
  },
  methods: {
    confirmReturn() {
      const query = this.$route.query || {}
      if (!query.out_trade_no || !query.trade_no || !query.total_amount || !query.sign) {
        return
      }
      this.checking = true
      confirmAlipayReturn(query).then(() => {
        this.failed = false
      }).catch(() => {
        this.failed = true
      }).finally(() => {
        this.checking = false
      })
    }
  }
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

.result-icon.pending {
  background: linear-gradient(135deg, #4d8bff, #7aa8ff);
}

.result-icon.error {
  background: linear-gradient(135deg, #ff6b3d, #f56c6c);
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
