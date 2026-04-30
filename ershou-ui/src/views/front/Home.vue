<template>
  <div class="home-page" v-loading="initialLoading">
    <section class="front-hero">
      <div class="hero-copy">
        <div class="hero-badge">校园闲置流转站</div>
        <h1>发现同学身边的好物</h1>
        <p>教材、数码、生活用品、运动装备，发布与购买都更轻松，让闲置继续发挥价值。</p>
        <div class="hero-actions">
          <el-button type="primary" class="primary-btn" @click="$router.push(token ? '/front/publish' : '/login')">
            {{ token ? '发布闲置' : '登录后发布' }}
          </el-button>
          <el-button class="ghost-btn" @click="scrollToGoods">浏览商品</el-button>
        </div>
      </div>
      <div class="hero-stats">
        <div class="stat-card">
          <strong>{{ total }}</strong>
          <span>在售好物</span>
        </div>
        <div class="stat-card">
          <strong>{{ categories.length }}</strong>
          <span>分类频道</span>
        </div>
        <div class="stat-card">
          <strong>24h</strong>
          <span>快速流转</span>
        </div>
      </div>
    </section>

    <el-alert v-if="notices.length" type="info" show-icon closable class="notice-card">
      <div v-for="n in notices" :key="n.noticeId" class="notice-line">
        <strong>{{ n.noticeTitle }}</strong>
        <span v-if="token" class="ml8">
          <el-button type="text" size="mini" v-if="!n.isRead" @click="markRead(n.noticeId)">标为已读</el-button>
        </span>
      </div>
    </el-alert>

    <section class="front-card search-panel">
      <div>
        <div class="section-kicker">Search</div>
        <h2>按分类或关键词筛选</h2>
      </div>
      <el-form :inline="true" size="small" class="search-form" @submit.native.prevent="reloadGoods">
        <el-form-item label="分类">
          <treeselect
            v-model="query.categoryId"
            :options="categories"
            :normalizer="categoryNormalizer"
            placeholder="全部分类"
            clearable
            class="category-select"
            @input="reloadGoods"
          />
        </el-form-item>
        <el-form-item label="关键词">
          <el-input v-model="query.title" placeholder="搜索标题 / 描述" clearable class="keyword-input" @keyup.enter.native="reloadGoods" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" class="search-btn" @click="reloadGoods">搜索</el-button>
          <el-button class="reset-btn" @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </section>

    <section v-if="quickCategories.length" class="category-strip">
      <button
        v-for="item in quickCategories"
        :key="item.categoryId"
        type="button"
        :class="['category-chip', { active: query.categoryId === item.categoryId }]"
        @click="selectCategory(item.categoryId)"
      >
        {{ item.categoryName }}
      </button>
    </section>

    <section ref="goodsSection" class="goods-section">
      <div class="section-head">
        <div>
          <div class="section-kicker">Market</div>
          <h2>最新上架</h2>
        </div>
        <span class="result-count">已展示 {{ goodsRows.length }} / {{ total }} 件</span>
      </div>

      <el-row :gutter="18">
        <el-col v-for="g in goodsRows" :key="g.goodsId" :xs="24" :sm="12" :md="8" :lg="6" class="mb18">
          <article class="goods-card" @click="goDetail(g.goodsId)">
            <div class="thumb" :style="thumbStyle(g)">
              <span v-if="!hasImage(g)" class="empty-thumb">暂无图片</span>
              <span v-if="g.qualityTag" class="quality-tag">{{ g.qualityTag }}</span>
            </div>
            <div class="goods-body">
              <div class="goods-category">{{ g.categoryName || '校园好物' }}</div>
              <h3>{{ g.title }}</h3>
              <p class="goods-desc">{{ plainText(g.description) || '卖家暂未填写更多描述，点击查看商品详情。' }}</p>
              <div class="goods-meta">
                <span class="price">￥{{ g.price }}</span>
                <span class="seller">{{ g.sellerNickName || '校园卖家' }}</span>
              </div>
              <div class="goods-footer">
                <span class="status-dot">在售</span>
                <span class="detail-link">查看详情</span>
              </div>
            </div>
          </article>
        </el-col>
      </el-row>

      <el-empty v-if="!initialLoading && goodsRows.length === 0" description="暂无商品，换个关键词试试" />
      <div v-if="goodsRows.length" class="load-state">
        <span v-if="loadingMore">正在加载更多好物...</span>
        <span v-else-if="finished">已经到底啦，去发布你的闲置吧</span>
        <span v-else>继续下滑查看更多</span>
      </div>
    </section>
  </div>
