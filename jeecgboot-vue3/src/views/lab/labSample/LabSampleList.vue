<template>
  <div>
    <BasicTable @register="registerTable">
      <template #toolbar>
        <a-button type="primary" @click="handleAdd" preIcon="ant-design:plus-outlined">
          新增样品
        </a-button>
      </template>

      <template #status="{ record }">
        <a-tag :color="getStatusColor(record.status)">
          {{ getStatusText(record.status) }}
        </a-tag>
      </template>

      <template #action="{ record }">
        <TableAction
          :actions="getActions(record)"
        />
      </template>
    </BasicTable>

    <!-- 新增/编辑弹窗 -->
    <a-modal
      v-model:visible="formVisible"
      :title="isUpdate ? '编辑样品' : '新增样品'"
      :width="700"
      @ok="handleFormOk"
      @cancel="formVisible = false"
    >
      <a-form :model="formData" :label-col="{ span: 6 }" :wrapper-col="{ span: 16 }">
        <a-form-item label="样品名称" required>
          <a-input v-model:value="formData.sampleName" />
        </a-form-item>
        <a-form-item label="样品编号">
          <a-input v-model:value="formData.sampleCode" />
        </a-form-item>
        <a-form-item label="样品类型">
          <a-input v-model:value="formData.sampleType" />
        </a-form-item>
        <a-form-item label="批次号">
          <a-input v-model:value="formData.batchNo" />
        </a-form-item>
        <a-form-item label="规格型号">
          <a-input v-model:value="formData.specification" />
        </a-form-item>
        <a-form-item label="数量">
          <a-input-number v-model:value="formData.quantity" :min="0" />
        </a-form-item>
        <a-form-item label="单位">
          <a-input v-model:value="formData.unit" />
        </a-form-item>
        <a-form-item label="样品来源">
          <a-input v-model:value="formData.source" />
        </a-form-item>
        <a-form-item label="存放位置">
          <a-input v-model:value="formData.storageLocation" />
        </a-form-item>
        <a-form-item label="保管人">
          <a-input v-model:value="formData.custodian" />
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
    getSampleList,
    addSample,
    editSample,
    deleteSample,
    inboundSample,
    startTest,
    completeTest,
    outboundSample,
    scrapSample,
    LabSample,
  } from '/@/api/lab/sample';

  const { createMessage, createConfirm } = useMessage();

  const columns = [
    { title: '样品编号', dataIndex: 'sampleCode', width: 130 },
    { title: '样品名称', dataIndex: 'sampleName', width: 150 },
    { title: '样品类型', dataIndex: 'sampleType', width: 100 },
    { title: '批次号', dataIndex: 'batchNo', width: 120 },
    { title: '规格型号', dataIndex: 'specification', width: 120 },
    { title: '数量', dataIndex: 'quantity', width: 80 },
    { title: '来源', dataIndex: 'source', width: 100 },
    { title: '保管人', dataIndex: 'custodian', width: 80 },
    {
      title: '状态',
      dataIndex: 'status',
      width: 100,
      slots: { customRender: 'status' },
    },
    { title: '创建时间', dataIndex: 'createTime', width: 160 },
    { title: '操作', dataIndex: 'action', width: 280, slots: { customRender: 'action' }, fixed: 'right' },
  ];

  const [registerTable, { reload: reloadTable }] = useTable({
    title: '样品管理',
    api: getSampleList,
    columns,
    formConfig: {
      labelWidth: 80,
      schemas: [
        { field: 'sampleName', label: '样品名称', component: 'Input' },
        { field: 'sampleType', label: '样品类型', component: 'Input' },
        {
          field: 'status',
          label: '状态',
          component: 'Select',
          componentProps: {
            options: [
              { label: '待入库', value: 0 },
              { label: '在库', value: 1 },
              { label: '测试中', value: 2 },
              { label: '已出库', value: 3 },
              { label: '已报废', value: 4 },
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

  // 表单
  const formVisible = ref(false);
  const isUpdate = ref(false);
  const formData = reactive<Partial<LabSample>>({});

  function handleAdd() {
    isUpdate.value = false;
    Object.assign(formData, {
      sampleName: '', sampleCode: '', sampleType: '', batchNo: '',
      specification: '', quantity: 0, unit: '件', source: '',
      storageLocation: '', custodian: '', remark: '',
    });
    formVisible.value = true;
  }

  function handleEdit(record: LabSample) {
    isUpdate.value = true;
    Object.assign(formData, { ...record });
    formVisible.value = true;
  }

  async function handleFormOk() {
    try {
      if (isUpdate.value) {
        await editSample(formData as LabSample);
        createMessage.success('样品更新成功');
      } else {
        await addSample(formData as LabSample);
        createMessage.success('样品创建成功');
      }
      formVisible.value = false;
      reloadTable();
    } catch (error: any) {
      createMessage.error(error?.message || '操作失败');
    }
  }

  async function handleDelete(record: LabSample) {
    try {
      await deleteSample(record.id);
      createMessage.success('删除成功');
      reloadTable();
    } catch (error: any) {
      createMessage.error(error?.message || '删除失败');
    }
  }

  async function handleInbound(record: LabSample) {
    try {
      await inboundSample(record.id);
      createMessage.success('入库成功');
      reloadTable();
    } catch (error: any) {
      createMessage.error(error?.message || '入库失败');
    }
  }

  async function handleStartTest(record: LabSample) {
    try {
      await startTest(record.id, record.testItem, record.testOperator);
      createMessage.success('已开始测试');
      reloadTable();
    } catch (error: any) {
      createMessage.error(error?.message || '操作失败');
    }
  }

  async function handleCompleteTest(record: LabSample) {
    try {
      await completeTest(record.id, record.testResult);
      createMessage.success('测试完成');
      reloadTable();
    } catch (error: any) {
      createMessage.error(error?.message || '操作失败');
    }
  }

  async function handleOutbound(record: LabSample) {
    try {
      await outboundSample(record.id, record.outboundReason);
      createMessage.success('出库成功');
      reloadTable();
    } catch (error: any) {
      createMessage.error(error?.message || '出库失败');
    }
  }

  async function handleScrap(record: LabSample) {
    try {
      await scrapSample(record.id, record.scrapReason);
      createMessage.success('已报废');
      reloadTable();
    } catch (error: any) {
      createMessage.error(error?.message || '操作失败');
    }
  }

  function getActions(record: LabSample) {
    const actions: any[] = [
      { label: '编辑', onClick: () => handleEdit(record), icon: 'ant-design:edit-outlined' },
    ];
    if (record.status === 0) {
      actions.push({ label: '入库', onClick: () => handleInbound(record), icon: 'ant-design:inbox-outlined' });
    }
    if (record.status === 1) {
      actions.push({ label: '开始测试', onClick: () => handleStartTest(record), icon: 'ant-design:experiment-outlined' });
    }
    if (record.status === 2) {
      actions.push({ label: '完成测试', onClick: () => handleCompleteTest(record), icon: 'ant-design:check-circle-outlined' });
    }
    if (record.status === 1 || record.status === 2) {
      actions.push({ label: '出库', onClick: () => handleOutbound(record), icon: 'ant-design:export-outlined' });
    }
    if (record.status !== 3 && record.status !== 4) {
      actions.push({
        label: '报废',
        color: 'error',
        popConfirm: { title: '确认报废该样品？', confirm: () => handleScrap(record) },
        icon: 'ant-design:delete-outlined',
      });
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
    const map: Record<number, string> = { 0: 'default', 1: 'blue', 2: 'orange', 3: 'green', 4: 'red' };
    return map[status] || 'default';
  }

  function getStatusText(status: number): string {
    const map: Record<number, string> = { 0: '待入库', 1: '在库', 2: '测试中', 3: '已出库', 4: '已报废' };
    return map[status] || '未知';
  }
</script>
