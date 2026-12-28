/**
 * VForm 可视化表单 - API 接口封装
 *
 * 【设计说明】
 * 封装表单设计（vform_design）与填报数据（vform_data）两张表的后端接口，
 * 实现"拖拽设计 -> 数据库持久化 -> 填报入库"的完整闭环。
 *
 * 【接口对照表】
 * - getDesignList:   GET    /vform/design/list       分页查询表单设计
 * - getAllDesigns:   GET    /vform/design/all        查询全部表单（下拉用）
 * - getDesignById:   GET    /vform/design/queryById  查询设计详情（含 JSON）
 * - addDesign:       POST   /vform/design/add        新建表单
 * - editDesign:      PUT    /vform/design/edit       保存设计（写入 JSON）
 * - deleteDesign:    DELETE /vform/design/delete     删除表单
 * - getDataList:     GET    /vform/data/list         分页查询填报数据
 * - getDataById:     GET    /vform/data/queryById    查询填报详情
 * - addData:         POST   /vform/data/add          提交填报入库
 * - deleteData:      DELETE /vform/data/delete       删除填报数据
 */
import { defHttp } from '/@/utils/http/axios';

// 基础 API 路径前缀
const Api = {
  DesignList: '/vform/design/list',
  DesignAll: '/vform/design/all',
  DesignQueryById: '/vform/design/queryById',
  DesignAdd: '/vform/design/add',
  DesignEdit: '/vform/design/edit',
  DesignDelete: '/vform/design/delete',
  DataList: '/vform/data/list',
  DataQueryById: '/vform/data/queryById',
  DataAdd: '/vform/data/add',
  DataDelete: '/vform/data/delete',
};

/** 表单设计实体类型定义 */
export interface VformDesign {
  id: string;
  formName: string;
  formJson?: string; // VForm3 formJson 的 JSON 字符串
  remark?: string;
  createBy?: string;
  createTime?: string;
  updateBy?: string;
  updateTime?: string;
}

/** 填报数据实体类型定义 */
export interface VformData {
  id: string;
  designId: string;
  formData: string; // 填报内容的 JSON 字符串
  createBy?: string;
  createTime?: string;
}

// ============================================================================
// 表单设计相关接口
// ============================================================================

/** 分页查询表单设计列表 */
export const getDesignList = (params?: { pageNo?: number; pageSize?: number; formName?: string }) =>
  defHttp.get({ url: Api.DesignList, params });

/** 查询全部表单设计（轻量字段，供下拉选择） */
export const getAllDesigns = () => defHttp.get({ url: Api.DesignAll });

/** 根据 ID 查询表单设计（含完整设计 JSON） */
export const getDesignById = (id: string) =>
  defHttp.get<VformDesign>({ url: Api.DesignQueryById, params: { id } });

/** 新建表单（名称+备注），返回带 id 的新记录 */
export const addDesign = (data: { formName: string; remark?: string }) =>
  defHttp.post<VformDesign>({ url: Api.DesignAdd, data });

/** 保存表单设计（写入完整 formJson） */
export const editDesign = (data: { id: string; formName?: string; formJson?: string; remark?: string }) =>
  defHttp.put({ url: Api.DesignEdit, data });

/** 删除表单设计（支持逗号分隔的多个 ID） */
export const deleteDesign = (id: string) =>
  defHttp.delete({ url: Api.DesignDelete, params: { id } });

// ============================================================================
// 填报数据相关接口
// ============================================================================

/** 分页查询某表单的填报数据 */
export const getDataList = (params: { designId: string; pageNo?: number; pageSize?: number }) =>
  defHttp.get({ url: Api.DataList, params });

/** 根据 ID 查询填报详情 */
export const getDataById = (id: string) => defHttp.get<VformData>({ url: Api.DataQueryById, params: { id } });

/** 提交填报数据入库（formData 为动态字段对象） */
export const addData = (data: { designId: string; formData: Record<string, any> }) =>
  defHttp.post({ url: Api.DataAdd, data });

/** 删除填报数据（支持逗号分隔的多个 ID） */
export const deleteData = (id: string) => defHttp.delete({ url: Api.DataDelete, params: { id } });
