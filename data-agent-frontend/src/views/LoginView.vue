<template>
  <div class="login">
    <!-- 移除了内联样式border，仅保留类名 -->
    <div class="login-body">
      <el-form ref="loginRef" :model="loginForm" :rules="loginRules" class="login-form">
        <h3 class="title">DataAgent后台管理系统</h3>
        <el-form-item prop="username">
          <el-input
              v-model="loginForm.username"
              type="text"
              size="large"
              auto-complete="off"
              placeholder="账号"
          >
            <template #prefix><svg-icon icon-class="user" class="el-input__icon input-icon" /></template>
          </el-input>
        </el-form-item>
        <el-form-item prop="password">
          <el-input
              v-model="loginForm.password"
              type="password"
              size="large"
              auto-complete="off"
              placeholder="密码"
              @keyup.enter="handleLogin"
          >
            <template #prefix><svg-icon icon-class="password" class="el-input__icon input-icon" /></template>
          </el-input>
        </el-form-item>
        <el-form-item style="width:100%;">
          <el-button
              :loading="loading"
              size="large"
              type="primary"
              style="width:100%;"
              @click.prevent="handleLogin"
          >
            <span v-if="!loading">登 录</span>
            <span v-else>登 录 中...</span>
          </el-button>

        </el-form-item>
        <div style="display: flex;justify-content: end">
          <p style="font-family: -apple-system, Arial, sans-serif;color: #e9ecef">还没注册？<router-link to="/register" class="link-type">立即注册</router-link></p>
        </div>
      </el-form>

    </div>
  </div>
</template>

<script setup>
import { getCurrentInstance, ref } from "vue";
import * as RsaUtils from "@/utils/RsaUtils.js";
import {useUserStore} from "@/stores/user.js";
const userStore = useUserStore()
import {useRouter} from "vue-router";
import login from "@/services/login";
const tempPassword = ref();
const router = useRouter()
const { proxy } = getCurrentInstance();

const loginForm = ref({
  username: "",
  password: "",
  rememberMe: false,
  uuid: ""
});

const loginRules = {
  username: [{ required: true, trigger: "blur", message: "请输入您的账号" }],
  password: [
      { required: true, trigger: "blur", message: "请输入您的密码" },
      { min: 6, max: 15, trigger: "blur", message: "密码长度在 6 到 15 个字符" }
  ],
};

const loading = ref(false);

function handleLogin() {
  // 兼容Vue 3 ref获取表单（原proxy.$refs可能存在警告，优化可选）
  if (proxy && proxy.$refs.loginRef) {
    proxy.$refs.loginRef.validate(valid => {
      if (valid) {
        // 后续登录逻辑可在此补充
        loading.value = true;
        tempPassword.value = loginForm.value.password;
        loginForm.value.password = RsaUtils.encrypt(loginForm.value.password);
        login.getLogin(loginForm.value.username,loginForm.value.password).then(res=>{
          console.log("登录结果：{}",res)
          if (res.code === 200) {
            // 登录成功
            // 提示信息
            proxy.$message.success("登录成功");
            // 跳转
            router.push("/homepage");
            userStore.login( res)
            // localStorage.setItem("token", "1231sda")

          } else {
            // 登录失败
            loading.value = false;
            proxy.$message.error("登录失败");
            loginForm.value.password = tempPassword.value;
          }
        }).catch(error => {
          console.log("异常错误：{}"+error)
          loading.value = false;
          proxy.$message.error("登录失败");
          loginForm.value.password = tempPassword.value;
        })
      }
    });
  }
}
</script>

<style scoped>
.login {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 100vh;
  background-image: url("src/assets/login-background.png");
  background-size: cover;
  /* 可选：添加背景固定，提升毛玻璃视觉效果 */
  background-attachment: fixed;
}

.title {
  margin: 0px auto 30px auto;
  text-align: center;
  color: #ffffff;
}

/* 核心改动：移除border属性，同时移除多余的padding（原配合边框的间距） */
.login-body {
  border-radius: 8px; /* 保留圆角，提升美观度 */
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1); /* 保留阴影，增强层次感 */
  /* 已移除：border: 1px solid rgba(241, 240, 240, 0.6); */
  /* 已移除：padding: 1px; */
}

/* 核心：登录表单毛玻璃效果实现 */
.login-form {
  /* 半透明背景（关键：不能用纯白色#ffffff，否则模糊效果无法显现） */
  background: rgba(255, 255, 255, 0.2); /* 白色半透明，可调整最后一个值（0-1）控制透明度 */
  /* 毛玻璃核心属性：backdrop-filter: blur() 实现背景模糊 */
  backdrop-filter: blur(10px); /* 模糊半径，数值越大模糊效果越强（推荐8-15px） */
  /* 兼容webkit内核浏览器（部分移动端/旧版Chrome） */
  -webkit-backdrop-filter: blur(10px);
  width: 400px;
  height: 43vh;
  padding: 25px 25px 5px 25px;
  border-radius: 8px; /* 与外层圆角一致，保持美观 */
  /* 无边框属性，无需额外移除 */
}

.login-form .el-input {
  height: 40px;
  input {
    height: 40px;
    /* 可选：输入框背景优化，避免与毛玻璃冲突 */
    background: rgba(255, 255, 255, 0.9);
  }
}

.login-form .input-icon {
  height: 39px;
  width: 14px;
  margin-left: 0px;
}

/* 可选：链接样式优化，提升毛玻璃页面整体质感 */
.link-type {
  color: #409eff;
  text-decoration: none;
  &:hover {
    color: #66b1ff;
  }
}
</style>