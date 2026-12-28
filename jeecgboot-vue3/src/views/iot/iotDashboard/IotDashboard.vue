<template>
  <!--
    IoT 数据监控仪表盘页面

    【功能说明】
    本页面通过 iframe 嵌入 ThingsBoard 仪表盘，实现以下功能：
    1. 选择并展示不同的 ThingsBoard 仪表盘
    2. 自动注入 JWT Token 实现免登录访问
    3. 支持全屏展示模式
    4. Token 过期自动刷新

    【iframe 嵌入原理】
    ThingsBoard 仪表盘的标准访问 URL 格式：
      http://tb-host:9090/dashboard/{dashboardId}

    为了实现免登录嵌入，通过后端接口获取带 Token 的 URL：
      http://tb-host:9090/dashboard/{dashboardId}?accessToken={jwt_token}

    前端将此 URL 设置为 iframe 的 src 属性即可直接展示仪表盘内容。

    【注意事项】
    - ThingsBoard 需要配置允许 iframe 嵌入（设置 X-Frame-Options）
    - 生产环境建议使用 HTTPS 防止 Token 泄露
    - Token 有过期时间，需定期刷新
  -->
  <div class="iot-dashboard-container">
    <!-- 顶部工具栏 -->
    <div class="dashboard-toolbar">
      <div class="toolbar-left">
        <a-space>
          <!-- 仪表盘选择器 -->
          <a-select
            v-model:value="selectedDashboardId"
            placeholder="请选择仪表盘"
            style="width: 300px"
            @change="handleDashboardChange"
          >
            <a-select-option
              v-for="item in dashboardOptions"
              :key="item.value"
              :value="item.value"
            >
              {{ item.label }}
            </a-select-option>
          </a-select>

          <!-- 刷新按钮 -->
          <a-button
            type="primary"
            @click="handleRefresh"
            :loading="loading"
            preIcon="ant-design:reload-outlined"
          >
            刷新仪表盘
          </a-button>
        </a-space>
      </div>

      <div class="toolbar-right">
        <a-space>
          <!-- Token 状态指示 -->
          <a-badge
            :status="tokenValid ? 'success' : 'error'"
            :text="tokenValid ? 'Token 有效' : 'Token 已过期'"
          />

          <!-- 全屏按钮 -->
          <a-button
            type="link"
            @click="handleFullscreen"
            preIcon="ant-design:fullscreen-outlined"
          >
            全屏
          </a-button>
        </a-space>
      </div>
    </div>

    <!-- iframe 仪表盘展示区域 -->
    <div class="dashboard-content" ref="dashboardContentRef">
      <!-- 加载中状态 -->
      <div v-if="loading" class="loading-overlay">
        <a-spin size="large" tip="正在加载仪表盘..." />
      </div>

      <!-- 未选择仪表盘时的提示 -->
      <div v-else-if="!embedUrl" class="empty-overlay">
        <a-empty description="请从上方选择一个仪表盘">
          <template #image>
            <ant-design:dashboard-outlined style="font-size: 64px; color: #d9d9d9" />
          </template>
        </a-empty>
        <div class="empty-hint">
          <a-steps :current="0" size="small" direction="vertical">
            <a-step title="登录 ThingsBoard" description="访问 http://localhost:9090，使用 tenant 账号登录" />
            <a-step title="创建仪表盘" description="在 TB 中创建仪表盘并添加 Widget 组件" />
            <a-step title="复制仪表盘 ID" description="从仪表盘 URL 中获取 ID，在上方选择器中配置" />
          </a-steps>
        </div>
      </div>

      <!-- 仪表盘 iframe -->
      <iframe
        v-else
        ref="iframeRef"
        :src="embedUrl"
        class="dashboard-iframe"
        frameborder="0"
        allowfullscreen
        @load="handleIframeLoad"
      />
    </div>
  </div>
</template>

