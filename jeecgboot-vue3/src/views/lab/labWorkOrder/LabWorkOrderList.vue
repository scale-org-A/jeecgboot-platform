<template>
  <div>
    <BasicTable @register="registerTable">
      <template #toolbar>
        <a-button type="primary" @click="handleAdd" preIcon="ant-design:plus-outlined">
          新增工单
        </a-button>
      </template>

      <template #status="{ record }">
        <a-tag :color="getStatusColor(record.status)">
          {{ getStatusText(record.status) }}
        </a-tag>
      </template>

      <template #progress="{ record }">
        <a-progress :percent="record.progress || 0" size="small" />
      </template>

      <template #action="{ record }">
        <TableAction :actions="getActions(record)" />
      </template>
    </BasicTable>

    <!-- 新增/编辑弹窗 -->
    <a-modal
      v-model:visible="formVisible"
      :title="isUpdate ? '编辑工单' : '新增工单'"
      :width="700"
      @ok="handleFormOk"
      @cancel="formVisible = false"
    >
      <a-form :model="formData" :label-col="{ span: 6 }" :wrapper-col="{ span: 16 }">
        <a-form-item label="工单编号" required>
          <a-input v-model:value="formData.workOrderNo" />
        </a-form-item>
        <a-form-item label="工序名称">
          <a-input v-model:value="formData.processName" />
        </a-form-item>
        <a-form-item label="工序序号">
          <a-input-number v-model:value="formData.processSeq" :min="0" />
        </a-form-item>
        <a-form-item label="负责人">
          <a-input v-model:value="formData.assignedTo" />
        </a-form-item>
        <a-form-item label="工作站/设备">
          <a-input v-model:value="formData.workstation" />
        </a-form-item>
        <a-form-item label="计划工时(h)">
          <a-input-number v-model:value="formData.planHours" :min="0" :step="0.5" />
        </a-form-item>
        <a-form-item label="计划数量">
          <a-input-number v-model:value="formData.planQuantity" :min="0" />
        </a-form-item>
        <a-form-item label="备注">
          <a-textarea v-model:value="formData.remark" :rows="3" />
        </a-form-item>
      </a-form>
    </a-modal>
  </div>
</template>

