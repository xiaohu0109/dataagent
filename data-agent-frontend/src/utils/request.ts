import axios, { AxiosInstance, AxiosResponse } from 'axios';
import {ElementPlus} from "@element-plus/icons-vue";
import {ElMessage} from "element-plus";

// 创建 axios 实例
const request: AxiosInstance = axios.create({
  baseURL: '/api', // 使用 Vite 环境变量或默认值
  timeout: 10000, // 请求超时时间
});

// 请求拦截器
request.interceptors.request.use(
  (config: any) => {
    // 在发送请求之前做些什么，比如添加认证 token
    // const token = localStorage.getItem('token');
    // if (token && config.headers) {
    //   config.headers.Authorization = `Bearer ${token}`;
    // }
    return config;
  },
  (error: any) => {
    // 对请求错误做些什么
    console.error('Request Error:', error);
    return Promise.reject(error);
  }
);

// 响应拦截器
request.interceptors.response.use(
  (response: AxiosResponse) => {
    // 对响应数据做点什么
    return response;
  },
  (error: any) => {
    // 对响应错误做点什么
    console.error('Response Error:', error);
    if (error.status === 500) {
      // 服务器返回错误信息
      console.log('Server Error:', error.response.data);

      ElMessage.error(error.response.data.message.split(':')[1]);
    }
    return Promise.reject(error);
  }
);


export default request;