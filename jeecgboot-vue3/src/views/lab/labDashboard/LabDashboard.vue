<template>
  <div class="lab-dashboard">
    <!-- 顶部统计卡片 -->
    <a-row :gutter="16" class="stats-row">
      <a-col :span="6">
        <a-card size="small" class="stat-card">
          <a-statistic title="样品总数" :value="stats.sampleTotal || 0" :value-style="{ color: '#1890ff' }">
            <template #prefix><span style="font-size: 20px">📦</span></template>
          </a-statistic>
        </a-card>
      </a-col>
      <a-col :span="6">
        <a-card size="small" class="stat-card">
          <a-statistic title="进行中订单" :value="stats.activeOrders || 0" :value-style="{ color: '#fa8c16' }">
            <template #prefix><span style="font-size: 20px">📋</span></template>
          </a-statistic>
        </a-card>
      </a-col>
      <a-col :span="6">
        <a-card size="small" class="stat-card">
          <a-statistic title="执行中工单" :value="stats.activeWorkOrders || 0" :value-style="{ color: '#52c41a' }">
            <template #prefix><span style="font-size: 20px">⚙️</span></template>
          </a-statistic>
        </a-card>
      </a-col>
      <a-col :span="6">
        <a-card size="small" class="stat-card">
          <a-statistic title="能耗总费用(元)" :value="stats.energyCost || 0" :precision="2" :value-style="{ color: '#f5222d' }">
            <template #prefix><span style="font-size: 20px"></span></template>
          </a-statistic>
        </a-card>
      </a-col>
    </a-row>

    <!-- 中间区域：样品状态 + 订单进度 -->
    <a-row :gutter="16" style="margin-top: 16px">
      <!-- 样品状态分布 -->
      <a-col :span="8">
        <a-card title="样品状态分布" size="small">
          <div v-if="overviewData['样品统计']" class="chart-container">
            <div v-for="(count, name) in overviewData['样品统计']" :key="name" class="stat-item">
              <span class="stat-label">{{ name }}</span>
              <a-progress :percent="getPercent(count, sampleTotal)" :stroke-color="getSampleColor(name)" />
              <span class="stat-value">{{ count }}</span>
            </div>
          </div>
          <a-empty v-else description="暂无数据" />
        </a-card>
      </a-col>

      <!-- 订单状态分布 -->
      <a-col :span="8">
        <a-card title="订单状态分布" size="small">
          <div v-if="overviewData['订单统计']" class="chart-container">
            <div v-for="(count, name) in overviewData['订单统计']" :key="name" class="stat-item">
              <span class="stat-label">{{ name }}</span>
              <a-progress :percent="getPercent(count, orderTotal)" :stroke-color="getOrderColor(name)" />
              <span class="stat-value">{{ count }}</span>
            </div>
          </div>
          <a-empty v-else description="暂无数据" />
        </a-card>
      </a-col>

      <!-- 工单状态分布 -->
      <a-col :span="8">
        <a-card title="工单状态分布" size="small">
          <div v-if="overviewData['工单统计']" class="chart-container">
            <div v-for="(count, name) in overviewData['工单统计']" :key="name" class="stat-item">
              <span class="stat-label">{{ name }}</span>
              <a-progress :percent="getPercent(count, workOrderTotal)" :stroke-color="getWoColor(name)" />
              <span class="stat-value">{{ count }}</span>
            </div>
          </div>
          <a-empty v-else description="暂无数据" />
        </a-card>
      </a-col>
    </a-row>

    <!-- 底部区域：进行中订单 + 最新样品 -->
    <a-row :gutter="16" style="margin-top: 16px">
      <a-col :span="12">
        <a-card title="进行中订单" size="small" :loading="loading">
          <a-table
            :columns="activeOrderColumns"
            :data-source="activeOrders"
            :pagination="false"
            size="small"
            row-key="id"
          >
            <template #bodyCell="{ column, record }">
              <template v-if="column.key === 'status'">
                <a-tag :color="getOrderStatusColor(record.status)">
                  {{ getOrderStatusText(record.status) }}
                </a-tag>
              </template>
              <template v-if="column.key === 'priority'">
                <a-tag :color="record.priority === 3 ? 'red' : record.priority === 2 ? 'blue' : 'default'">
                  {{ record.priority === 3 ? '紧急' : record.priority === 2 ? '重要' : '普通' }}
                </a-tag>
              </template>
              <template v-if="column.key === 'progress'">
                <a-progress
                  :percent="record.quantity ? Math.round((record.completedQuantity || 0) / record.quantity * 100) : 0"
                  size="small"
                />
              </template>
            </template>
          </a-table>
        </a-card>
      </a-col>

      <a-col :span="12">
        <a-card title="最新样品动态" size="small" :loading="loading">
          <a-table
            :columns="recentSampleColumns"
            :data-source="recentSamples"
            :pagination="false"
            size="small"
            row-key="id"
          >
            <template #bodyCell="{ column, record }">
              <template v-if="column.key === 'status'">
                <a-tag :color="getSampleStatusColor(record.status)">
                  {{ getSampleStatusText(record.status) }}
                </a-tag>
              </template>
            </template>
          </a-table>
        </a-card>
      </a-col>
    </a-row>
  </div>
</template>

