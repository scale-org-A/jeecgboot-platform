<template>
  <div>
    <BasicTable @register="registerTable">
      <template #toolbar>
        <a-button type="primary" @click="handleAdd" preIcon="ant-design:plus-outlined">
          新增订单
        </a-button>
      </template>

      <template #status="{ record }">
        <a-tag :color="getOrderStatusColor(record.status)">
          {{ getOrderStatusText(record.status) }}
        </a-tag>
      </template>

      <template #priority="{ record }">
        <a-tag :color="getPriorityColor(record.priority)">
          {{ getPriorityText(record.priority) }}
        </a-tag>
      </template>

      <template #progress="{ record }">
        <a-progress
          :percent="record.quantity ? Math.round((record.completedQuantity || 0) / record.quantity * 100) : 0"
          :status="record.status === 2 ? 'success' : record.status === 4 ? 'exception' : 'active'"
          size="small"
        />
      </template>

      <template #action="{ record }">
        <TableAction :actions="getOrderActions(record)" />
      </template>
    </BasicTable>

    <!-- 新增/编辑弹窗 -->
    <a-modal
      v-model:visible="formVisible"
      :title="isUpdate ? '编辑订单' : '新增订单'"
      :width="700"
      @ok="handleFormOk"
      @cancel="formVisible = false"
    >
      <a-form :model="formData" :label-col="{ span: 6 }" :wrapper-col="{ span: 16 }">
        <a-form-item label="订单名称" required>
          <a-input v-model:value="formData.orderName" />
        </a-form-item>
        <a-form-item label="订单编号">
          <a-input v-model:value="formData.orderNo" />
        </a-form-item>
        <a-form-item label="产品名称">
          <a-input v-model:value="formData.productName" />
        </a-form-item>
        <a-form-item label="订单数量">
          <a-input-number v-model:value="formData.quantity" :min="0" />
        </a-form-item>
        <a-form-item label="优先级">
          <a-select v-model:value="formData.priority">
            <a-select-option :value="1">普通</a-select-option>
            <a-select-option :value="2">重要</a-select-option>
            <a-select-option :value="3">紧急</a-select-option>
          </a-select>
        </a-form-item>
        <a-form-item label="计划开始">
          <a-date-picker v-model:value="formData.planStartDate" show-time format="YYYY-MM-DD HH:mm:ss" />
        </a-form-item>
        <a-form-item label="计划结束">
          <a-date-picker v-model:value="formData.planEndDate" show-time format="YYYY-MM-DD HH:mm:ss" />
        </a-form-item>
        <a-form-item label="备注">
          <a-textarea v-model:value="formData.remark" :rows="3" />
        </a-form-item>
      </a-form>
    </a-modal>

    <!-- 工单列表抽屉 -->
    <a-drawer v-model:visible="workOrderDrawer" title="工单列表" :width="800" destroyOnClose>
      <BasicTable @register="registerWorkOrderTable" />
    </a-drawer>
  </div>
</template>

