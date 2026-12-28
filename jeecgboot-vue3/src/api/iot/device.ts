/**
 * IoT 设备管理 - API 接口封装
 *
 * 【设计说明】
 * 本文件封装了所有 IoT 设备相关的后端 API 调用，使用 JeecgBoot-Vue3 框架
 * 提供的 defHttp 工具函数（基于 Axios 封装）。
 *
 * 【使用方式】
 * 在 Vue 组件中导入并使用：
 *   import { getDeviceList, addDevice } from '/@/api/iot/device';
 *   const list = await getDeviceList(params);
 *
 * 【接口对照表】
 * - getDeviceList:     GET  /iot/device/list         分页查询
 * - getDeviceById:     GET  /iot/device/queryById    详情查询
 * - addDevice:         POST /iot/device/add          新增设备
 * - editDevice:        PUT  /iot/device/edit         编辑设备
 * - deleteDevice:      DELETE /iot/device/delete     删除设备
 * - syncAllDevices:    POST /iot/device/syncAll      批量同步
 * - getDeviceTelemetry: GET  /iot/device/telemetry   遥测数据
 * - getDeviceAttributes: GET /iot/device/attributes  设备属性
 * - updateAttributes:  POST /iot/device/attributes   更新属性
 */
import { defHttp } from '/@/utils/http/axios';

// 基础 API 路径前缀
const Api = {
  DeviceList: '/iot/device/list',
  DeviceQueryById: '/iot/device/queryById',
  DeviceAdd: '/iot/device/add',
  DeviceEdit: '/iot/device/edit',
  DeviceDelete: '/iot/device/delete',
  DeviceSyncAll: '/iot/device/syncAll',
  DeviceTelemetry: '/iot/device/telemetry',
  DeviceAttributes: '/iot/device/attributes',
};

/** IoT 设备实体类型定义 */
export interface IotDevice {
  id: string;
  name: string;
  type: string;
  label?: string;
  location?: string;
  owner?: string;
  description?: string;
  status: number;       // 0-离线, 1-在线, 2-故障, 3-维护中
  tbDeviceId?: string;  // ThingsBoard 设备 ID
  tbDeviceName?: string;
  tbDeviceType?: string;
  syncStatus: number;   // 0-未同步, 1-已同步
  createTime?: string;
  updateTime?: string;
}

/** 设备同步请求 VO */
export interface DeviceSyncVO {
  id?: string;
  name: string;
  type: string;
  label?: string;
  location?: string;
  owner?: string;
  description?: string;
  syncToTB?: boolean;
}

/** 遥测数据 VO */
export interface TelemetryDataVO {
  deviceName: string;
  tbDeviceId: string;
  keys: string[];
  data: Record<string, TelemetryPoint[]>;
}

/** 单个遥测数据点 */
export interface TelemetryPoint {
  ts: number;   // 时间戳（毫秒）
  value: any;   // 测量值
}

/** 分页查询参数 */
export interface DeviceListParams {
  pageNo?: number;
  pageSize?: number;
  name?: string;
  type?: string;
  status?: number;
  syncStatus?: number;
}

// ============================================================================
// API 方法定义
// ============================================================================

/**
 * 分页查询设备列表
 * @param params 查询参数（含分页和过滤条件）
 */
export const getDeviceList = (params?: DeviceListParams) =>
  defHttp.get({ url: Api.DeviceList, params });

/**
 * 根据 ID 查询设备详情
 * @param id 设备 ID
 */
export const getDeviceById = (id: string) =>
  defHttp.get({ url: Api.DeviceQueryById, params: { id } });

/**
 * 新增 IoT 设备（同步到 ThingsBoard）
 * @param data 设备信息
 */
export const addDevice = (data: DeviceSyncVO) =>
  defHttp.post({ url: Api.DeviceAdd, data });

/**
 * 编辑 IoT 设备（同步更新到 ThingsBoard）
 * @param data 设备信息（需包含 id）
 */
export const editDevice = (data: DeviceSyncVO) =>
  defHttp.put({ url: Api.DeviceEdit, data });

/**
 * 删除 IoT 设备（同时删除 ThingsBoard 中的对应设备）
 * @param id 设备 ID（支持逗号分隔的多个 ID）
 */
export const deleteDevice = (id: string) =>
  defHttp.delete({ url: Api.DeviceDelete, params: { id } });

/**
 * 批量同步未同步设备到 ThingsBoard
 */
export const syncAllDevices = () =>
  defHttp.post({ url: Api.DeviceSyncAll });

/**
 * 查询设备实时遥测数据
 * @param id   本地设备 ID
 * @param keys 遥测键名（如 "temperature,humidity"）
 */
export const getDeviceTelemetry = (id: string, keys?: string) =>
  defHttp.get({ url: Api.DeviceTelemetry, params: { id, keys } });

/**
 * 查询设备服务端属性
 * @param id   本地设备 ID
 * @param keys 属性键名（逗号分隔）
 */
export const getDeviceAttributes = (id: string, keys?: string) =>
  defHttp.get({ url: Api.DeviceAttributes, params: { id, keys } });

/**
 * 更新设备服务端属性
 * @param data { deviceId, attributes }
 */
export const updateAttributes = (data: { deviceId: string; attributes: Record<string, any> }) =>
  defHttp.post({ url: Api.DeviceAttributes, data });
