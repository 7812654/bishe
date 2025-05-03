<template>

  <div style="text-align: center;margin:20px">
    <div style="margin-top: 35px">
      <div style="font-size:30px;font-weight: bold">登录</div>
      <div style="font-size:15px;margin-top: 5px" >在进入系统之前请先输入用户名和密码</div>
      <div style="margin-top: 20px;width:250px ">
        <el-input type="text" placeholder="用户名/邮箱 " style="margin-top: 20px" v-model="form.name">
          <template #prefix>
            <el-icon><User /></el-icon>
          </template>
        </el-input>

        <el-input type="password" placeholder="密码" style="margin-top: 20px" v-model="form.password">
          <template #prefix>
            <el-icon><Lock /></el-icon>
          </template>
        </el-input>

        <el-row style="margin-top: 10px">
          <el-col :span="12" style="text-align: left" >

          </el-col>
          <el-col :span="12" style="text-align: right">
            <el-link  @click="router.push('/ForgetPassword')">忘记密码?</el-link>
          </el-col>
        </el-row>

        <!-- 身份选择按钮组 -->
        <div style="text-align: left;font-size: small;">身份选择：</div>
        <div  >

          <span class="radio-label"></span>
          <el-radio-group v-model="form.role" class="el-radio">
            <el-radio label="USER" >用户</el-radio>
            <el-radio label="MERCHANT" >商家</el-radio>
            <el-radio label="ADMIN" >管理员</el-radio>
          </el-radio-group>
        </div>


      </div>
    </div>

    <div style="margin-top: 30px" @click="login">
      <el-button style="width:170px" type="success" plain>登录</el-button>
    </div>



    <div style="margin-top: 15px">
      <el-button style="width:170px" @click="router.push('/register')"  type="warning" plain>注册账号</el-button>
    </div>
  </div>
</template>

<script setup>

import {Lock, User} from "@element-plus/icons-vue";
import {post}from"@/net"
import {ElMessage} from "element-plus";
import router from "@/router/index.js";
import { reactive } from 'vue';
const form = reactive({
  name: '',
  password: '',
  role:'USER'
})
const login = () => {
  if (!form.name || !form.password) {
    ElMessage.error("请输入用户名和密码!");

    return;
  }

  post(
      "/api/auth/login",
      {
        username: form.name,
        password: form.password,
        role: form.role,
      },
      (message) => {
        ElMessage.success("登录成功!");
        if(form.role==='USER')
          router.push("/User");
        else if(form.role==='MERCHANT')
          router.push("/Merchant");
        else if(form.role==='ADMIN')
          router.push("/Admin");

      }
  );
};

</script>




















<style scoped>

</style>