</template>

<script>
import { listPublicCategory } from '@/api/ershou/category'
import { listPublicGoods } from '@/api/ershou/goods'
import { listNoticeTop, markNoticeRead } from '@/api/system/notice'
import { getToken } from '@/utils/auth'
import Treeselect from '@riophae/vue-treeselect'
import '@riophae/vue-treeselect/dist/vue-treeselect.css'

export default {
  name: 'FrontHome',
  components: { Treeselect },
  data() {
    return {
      initialLoading: false,
      loadingMore: false,
      finished: false,
      categories: [],
      goodsRows: [],
      total: 0,
      notices: [],
      query: { pageNum: 1, pageSize: 12, categoryId: undefined, title: undefined }
    }
  },
  computed: {
    token() {
      return getToken()
    },
    quickCategories() {
      return (this.categories || []).slice(0, 8)
    }
  },
  created() {
    this.loadCategories()
    this.loadGoods(true)
    this.loadNotices()
  },
  mounted() {
    window.addEventListener('scroll', this.handleScroll, { passive: true })
  },
  beforeDestroy() {
    window.removeEventListener('scroll', this.handleScroll)
  },
  methods: {
    hasImage(g) {
      return !!(g.images || '').split(',')[0]
    },
    thumbStyle(g) {
      const url = (g.images || '').split(',')[0]
      if (!url) {
        return {}
      }
      const full = url.startsWith('http') ? url : process.env.VUE_APP_BASE_API + url
      return { backgroundImage: `url(${full})` }
    },
    plainText(html) {
      if (!html) return ''
      return String(html).replace(/<[^>]+>/g, '').replace(/&nbsp;/g, ' ').trim().slice(0, 48)
    },
    goDetail(id) {
      this.$router.push('/front/detail/' + id)
    },
    scrollToGoods() {
      this.$refs.goodsSection && this.$refs.goodsSection.scrollIntoView({ behavior: 'smooth', block: 'start' })
    },
    handleScroll() {
      const distanceToBottom = document.documentElement.scrollHeight - window.innerHeight - window.scrollY
      if (distanceToBottom < 220) {
        this.loadMore()
      }
    },
    selectCategory(categoryId) {
      this.query.categoryId = this.query.categoryId === categoryId ? undefined : categoryId
      this.reloadGoods()
    },
    resetQuery() {
      this.query = { pageNum: 1, pageSize: this.query.pageSize, categoryId: undefined, title: undefined }
      this.reloadGoods()
    },
    reloadGoods() {
      this.query.pageNum = 1
      this.finished = false
      this.loadGoods(true)
    },
    loadMore() {
      if (this.initialLoading || this.loadingMore || this.finished) return
      if (this.total > 0 && this.goodsRows.length >= this.total) {
        this.finished = true
        return
      }
      this.query.pageNum += 1
      this.loadGoods(false)
    },
    categoryNormalizer(node) {
      return {
        id: node.categoryId,
        label: node.categoryName,
        children: node.children && node.children.length ? node.children : undefined
      }
    },
    loadCategories() {
      listPublicCategory().then(res => {
        this.categories = res.data || []
      })
    },
    loadGoods(reset = false) {
      if (reset) {
        this.initialLoading = true
      } else {
        this.loadingMore = true
      }
      listPublicGoods(this.query).then(res => {
        const rows = res.rows || []
        this.total = res.total || 0
        this.goodsRows = reset ? rows : this.goodsRows.concat(rows)
        this.finished = this.goodsRows.length >= this.total || rows.length === 0
      }).catch(() => {
        if (!reset) {
          this.query.pageNum = Math.max(1, this.query.pageNum - 1)
        }
      }).finally(() => {
        this.initialLoading = false
        this.loadingMore = false
      })
    },
    loadNotices() {
      if (!getToken()) {
        this.notices = []
        return
      }
      listNoticeTop().then(res => {
        this.notices = res.data || []
      }).catch(() => { this.notices = [] })
    },
    markRead(id) {
      markNoticeRead(id).then(() => this.loadNotices())
    }
  }
}
</script>

