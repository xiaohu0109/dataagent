import { defineStore } from 'pinia'
import router from "@/router/index.js";

export const useUserStore = defineStore('user', {
  state: () => ({
    token: '',
    isAdmin: false,
    isCollapse: false,
    avatar: '',
    username: ''
  }),
  actions: {
    /**
     * 登录：保存 token 及用户基础信息
     * @param {Object} loginRes - 登录接口返回结果，包含 token 和用户信息
     */
    login(loginRes) {
      this.token = loginRes.token || ''
      this.isAdmin = loginRes.isAdmin
      this.avatar = loginRes.avatar || ''
      this.username = loginRes.username
      console.log("存储成功")
    },

    /**
     * 退出登录：清空所有状态，同时自动清除本地存储中的 token
     */
    logout() {
      // 重置 Store 到初始状态（token 会被置为空，同时插件自动同步删除本地存储的 token）
      this.$reset()
      // 可选：附加其他退出逻辑（如跳转到登录页、清除其他缓存等）
      console.log("退出成功")
      router.push('/login')
    },

    /**
     * 切换侧边栏折叠状态
     * @param {boolean} collapse - 是否折叠侧边栏
     */
    toggleCollapse(collapse) {
      this.isCollapse = collapse;
    },
  },

  persist: {
    // 选择存储位置（sessionStorage 更安全，浏览器关闭后自动销毁 token）
    storage: localStorage, // 如需切换为 sessionStorage，直接替换即可
    // 精准指定持久化 token（即使后续新增 state 属性，也不会被意外持久化）
    paths: ['token', 'isAdmin']
  }
})