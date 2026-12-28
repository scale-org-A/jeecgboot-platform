import { defHttp } from '/@/utils/http/axios';

const Api = {
  List: '/lab/productionOrder/list',
  QueryById: '/lab/productionOrder/queryById',
  Add: '/lab/productionOrder/add',
  Edit: '/lab/productionOrder/edit',
  Delete: '/lab/productionOrder/delete',
  StartProduction: '/lab/productionOrder/startProduction',
  Complete: '/lab/productionOrder/complete',
  Cancel: '/lab/productionOrder/cancel',
  MarkException: '/lab/productionOrder/markException',
};

export interface LabProductionOrder {
  id: string;
  orderNo: string;
  orderName: string;
  productName?: string;
  quantity?: number;
  completedQuantity?: number;
  planStartDate?: string;
  planEndDate?: string;
  actualStartDate?: string;
  actualEndDate?: string;
  priority?: number;
  status: number;
  processFlow?: string;
  capacityPlan?: number;
  actualCapacity?: number;
  exceptionDesc?: string;
  remark?: string;
  createTime?: string;
}

export const getOrderList = (params?: any) => defHttp.get({ url: Api.List, params });
export const getOrderById = (id: string) => defHttp.get({ url: Api.QueryById, params: { id } });
export const addOrder = (data: LabProductionOrder) => defHttp.post({ url: Api.Add, data });
export const editOrder = (data: LabProductionOrder) => defHttp.put({ url: Api.Edit, data });
export const deleteOrder = (id: string) => defHttp.delete({ url: Api.Delete, params: { id } });
export const startProduction = (id: string) => defHttp.post({ url: Api.StartProduction, params: { id } });
export const completeOrder = (id: string) => defHttp.post({ url: Api.Complete, params: { id } });
export const cancelOrder = (id: string) => defHttp.post({ url: Api.Cancel, params: { id } });
export const markException = (id: string, exceptionDesc?: string) =>
  defHttp.post({ url: Api.MarkException, params: { id, exceptionDesc } });
