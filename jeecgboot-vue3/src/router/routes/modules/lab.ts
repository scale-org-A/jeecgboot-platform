import type { AppRouteModule } from '/@/router/types';
import { LAYOUT } from '/@/router/constant';

/**
 * 实验室管理模块路由配置（v3.9.x modules 格式）
 * 由 build 脚本复制到平台项目 src/router/routes/modules/ 目录后生效
 */
const labRoutes: AppRouteModule = {
  path: '/lab',
  name: 'Lab',
  component: LAYOUT,
  redirect: '/lab/dashboard',
  meta: {
    title: '实验室管理',
    icon: 'ant-design:experiment-outlined',
    orderNo: 25,
  },
  children: [
    // ---- 可视化大屏 ----
    {
      path: 'dashboard',
      name: 'LabDashboard',
      component: () => import('/@/views/lab/labDashboard/LabDashboard.vue'),
      meta: {
        title: '可视化大屏',
        icon: 'ant-design:dashboard-outlined',
      },
    },
    // ---- 样品管理 ----
    {
      path: 'sample',
      name: 'LabSample',
      component: () => import('/@/views/lab/labSample/LabSampleList.vue'),
      meta: {
        title: '样品管理',
        icon: 'ant-design:box-plot-outlined',
      },
    },
    // ---- 排产管理 ----
    {
      path: 'productionOrder',
      name: 'LabProductionOrder',
      component: () => import('/@/views/lab/labProductionOrder/LabProductionOrderList.vue'),
      meta: {
        title: '排产管理',
        icon: 'ant-design:schedule-outlined',
      },
    },
    // ---- 工单管理 ----
    {
      path: 'workOrder',
      name: 'LabWorkOrder',
      component: () => import('/@/views/lab/labWorkOrder/LabWorkOrderList.vue'),
      meta: {
        title: '工单管理',
        icon: 'ant-design:file-text-outlined',
      },
    },
  ],
};

export default labRoutes;
