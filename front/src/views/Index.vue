
<template>
  <div>欢迎使用</div>
  <div>
    <el-button @click="logout" type="danger" plain  >退出登录</el-button>
  </div>
</template>

<script setup>
import {get} from "@/net";
import {ElMessage} from "element-plus";
import router from "@/router";
const logout = () => {
  get('/api/auth/logout',(message) => {
    ElMessage.success('退出成功!')
    router.push('/')
  })
}
</script>
<style scoped>

</style>