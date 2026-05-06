<template>
  <div class="front-page my-goods-page" v-loading="loading">
    <section class="front-hero compact">
      <div>
        <div class="hero-badge">My Listings</div>
        <h1>我的发布</h1>
        <p>查看自己发布的商品、审核进度和上架状态，及时处理未通过审核或已下架的商品。</p>
      </div>
      <el-button type="primary" class="primary-btn" @click="$router.push('/front/publish')">继续发布</el-button>
    </section>

    <el-row :gutter="14" class="summary-row">
      <el-col v-for="item in summaryCards" :key="item.key" :xs="12" :sm="8" :md="4">
        <section class="summary-card">
          <span>{{ item.label }}</span>
          <strong>{{ item.value }}</strong>
        </section>
      </el-col>
    </el-row>

    <section class="front-card list-card">
      <div class="toolbar">
        <div>
          <h2>发布记录</h2>
          <p>共 {{ total }} 件商品</p>
        </div>
        <el-select v-model="query.auditStatus" clearable placeholder="审核状态" size="small" @change="refresh">
          <el-option label="待审核" value="0" />
          <el-option label="审核通过" value="1" />
          <el-option label="审核驳回" value="2" />
        </el-select>
      </div>

      <el-empty v-if="!rows.length" description="暂无发布记录，去发布第一件闲置吧" />
      <div v-else class="goods-list">
        <article v-for="item in rows" :key="item.goodsId" class="goods-card">
          <img :src="goodsImage(item)" alt="" />
          <div class="goods-main">
            <div class="goods-title">{{ item.title }}</div>
            <div class="goods-meta">
              <span>{{ item.categoryName || '未分类' }}</span>
              <span>{{ item.qualityTag || '成色未填写' }}</span>
              <span>{{ item.createTime || '-' }}</span>
            </div>
            <div v-if="item.auditRemark" class="audit-remark">审核备注：{{ item.auditRemark }}</div>
          </div>
          <div class="goods-side">
            <div class="price">￥{{ item.price }}</div>
            <div class="tags">
              <el-tag size="mini" :type="auditTagType(item.auditStatus)">{{ auditLabel(item.auditStatus) }}</el-tag>
              <el-tag size="mini" :type="saleTagType(item.saleStatus)">{{ saleLabel(item.saleStatus) }}</el-tag>
            </div>
            <div class="actions">
              <el-button type="text" @click="$router.push('/front/detail/' + item.goodsId)">查看</el-button>
              <el-button
                v-if="item.saleStatus === '1'"
                type="text"
                class="danger-text"
                @click="offline(item)"
              >下架</el-button>
            </div>
          </div>
        </article>
      </div>
      <div v-if="rows.length" class="load-state">
        <span v-if="loadingMore">正在加载更多...</span>
        <span v-else-if="finished">已经查询所有数据</span>
        <span v-else>向下滑动加载更多</span>
      </div>
    </section>
  </div>
</template>

<script>
import { listMyGoods, offlineGoods } from '@/api/ershou/goods'

