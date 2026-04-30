<template>
  <div class="front-page favorites-page" v-loading="loading">
    <section class="front-hero">
      <el-button class="ghost-btn" icon="el-icon-arrow-left" @click="$router.push('/front/home')">返回首页</el-button>
      <div class="hero-badge">我的收藏</div>
      <h1>收藏夹里的心动好物</h1>
      <p>统一查看已收藏商品，快速打开详情或移出收藏。</p>
    </section>

    <section class="favorites-grid" v-if="rows.length">
      <article v-for="item in rows" :key="item.goodsId" class="favorite-card">
        <div class="thumb" :style="thumbStyle(item.goods)">
          <span v-if="!hasImage(item.goods)" class="empty-thumb">暂无图片</span>
          <span class="status-pill">{{ saleLabel(item.goods && item.goods.saleStatus) }}</span>
        </div>
        <div class="card-body">
          <h3>{{ item.goods && item.goods.title }}</h3>
          <div class="meta">
            <span class="price">￥{{ item.goods && item.goods.price }}</span>
            <span>{{ item.goods && item.goods.qualityTag }}</span>
          </div>
          <div class="actions">
            <el-button type="primary" class="primary-btn" size="small" @click="$router.push('/front/detail/' + item.goodsId)">查看详情</el-button>
            <el-button class="ghost-btn" size="small" @click="remove(item.goodsId)">取消收藏</el-button>
          </div>
        </div>
      </article>
    </section>

    <el-empty v-else description="暂无收藏，去首页发现更多好物" />
  </div>
</template>

<script>
import { listFavorites, removeFavorite } from '@/api/ershou/favorite'

export default {
  name: 'FrontFavorites',
  data() {
    return { loading: false, rows: [] }
  },
  created() {
    this.load()
  },
  methods: {
    saleLabel(s) {
      const m = { '0': '已下架', '1': '在售', '2': '交易中', '3': '已售出' }
      return m[s] || '-'
    },
    hasImage(goods) {
      return !!(goods && goods.images && goods.images.split(',')[0])
    },
    thumbStyle(goods) {
      const url = goods && goods.images ? goods.images.split(',')[0] : ''
      if (!url) return {}
      const full = url.startsWith('http') ? url : process.env.VUE_APP_BASE_API + url
      return { backgroundImage: `url(${full})` }
    },
    load() {
      this.loading = true
      listFavorites().then(res => {
        this.rows = res.data || []
      }).finally(() => { this.loading = false })
    },
    remove(goodsId) {
      this.$confirm('确定取消收藏？', '提示', { type: 'warning' }).then(() => {
        removeFavorite(goodsId).then(() => {
          this.$message.success('已取消')
          this.load()
        })
      }).catch(() => {})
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
}

.hero-badge {
  display: inline-flex;
  margin-top: 18px;
  padding: 8px 14px;
  border-radius: 999px;
  color: #119f73;
  font-size: 13px;
  font-weight: 800;
  background: rgba(24, 184, 133, 0.1);
}

.favorites-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(250px, 1fr));
  gap: 18px;
}

.favorite-card {
  overflow: hidden;
  border-radius: 24px;
  background: rgba(255, 255, 255, 0.88);
  border: 1px solid rgba(255, 255, 255, 0.8);
  box-shadow: 0 16px 38px rgba(43, 84, 121, 0.1);
}

.thumb {
  position: relative;
  height: 170px;
  background:
    linear-gradient(135deg, rgba(24, 184, 133, 0.12), rgba(77, 139, 255, 0.12)),
    #e9f2f2;
  background-size: cover;
  background-position: center;
}

.empty-thumb {
  position: absolute;
  inset: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #8aa1a8;
}

.status-pill {
  position: absolute;
  top: 12px;
  right: 12px;
  padding: 6px 10px;
  border-radius: 999px;
  color: #119f73;
  font-size: 12px;
  font-weight: 700;
  background: rgba(255, 255, 255, 0.88);
}

.card-body {
  padding: 16px;
}

.card-body h3 {
  margin: 0 0 12px;
  min-height: 44px;
  line-height: 1.45;
}

.meta {
  display: flex;
  justify-content: space-between;
  color: #8aa1a8;
}

.price {
  color: #ff6b3d;
  font-size: 18px;
  font-weight: 800;
}

.actions {
  display: flex;
  gap: 10px;
  margin-top: 16px;
}

.primary-btn {
  border: none;
  border-radius: 12px;
  background: linear-gradient(135deg, #18b885, #4d8bff);
}

.ghost-btn {
  border-radius: 12px;
  color: #2f78ff;
  border-color: rgba(47, 120, 255, 0.22);
  background: rgba(255, 255, 255, 0.72);
}
</style>
