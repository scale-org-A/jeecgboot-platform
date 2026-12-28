<template>
  <!--
    IoT 设备管理列表页面

    【页面功能】
    1. 展示所有 IoT 设备的分页列表（从 JeecgBoot 后端查询）
    2. 支持按名称、类型、状态等条件过滤
    3. 提供新增、编辑、删除、同步等操作按钮
    4. 显示设备与 ThingsBoard 的同步状态

    【组件说明】
    - BasicTable: JeecgBoot-Vue3 封装的表格组件，支持分页、排序、筛选
    - useListPage: JeecgBoot 列表页 Hook，自动处理分页和查询逻辑
  -->
  <div>
    <!-- 设备列表表格 -->
    <BasicTable @register="registerTable">
      <!-- 表格顶部操作栏 -->
      <template #toolbar>
        <a-button type="primary" @click="handleAdd" preIcon="ant-design:plus-outlined">
          新增设备
        </a-button>
        <a-button type="primary" @click="handleSyncAll" preIcon="ant-design:sync-outlined">
          批量同步到 TB
        </a-button>
      </template>

      <!-- 设备状态列：使用标签展示不同状态 -->
      <template #status="{ record }">
        <a-tag :color="getStatusColor(record.status)">
          {{ getStatusText(record.status) }}
        </a-tag>
      </template>

      <!-- 同步状态列 -->
      <template #syncStatus="{ record }">
        <a-badge
          :status="record.syncStatus === 1 ? 'success' : 'default'"
          :text="record.syncStatus === 1 ? '已同步' : '未同步'"
        />
      </template>

      <!-- 操作列：编辑、删除、查看遥测 -->
      <template #action="{ record }">
        <TableAction
          :actions="[
            {
              label: '编辑',
              onClick: handleEdit.bind(null, record),
              icon: 'ant-design:edit-outlined',
            },
            {
              label: '遥测数据',
              onClick: handleViewTelemetry.bind(null, record),
              icon: 'ant-design:line-chart-outlined',
            },
            {
              label: '删除',
              color: 'error',
              popConfirm: {
                title: '确认删除该设备？（将同时删除 ThingsBoard 中的设备）',
                confirm: handleDelete.bind(null, record),
              },
              icon: 'ant-design:delete-outlined',
            },
          ]"
        />
      </template>
    </BasicTable>

    <!-- 设备编辑表单弹窗 -->
    <IotDeviceForm @register="registerForm" @success="reloadTable" />

    <!-- 遥测数据查看弹窗 -->
    <a-modal
      v-model:visible="telemetryVisible"
      title="设备遥测数据"
      :width="700"
      :footer="null"
      destroyOnClose
    >
      <div v-if="telemetryData">
        <a-descriptions :column="2" bordered size="small">
          <a-descriptions-item label="设备名称">
            {{ telemetryData.deviceName }}
          </a-descriptions-item>
          <a-descriptions-item label="TB 设备 ID">
            {{ telemetryData.tbDeviceId }}
          </a-descriptions-item>
        </a-descriptions>

        <a-divider>最新遥测数据</a-divider>

        <a-table
          v-if="telemetryData.keys && telemetryData.keys.length > 0"
          :columns="telemetryColumns"
          :data-source="telemetryRows"
          :pagination="false"
          size="small"
          bordered
        />
        <a-empty v-else description="暂无遥测数据" />
      </div>
      <a-spin v-else tip="加载中..." />
    </a-modal>
  </div>
</template>

