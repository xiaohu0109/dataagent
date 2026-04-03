<template>
  <BaseLayout>
    <div class="agent-dashboard-page">
      <!-- 页面标题 -->
      <div class="page-header">
        <h2>智能体管理总览</h2>
      </div>

      <!-- 数据概览卡片 -->
      <el-row :gutter="20" class="overview-cards">
        <el-col :span="6" v-for="(item, index) in overviewData" :key="index">
          <el-card class="stat-card">
            <el-statistic
                :title="item.title"
                :value="item.value"
                :value-style="{ color: item.color, fontSize: '24px', fontWeight: '600' }"
            >
              <template #prefix>
                <el-icon :style="{ color: item.color }">
                  <component :is="item.icon" />
                </el-icon>
              </template>
            </el-statistic>
          </el-card>
        </el-col>
      </el-row>

      <!-- 数据图表区域 -->
      <el-row :gutter="20" class="chart-section" style="margin-top: 20px;">
        <el-col :span="24">
          <el-card>
            <v-chart :option="chartOption" style="width: 100%; height: 400px;" />
          </el-card>
        </el-col>
      </el-row>

      <!-- 智能体列表 -->
      <div class="agent-list-section" style="margin-top: 20px;">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>智能体列表</span>
              <el-button type="text" icon="Refresh">刷新列表</el-button>
            </div>
          </template>
          <el-table :data="agentList" border style="width: 100%;">
            <el-table-column prop="id" label="ID" width="80" align="center" />
            <el-table-column prop="name" label="智能体名称" min-width="180" />
            <el-table-column prop="status" label="状态" width="100" align="center">
              <template #default="scope">
                <el-tag :type="formatStatus(scope.row.status).type">
                  {{ formatStatus(scope.row.status).text }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="category" label="分类" width="120" align="center" />
            <el-table-column prop="tags" label="标签" width="120" align="center" />
            <el-table-column prop="updateTime" label="最后更新时间" width="180" />
            <el-table-column label="头像" width="100" align="center">
              <template #default="scope">
                <el-image
                  style="width: 50px; height: 50px"
                  :src="scope.row.avatar"
                  :preview-src-list="[scope.row.avatar]"
                  :preview-teleported="true"
                  fit="cover"
                />
              </template>
            </el-table-column>
            <el-table-column label="操作" width="180" align="center">
              <template #default="scope">
                <el-button type="primary" size="small" icon="Edit">编辑</el-button>
                <el-button type="info" size="small" icon="Setting">配置</el-button>
                <el-button type="danger" size="small" icon="Delete">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </div>
    </div>
  </BaseLayout>
</template>
<script setup>
import { ref, onMounted } from 'vue';
import BaseLayout from "@/layouts/BaseLayout.vue";
// 引入Element Plus组件和图标
import {
  ElCard, ElStatistic, ElRow, ElCol, ElButton,
  ElTable, ElTableColumn, ElTag, ElIcon, ElImage
} from 'element-plus';
// 引入ECharts（数据可视化）
import { use } from 'echarts/core';
import { CanvasRenderer } from 'echarts/renderers';
import { BarChart, LineChart } from 'echarts/charts';
import {
  GridComponent,
  TooltipComponent,
  LegendComponent
} from 'echarts/components';
import VChart from 'vue-echarts';
import {getAgents} from "@/services/dept";
import {getUserCount} from "@/services/Sysuser";

// 注册ECharts模块
use([
  CanvasRenderer, BarChart, LineChart,
  GridComponent, TooltipComponent, LegendComponent
]);

// 模拟概览数据 - 将通过接口获取真实数据
const overviewData = ref([
  { title: '全部智能体', value: 0, icon: 'TurnOff', color: '#409EFF' },
  { title: '已发布', value: 0, icon: 'Check', color: '#67C23A' },
  { title: '待发布', value: 0, icon: 'Clock', color: '#E6A23C' },
  { title: '总用户', value: 0, icon: 'User', color: '#ea0000' },
]);

// 智能体列表数据 - 从接口获取真实数据
const agentList = ref([]);

const GetAgentAll = () => {
  getAgents().then(response => {
    agentList.value = response.data;

    // 更新概览数据统计
    const allAgents = response.data;
    const publishedAgents = allAgents.filter(agent => agent.status === 'published').length;
    const draftAgents = allAgents.filter(agent => agent.status === 'draft').length;
    // const offlineAgents = allAgents.filter(agent => agent.status === 'offline').length;

    overviewData.value[0].value = allAgents.length;
    overviewData.value[1].value = publishedAgents;
    overviewData.value[2].value = draftAgents;
    // overviewData.value[3].value = offlineAgents;
  }).catch(error => {
    console.error('获取智能体列表失败:', error);
  });

  getUserCount().then(response => {
    console.log(response.data);
    overviewData.value[3].value = response.data.data;
  }).catch(error => {
    console.error('获取用户数量失败:', error);
  });

};

// 图表配置（调用量趋势）
const chartOption = ref({
  title: { text: '近7天智能体调用量趋势', left: 'center' },
  tooltip: { trigger: 'axis' },
  legend: { data: ['总调用量', '成功调用'], top: 30 },
  grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
  xAxis: {
    type: 'category',
    data: ['1月16日', '1月17日', '1月18日', '1月19日', '1月20日', '1月21日', '今日'],
  },
  yAxis: { type: 'value' },
  series: [
    {
      name: '总调用量',
      type: 'line',
      data: [6580, 7250, 7890, 8120, 7980, 8542, 4250],
      smooth: true,
      itemStyle: { color: '#409EFF' }
    },
    {
      name: '成功调用',
      type: 'bar',
      data: [6250, 6980, 7560, 7890, 7650, 8210, 4020],
      itemStyle: { color: '#67C23A' }
    }
  ]
});

// 状态标签格式化
const formatStatus = (status) => {
  const statusMap = {
    draft: { text: '待发布', type: 'info' },
    published: { text: '已发布', type: 'success' },
    offline: { text: '已下线', type: 'warning' }
  };
  return statusMap[status] || { text: status, type: 'info' };
};

onMounted(() => {
  GetAgentAll();
});
</script>
<style scoped>
.agent-dashboard-page {
  min-height: 90vh;
  background: #ffffff;
  width: 89.5vw;
  padding: 20px;
}

/* 页面头部 */
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.page-header h2 {
  margin: 0;
  color: #1f2937;
  font-weight: 600;
}

/* 概览卡片 */
.overview-cards {
  margin-bottom: 0;
}

.stat-card {
  height: 120px;
  display: flex;
  align-items: center;
  padding: 0 20px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.05);
}

/* 卡片头部 */
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: #ffffff;
}
</style>