<template>
  <el-card>
    <p>已从支付宝沙箱同步跳转返回。</p>
    <p>最终支付结果以服务端异步通知为准，请到<strong>我的订单</strong>查看状态。</p>
    <el-button type="primary" @click="$router.push('/front/orders')">我的订单</el-button>
    <el-button @click="$router.push('/front/home')">返回首页</el-button>
  </el-card>
</template>

<script>
export default {
  name: 'FrontPayReturn'
}
</script>