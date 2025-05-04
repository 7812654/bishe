<template>

  <div style="width: 100vw; height: 100vh; overflow: hidden; position: relative;">
    <!-- 背景图片容器 -->
    <div style="position: absolute; width: 100%; height: 100%; z-index: 0">
      <el-image
          style="width: 100%; height: 100%"
          src="src/assets/img/5.jpg"
          fit="cover"
      />
    </div>

    <div class="welcome-title">
      <div style=" font-size: 50px;">欢迎使用篮球赛事智能化编排系统</div>

    </div>

    <div class="type-title">
      <div style=" font-size: 30px;margin: 20px"> &nbsp; &nbsp; &nbsp; &nbsp; &nbsp;·您的赛事编排专家，助力每一场热血对决！</div>
    </div>
    <div class="tech-style">
      <transition name="el-zoom-in-top">
        <router-view />
      </transition>



    </div>

    <div class="tech-style">
<!--    step框-->
      <div style="margin-top: 20px">
        <el-steps :active="active" finish-status="success" align-center >
          <el-step title="身份验证" ></el-step>
          <el-step title="密码重置"></el-step>
          <el-step title="重置完成"></el-step>
        </el-steps>
        <el-divider style="box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1); border: none; border-top: 1px solid #ccc; margin-top: 10px; margin-bottom: 20px;"></el-divider>
      </div>

    <div style="position: absolute;left: 10px;top: 140px;width: 260px;">
      <el-form :model="form" :rules="rules" @validate="onValidate"  ref="refForm">
<!--身份验证-->
    <div v-if="active === 0" >

          <el-form-item prop="email">
            <el-input type="email"  placeholder="电子邮箱地址"  v-model="form.email"  >
              <template #prefix>
                <el-icon><Message /></el-icon>
              </template>
            </el-input>
          </el-form-item>

      <el-form-item prop="role">
        <el-select v-model="form.role" placeholder="请选择身份">
          <el-option label="用户" value="USER"></el-option>
          <el-option label="商家" value="MERCHANT"></el-option>
          <el-option label="管理员" value="ADMIN"></el-option>
        </el-select>
      </el-form-item>

          <el-form-item prop="code">
            <div>
              <el-row gutter="8" >
                <el-col :span="17">
                  <el-input type="text" placeholder="请输入验证码"  v-model="form.code" :maxlength="6">
                    <template #prefix>
                      <el-icon><EditPen /></el-icon>
                    </template>
                  </el-input>
                </el-col>
                <el-col :span="5">
                  <el-button  type="success" :disabled="!isEmailValid" plain size="small" style="margin-top: 4px" @click="getCode">获取验证码</el-button>
                </el-col>
              </el-row>
            </div>
          </el-form-item>
      <el-button style="position: absolute;left:90px;top:170px" @click="IsRegister">下一步</el-button>
      </div>
<!--重置密码-->
    <div v-if="active === 1">
      <el-form-item prop="name">
        <el-input type="text" placeholder="用户名 "  v-model="form.name" >
          <template #prefix>
            <el-icon><User /></el-icon>
          </template>
        </el-input>
      </el-form-item>

      <el-form :model="form" :rules="rules" @validate="onValidate"  ref="refForm">
        <el-form-item prop="password">
          <el-input type="password" placeholder="新登录密码"  v-model="form.password" >
            <template #prefix>
              <el-icon><Lock /></el-icon>
           </template>
          </el-input>
        </el-form-item>
      </el-form>

      <el-form-item prop="password_repeat">
        <el-input type="password" placeholder="重复密码"  v-model="form.password_repeat">
          <template #prefix>
            <el-icon><Lock /></el-icon>
          </template>
        </el-input>
      </el-form-item>
      <el-button style="position: absolute;left:90px;top:160px" @click="ResetPassword">提交</el-button>
    </div>
<!--重置完成-->
    <div v-if="active === 2" style="margin-top: 20px;margin-left: 20px">
      &nbsp; &nbsp; &nbsp; &nbsp; &nbsp; &nbsp;新登录密码已重置成功，<br>请重新登录！
      <el-button style="position: absolute;left:90px;top:160px" @click="router.push('/')" >重新登录</el-button>


    </div>
      </el-form>


    </div>

    </div>


  </div>

</template>




