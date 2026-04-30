<template>
  <div v-loading="loading">
    <el-page-header @back="$router.push('/front/home')" content="商品详情" class="mb16" />
    <el-row :gutter="20" v-if="goods">
      <el-col :span="10">
        <el-carousel height="280px" v-if="imageList.length">
          <el-carousel-item v-for="(img, i) in imageList" :key="i">
            <img :src="img" class="slide-img" alt="" />
          </el-carousel-item>
        </el-carousel>
        <div v-else class="no-img">暂无图片</div>
      </el-col>
      <el-col :span="14">
        <h2>{{ goods.title }}</h2>
        <p class="price">￥{{ goods.price }}</p>
        <p>成色：{{ goods.qualityTag || '-' }} | 分类：{{ goods.categoryName }}</p>
        <p>卖家：{{ goods.sellerNickName }}</p>
        <p>状态：{{ saleLabel(goods.saleStatus) }}</p>
        <div class="actions">
          <el-button v-if="token && !isSeller" type="warning" :disabled="!canBuy" @click="toggleFav">{{ goods.favorited ? '取消收藏' : '收藏' }}</el-button>
          <el-button v-if="token && !isSeller" type="primary" :disabled="!canBuy" :loading="orderLoading" @click="buy">立即购买</el-button>
          <el-button size="small" @click="copyLink">复制链接</el-button>
        </div>
      </el-col>
    </el-row>
    <el-card v-if="goods" header="商品描述" shadow="never" class="mt16">
      <div v-html="goods.description"></div>
    </el-card>
  </div>
</template>

<script>
import { getPublicGoods } from '@/api/ershou/goods'
import { addFavorite, removeFavorite } from '@/api/ershou/favorite'
import { createOrder } from '@/api/ershou/order'
import { getToken } from '@/utils/auth'

export default {
  name: 'FrontGoodsDetail',
  data() {
    return { loading: false, goods: null, orderLoading: false }
  },
  computed: {
    token() {
      return getToken()
    },
    isSeller() {
      if (!this.goods || !this.token) return false
      const uid = this.$store.getters.id
      return uid && String(this.goods.sellerUserId) === String(uid)
    },
    canBuy() {
      if (!this.goods) return false
      return this.goods.saleStatus === '1' && this.goods.auditStatus === '1'
    },
    imageList() {
      if (!this.goods || !this.goods.images) return []
      return this.goods.images.split(',').filter(Boolean).map(u =>
        u.startsWith('http') ? u : process.env.VUE_APP_BASE_API + u
      )
    }
  },
  watch: {
    '$route.params.id': 'fetch'
  },
  created() {
    this.fetch()
  },
  methods: {
    saleLabel(s) {
      const m = { '0': '已下架', '1': '在售', '2': '交易中', '3': '已售出' }
      return m[s] || s
    },
    fetch() {
      const id = this.$route.params.id
      this.loading = true
      getPublicGoods(id).then(res => {
        this.goods = res.data
      }).finally(() => { this.loading = false })
    },
    toggleFav() {
      if (!this.goods) return
      const id = this.goods.goodsId
      const api = this.goods.favorited ? removeFavorite : addFavorite
      api(id).then(() => {
        this.$message.success('操作成功')
        this.fetch()
      })
    },
    buy() {
      if (!this.goods) return
      this.$confirm('确认创建订单？', '提示', { type: 'warning' }).then(() => {
        this.orderLoading = true
        createOrder(this.goods.goodsId).then(res => {
          this.$router.push({ path: '/front/orders', query: { highlight: res.data.orderId } })
          this.$message.success('订单已创建，请在「我的订单」中支付')
        }).finally(() => { this.orderLoading = false })
      }).catch(() => {})
    },
    copyLink() {
      const url = window.location.href
      navigator.clipboard.writeText(url).then(() => this.$message.success('已复制')).catch(() => {
        this.$message.info(url)
      })
    }
  }
}
</script>

<style scoped>
.mb16 { margin-bottom: 16px; }
.mt16 { margin-top: 16px; }
.slide-img { width: 100%; height: 280px; object-fit: contain; background: #fafafa; }
.no-img { height: 280px; background: #eee; display: flex; align-items: center; justify-content: center; color: #999; }
.price { font-size: 22px; color: #f56c6c; font-weight: 700; }
.actions { margin-top: 16px; }
</style>