<style scoped>
.home-page {
  color: #172b4d;
}

.front-hero {
  min-height: 360px;
  display: grid;
  grid-template-columns: minmax(0, 1.15fr) 360px;
  gap: 28px;
  align-items: stretch;
  padding: 42px;
  border-radius: 32px;
  border: 1px solid rgba(255, 255, 255, 0.78);
  background:
    linear-gradient(145deg, rgba(255, 255, 255, 0.9), rgba(238, 255, 248, 0.72)),
    url("../../assets/images/login-background.jpg") center/cover;
  background-blend-mode: screen;
  box-shadow: 0 24px 70px rgba(43, 84, 121, 0.14);
}

.front-card {
  background: rgba(255, 255, 255, 0.84);
  border: 1px solid rgba(255, 255, 255, 0.78);
  border-radius: 24px;
  box-shadow: 0 18px 42px rgba(43, 84, 121, 0.08);
}

.hero-badge,
.section-kicker {
  display: inline-flex;
  align-items: center;
  padding: 8px 14px;
  border-radius: 999px;
  color: #119f73;
  font-size: 13px;
  font-weight: 800;
  background: rgba(24, 184, 133, 0.1);
}

.hero-copy h1 {
  max-width: 580px;
  margin: 28px 0 16px;
  font-size: 44px;
  line-height: 1.14;
  letter-spacing: -1px;
}

.hero-copy p {
  max-width: 620px;
  margin: 0;
  color: #557077;
  font-size: 16px;
  line-height: 1.9;
}

.hero-actions {
  display: flex;
  gap: 12px;
  margin-top: 34px;
}