<script lang="ts" setup>
  import { ref, reactive } from 'vue';
  import { BasicTable, useTable, TableAction } from '/@/components/Table';
  import { useMessage } from '/@/hooks/web/useMessage';
  import {
    getWorkOrderList, addWorkOrder, editWorkOrder, deleteWorkOrder,
    startWork, completeWork, markWorkException, LabWorkOrder,
  } from '/@/api/lab/workOrder';

  const { createMessage } = useMessage();

  const columns = [
    { title: '工单编号', dataIndex: 'workOrderNo', width: 130 },
    { title: '工序名称', dataIndex: 'processName', width: 120 },
    { title: '序号', dataIndex: 'processSeq', width: 60 },
    { title: '负责人', dataIndex: 'assignedTo', width: 80 },
    { title: '工作站', dataIndex: 'workstation', width: 120 },
    { title: '计划工时', dataIndex: 'planHours', width: 80 },
    { title: '实际工时', dataIndex: 'actualHours', width: 80 },
    { title: '计划数量', dataIndex: 'planQuantity', width: 80 },
    { title: '完成数量', dataIndex: 'completedQuantity', width: 80 },
    { title: '不良数量', dataIndex: 'defectQuantity', width: 80 },
    {
      title: '进度',
      dataIndex: 'progress',
      width: 120,
      slots: { customRender: 'progress' },
    },
    {
      title: '状态',
      dataIndex: 'status',
      width: 100,
      slots: { customRender: 'status' },
    },
    { title: '开始时间', dataIndex: 'startTime', width: 160 },
    { title: '操作', dataIndex: 'action', width: 220, slots: { customRender: 'action' }, fixed: 'right' },
  ];

  const [registerTable, { reload: reloadTable }] = useTable({
    title: '工单管理',
    api: getWorkOrderList,
    columns,
    formConfig: {
      labelWidth: 80,
      schemas: [
        { field: 'workOrderNo', label: '工单编号', component: 'Input' },
        { field: 'processName', label: '工序名称', component: 'Input' },
        { field: 'assignedTo', label: '负责人', component: 'Input' },
        {
          field: 'status',
          label: '状态',
          component: 'Select',
          componentProps: {
            options: [
              { label: '待执行', value: 0 },
              { label: '执行中', value: 1 },
              { label: '已完成', value: 2 },
              { label: '异常暂停', value: 3 },
            ],
          },
        },
      ],
    },
    useSearchForm: true,
    showTableSetting: true,
    bordered: true,
    showIndexColumn: true,
  });

  const formVisible = ref(false);
  const isUpdate = ref(false);
  const formData = reactive<Partial<LabWorkOrder>>({});

  function handleAdd() {
    isUpdate.value = false;
    Object.assign(formData, {
      workOrderNo: '', processName: '', processSeq: 0, assignedTo: '',
      workstation: '', planHours: 0, planQuantity: 0, remark: '',
    });
    formVisible.value = true;
  }

  function handleEdit(record: LabWorkOrder) {
    isUpdate.value = true;
    Object.assign(formData, { ...record });
    formVisible.value = true;
  }

  async function handleFormOk() {
    try {
      if (isUpdate.value) {
        await editWorkOrder(formData as LabWorkOrder);
        createMessage.success('工单更新成功');
      } else {
        await addWorkOrder(formData as LabWorkOrder);
        createMessage.success('工单创建成功');
      }
      formVisible.value = false;
      reloadTable();
    } catch (error: any) {
      createMessage.error(error?.message || '操作失败');
    }
  }

  async function handleDelete(record: LabWorkOrder) {
    try {
      await deleteWorkOrder(record.id);
      createMessage.success('删除成功');
      reloadTable();
    } catch (error: any) {
      createMessage.error(error?.message || '删除失败');
    }
  }

  async function handleStart(record: LabWorkOrder) {
    try {
      await startWork(record.id);
      createMessage.success('工单开始执行');
      reloadTable();
    } catch (error: any) {
      createMessage.error(error?.message || '操作失败');
    }
  }

  async function handleComplete(record: LabWorkOrder) {
    try {
      await completeWork(record.id, record.completedQuantity, record.defectQuantity);
      createMessage.success('工单完成');
      reloadTable();
    } catch (error: any) {
      createMessage.error(error?.message || '操作失败');
    }
  }

  async function handleMarkException(record: LabWorkOrder) {
    try {
      await markWorkException(record.id, record.exceptionType, record.exceptionDesc);
      createMessage.success('已标记异常');
      reloadTable();
    } catch (error: any) {
      createMessage.error(error?.message || '操作失败');
    }
  }

  function getActions(record: LabWorkOrder) {
    const actions: any[] = [
      { label: '编辑', onClick: () => handleEdit(record), icon: 'ant-design:edit-outlined' },
    ];
    if (record.status === 0) {
      actions.push({ label: '开始', onClick: () => handleStart(record), icon: 'ant-design:play-circle-outlined' });
    }
    if (record.status === 1) {
      actions.push({ label: '完成', onClick: () => handleComplete(record), icon: 'ant-design:check-circle-outlined' });
      actions.push({ label: '异常', onClick: () => handleMarkException(record), icon: 'ant-design:warning-outlined' });
    }
    actions.push({
      label: '删除',
      color: 'error',
      popConfirm: { title: '确认删除？', confirm: () => handleDelete(record) },
      icon: 'ant-design:delete-outlined',
    });
    return actions;
  }

  function getStatusColor(status: number): string {
    const map: Record<number, string> = { 0: 'default', 1: 'blue', 2: 'green', 3: 'red' };
    return map[status] || 'default';
  }

  function getStatusText(status: number): string {
    const map: Record<number, string> = { 0: '待执行', 1: '执行中', 2: '已完成', 3: '异常暂停' };
    return map[status] || '未知';
  }
</script>
