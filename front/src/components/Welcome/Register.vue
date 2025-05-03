<template>
  <div style="text-align: center; margin: 0 20px">
    <div style="margin-top: 10px">
      <div style="font-size: 30px; font-weight: bold">注册账号</div>
      <div style="margin: 10px;font-size: 14px">开启温馨民宿之旅,共赴民宿温暖之约!</div>
      <div style="width: 250px">
        <el-form :model="form" :rules="rules" @validate="onValidate" ref="refForm">
          <el-form-item prop="name">
            <el-input type="text" placeholder="用户名" v-model="form.name">
              <template #prefix>
                <el-icon><User /></el-icon>
              </template>
            </el-input>
          </el-form-item>

          <el-form-item prop="password">
            <el-input type="password" placeholder="密码" v-model="form.password">
              <template #prefix>
                <el-icon><Lock /></el-icon>
              </template>
            </el-input>
          </el-form-item>

          <el-form-item prop="password_repeat">
            <el-input type="password" placeholder="重复密码" v-model="form.password_repeat">
              <template #prefix>
                <el-icon><Lock /></el-icon>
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

          <el-form-item prop="email">
            <el-input type="email" placeholder="电子邮箱地址" v-model="form.email">
              <template #prefix>
                <el-icon><Message /></el-icon>
              </template>
            </el-input>
          </el-form-item>

          <el-form-item prop="code">
            <div style="width: 250px">
              <el-row gutter="8">
                <el-col :span="15">
                  <el-input type="text" placeholder="请输入验证码" v-model="form.code" :maxlength="6">
                    <template #prefix>
                      <el-icon><EditPen /></el-icon>
                    </template>
                  </el-input>
                </el-col>
                <el-col :span="5">
                  <el-button
                      type="success"
                      :disabled="!isEmailValid"
                      plain
                      size="small"
                      style="margin-top: 4px"
                      @click="getCode"
                  >
                    获取验证码
                  </el-button>
                </el-col>
              </el-row>
            </div>
          </el-form-item>
        </el-form>

        <div style="margin-top: 10px">
          <el-button style="width: 170px" type="warning" plain @click="IsRegister">立即注册</el-button>
        </div>

        <div style="margin-top: 10px">
          <span style=" font-size: 12px">已有账号？</span>
          <el-link style="font-size: 13px" type="primary" @click="router.push('/')">立即登录</el-link>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { EditPen, Lock, Message, User } from "@element-plus/icons-vue";
import { post } from "@/net/index.js";
import { ElMessage } from "element-plus";
import router from "@/router/index.js";
import { reactive, ref } from "vue";

const form = reactive({
  name: "",
  password: "",
  password_repeat: "",
  email: "",
  code: "",
  role: "",
});

const validateUsername = (rule, value, callback) => {
  if (value === "") {
    callback(new Error("用户名不能为空"));
  } else if (!/^[a-zA-Z\u4e00-\u9fa5]+$/.test(value)) {
    callback(new Error("用户名不能包含特殊字符，只能使用中文/英文"));
  } else {
    callback();
  }
};

const getCode = () => {
  if (!form.email) {
    ElMessage.error("请输入电子邮箱地址!");
  } else {
    post("/api/auth/valid-email", {
      email: form.email,
      flag: 1,
      role: form.role,
    }, (message) => {
      ElMessage.success("验证码发送成功!");
    });
  }
};

const validatePassword = (rule, value, callback) => {
  if (value === "") {
    callback(new Error("请再次输入密码"));
  } else if (value !== form.password) {
    callback(new Error("两次输入密码不一致!请重新输入"));
  } else {
    callback();
  }
};

const isEmailValid = ref(false);
const onValidate = (prop, isValid) => {
  if (prop === "email") {
    isEmailValid.value = isValid;
  }
};

const refForm = ref();
const IsRegister = () => {
  refForm.value.validate((valid) => {
    if (valid) {
      post("/api/auth/register", {
        name: form.name,
        password: form.password,
        email: form.email,
        code: form.code,
        role: form.role,
      }, (message) => {
        ElMessage.success(message);
        router.push("/");
      });
    } else {
      ElMessage.error("请完整填写注册表单内容!");
      return false;
    }
  });
};

const rules = {
  name: [
    { validator: validateUsername, trigger: ["blur", "change"] },
    { min: 2, max: 8, message: "长度需在 2 到 8 个字符", trigger: ["blur", "change"] },
  ],
  password: [
    { required: true, message: "请输入密码", trigger: ["blur", "change"] },
    { min: 6, max: 15, message: "长度需在 6 到 15 个字符", trigger: ["blur", "change"] },
  ],
  password_repeat: [
    { validator: validatePassword, trigger: ["blur", "change"] },
  ],
  email: [
    { required: true, message: "请输入电子邮箱地址", trigger: ["blur", "change"] },
    { type: "email", message: "请输入正确的电子邮箱地址", trigger: ["blur", "change"] },
  ],
  code: [
    { required: true, message: "请输入获取的验证码", trigger: ["blur", "change"] },
  ],
  role: [
    { required: true, message: "请选择身份", trigger: ["change"] },
  ],
};
</script>

<style scoped>
/* 可根据需要调整下拉框样式 */
.el-select {
  width: 100%;
}
</style>

