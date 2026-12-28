/**
 * IoT 模块路由配置（v3.9.x modules 格式）
 * 由 build 脚本复制到平台项目 src/router/routes/modules/ 目录后生效
 *
 * 【路由结构】
 * /iot
 *   ├── /iot/device        设备管理（列表 + 表单）
 *   └── /iot/dashboard     数据监控（ThingsBoard 仪表盘）
 */
import type { AppRouteModule } from '/@/router/types';
import { LAYOUT } from '/@/router/constant';

const iotRoutes: AppRouteModule = {
  path: '/iot',
  name: 'IoT',
  component: LAYOUT,
  redirect: '/iot/device',
  meta: {
    title: 'IoT 管理',
    icon: 'ant-design:cloud-server-outlined',
    orderNo: 30,
  },
  children: [
    // ---- 设备管理 ----
    {
      path: 'device',
      name: 'IotDevice',
      component: () => import('/@/views/iot/device/IotDeviceList.vue'),
      meta: {
        title: '设备管理',
        icon: 'ant-design:api-outlined',
      },
    },
    // ---- 设备表单（隐藏路由，从列表页跳转） ----
    {
      path: 'device/form/:id?',
      name: 'IotDeviceForm',
      component: () => import('/@/views/iot/device/IotDeviceForm.vue'),
      meta: {
        title: '设备编辑',
        hideMenu: true,
      },
    },
    // ---- 数据监控 ----
    {
      path: 'dashboard',
      name: 'IotDashboard',
      component: () => import('/@/views/iot/dashboard/IotDashboard.vue'),
      meta: {
        title: '数据监控',
        icon: 'ant-design:dashboard-outlined',
      },
    },
  ],
};

export default iotRoutes;
