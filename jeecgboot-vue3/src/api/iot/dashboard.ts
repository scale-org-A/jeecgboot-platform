/**
 * IoT 仪表盘 - API 接口封装
 *
 * 封装 ThingsBoard 仪表盘相关的前端 API 调用。
 */
import { defHttp } from '/@/utils/http/axios';

const Api = {
  EmbedUrl: '/iot/dashboard/embedUrl',
  DashboardList: '/iot/dashboard/list',
  RefreshToken: '/iot/dashboard/refreshToken',
};

/** 仪表盘嵌入 URL 响应 */
export interface DashboardEmbedUrl {
  url: string;
  dashboardId: string;
  expiresIn: number;
}

/**
 * 获取仪表盘嵌入 URL（含 JWT Token）
 * @param dashboardId ThingsBoard 仪表盘 ID
 */
export const getDashboardEmbedUrl = (dashboardId: string) =>
  defHttp.get<DashboardEmbedUrl>({ url: Api.EmbedUrl, params: { dashboardId } });

/**
 * 获取仪表盘列表
 */
export const getDashboardList = (pageSize = 10, page = 0) =>
  defHttp.get({ url: Api.DashboardList, params: { pageSize, page } });

/**
 * 刷新 ThingsBoard JWT Token
 */
export const refreshToken = () =>
  defHttp.post<{ token: string }>({ url: Api.RefreshToken });