<script lang="ts" setup>
  /**
   * IoT 设备列表页 - 脚本部分
   *
   * 使用 JeecgBoot-Vue3 的 Composition API 风格编写，
   * 通过 useListPage Hook 自动管理表格的分页、查询、加载状态。
   */
  import { ref, computed } from 'vue';
  import { BasicTable, useTable, TableAction } from '/@/components/Table';
  import { useModal } from '/@/components/Modal';
  import { useMessage } from '/@/hooks/web/useMessage';
  import { getDeviceList, deleteDevice, syncAllDevices, getDeviceTelemetry } from '/@/api/iot/device';
  import { IotDevice, TelemetryDataVO } from '/@/api/iot/device';
  import IotDeviceForm from './IotDeviceForm.vue';

  const { createMessage, createConfirm } = useMessage();

  // ============================================================================
  // 表格配置
  // ============================================================================

  /**
   * 表格列定义
   * 每个列通过 dataIndex 绑定到 IotDevice 实体的对应字段
   */
  const columns = [
    { title: '设备名称', dataIndex: 'name', width: 150, sorter: true },
    { title: '设备类型', dataIndex: 'type', width: 130 },
    { title: '设备标签', dataIndex: 'label', width: 130 },
    { title: '安装位置', dataIndex: 'location', width: 130 },
    { title: '负责人', dataIndex: 'owner', width: 100 },
    {
      title: '设备状态',
      dataIndex: 'status',
      width: 100,
      slots: { customRender: 'status' },
    },
    {
      title: '同步状态',
      dataIndex: 'syncStatus',
      width: 100,
      slots: { customRender: 'syncStatus' },
    },
    { title: '创建时间', dataIndex: 'createTime', width: 160, sorter: true },
    { title: '操作', dataIndex: 'action', width: 200, slots: { customRender: 'action' }, fixed: 'right' },
  ];

  // 使用 JeecgBoot 的 useTable Hook 注册表格
  const [registerTable, { reload: reloadTable }] = useTable({
    title: 'IoT 设备列表',
    api: getDeviceList,
    columns,
    formConfig: {
      // 搜索表单配置
      labelWidth: 80,
      schemas: [
        { field: 'name', label: '设备名称', component: 'Input' },
        {
          field: 'type',
          label: '设备类型',
          component: 'Select',
          componentProps: {
            options: [
              { label: '温度传感器', value: 'temperature-sensor' },
              { label: '湿度传感器', value: 'humidity-sensor' },
              { label: '压力传感器', value: 'pressure-sensor' },
              { label: '智能网关', value: 'smart-gateway' },
            ],
          },
        },
        {
          field: 'status',
          label: '设备状态',
          component: 'Select',
          componentProps: {
            options: [
              { label: '离线', value: 0 },
              { label: '在线', value: 1 },
              { label: '故障', value: 2 },
              { label: '维护中', value: 3 },
            ],
          },
        },
        {
          field: 'syncStatus',
          label: '同步状态',
          component: 'Select',
          componentProps: {
            options: [
              { label: '未同步', value: 0 },
              { label: '已同步', value: 1 },
            ],
          },
        },
      ],
    },
    useSearchForm: true,
    showTableSetting: true,
    bordered: true,
    showIndexColumn: true,
    actionColumn: { width: 120 },
  });

  // ============================================================================
  // 表单弹窗
  // ============================================================================

  const [registerForm, { openModal }] = useModal();

  /** 新增设备：打开空表单 */
  function handleAdd() {
    openModal(true, { isUpdate: false });
  }

  /** 编辑设备：打开表单并传入设备数据 */
  function handleEdit(record: IotDevice) {
    openModal(true, { record, isUpdate: true });
  }

  // ============================================================================
  // 删除设备
  // ============================================================================

  async function handleDelete(record: IotDevice) {
    try {
      await deleteDevice(record.id);
      createMessage.success('设备删除成功');
      reloadTable();
    } catch (error: any) {
      createMessage.error(error?.message || '删除失败');
    }
  }

  // ============================================================================
  // 批量同步
  // ============================================================================

  async function handleSyncAll() {
    createConfirm({
      iconType: 'info',
      title: '批量同步',
      content: '将所有未同步的设备推送到 ThingsBoard，确认继续？',
      onOk: async () => {
        try {
          const res = await syncAllDevices();
          createMessage.success(res?.message || '同步完成');
          reloadTable();
        } catch (error: any) {
          createMessage.error(error?.message || '同步失败');
        }
      },
    });
  }

  // ============================================================================
  // 遥测数据查看
  // ============================================================================

  const telemetryVisible = ref(false);
  const telemetryData = ref<TelemetryDataVO | null>(null);
  const telemetryLoading = ref(false);

  /** 查看设备遥测数据 */
  async function handleViewTelemetry(record: IotDevice) {
    if (!record.tbDeviceId) {
      createMessage.warning('该设备尚未同步到 ThingsBoard，无法查看遥测数据');
      return;
    }

    telemetryVisible.value = true;
    telemetryLoading.value = true;

    try {
      telemetryData.value = await getDeviceTelemetry(record.id);
    } catch (error: any) {
      createMessage.error(error?.message || '获取遥测数据失败');
      telemetryData.value = null;
    } finally {
      telemetryLoading.value = false;
    }
  }

  /** 将遥测数据转换为表格行数据 */
  const telemetryColumns = [
    { title: '遥测项', dataIndex: 'key', width: 150 },
    { title: '最新值', dataIndex: 'value', width: 150 },
    { title: '时间', dataIndex: 'time', width: 200 },
  ];

  const telemetryRows = computed(() => {
    if (!telemetryData.value?.data) return [];
    const rows: any[] = [];
    for (const key of telemetryData.value.keys) {
      const points = telemetryData.value.data[key];
      const latest = points?.[0];
      rows.push({
        key,
        value: latest?.value ?? '-',
        time: latest?.ts ? new Date(latest.ts).toLocaleString('zh-CN') : '-',
      });
    }
    return rows;
  });

  // ============================================================================
  // 工具方法
  // ============================================================================

  /** 获取设备状态对应的标签颜色 */
  function getStatusColor(status: number): string {
    const colorMap: Record<number, string> = {
      0: 'default',  // 离线 - 灰色
      1: 'green',    // 在线 - 绿色
      2: 'red',      // 故障 - 红色
      3: 'orange',   // 维护中 - 橙色
    };
    return colorMap[status] || 'default';
  }

  /** 获取设备状态对应的文本 */
  function getStatusText(status: number): string {
    const textMap: Record<number, string> = {
      0: '离线',
      1: '在线',
      2: '故障',
      3: '维护中',
    };
    return textMap[status] || '未知';
  }
</script>
