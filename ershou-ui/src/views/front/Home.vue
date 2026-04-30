<template>
  <div v-loading="loading">
    <el-alert v-if="notices.length" type="info" show-icon closable class="mb16">
      <div v-for="n in notices" :key="n.noticeId" class="notice-line">
        <strong>{{ n.noticeTitle }}</strong>
        <span v-if="token" class="ml8">
          <el-button type="text" size="mini" v-if="!n.isRead" @click="markRead(n.noticeId)">标为已读</el-button>
        </span>
      </div>
    </el-alert>
    <el-card shadow="never" class="mb16">
      <el-form :inline="true" size="small" @submit.native.prevent="loadGoods">
        <el-form-item label="分类">
          <el-select v-model="query.categoryId" clearable placeholder="全部" style="width:160px">
            <el-option v-for="c in categories" :key="c.categoryId" :label="c.categoryName" :value="c.categoryId" />
          </el-select>
        </el-form-item>
        <el-form-item label="关键词">
          <el-input v-model="query.title" placeholder="标题 / 描述" clearable style="width:200px" @keyup.enter.native="loadGoods" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadGoods">搜索</el-button>
        </el-form-item>
      </el-form>
    </el-card>
    <el-row :gutter="16">
      <el-col v-for="g in goodsRows" :key="g.goodsId" :xs="24" :sm="12" :md="8" class="mb16">
        <el-card shadow="hover" class="goods-card" @click.native="goDetail(g.goodsId)">
          <div class="thumb" :style="thumbStyle(g)"></div>
          <div class="title">{{ g.title }}</div>
          <div class="meta">
            <span class="price">￥{{ g.price }}</span>
            <span class="quality">{{ g.qualityTag }}</span>
          </div>
        </el-card>
      </el-col>
    </el-row>
    <el-empty v-if="!loading && goodsRows.length === 0" description="暂无商品" />
    <pagination v-show="total > 0" :total="total" :page.sync="query.pageNum" :limit.sync="query.pageSize" @pagination="loadGoods" />
  </div>
</template>

<script>
import { listPublicCategory } from '@/api/ershou/category'
import { listPublicGoods } from '@/api/ershou/goods'
import { listNoticeTop, markNoticeRead } from '@/api/system/notice'
import { getToken } from '@/utils/auth'
import Pagination from '@/components/Pagination'

export default {
  name: 'FrontHome',
  components: { Pagination },
  data() {
    return {
      loading: false,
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
    }
  },
  created() {
    this.loadCategories()
    this.loadGoods()
    this.loadNotices()
  },
  methods: {
    thumbStyle(g) {
      const url = (g.images || '').split(',')[0]
      if (!url) return { background: '#e4e7ed' }
      const full = url.startsWith('http') ? url : process.env.VUE_APP_BASE_API + url
      return { backgroundImage: `url(${full})`, backgroundSize: 'cover', backgroundPosition: 'center' }
    },
    goDetail(id) {
      this.$router.push('/front/detail/' + id)
    },
    loadCategories() {
      listPublicCategory().then(res => {
        this.categories = res.data || []
      })
    },
    loadGoods() {
      this.loading = true
      listPublicGoods(this.query).then(res => {
        this.goodsRows = res.rows || []
        this.total = res.total || 0
      }).finally(() => { this.loading = false })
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
.mb16 { margin-bottom: 16px; }
.ml8 { margin-left: 8px; }
.notice-line { margin-bottom: 4px; }
.goods-card { cursor: pointer; }
.thumb { height: 140px; border-radius: 4px; margin-bottom: 8px; }
.title { font-weight: 600; margin-bottom: 6px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.price { color: #f56c6c; font-weight: 600; }
.quality { margin-left: 8px; color: #909399; font-size: 12px; }
</style>