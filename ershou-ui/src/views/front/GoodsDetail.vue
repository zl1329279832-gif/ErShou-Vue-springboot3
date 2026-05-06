<template>
  <div class="front-page detail-page" v-loading="loading">
    <section class="front-hero compact">
      <div>
        <el-button class="ghost-btn" icon="el-icon-arrow-left" @click="$router.push('/front/home')">返回首页</el-button>
        <div class="hero-badge">商品详情</div>
        <h1>{{ goods ? goods.title : '商品详情' }}</h1>
        <p>查看商品图片、卖家信息和交易状态，确认无误后再收藏或下单。</p>
      </div>
    </section>

    <el-row v-if="goods" :gutter="22">
      <el-col :xs="24" :md="11" class="mb18">
        <section class="front-card media-card">
          <el-carousel height="360px" v-if="imageList.length" indicator-position="outside">
            <el-carousel-item v-for="(img, i) in imageList" :key="i">
              <img :src="img" class="slide-img" alt="" />
            </el-carousel-item>
          </el-carousel>
          <div v-else class="no-img">暂无图片</div>
        </section>
      </el-col>
      <el-col :xs="24" :md="13" class="mb18">
        <section class="front-card info-card">
          <div class="status-row">
            <span class="status-pill">{{ saleLabel(goods.saleStatus) }}</span>
            <span class="category-pill">{{ goods.categoryName || '校园好物' }}</span>
          </div>
          <h2>{{ goods.title }}</h2>
          <div class="price">￥{{ goods.price }}</div>
          <div class="info-grid">
            <div>
              <span>成色</span>
              <strong>{{ goods.qualityTag || '-' }}</strong>
            </div>
            <div>
              <span>卖家</span>
              <strong>{{ goods.sellerNickName || '校园卖家' }}</strong>
            </div>
            <div>
              <span>库存</span>
              <strong>{{ goods.stock || 1 }}</strong>
            </div>
          </div>
          <div class="actions">
            <el-button v-if="token && !isSeller" class="ghost-btn" :disabled="!canBuy" @click="toggleFav">
              {{ goods.favorited ? '取消收藏' : '收藏商品' }}
            </el-button>
            <el-button v-if="token && !isSeller" class="ghost-btn" :loading="chatLoading" @click="contactSeller">联系卖家</el-button>
            <el-button v-if="token && !isSeller" type="primary" class="primary-btn" :disabled="!canBuy" :loading="orderLoading" @click="buy">立即购买</el-button>
            <el-button v-if="!token" type="primary" class="primary-btn" @click="$router.push('/login')">登录后购买</el-button>
            <el-button v-if="!token" class="ghost-btn" @click="$router.push('/login')">登录后联系</el-button>
            <el-button class="ghost-btn" @click="copyLink">复制链接</el-button>
          </div>
          <div v-if="isSeller" class="seller-tip">这是你发布的商品，无法购买自己的商品。</div>
        </section>
      </el-col>
    </el-row>

    <section v-if="goods" class="front-card desc-card">
      <div class="section-kicker">Description</div>
      <h2>商品描述</h2>
      <div v-if="goods.description" class="desc-content rich-content" v-html="goods.description"></div>
      <div v-else class="desc-empty">卖家暂未填写商品描述。</div>
    </section>
  </div>
</template>

<script>
import { getPublicGoods } from '@/api/ershou/goods'
import { addFavorite, removeFavorite } from '@/api/ershou/favorite'
import { createOrder } from '@/api/ershou/order'
import { createChatSession } from '@/api/ershou/chat'
import { getToken } from '@/utils/auth'

export default {
  name: 'FrontGoodsDetail',
  data() {
    return { loading: false, goods: null, orderLoading: false, chatLoading: false }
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
    contactSeller() {
      if (!this.goods) return
      this.chatLoading = true
      createChatSession(this.goods.goodsId).then(res => {
        this.$router.push({ path: '/front/chat', query: { sessionId: res.data.sessionId } })
      }).finally(() => { this.chatLoading = false })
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
.front-page {
  color: #172b4d;
}

.front-hero {
  margin-bottom: 22px;
  padding: 34px;
  border-radius: 28px;
  border: 1px solid rgba(255, 255, 255, 0.78);
  background:
    linear-gradient(145deg, rgba(255, 255, 255, 0.92), rgba(238, 255, 248, 0.76)),
    url("../../assets/images/login-background.jpg") center/cover;
  background-blend-mode: screen;
  box-shadow: 0 24px 70px rgba(43, 84, 121, 0.14);
}

.front-hero h1 {
  margin: 16px 0 10px;
  font-size: 32px;
}

.front-hero p {
  margin: 0;
  color: #557077;
  line-height: 1.8;
}

.front-card {
  border-radius: 24px;
  background: rgba(255, 255, 255, 0.86);
  border: 1px solid rgba(255, 255, 255, 0.8);
  box-shadow: 0 16px 38px rgba(43, 84, 121, 0.1);
}

.hero-badge,
.section-kicker {
  display: inline-flex;
  align-items: center;
  margin-top: 18px;
  padding: 8px 14px;
  border-radius: 999px;
  color: #119f73;
  font-size: 13px;
  font-weight: 800;
  background: rgba(24, 184, 133, 0.1);
}

.media-card {
  overflow: hidden;
  padding: 14px;
}

.slide-img {
  width: 100%;
  height: 360px;
  object-fit: contain;
  border-radius: 18px;
  background: #f6faf9;
}

.no-img {
  height: 360px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 18px;
  color: #8aa1a8;
  background: linear-gradient(135deg, rgba(24, 184, 133, 0.12), rgba(77, 139, 255, 0.12));
}

.info-card {
  padding: 28px;
}

.status-row {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

.status-pill,
.category-pill {
  padding: 7px 12px;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 700;
}

.status-pill {
  color: #119f73;
  background: rgba(24, 184, 133, 0.12);
}

.category-pill {
  color: #2f78ff;
  background: rgba(47, 120, 255, 0.1);
}

.info-card h2 {
  margin: 22px 0 12px;
  font-size: 28px;
  line-height: 1.35;
}

.price {
  color: #ff6b3d;
  font-size: 32px;
  font-weight: 800;
}

.info-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 12px;
  margin: 26px 0;
}

.info-grid div {
  padding: 16px;
  border-radius: 18px;
  background: #f7fbfa;
}

.info-grid span {
  display: block;
  color: #8aa1a8;
  font-size: 12px;
  margin-bottom: 8px;
}

.info-grid strong {
  color: #172b4d;
}

.actions {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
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

.seller-tip {
  margin-top: 14px;
  color: #8aa1a8;
}

.desc-card {
  padding: 28px;
}

.desc-card h2 {
  margin: 12px 0 18px;
}

.desc-content {
  color: #52656f;
  line-height: 1.9;
}

.desc-empty {
  color: #8aa1a8;
}

.rich-content ::v-deep p {
  margin: 0 0 12px;
}

.rich-content ::v-deep img {
  max-width: 100%;
  height: auto;
  border-radius: 12px;
}

.rich-content ::v-deep table {
  width: 100%;
  border-collapse: collapse;
}

.rich-content ::v-deep th,
.rich-content ::v-deep td {
  padding: 8px 10px;
  border: 1px solid #e5eeee;
}

.rich-content ::v-deep ul,
.rich-content ::v-deep ol {
  padding-left: 22px;
}

.mb18 {
  margin-bottom: 18px;
}

@media (max-width: 720px) {
  .front-hero,
  .info-card,
  .desc-card {
    padding: 22px;
  }

  .info-grid {
    grid-template-columns: 1fr;
  }
}
</style>
