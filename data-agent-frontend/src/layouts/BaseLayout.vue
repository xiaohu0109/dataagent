<!--
 * Copyright 2025 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
-->
<template>
  <div class="base-layout">
    <!-- 现代化头部导航 -->
    <header class="page-header">
      <div class="header-content">
        <div class="brand-section">
          <div class="brand-logo">
            <el-avatar src="http://localhost:8065/uploads/data-agent/avatars/agent.png"/>
            <span class="brand-text">问数</span>
          </div>
        </div>

        <div class="brand-section">
          <span style="font-size: 1.5rem;margin-end: -1vw">{{ userInfo.username }}</span>
          <el-dropdown>
            <el-avatar :src="userInfo.avatar"/>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item @click="handleClick">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </div>
    </header>
    <!-- 页面内容区域 -->
    <main class="page-content" >
      <div v-if="isAdmin">
        <el-menu
            :default-active="route.path"
            class="el-menu-vertical-demo"
            style="height: 100%;max-width: 10vw"
            :collapse="isCollapse"
            :router="true"
            @select="handleMenuSelect"
        >
          <el-menu-item index="/homepage">
            <el-icon><location /></el-icon>
            <span>首页</span>
          </el-menu-item>
          <el-menu-item index="/agents">
            <el-icon><document /></el-icon>
            <span>智能体配置</span>
          </el-menu-item>
          <el-menu-item index="/model-config" >
            <el-icon><MessageBox /></el-icon>
            <span>模型配置</span>
          </el-menu-item>

          <el-sub-menu index="4">
            <template #title>
              <el-icon><location /></el-icon>
              <span>系统管理</span>
            </template>
            <el-menu-item-group>
              <el-menu-item index="/users">用户管理</el-menu-item>
              <el-menu-item index="/role">角色管理</el-menu-item>
              <el-menu-item index="/dept">部门管理</el-menu-item>
            </el-menu-item-group>
          </el-sub-menu>
        </el-menu>
      </div>
      <div v-else>
        <el-menu
            :default-active="route.path"
            class="el-menu-vertical-demo"
            style="height: 100%;max-width: 10vw"
            :collapse="isCollapse"
            :router="true"
            @select="handleMenuSelect"
        >
          <el-menu-item index="/homepage">
            <el-icon><location /></el-icon>
            <span>首页</span>
          </el-menu-item>
          <el-menu-item index="/usersagents">
            <el-icon><document /></el-icon>
            <span>智能体</span>
          </el-menu-item>
        </el-menu>
      </div>
      <div>
        <slot></slot>
      </div>
    </main>
  </div>
</template>

<script setup>
import {useRoute} from 'vue-router';
import {useUserStore} from "@/stores/user.js";
import {onMounted, ref} from "vue";
const userStore = useUserStore()
const route = useRoute()

const handleClick = () => {
  // eslint-disable-next-line no-alert
  userStore.logout()
}
const isCollapse = userStore.isCollapse
// 核心：滚动到内容区域顶部的方法
const isAdmin = userStore.isAdmin

const handleMenuSelect = () => {
  userStore.isCollapse = false
}
const userInfo = ref({
  avatar: '',
  username: '',
})
const handleInfo=()=>{
  userInfo.value.avatar = userStore.avatar
  userInfo.value.username = userStore.username
  console.log("userInfo",userInfo.value)
}

onMounted(()=>{
  handleInfo()
})

</script>

<style scoped>
.base-layout {
  min-height: 100vh;
  background: linear-gradient(135deg, #f8fafc 0%, #f1f5f9 100%);
}

.page-header {
  background: white;
  border-bottom: 1px solid #e2e8f0;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
  position: sticky;
  top: 0;
  z-index: 100;
}

.header-content {
  width: 100%;
  padding: 0 1.5rem;
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 4rem;
}

.brand-section {
  display: flex;
  align-items: center;
  gap: 2rem;
}

.brand-logo {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  font-size: 1.25rem;
  font-weight: 600;
  color: #1e293b;
}

.brand-logo i {
  font-size: 1.5rem;
  color: #3b82f6;
}

.header-nav {
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.nav-item {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  padding: 0.5rem 1rem;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.2s ease;
  color: #64748b;
  font-weight: 500;
}

.nav-item:hover {
  background: #f1f5f9;
  color: #334155;
}

.nav-item.active {
  background: #e0f2fe;
  color: #0369a1;
}

.nav-item i {
  font-size: 1rem;
}

.page-content {
  flex: 1;
  padding: 0;
  display: flex;
  background: #ffffff;
}
</style>