export default {
  name: 'FrontMyGoods',
  data() {
    return {
      loading: false,
      loadingMore: false,
      finished: false,
      rows: [],
      total: 0,
      query: { pageNum: 1, pageSize: 5, auditStatus: undefined }
    }
  },
  computed: {
    summaryCards() {
      return [
        { key: 'all', label: '全部', value: this.rows.length },
        { key: 'pending', label: '待审核', value: this.countBy('auditStatus', '0') },
        { key: 'pass', label: '审核通过', value: this.countBy('auditStatus', '1') },
        { key: 'reject', label: '审核驳回', value: this.countBy('auditStatus', '2') },
        { key: 'sale', label: '在售', value: this.countBy('saleStatus', '1') },
        { key: 'sold', label: '已售出', value: this.countBy('saleStatus', '3') }
      ]
    }
  },
  created() {
    this.resetAndLoad()
  },
  mounted() {
    window.addEventListener('scroll', this.handleScroll)
  },
  beforeDestroy() {
    window.removeEventListener('scroll', this.handleScroll)
  },
  methods: {
    load() {
      if (this.loading || this.loadingMore || this.finished) return
      const isFirstPage = this.query.pageNum === 1
      this.loading = isFirstPage
      this.loadingMore = !isFirstPage
      listMyGoods(this.query).then(res => {
        const list = res.rows || []
        this.rows = isFirstPage ? list : this.rows.concat(list)
        this.total = res.total || 0
        this.finished = this.rows.length >= this.total || list.length < this.query.pageSize
        if (this.finished && this.rows.length > 0 && !isFirstPage) {
          this.$message.info('已经查询所有数据')
        }
      }).finally(() => {
        this.loading = false
        this.loadingMore = false
      })
    },
    resetAndLoad() {
      this.query.pageNum = 1
      this.rows = []
      this.total = 0
      this.finished = false
      this.load()
    },
    refresh() {
      this.resetAndLoad()
    },
    handleScroll() {
      if (this.loading || this.loadingMore || this.finished) return
      const scrollTop = window.pageYOffset || document.documentElement.scrollTop || document.body.scrollTop
      const clientHeight = document.documentElement.clientHeight || window.innerHeight
      const scrollHeight = document.documentElement.scrollHeight || document.body.scrollHeight
      if (scrollHeight - scrollTop - clientHeight <= 120) {
        this.query.pageNum += 1
        this.load()
      }
    },
    countBy(field, value) {
      return this.rows.filter(item => String(item[field]) === value).length
    },
    auditLabel(status) {
      const map = { '0': '待审核', '1': '审核通过', '2': '审核驳回' }
      return map[status] || status || '未知'
    },
    auditTagType(status) {
      const map = { '0': 'warning', '1': 'success', '2': 'danger' }
      return map[status] || 'info'
    },
    saleLabel(status) {
      const map = { '0': '已下架', '1': '在售', '2': '交易中', '3': '已售出' }
      return map[status] || status || '未知'
    },
    saleTagType(status) {
      const map = { '0': 'info', '1': 'success', '2': 'warning', '3': 'info' }
      return map[status] || 'info'
    },
    goodsImage(item) {
      if (!item.images) return require('@/assets/images/profile.jpg')
      const first = item.images.split(',').filter(Boolean)[0]
      return first && first.startsWith('http') ? first : process.env.VUE_APP_BASE_API + first
    },
    offline(item) {
      this.$confirm('确认下架该商品吗？下架后前台将不再展示。', '提示', { type: 'warning' }).then(() => {
        return offlineGoods(item.goodsId)
      }).then(() => {
        this.$message.success('已下架')
        this.resetAndLoad()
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
  margin-bottom: 18px;
  padding: 30px;
  border-radius: 28px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  border: 1px solid rgba(255, 255, 255, 0.78);
  background:
    linear-gradient(145deg, rgba(255, 255, 255, 0.92), rgba(238, 255, 248, 0.76)),
    url("../../assets/images/login-background.jpg") center/cover;
  background-blend-mode: screen;
  box-shadow: 0 18px 42px rgba(43, 84, 121, 0.08);
}

.front-hero h1 {
  margin: 14px 0 10px;
  font-size: 32px;
}

.front-hero p {
  margin: 0;
  color: #557077;
  line-height: 1.8;
}

.hero-badge {
  display: inline-flex;
  padding: 8px 14px;
  border-radius: 999px;
  color: #119f73;
  font-size: 13px;
  font-weight: 800;
  background: rgba(24, 184, 133, 0.1);
}

.primary-btn {
  border: none;
  border-radius: 14px;
  font-weight: 700;
  background: linear-gradient(135deg, #18b885, #4d8bff);
}

.summary-row {
  margin-bottom: 4px;
}

.summary-card,
.front-card {
  border-radius: 22px;
  border: 1px solid rgba(255, 255, 255, 0.82);
  background: rgba(255, 255, 255, 0.9);
  box-shadow: 0 16px 38px rgba(43, 84, 121, 0.08);
}

.summary-card {
  margin-bottom: 14px;
  padding: 18px;
}

.summary-card span {
  color: #8aa1a8;
}

.summary-card strong {
  display: block;
  margin-top: 8px;
  color: #172b4d;
  font-size: 26px;
}

.list-card {
  padding: 24px;
}

.toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 18px;
}

.toolbar h2 {
  margin: 0 0 6px;
}

.toolbar p {
  margin: 0;
  color: #8aa1a8;
}

.goods-card {
  display: grid;
  grid-template-columns: 112px 1fr 180px;
  gap: 16px;
  padding: 16px 0;
  border-bottom: 1px solid #e9f1f0;
}

.goods-card img {
  width: 112px;
  height: 92px;
  border-radius: 16px;
  object-fit: cover;
  background: #eef5f4;
}

.goods-title {
  font-size: 16px;
  font-weight: 800;
}

.goods-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin-top: 10px;
  color: #8aa1a8;
  font-size: 13px;
}

.audit-remark {
  margin-top: 10px;
  color: #ff6b3d;
  font-size: 13px;
}

.goods-side {
  text-align: right;
}

.price {
  color: #ff6b3d;
  font-size: 22px;
  font-weight: 800;
}

.tags {
  margin: 10px 0;
}

.tags .el-tag {
  margin-left: 6px;
}

.danger-text {
  color: #f56c6c;
}

.load-state {
  padding: 18px 0 4px;
  color: #8aa1a8;
  text-align: center;
  font-size: 13px;
}

@media (max-width: 720px) {
  .front-hero,
  .toolbar {
    align-items: flex-start;
    flex-direction: column;
    gap: 14px;
  }

  .goods-card {
    grid-template-columns: 1fr;
  }

  .goods-card img {
    width: 100%;
    height: 180px;
  }

  .goods-side {
    text-align: left;
  }
}
</style>
