<template>
  <div v-loading="loading">
    <el-page-header @back="$router.push('/front/home')" content="我的收藏" />
    <el-table :data="rows" class="mt16" empty-text="暂无收藏">
      <el-table-column label="标题" prop="goods.title" />
      <el-table-column label="价格" width="100">
        <template slot-scope="s">￥{{ s.row.goods && s.row.goods.price }}</template>
      </el-table-column>
      <el-table-column label="售卖状态" width="120">
        <template slot-scope="s">{{ saleLabel(s.row.goods && s.row.goods.saleStatus) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="200">
        <template slot-scope="s">
          <el-button type="text" size="small" @click="$router.push('/front/detail/' + s.row.goodsId)">打开</el-button>
          <el-button type="text" size="small" @click="remove(s.row.goodsId)">取消收藏</el-button>
        </template>
      </el-table-column>
    </el-table>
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
.mt16 { margin-top: 16px; }
</style>