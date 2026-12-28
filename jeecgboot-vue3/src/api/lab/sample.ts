import { defHttp } from '/@/utils/http/axios';

const Api = {
  List: '/lab/sample/list',
  QueryById: '/lab/sample/queryById',
  Add: '/lab/sample/add',
  Edit: '/lab/sample/edit',
  Delete: '/lab/sample/delete',
  Inbound: '/lab/sample/inbound',
  StartTest: '/lab/sample/startTest',
  CompleteTest: '/lab/sample/completeTest',
  Outbound: '/lab/sample/outbound',
  Scrap: '/lab/sample/scrap',
  StatusStats: '/lab/sample/statusStats',
};

export interface LabSample {
  id: string;
  sampleCode: string;
  sampleName: string;
  sampleType?: string;
  batchNo?: string;
  specification?: string;
  quantity?: number;
  unit?: string;
  source?: string;
  status: number;
  storageLocation?: string;
  custodian?: string;
  testItem?: string;
  testResult?: string;
  testOperator?: string;
  testTime?: string;
  outboundTime?: string;
  outboundReason?: string;
  scrapTime?: string;
  scrapReason?: string;
  remark?: string;
  createTime?: string;
}

export const getSampleList = (params?: any) => defHttp.get({ url: Api.List, params });
export const getSampleById = (id: string) => defHttp.get({ url: Api.QueryById, params: { id } });
export const addSample = (data: LabSample) => defHttp.post({ url: Api.Add, data });
export const editSample = (data: LabSample) => defHttp.put({ url: Api.Edit, data });
export const deleteSample = (id: string) => defHttp.delete({ url: Api.Delete, params: { id } });
export const inboundSample = (id: string) => defHttp.post({ url: Api.Inbound, params: { id } });
export const startTest = (id: string, testItem?: string, testOperator?: string) =>
  defHttp.post({ url: Api.StartTest, params: { id, testItem, testOperator } });
export const completeTest = (id: string, testResult?: string) =>
  defHttp.post({ url: Api.CompleteTest, params: { id, testResult } });
export const outboundSample = (id: string, reason?: string) =>
  defHttp.post({ url: Api.Outbound, params: { id, reason } });
export const scrapSample = (id: string, reason?: string) =>
  defHttp.post({ url: Api.Scrap, params: { id, reason } });
export const getStatusStats = () => defHttp.get({ url: Api.StatusStats });