<script setup>
import {EditPen, Lock, Message, User} from "@element-plus/icons-vue";
import {post}from "@/net/index.js"
import {ElMessage} from "element-plus";
import router from "@/router/index.js";
import { reactive } from 'vue';
import { ref } from 'vue';

const active = ref(0);




const form = reactive({
  name: '',
  password: '',
  password_repeat:'',
  email:'',
  code:'',
  role:'',
})

const isEmailValid=ref(false)
const onValidate = (prop,isValid) => {
  if (prop==='email') {
    isEmailValid.value=isValid
  }
};

const refForm=ref()
const getCode=()=>{
  if(!form.email){
    ElMessage.error('请输入电子邮箱地址!')
  }else{
    post('/api/auth/valid-email',{
          email:form.email,
          flag:0,
          role:form.role,
        },(message)=>{
          ElMessage.success('验证码发送成功!')
        }

    )
  }
}
const IsRegister=()=>{
  refForm.value.validate((valid) => {
    if (valid) {
      console.log(form.name, form.password, form.email, form.code)
      post('/api/auth/ForgetPassword',{
        email:form.email,
        code:form.code,
        role:form.role,
      },(message)=>{
        ElMessage.success(message)
        active.value++
      })
    } else {
      ElMessage.error('请完整填写表单内容!')
      return false;
    }
  })
}

const ResetPassword=()=>{
  refForm.value.validate((valid) => {
    if (valid) {
      console.log(form.name, form.password, form.email, form.code)
      post('/api/auth/ForgetPassword2',{
        email:form.email,
        name:form.name,
        password:form.password,
      },(message)=>{
        ElMessage.success(message)
        active.value++
      })
    } else {
      ElMessage.error('请完整填写表单内容!')
      return false;
    }
  })
}

const validateUsername = (rule, value, callback) => {
  if (value === '') {
    callback(new Error('用户名不能为空'));
  } else if (!/^[a-zA-Z\u4e00-\u9fa5]+$/.test(value)) {
    callback(new Error('用户名不能包含特殊字符，只能使用中文/英文'));
  }else{
    callback();
  }
};
const validatePassword = (rule, value, callback) => {
  if (value === '') {
    callback(new Error('请再次输入密码'));
  } else if (value !== form.password) {
    callback(new Error('两次输入密码不一致!请重新输入'));
  }else{
    callback();
  }
};

const rules = {
  name: [
    { validator: validateUsername, trigger: ['blur', 'change'] },
    { min: 2, max: 8, message: '长度需在 2 到 8 个字符', trigger: ['blur', 'change'] }
  ],
  password: [
    { required: true, message: '请输入密码', trigger:  ['blur', 'change'] },
    { min: 6, max: 15, message: '长度需在 6 到 15 个字符', trigger:  ['blur', 'change']}
  ],
  password_repeat: [
    { validator: validatePassword, trigger: ['blur', 'change'] },
  ],
  email: [
    { required: true, message: '请输入电子邮箱地址', trigger: ['blur', 'change'] },
    { type: 'email', message: '请输入正确的电子邮箱地址', trigger: ['blur', 'change'] }
  ],
  code: [
    { required: true, message: '请输入获取的验证码', trigger: ['blur', 'change'] },

  ],
  role: [
    { required: true, message: '请选择用户角色', trigger: ['blur', 'change'] },
  ],

}


</script>

<style scoped>
.welcome-title{
  position: absolute ;
  top: 20px;
  width: auto !important;
  white-space: nowrap; /* 禁止换行 */
  left:50%;/*定位到水平居中线*/
  color: white;
  font-weight: bold;
  transform: translateX(-50%); /* 向左回退自身宽度50% */
  letter-spacing: 5px;  /* 字间距（按需调整数值）*/
  text-shadow: #ed7855 1px 1px 2px; /* 文本阴影：颜色、水平偏移、垂直偏移、模糊半径 */
  text-align: center;/*文字居中*/
}

.type-title {
  position: absolute ;
  top:13%;
  width: auto !important;
  white-space: nowrap; /* 禁止换行 */
  left:45%;/*定位到水平居中线*/
  color: white;
  font-weight: bold;
  transform: translateX(-50%); /* 向左回退自身宽度50% */
  letter-spacing: 5px;  /* 字间距（按需调整数值）*/
  text-shadow: #ed7855 1px 1px 2px; /* 文本阴影：颜色、水平偏移、垂直偏移、模糊半径 */
  text-align: center;/*文字居中*/
}
</style>
