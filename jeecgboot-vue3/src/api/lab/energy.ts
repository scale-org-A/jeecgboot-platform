import { defHttp } from '/@/utils/http/axios';

const Api = {
  List: '/lab/energy/list',
  Add: '/lab/energy/add',
  Delete: '/lab/energy/delete',
  StatsByType: '/lab/energy/statsByType',
  TodayOverview: '/lab/energy/todayOverview',
};

export interface LabEnergyRecord {
  id: string;
  deviceId?: string;
  deviceName?: string;
  energyType: string;
  readingValue: number;
  unit?: string;
  recordTime: string;
  periodType?: string;
  cost?: number;
  createTime?: string;
}

export const getEnergyList = (params?: any) => defHttp.get({ url: Api.List, params });
export const addEnergyRecord = (data: LabEnergyRecord) => defHttp.post({ url: Api.Add, data });
export const deleteEnergyRecord = (id: string) => defHttp.delete({ url: Api.Delete, params: { id } });
export const getStatsByType = () => defHttp.get({ url: Api.StatsByType });
export const getTodayOverview = () => defHttp.get({ url: Api.TodayOverview });