.primary-btn {
  border: none;
  border-radius: 14px;
  padding: 13px 24px;
  font-weight: 700;
  background: linear-gradient(135deg, #18b885, #4d8bff);
  box-shadow: 0 14px 28px rgba(24, 184, 133, 0.22);
}

.ghost-btn,
.reset-btn {
  border-radius: 14px;
  color: #2f78ff;
  border-color: rgba(47, 120, 255, 0.22);
  background: rgba(255, 255, 255, 0.72);
}

.hero-stats {
  display: grid;
  gap: 14px;
  align-content: center;
}

.stat-card {
  padding: 22px;
  border-radius: 22px;
  background: rgba(255, 255, 255, 0.74);
  border: 1px solid rgba(255, 255, 255, 0.86);
}

.stat-card strong {
  display: block;
  color: #172b4d;
  font-size: 30px;
  line-height: 1.1;
}

.stat-card span {
  display: block;
  margin-top: 8px;
  color: #6b7d86;
}

.notice-card,
.search-panel,
.goods-section {
  margin-top: 22px;
}

.notice-card {
  border-radius: 18px;
}

.notice-line {
  margin-bottom: 4px;
}

.ml8 {
  margin-left: 8px;
}

.search-panel {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 18px;
  padding: 24px;
}

.search-panel h2,
.section-head h2 {
  margin: 10px 0 0;
  color: #172b4d;
  font-size: 24px;
}

.search-form {
  display: flex;
  flex-wrap: wrap;
  justify-content: flex-end;
}

.category-select {
  width: 220px;
}

.keyword-input {
  width: 220px;
}

.search-btn {
  border: none;
  border-radius: 12px;
  background: linear-gradient(135deg, #18b885, #4d8bff);
}

.category-strip {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin-top: 18px;
}

.category-chip {
  padding: 10px 16px;
  border: 1px solid rgba(24, 184, 133, 0.16);
  border-radius: 999px;
  color: #557077;
  background: rgba(255, 255, 255, 0.76);
  cursor: pointer;
  transition: all 0.2s ease;
}

.category-chip:hover,
.category-chip.active {
  color: #119f73;
  background: rgba(24, 184, 133, 0.12);
  box-shadow: 0 10px 22px rgba(24, 184, 133, 0.12);
}

.section-head {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  margin-bottom: 18px;
}

.result-count,
.load-state {
  color: #7a8a96;
  font-weight: 600;
}

.mb18 {
  margin-bottom: 18px;
}

.goods-card {
  height: 100%;
  overflow: hidden;
  border-radius: 24px;
  background: rgba(255, 255, 255, 0.88);
  border: 1px solid rgba(255, 255, 255, 0.8);
  box-shadow: 0 16px 38px rgba(43, 84, 121, 0.1);
  cursor: pointer;
  transition: transform 0.22s ease, box-shadow 0.22s ease;
}

.goods-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 22px 50px rgba(43, 84, 121, 0.16);
}

.thumb {
  position: relative;
  height: 176px;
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

.quality-tag {
  position: absolute;
  top: 12px;
  right: 12px;
  padding: 6px 10px;
  border-radius: 999px;
  color: #119f73;
  font-size: 12px;
  font-weight: 700;
  background: rgba(255, 255, 255, 0.86);
}

.goods-body {
  padding: 16px 18px 18px;
}

.goods-category {
  margin-bottom: 8px;
  color: #119f73;
  font-size: 12px;
  font-weight: 700;
}

.goods-body h3 {
  margin: 0 0 10px;
  min-height: 44px;
  color: #172b4d;
  font-size: 16px;
  line-height: 1.45;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.goods-desc {
  min-height: 38px;
  margin: 0 0 14px;
  color: #7a8a96;
  font-size: 13px;
  line-height: 1.45;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.goods-meta,
.goods-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
}

.price {
  color: #ff6b3d;
  font-size: 20px;
  font-weight: 800;
}

.seller {
  color: #8aa1a8;
  font-size: 13px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.goods-footer {
  margin-top: 14px;
  padding-top: 12px;
  border-top: 1px solid #eef3f4;
}

.status-dot {
  color: #119f73;
  font-size: 12px;
  font-weight: 700;
}

.status-dot::before {
  content: "";
  display: inline-block;
  width: 7px;
  height: 7px;
  margin-right: 6px;
  border-radius: 50%;
  background: #18b885;
}

.detail-link {
  color: #2f78ff;
  font-size: 13px;
  font-weight: 700;
}

.load-state {
  padding: 24px 0 8px;
  text-align: center;
}

@media (max-width: 920px) {
  .front-hero {
    grid-template-columns: 1fr;
    padding: 30px;
  }

  .hero-copy h1 {
    font-size: 34px;
  }

  .hero-stats {
    grid-template-columns: repeat(3, 1fr);
  }

  .search-panel {
    align-items: stretch;
    flex-direction: column;
  }

  .search-form {
    justify-content: flex-start;
  }
}

@media (max-width: 560px) {
  .front-hero {
    padding: 24px;
    border-radius: 24px;
  }

  .hero-actions,
  .hero-stats {
    grid-template-columns: 1fr;
    flex-direction: column;
  }

  .category-select,
  .keyword-input {
    width: 100%;
  }
}
</style>
