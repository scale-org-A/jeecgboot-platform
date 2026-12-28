import { defHttp } from '/@/utils/http/axios';

const Api = {
  Overview: '/lab/dashboard/overview',
  ActiveOrders: '/lab/dashboard/activeOrders',
  RecentSamples: '/lab/dashboard/recentSamples',
  EnergyTrend: '/lab/dashboard/energyTrend',
  ConfigList: '/lab/dashboard/configList',
  ConfigSave: '/lab/dashboard/configSave',
};

export const getOverview = () => defHttp.get({ url: Api.Overview });
export const getActiveOrders = () => defHttp.get({ url: Api.ActiveOrders });
export const getRecentSamples = (limit?: number) =>
  defHttp.get({ url: Api.RecentSamples, params: { limit } });
export const getEnergyTrend = (days?: number) =>
  defHttp.get({ url: Api.EnergyTrend, params: { days } });
export const getConfigList = () => defHttp.get({ url: Api.ConfigList });
export const saveConfig = (data: any) => defHttp.post({ url: Api.ConfigSave, data });
