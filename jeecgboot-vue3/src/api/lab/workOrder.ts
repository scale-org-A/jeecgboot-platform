import { defHttp } from '/@/utils/http/axios';

const Api = {
  List: '/lab/workOrder/list',
  ListByOrderId: '/lab/workOrder/listByOrderId',
  QueryById: '/lab/workOrder/queryById',
  Add: '/lab/workOrder/add',
  Edit: '/lab/workOrder/edit',
  Delete: '/lab/workOrder/delete',
  StartWork: '/lab/workOrder/startWork',
  CompleteWork: '/lab/workOrder/completeWork',
  MarkException: '/lab/workOrder/markException',
};

export interface LabWorkOrder {
  id: string;
  workOrderNo: string;
  orderId?: string;
  processName?: string;
  processSeq?: number;
  assignedTo?: string;
  workstation?: string;
  planHours?: number;
  actualHours?: number;
  planQuantity?: number;
  completedQuantity?: number;
  defectQuantity?: number;
  status: number;
  progress?: number;
  exceptionType?: string;
  exceptionDesc?: string;
  startTime?: string;
  endTime?: string;
  remark?: string;
  createTime?: string;
}

export const getWorkOrderList = (params?: any) => defHttp.get({ url: Api.List, params });
export const getWorkOrderByOrderId = (orderId: string) =>
  defHttp.get({ url: Api.ListByOrderId, params: { orderId } });
export const getWorkOrderById = (id: string) => defHttp.get({ url: Api.QueryById, params: { id } });
export const addWorkOrder = (data: LabWorkOrder) => defHttp.post({ url: Api.Add, data });
export const editWorkOrder = (data: LabWorkOrder) => defHttp.put({ url: Api.Edit, data });
export const deleteWorkOrder = (id: string) => defHttp.delete({ url: Api.Delete, params: { id } });
export const startWork = (id: string) => defHttp.post({ url: Api.StartWork, params: { id } });
export const completeWork = (id: string, completedQty?: number, defectQty?: number) =>
  defHttp.post({ url: Api.CompleteWork, params: { id, completedQty, defectQty } });
export const markWorkException = (id: string, exceptionType?: string, exceptionDesc?: string) =>
  defHttp.post({ url: Api.MarkException, params: { id, exceptionType, exceptionDesc } });