<script lang="ts" setup>
  import { ref, reactive, computed, onMounted, onUnmounted } from 'vue';
  import { getOverview, getActiveOrders, getRecentSamples } from '/@/api/lab/dashboard';

  const loading = ref(true);
  const overviewData = reactive<Record<string, any>>({});
  const activeOrders = ref<any[]>([]);
  const recentSamples = ref<any[]>([]);
  let refreshTimer: any = null;

  const stats = computed(() => {
    const sampleStats = overviewData['样品统计'] || {};
    const orderStats = overviewData['订单统计'] || {};
    const woStats = overviewData['工单统计'] || {};
    return {
      sampleTotal: Object.values(sampleStats).reduce((a: number, b: any) => a + Number(b), 0),
      activeOrders: (orderStats['待排产'] || 0) + (orderStats['生产中'] || 0) + (orderStats['异常'] || 0),
      activeWorkOrders: (woStats['待执行'] || 0) + (woStats['执行中'] || 0),
      energyCost: overviewData['能耗总费用'] || 0,
    };
  });

  const sampleTotal = computed(() => stats.value.sampleTotal);
  const orderTotal = computed(() => {
    const s = overviewData['订单统计'] || {};
    return Object.values(s).reduce((a: number, b: any) => a + Number(b), 0);
  });
  const workOrderTotal = computed(() => {
    const s = overviewData['工单统计'] || {};
    return Object.values(s).reduce((a: number, b: any) => a + Number(b), 0);
  });

  const activeOrderColumns = [
    { title: '订单编号', dataIndex: 'orderNo', key: 'orderNo', width: 120 },
    { title: '订单名称', dataIndex: 'orderName', key: 'orderName', ellipsis: true },
    { title: '优先级', key: 'priority', width: 70 },
    { title: '进度', key: 'progress', width: 120 },
    { title: '状态', key: 'status', width: 80 },
  ];

  const recentSampleColumns = [
    { title: '样品编号', dataIndex: 'sampleCode', key: 'sampleCode', width: 120 },
    { title: '样品名称', dataIndex: 'sampleName', key: 'sampleName', ellipsis: true },
    { title: '类型', dataIndex: 'sampleType', key: 'sampleType', width: 80 },
    { title: '状态', key: 'status', width: 80 },
    { title: '创建时间', dataIndex: 'createTime', key: 'createTime', width: 150 },
  ];

  async function loadData() {
    loading.value = true;
    try {
      const [overviewRes, ordersRes, samplesRes] = await Promise.all([
        getOverview(),
        getActiveOrders(),
        getRecentSamples(10),
      ]);
      Object.assign(overviewData, overviewRes || {});
      activeOrders.value = ordersRes || [];
      recentSamples.value = samplesRes || [];
    } catch (error) {
      console.error('加载大屏数据失败', error);
    } finally {
      loading.value = false;
    }
  }

  function getPercent(count: number, total: number): number {
    if (!total) return 0;
    return Math.round((Number(count) / total) * 100);
  }

  function getSampleColor(name: string): string {
    const map: Record<string, string> = { '待入库': '#d9d9d9', '在库': '#1890ff', '测试中': '#fa8c16', '已出库': '#52c41a', '已报废': '#f5222d' };
    return map[name] || '#1890ff';
  }

  function getOrderColor(name: string): string {
    const map: Record<string, string> = { '待排产': '#d9d9d9', '生产中': '#1890ff', '已完成': '#52c41a', '已取消': '#f5222d', '异常': '#fa8c16' };
    return map[name] || '#1890ff';
  }

  function getWoColor(name: string): string {
    const map: Record<string, string> = { '待执行': '#d9d9d9', '执行中': '#1890ff', '已完成': '#52c41a', '异常暂停': '#f5222d' };
    return map[name] || '#1890ff';
  }

  function getOrderStatusColor(status: number): string {
    const map: Record<number, string> = { 0: 'default', 1: 'blue', 2: 'green', 3: 'red', 4: 'orange' };
    return map[status] || 'default';
  }

  function getOrderStatusText(status: number): string {
    const map: Record<number, string> = { 0: '待排产', 1: '生产中', 2: '已完成', 3: '已取消', 4: '异常' };
    return map[status] || '未知';
  }

  function getSampleStatusColor(status: number): string {
    const map: Record<number, string> = { 0: 'default', 1: 'blue', 2: 'orange', 3: 'green', 4: 'red' };
    return map[status] || 'default';
  }

  function getSampleStatusText(status: number): string {
    const map: Record<number, string> = { 0: '待入库', 1: '在库', 2: '测试中', 3: '已出库', 4: '已报废' };
    return map[status] || '未知';
  }

  onMounted(() => {
    loadData();
    refreshTimer = setInterval(loadData, 30000); // 30秒自动刷新
  });

  onUnmounted(() => {
    if (refreshTimer) clearInterval(refreshTimer);
  });
</script>

<style lang="less" scoped>
  .lab-dashboard {
    padding: 16px;
    background: #f0f2f5;
    min-height: calc(100vh - 64px);
  }

  .stats-row {
    .stat-card {
      border-radius: 8px;
      box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
    }
  }

  .chart-container {
    padding: 8px 0;
  }

  .stat-item {
    display: flex;
    align-items: center;
    margin-bottom: 12px;
    gap: 8px;

    .stat-label {
      width: 60px;
      font-size: 13px;
      color: #666;
      flex-shrink: 0;
    }

    .stat-value {
      width: 40px;
      text-align: right;
      font-size: 14px;
      font-weight: 600;
      flex-shrink: 0;
    }
  }
</style>
