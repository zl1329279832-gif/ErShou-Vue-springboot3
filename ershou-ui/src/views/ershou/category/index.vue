<template>
  <div class="app-container">
    <el-form ref="queryForm" :model="query" :inline="true" size="small">
      <el-form-item label="名称" prop="categoryName">
        <el-input v-model="query.categoryName" clearable placeholder="请输入分类名称" @keyup.enter.native="getList" />
      </el-form-item>
      <el-form-item label="状态" prop="status">
        <el-select v-model="query.status" clearable placeholder="全部">
          <el-option label="正常" value="0" />
          <el-option label="停用" value="1" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="el-icon-search" @click="getList">搜索</el-button>
        <el-button icon="el-icon-refresh" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button type="primary" plain icon="el-icon-plus" size="mini" @click="openForm()" v-hasPermi="['ershou:category:add']">新增</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="info" plain icon="el-icon-sort" size="mini" @click="toggleExpandAll">展开/折叠</el-button>
      </el-col>
    </el-row>

    <el-table
      v-if="refreshTable"
      v-loading="loading"
      :data="rows"
      row-key="categoryId"
      :default-expand-all="isExpandAll"
      :tree-props="{ children: 'children', hasChildren: 'hasChildren' }"
    >
      <el-table-column label="分类名称" prop="categoryName" min-width="220" />
      <el-table-column label="ID" prop="categoryId" width="90" />
      <el-table-column label="上级分类" prop="parentName" min-width="160">
        <template slot-scope="scope">{{ scope.row.parentName || '顶级分类' }}</template>
      </el-table-column>
      <el-table-column label="排序" prop="orderNum" width="90" />
      <el-table-column label="状态" prop="status" width="100">
        <template slot-scope="scope">
          <el-tag v-if="scope.row.status === '0'" type="success" size="small">正常</el-tag>
          <el-tag v-else type="info" size="small">停用</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="260" fixed="right">
        <template slot-scope="scope">
          <el-button size="mini" type="text" icon="el-icon-edit" @click="openForm(scope.row)" v-hasPermi="['ershou:category:edit']">编辑</el-button>
          <el-button size="mini" type="text" icon="el-icon-plus" @click="openChildForm(scope.row)" v-hasPermi="['ershou:category:add']">新增子类</el-button>
          <el-button size="mini" type="text" icon="el-icon-delete" class="danger-text" @click="del(scope.row)" v-hasPermi="['ershou:category:remove']">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog :title="form.categoryId ? '编辑分类' : '新增分类'" :visible.sync="open" width="560px" append-to-body @close="resetFormData">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="上级分类" prop="parentId">
          <treeselect v-model="form.parentId" :options="parentOptions" :normalizer="normalizer" placeholder="请选择上级分类" />
        </el-form-item>
        <el-form-item label="名称" prop="categoryName">
          <el-input v-model="form.categoryName" maxlength="64" show-word-limit />
        </el-form-item>
        <el-form-item label="排序" prop="orderNum">
          <el-input-number v-model="form.orderNum" :min="0" controls-position="right" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio label="0">正常</el-radio>
            <el-radio label="1">停用</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" maxlength="255" show-word-limit />
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submit">确定</el-button>
        <el-button @click="open = false">取消</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { listCategory, listCategoryExcludeChild, getCategory, addCategory, updateCategory, delCategory } from '@/api/ershou/category'
import Treeselect from '@riophae/vue-treeselect'
import '@riophae/vue-treeselect/dist/vue-treeselect.css'

const emptyForm = () => ({
  categoryId: undefined,
  parentId: 0,
  categoryName: '',
  orderNum: 0,
  status: '0',
  remark: ''
})

export default {
  name: 'ErshouCategory',
  components: { Treeselect },
  data() {
    return {
      loading: false,
      rows: [],
      parentOptions: [],
      refreshTable: true,
      isExpandAll: true,
      query: { categoryName: undefined, status: undefined },
      open: false,
      form: emptyForm(),
      rules: {
        parentId: [{ required: true, message: '请选择上级分类', trigger: 'change' }],
        categoryName: [{ required: true, message: '请输入名称', trigger: 'blur' }],
        orderNum: [{ required: true, message: '请输入排序', trigger: 'change' }]
      }
    }
  },
  created() {
    this.getList()
  },
  methods: {
    normalizer(node) {
      return {
        id: node.categoryId,
        label: node.categoryName,
        children: node.children && node.children.length ? node.children : undefined
      }
    },
    getList() {
      this.loading = true
      listCategory(this.query).then(res => {
        this.rows = this.handleTree(res.data || [], 'categoryId')
      }).finally(() => { this.loading = false })
    },
    loadParentOptions(excludeId) {
      const req = excludeId ? listCategoryExcludeChild(excludeId) : listCategory({})
      return req.then(res => {
        this.parentOptions = [{
          categoryId: 0,
          categoryName: '顶级分类',
          children: this.handleTree(res.data || [], 'categoryId')
        }]
      })
    },
    resetQuery() {
      this.resetForm('queryForm')
      this.getList()
    },
    resetFormData() {
      this.form = emptyForm()
      this.resetForm('formRef')
    },
    toggleExpandAll() {
      this.refreshTable = false
      this.isExpandAll = !this.isExpandAll
      this.$nextTick(() => { this.refreshTable = true })
    },
    openForm(row) {
      if (row) {
        getCategory(row.categoryId).then(res => {
          this.form = Object.assign(emptyForm(), res.data)
          this.loadParentOptions(row.categoryId).then(() => { this.open = true })
        })
      } else {
        this.form = emptyForm()
        this.loadParentOptions().then(() => { this.open = true })
      }
    },
    openChildForm(row) {
      this.form = Object.assign(emptyForm(), { parentId: row.categoryId })
      this.loadParentOptions().then(() => { this.open = true })
    },
    submit() {
      this.$refs.formRef.validate(valid => {
        if (!valid) return
        const req = this.form.categoryId ? updateCategory(this.form) : addCategory(this.form)
        req.then(() => {
          this.$message.success('保存成功')
          this.open = false
          this.getList()
        })
      })
    },
    del(row) {
      this.$confirm('确定删除分类「' + row.categoryName + '」？', '提示', { type: 'warning' }).then(() => {
        delCategory(row.categoryId).then(() => {
          this.$message.success('删除成功')
          this.getList()
        })
      }).catch(() => {})
    }
  }
}
</script>

<style scoped>
.danger-text {
  color: #f56c6c;
}
</style>
