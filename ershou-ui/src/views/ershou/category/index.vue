<template>
  <div class="app-container">
    <el-form :inline="true" size="small">
      <el-form-item label="名称">
        <el-input v-model="query.categoryName" clearable @keyup.enter.native="getList" />
      </el-form-item>
      <el-form-item label="状态">
        <el-select v-model="query.status" clearable placeholder="全部">
          <el-option label="正常" value="0" />
          <el-option label="停用" value="1" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="el-icon-search" @click="getList">搜索</el-button>
        <el-button type="primary" plain icon="el-icon-plus" @click="openForm()" v-hasPermi="['ershou:category:add']">新增</el-button>
      </el-form-item>
    </el-form>
    <el-table v-loading="loading" :data="rows">
      <el-table-column label="ID" prop="categoryId" width="80" />
      <el-table-column label="名称" prop="categoryName" />
      <el-table-column label="排序" prop="orderNum" width="80" />
      <el-table-column label="状态" prop="status" width="100" />
      <el-table-column label="操作" width="200">
        <template slot-scope="s">
          <el-button size="mini" @click="openForm(s.row)" v-hasPermi="['ershou:category:edit']">编辑</el-button>
          <el-button size="mini" type="danger" @click="del(s.row)" v-hasPermi="['ershou:category:remove']">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <pagination v-show="total>0" :total="total" :page.sync="query.pageNum" :limit.sync="query.pageSize" @pagination="getList" />
    <el-dialog :title="form.categoryId ? '编辑分类' : '新增分类'" :visible.sync="open" width="500px" append-to-body>
      <el-form ref="f" :model="form" label-width="90px">
        <el-form-item label="名称" prop="categoryName" :rules="[{required:true,message:'请输入名称'}]">
          <el-input v-model="form.categoryName" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.orderNum" :min="0" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio label="0">正常</el-radio>
            <el-radio label="1">停用</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" />
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button type="primary" @click="submit">确定</el-button>
        <el-button @click="open=false">取消</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { listCategory, getCategory, addCategory, updateCategory, delCategory } from '@/api/ershou/category'
import Pagination from '@/components/Pagination'

export default {
  name: 'ErshouCategory',
  components: { Pagination },
  data() {
    return {
      loading: false,
      rows: [],
      total: 0,
      query: { pageNum: 1, pageSize: 10, categoryName: undefined, status: undefined },
      open: false,
      form: {}
    }
  },
  created() { this.getList() },
  methods: {
    getList() {
      this.loading = true
      listCategory(this.query).then(res => {
        this.rows = res.rows || []
        this.total = res.total || 0
      }).finally(() => { this.loading = false })
    },
    openForm(row) {
      if (row) {
        getCategory(row.categoryId).then(res => {
          this.form = Object.assign({}, res.data)
          this.open = true
        })
      } else {
        this.form = { categoryName: '', orderNum: 0, status: '0', remark: '' }
        this.open = true
      }
    },
    submit() {
      this.$refs.f.validate(valid => {
        if (!valid) return
        const req = this.form.categoryId ? updateCategory(this.form) : addCategory(this.form)
        req.then(() => { this.$message.success('保存成功'); this.open = false; this.getList() })
      })
    },
    del(row) {
      this.$confirm('确定删除分类 ' + row.categoryId + '？', '提示', { type: 'warning' }).then(() => {
        delCategory(row.categoryId).then(() => { this.getList() })
      }).catch(() => {})
    }
  }
}
</script>