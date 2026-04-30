<template>
  <el-card header="发布商品">
    <el-form ref="form" :model="form" :rules="rules" label-width="100px" v-loading="submitting">
      <el-form-item label="标题" prop="title">
        <el-input v-model="form.title" maxlength="128" show-word-limit />
      </el-form-item>
      <el-form-item label="分类" prop="categoryId">
        <el-select v-model="form.categoryId" placeholder="请选择" style="width:100%">
          <el-option v-for="c in categories" :key="c.categoryId" :label="c.categoryName" :value="c.categoryId" />
        </el-select>
      </el-form-item>
      <el-form-item label="价格" prop="price">
        <el-input-number v-model="form.price" :min="0.01" :precision="2" :step="1" />
      </el-form-item>
      <el-form-item label="成色" prop="qualityTag">
        <el-input v-model="form.qualityTag" maxlength="32" />
      </el-form-item>
      <el-form-item label="图片" prop="images">
        <el-input v-model="form.images" placeholder="多张图片 URL 用英文逗号分隔" type="textarea" :rows="2" />
      </el-form-item>
      <el-form-item label="描述" prop="description">
        <el-input v-model="form.description" type="textarea" :rows="8" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" :loading="submitting" @click="submit">提交审核</el-button>
      </el-form-item>
    </el-form>
  </el-card>
</template>

<script>
import { listPublicCategory } from '@/api/ershou/category'
import { publishGoods } from '@/api/ershou/goods'

export default {
  name: 'FrontPublish',
  data() {
    return {
      categories: [],
      submitting: false,
      form: { title: '', categoryId: undefined, price: undefined, qualityTag: '', images: '', description: '' },
      rules: {
        title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
        categoryId: [{ required: true, message: '请选择分类', trigger: 'change' }],
        price: [{ required: true, message: '请输入价格', trigger: 'change' }]
      }
    }
  },
  created() {
    listPublicCategory().then(res => { this.categories = res.data || [] })
  },
  methods: {
    submit() {
      this.$refs.form.validate(valid => {
        if (!valid) return
        this.submitting = true
        publishGoods(this.form).then(() => {
          this.$message.success('已提交')
          this.$router.push('/front/home')
        }).finally(() => { this.submitting = false })
      })
    }
  }
}
</script>