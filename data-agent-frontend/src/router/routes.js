/*
 * Copyright 2024-2026 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

// 路由模块化配置
const routes = [
  // 首页重定向
  {
    path: '/',
    redirect: '/login',
  },

  // 智能体管理模块
  {
    path: '/agents',
    name: 'AgentList',
    component: () => import('@/views/AgentList.vue'),
    meta: {
      title: '智能体列表',
      module: 'agent',
    },
  },
  {
    path: '/agent/create',
    name: 'AgentCreate',
    component: () => import('@/views/AgentCreate.vue'),
    meta: {
      title: '创建智能体',
      module: 'agent',
    },
  },
  {
    path: '/agent/:id',
    name: 'AgentDetail',
    component: () => import('@/views/AgentDetail.vue'),
    meta: {
      title: '智能体详情',
      module: 'agent',
    },
  },

  {
    path: '/agent/:id/run',
    name: 'AgentRun',
    component: () => import('@/views/AgentRun.vue'),
    meta: {
      title: '运行智能体',
      module: 'agent',
    },
  },

  // 模型配置模块
  {
    path: '/model-config',
    name: 'ModelConfig',
    component: () => import('@/views/ModelConfig.vue'),
    meta: {
      title: '模型配置',
      module: 'config',
    },
  },

  // 404页面
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    component: () => import('@/views/NotFound.vue'),
    meta: {
      title: '页面未找到',
      module: 'error',
    },
  }
  ,{
    path: '/homepage',
    name: 'homepage',
    component: () => import('@/views/Homepage.vue'),
  },
  {
    path: '/login',
    name: 'login',
    component: () => import('@/views/LoginView.vue')
  },
  {
    path: '/register',
    name: 'register',
    component: () => import('@/views/Register.vue')
  },
  {
    path: '/users',
    name: 'UserInfo',
    component: () => import('@/views/UserInfo.vue'),
    meta: {
      title: '用户管理',
      module: 'user',
    },
  },{
    path: '/role',
    name: 'role',
    component: () => import('@/views/Role.vue'),
    meta: {
      title: '角色管理',
      module: 'role',
    },
  },{
    path: '/dept',
    name: 'dept',
    component: () => import('@/views/dept.vue'),
    meta: {
      title: '部门管理',
      module: 'dept',
    },
  },// 智能体管理模块
  {
    path: '/usersagents',
    name: 'usersagents',
    component: () => import('@/views/UserAgentList.vue'),
    meta: {
      title: '智能体列表',
      module: 'usersagents',
    },
  },
];

export default routes;
