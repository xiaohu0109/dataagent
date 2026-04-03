<template>
  <div class="login">
    <!-- 移除了内联样式border，仅保留类名 -->
    <div class="login-body">
      <el-form ref="loginRef" :model="loginForm" :rules="loginRules" class="login-form">
        <h3 class="title">DataAgent系统账号注册</h3>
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
        <el-form-item prop="confirmPassword">
          <el-input
              v-model="loginForm.confirmPassword"
              type="password"
              size="large"
              auto-complete="off"
              placeholder="确认密码"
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
            <span v-if="!loading">注 册</span>
            <span v-else>注 册 中...</span>
          </el-button>

        </el-form-item>
        <div style="display: flex;justify-content: end">
          <router-link to="/login" class="link-type">使用已有账号进行登录</router-link>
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
import login from '@/services/login.ts';

const router = useRouter()
const { proxy } = getCurrentInstance();

const loginForm = ref({
  username: "",
  password: "",           // 第一次输入的密码
  confirmPassword: ""     // 确认密码字段
});

const loginRules = {
  username: [{ required: true, trigger: "blur", message: "请输入您的账号" }],
  password: [
    {required: true, message: '请输入密码', trigger: 'blur'},
    {min: 8, max: 20, message: '密码长度应在8-20之间', trigger: 'blur'},
    {
      pattern: /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[@$!%*?&])[A-Za-z\d@$!%*?&]/,
      message: '密码必须包含大小写字母、数字和特殊字符',
      trigger: 'blur'
    }
  ],
  confirmPassword: [
    { required: true, trigger: "blur", message: "请再次输入密码" },
    {
      validator: (rule, value, callback) => {
        if (value !== loginForm.value.password) {
          callback(new Error('两次输入的密码不一致'));
        } else {
          callback();
        }
      },
      trigger: "blur"
    }
  ]
};

const loading = ref(false);

function handleLogin() {
  // 兼容Vue 3 ref获取表单（原proxy.$refs可能存在警告，优化可选）
  if (proxy && proxy.$refs.loginRef) {
    proxy.$refs.loginRef.validate(valid => {
      if (valid) {
        // 后续登录逻辑可在此补充
        loading.value = true;
        login.getRegister(loginForm.value.username, RsaUtils.encrypt(loginForm.value.password)).then(res => {
          console.log("注册结果：{}", res)
          if (res.code === 200) {
            // 注册成功
            // 提示信息
            proxy.$message.success("注册成功");
            // 首页
            router.push("/agents");
            userStore.login({
              token: res.token,
              isAdmin: res.isAdmin
            })
          } else {
            // 注册失败
            loading.value = false;
            proxy.$message.error("注册失败");
            // 不需要恢复密码，因为我们只加密了一次用于传输
          }
        }).catch(error => {
          console.log("异常错误：{}" + error)
          loading.value = false;
          proxy.$message.error("注册失败");
          // 不需要恢复密码，因为我们只加密了一次用于传输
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
  height: 52vh;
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