<script lang="ts" setup>
  /**
   * IoT 仪表盘页面 - 脚本部分
   *
   * 核心逻辑：
   * 1. 从后端获取仪表盘嵌入 URL（含 JWT Token）
   * 2. 将 URL 设置为 iframe 的 src
   * 3. 定时刷新 Token 防止过期
   * 4. 支持全屏展示
   */
  import { ref, onMounted, onUnmounted } from 'vue';
  import { useMessage } from '/@/hooks/web/useMessage';
  import { getDashboardEmbedUrl, refreshToken } from '/@/api/iot/dashboard';

  const { createMessage } = useMessage();

  // ============================================================================
  // 响应式数据
  // ============================================================================

  /** 当前选中的仪表盘 ID */
  const selectedDashboardId = ref('');

  /** 仪表盘嵌入 URL（由后端返回，含 Token） */
  const embedUrl = ref('');

  /** 加载状态 */
  const loading = ref(false);

  /** Token 是否有效 */
  const tokenValid = ref(false);

  /** iframe DOM 引用 */
  const iframeRef = ref<HTMLIFrameElement>();

  /** 仪表盘容器 DOM 引用（用于全屏） */
  const dashboardContentRef = ref<HTMLElement>();

  /** Token 刷新定时器 */
  let tokenRefreshTimer: ReturnType<typeof setInterval> | null = null;

  // ============================================================================
  // 仪表盘选项配置
  // ============================================================================

  /**
   * 仪表盘下拉选项
   *
   * 【配置说明】
   * 实际项目中，仪表盘列表应从后端 API 动态获取。
   * 这里提供静态配置作为演示，value 为 ThingsBoard 仪表盘的 UUID。
   *
   * 获取仪表盘 ID 的方法：
   * 1. 登录 ThingsBoard Web UI
   * 2. 打开目标仪表盘
   * 3. 从浏览器地址栏获取 UUID：/dashboard/{这里就是ID}
   */
  const dashboardOptions = [
    {
      label: '设备总览仪表盘',
      value: 'your-dashboard-uuid-here',
    },
    {
      label: '温度监控仪表盘',
      value: 'your-temperature-dashboard-uuid',
    },
    {
      label: '能耗分析仪表盘',
      value: 'your-energy-dashboard-uuid',
    },
  ];

  // ============================================================================
  // 核心方法
  // ============================================================================

  /**
   * 加载仪表盘（获取嵌入 URL 并设置到 iframe）
   *
   * 流程：
   * 1. 调用后端 /iot/dashboard/embedUrl 接口
   * 2. 后端返回含 JWT Token 的完整 URL
   * 3. 将 URL 设置为 iframe 的 src 属性
   * 4. ThingsBoard 验证 Token 后直接展示仪表盘
   */
  async function loadDashboard(dashboardId: string) {
    if (!dashboardId) {
      embedUrl.value = '';
      return;
    }

    loading.value = true;
    try {
      const res = await getDashboardEmbedUrl(dashboardId);
      embedUrl.value = res?.url || '';
      tokenValid.value = true;
    } catch (error: any) {
      createMessage.error('加载仪表盘失败: ' + (error?.message || '未知错误'));
      embedUrl.value = '';
      tokenValid.value = false;
    } finally {
      loading.value = false;
    }
  }

  /** 仪表盘选择变更 */
  function handleDashboardChange(dashboardId: string) {
    selectedDashboardId.value = dashboardId;
    loadDashboard(dashboardId);
  }

  /** 手动刷新仪表盘 */
  function handleRefresh() {
    if (!selectedDashboardId.value) {
      createMessage.warning('请先选择仪表盘');
      return;
    }
    loadDashboard(selectedDashboardId.value);
  }

  /** iframe 加载完成回调 */
  function handleIframeLoad() {
    loading.value = false;
    console.log('仪表盘 iframe 加载完成');
  }

  /**
   * 全屏展示
   * 使用浏览器 Fullscreen API 将仪表盘容器设为全屏
   */
  function handleFullscreen() {
    const el = dashboardContentRef.value;
    if (!el) return;

    if (document.fullscreenElement) {
      document.exitFullscreen();
    } else {
      el.requestFullscreen().catch((err) => {
        createMessage.error('全屏失败: ' + err.message);
      });
    }
  }

  // ============================================================================
  // Token 自动刷新
  // ============================================================================

  /**
   * 启动 Token 定时刷新
   *
   * JWT Token 默认有效期 3600 秒（1 小时），
   * 每 30 分钟自动刷新一次，确保仪表盘不会因 Token 过期而中断。
   */
  function startTokenRefresh() {
    tokenRefreshTimer = setInterval(async () => {
      try {
        await refreshToken();
        tokenValid.value = true;
        // 如果当前有仪表盘在展示，重新加载以使用新 Token
        if (selectedDashboardId.value && embedUrl.value) {
          loadDashboard(selectedDashboardId.value);
        }
      } catch {
        tokenValid.value = false;
        createMessage.warning('Token 刷新失败，仪表盘可能需要重新登录');
      }
    }, 30 * 60 * 1000); // 30 分钟
  }

  // ============================================================================
  // 生命周期
  // ============================================================================

  onMounted(() => {
    startTokenRefresh();
  });

  onUnmounted(() => {
    // 组件销毁时清除定时器，防止内存泄漏
    if (tokenRefreshTimer) {
      clearInterval(tokenRefreshTimer);
    }
  });
</script>

<style lang="less" scoped>
  /**
   * 仪表盘页面样式
   *
   * 布局说明：
   * - 顶部工具栏：固定高度 56px，包含仪表盘选择器和操作按钮
   * - 内容区域：占据剩余全部空间，iframe 自适应填充
   */
  .iot-dashboard-container {
    display: flex;
    flex-direction: column;
    height: calc(100vh - 64px); // 减去顶部导航栏高度
    background: #f0f2f5;
  }

  .dashboard-toolbar {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 12px 16px;
    background: #fff;
    border-bottom: 1px solid #f0f0f0;
    box-shadow: 0 1px 2px rgba(0, 0, 0, 0.03);
  }

  .dashboard-content {
    position: relative;
    flex: 1;
    overflow: hidden;
    background: #fff;
    margin: 12px;
    border-radius: 4px;
    box-shadow: 0 1px 3px rgba(0, 0, 0, 0.08);
  }

  .dashboard-iframe {
    width: 100%;
    height: 100%;
    border: none;
  }

  .loading-overlay,
  .empty-overlay {
    position: absolute;
    top: 0;
    left: 0;
    right: 0;
    bottom: 0;
    display: flex;
    flex-direction: column;
    justify-content: center;
    align-items: center;
    background: #fff;
  }

  .empty-hint {
    margin-top: 24px;
    padding: 0 40px;
    max-width: 500px;
  }
</style>