<script lang="ts" setup>
  import { ref, reactive } from 'vue';
  import { BasicTable, useTable, TableAction } from '/@/components/Table';
  import { useMessage } from '/@/hooks/web/useMessage';
  import {
    getOrderList, addOrder, editOrder, deleteOrder,
    startProduction, completeOrder, cancelOrder, markException,
    LabProductionOrder,
  } from '/@/api/lab/productionOrder';
  import { getWorkOrderByOrderId, LabWorkOrder } from '/@/api/lab/workOrder';

  const { createMessage } = useMessage();

  const columns = [
    { title: '订单编号', dataIndex: 'orderNo', width: 130 },
    { title: '订单名称', dataIndex: 'orderName', width: 180 },
    { title: '产品名称', dataIndex: 'productName', width: 130 },
    { title: '数量', dataIndex: 'quantity', width: 80 },
    { title: '已完成', dataIndex: 'completedQuantity', width: 80 },
    {
      title: '进度',
      dataIndex: 'progress',
      width: 150,
      slots: { customRender: 'progress' },
    },
    {
      title: '优先级',
      dataIndex: 'priority',
      width: 80,
      slots: { customRender: 'priority' },
    },
    {
      title: '状态',
      dataIndex: 'status',
      width: 100,
      slots: { customRender: 'status' },
    },
    { title: '计划开始', dataIndex: 'planStartDate', width: 160 },
    { title: '计划结束', dataIndex: 'planEndDate', width: 160 },
    { title: '操作', dataIndex: 'action', width: 250, slots: { customRender: 'action' }, fixed: 'right' },
  ];

  const [registerTable, { reload: reloadTable }] = useTable({
    title: '生产订单管理',
    api: getOrderList,
    columns,
    formConfig: {
      labelWidth: 80,
      schemas: [
        { field: 'orderName', label: '订单名称', component: 'Input' },
        {
          field: 'status',
          label: '状态',
          component: 'Select',
          componentProps: {
            options: [
              { label: '待排产', value: 0 },
              { label: '生产中', value: 1 },
              { label: '已完成', value: 2 },
              { label: '已取消', value: 3 },
              { label: '异常', value: 4 },
            ],
          },
        },
        {
          field: 'priority',
          label: '优先级',
          component: 'Select',
          componentProps: {
            options: [
              { label: '普通', value: 1 },
              { label: '重要', value: 2 },
              { label: '紧急', value: 3 },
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

  // 工单表格
  const woColumns = [
    { title: '工单编号', dataIndex: 'workOrderNo', width: 130 },
    { title: '工序名称', dataIndex: 'processName', width: 120 },
    { title: '序号', dataIndex: 'processSeq', width: 60 },
    { title: '负责人', dataIndex: 'assignedTo', width: 80 },
    { title: '工作站', dataIndex: 'workstation', width: 120 },
    { title: '计划数量', dataIndex: 'planQuantity', width: 80 },
    { title: '完成数量', dataIndex: 'completedQuantity', width: 80 },
    { title: '不良数量', dataIndex: 'defectQuantity', width: 80 },
    { title: '进度(%)', dataIndex: 'progress', width: 80 },
    { title: '状态', dataIndex: 'status', width: 100 },
  ];

  const [registerWorkOrderTable, { reload: reloadWorkOrderTable, setLoading: setWoLoading }] = useTable({
    api: async (params) => {
      const orderId = params?.orderId;
      if (!orderId) return { items: [], total: 0 };
      const data = await getWorkOrderByOrderId(orderId);
      return { items: data, total: data.length };
    },
    columns: woColumns,
    useSearchForm: false,
    bordered: true,
    showIndexColumn: true,
    pagination: false,
  });

  // 表单
  const formVisible = ref(false);
  const isUpdate = ref(false);
  const formData = reactive<Partial<LabProductionOrder>>({});

  function handleAdd() {
    isUpdate.value = false;
    Object.assign(formData, {
      orderName: '', orderNo: '', productName: '', quantity: 0,
      priority: 1, remark: '',
    });
    formVisible.value = true;
  }

  function handleEdit(record: LabProductionOrder) {
    isUpdate.value = true;
    Object.assign(formData, { ...record });
    formVisible.value = true;
  }

  async function handleFormOk() {
    try {
      if (isUpdate.value) {
        await editOrder(formData as LabProductionOrder);
        createMessage.success('订单更新成功');
      } else {
        await addOrder(formData as LabProductionOrder);
        createMessage.success('订单创建成功');
      }
      formVisible.value = false;
      reloadTable();
    } catch (error: any) {
      createMessage.error(error?.message || '操作失败');
    }
  }

  async function handleDelete(record: LabProductionOrder) {
    try {
      await deleteOrder(record.id);
      createMessage.success('删除成功');
      reloadTable();
    } catch (error: any) {
      createMessage.error(error?.message || '删除失败');
    }
  }

  async function handleStart(record: LabProductionOrder) {
    try {
      await startProduction(record.id);
      createMessage.success('订单开始生产');
      reloadTable();
    } catch (error: any) {
      createMessage.error(error?.message || '操作失败');
    }
  }

  async function handleComplete(record: LabProductionOrder) {
    try {
      await completeOrder(record.id);
      createMessage.success('订单已完成');
      reloadTable();
    } catch (error: any) {
      createMessage.error(error?.message || '操作失败');
    }
  }

  async function handleCancel(record: LabProductionOrder) {
    try {
      await cancelOrder(record.id);
      createMessage.success('订单已取消');
      reloadTable();
    } catch (error: any) {
      createMessage.error(error?.message || '操作失败');
    }
  }

  async function handleMarkException(record: LabProductionOrder) {
    try {
      await markException(record.id, record.exceptionDesc);
      createMessage.success('已标记异常');
      reloadTable();
    } catch (error: any) {
      createMessage.error(error?.message || '操作失败');
    }
  }

  const workOrderDrawer = ref(false);
  function handleViewWorkOrders(record: LabProductionOrder) {
    workOrderDrawer.value = true;
    setTimeout(() => {
      reloadWorkOrderTable({ orderId: record.id });
    }, 300);
  }

  function getOrderActions(record: LabProductionOrder) {
    const actions: any[] = [
      { label: '编辑', onClick: () => handleEdit(record), icon: 'ant-design:edit-outlined' },
      { label: '工单', onClick: () => handleViewWorkOrders(record), icon: 'ant-design:file-text-outlined' },
    ];
    if (record.status === 0) {
      actions.push({ label: '开始生产', onClick: () => handleStart(record), icon: 'ant-design:play-circle-outlined' });
    }
    if (record.status === 1) {
      actions.push({ label: '完成', onClick: () => handleComplete(record), icon: 'ant-design:check-circle-outlined' });
      actions.push({ label: '异常', onClick: () => handleMarkException(record), icon: 'ant-design:warning-outlined' });
      actions.push({ label: '取消', onClick: () => handleCancel(record), icon: 'ant-design:close-circle-outlined' });
    }
    actions.push({
      label: '删除',
      color: 'error',
      popConfirm: { title: '确认删除？', confirm: () => handleDelete(record) },
      icon: 'ant-design:delete-outlined',
    });
    return actions;
  }

  function getOrderStatusColor(status: number): string {
    const map: Record<number, string> = { 0: 'default', 1: 'blue', 2: 'green', 3: 'red', 4: 'orange' };
    return map[status] || 'default';
  }

  function getOrderStatusText(status: number): string {
    const map: Record<number, string> = { 0: '待排产', 1: '生产中', 2: '已完成', 3: '已取消', 4: '异常' };
    return map[status] || '未知';
  }

  function getPriorityColor(priority: number): string {
    const map: Record<number, string> = { 1: 'default', 2: 'blue', 3: 'red' };
    return map[priority] || 'default';
  }

  function getPriorityText(priority: number): string {
    const map: Record<number, string> = { 1: '普通', 2: '重要', 3: '紧急' };
    return map[priority] || '未知';
  }
</script>
