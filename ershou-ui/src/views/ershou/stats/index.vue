<template>
  <div class="app-container" v-loading="loading">
    <el-row :gutter="16">
      <el-col :span="6" v-for="c in cards" :key="c.k">
        <el-card><div class="n">{{ stats[c.k] }}</div><div class="t">{{ c.t }}</div></el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script>
import { getDashboard } from '@/api/ershou/stats'

export default {
  name: 'ErshouStats',
  data() {
    return {
      loading: false,
      stats: {},
      cards: [
        { k: 'userTotal', t: '用户总数' },
        { k: 'goodsTotal', t: '商品总数' },
        { k: 'goodsPendingAudit', t: '待审核商品' },
        { k: 'orderTotal', t: '订单总数' },
        { k: 'orderPendingPay', t: '待支付订单' },
        { k: 'orderCompleted', t: '已完成订单' },
        { k: 'orderPaySuccess', t: '已支付订单' },
        { k: 'categoryTotal', t: '分类数' },
        { k: 'goodsRecentCount', t: '近7日上新' }
      ]
    }
  },
  created() {
    this.loading = true
    getDashboard(7).then(res => {
      this.stats = res.data || {}
    }).finally(() => { this.loading = false })
  }
}
</script>

<style scoped>
.n { font-size: 24px; font-weight: 700; color: #409EFF; }
.t { color: #909399; margin-top: 6px; }
</style>