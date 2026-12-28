<template>
  <!--
    VForm 表单管理列表页

    【功能说明】
    统一管理平台内所有拖拽设计的表单（vform_design 表）：
    - 新建表单：填写名称/备注后创建，跳转到设计器拖拽设计
    - 设计：进入拖拽设计器编辑表单结构
    - 填报：进入渲染页填写并提交，数据写入 vform_data 表
    - 填报数据：查看该表单收集到的全部提交记录
  -->
  <div class="vform-list-wrap">
    <a-card title="表单管理">
      <!-- 搜索与操作栏 -->
      <div class="vform-list-toolbar">
        <a-input-search
          v-model:value="queryParam.formName"
          placeholder="按表单名称搜索"
          style="width: 240px"
          allow-clear
          @search="loadData"
        />
        <a-button type="primary" @click="showCreateModal">
          <template #icon><PlusOutlined /></template>
          新建表单
        </a-button>
      </div>

      <!-- 表单列表 -->
      <a-table
        :columns="columns"
        :data-source="dataSource"
        :loading="loading"
        :pagination="pagination"
        row-key="id"
        @change="handleTableChange"
      >
        <template #bodyCell="{ column, record }">
          <template v-if="column.key === 'action'">
            <a-space>
              <a @click="goDesigner(record)">设计</a>
              <a-divider type="vertical" />
              <a @click="goRender(record)">填报</a>
              <a-divider type="vertical" />
              <a @click="goData(record)">填报数据</a>
              <a-divider type="vertical" />
              <a-popconfirm title="确定删除该表单？其填报数据仍会保留" @confirm="handleDelete(record)">
                <a class="danger-link">删除</a>
              </a-popconfirm>
            </a-space>
          </template>
        </template>
      </a-table>
    </a-card>

    <!-- 新建表单弹窗 -->
    <a-modal v-model:open="createVisible" title="新建表单" :confirm-loading="creating" @ok="handleCreate">
      <a-form :label-col="{ span: 5 }">
        <a-form-item label="表单名称" required>
          <a-input v-model:value="createForm.formName" placeholder="如：设备巡检登记表" :maxlength="100" />
        </a-form-item>
        <a-form-item label="备注">
          <a-textarea v-model:value="createForm.remark" placeholder="表单用途说明（可选）" :rows="3" :maxlength="255" />
        </a-form-item>
      </a-form>
    </a-modal>
  </div>
</template>

<script lang="ts" setup>
  import { ref, reactive, onMounted } from 'vue';
  import { useRouter } from 'vue-router';
  import { message } from 'ant-design-vue';
  import { PlusOutlined } from '@ant-design/icons-vue';
  import { getDesignList, addDesign, deleteDesign, VformDesign } from '/@/api/vform/index';

  const router = useRouter();

  const loading = ref(false);
  const dataSource = ref<VformDesign[]>([]);
  const queryParam = reactive({ formName: '' });
  const pagination = reactive({ current: 1, pageSize: 10, total: 0, showTotal: (total: number) => `共 ${total} 条` });

  /** 表格列定义 */
  const columns = [
    { title: '表单名称', dataIndex: 'formName', key: 'formName' },
    { title: '备注', dataIndex: 'remark', key: 'remark', ellipsis: true },
    { title: '创建人', dataIndex: 'createBy', key: 'createBy', width: 100 },
    { title: '创建时间', dataIndex: 'createTime', key: 'createTime', width: 170 },
    { title: '操作', key: 'action', width: 260 },
  ];

  /** 加载列表数据 */
  async function loadData() {
    loading.value = true;
    try {
      const res = await getDesignList({
        pageNo: pagination.current,
        pageSize: pagination.pageSize,
        formName: queryParam.formName ? `*${queryParam.formName}*` : undefined,
      });
      dataSource.value = res?.records || [];
      pagination.total = res?.total || 0;
    } finally {
      loading.value = false;
    }
  }

  function handleTableChange(pag: any) {
    pagination.current = pag.current;
    loadData();
  }

  // ===== 新建表单 =====
  const createVisible = ref(false);
  const creating = ref(false);
  const createForm = reactive({ formName: '', remark: '' });

  function showCreateModal() {
    createForm.formName = '';
    createForm.remark = '';
    createVisible.value = true;
  }

  /** 创建后直接跳转设计器 */
  async function handleCreate() {
    if (!createForm.formName.trim()) {
      message.warning('请填写表单名称');
      return;
    }
    creating.value = true;
    try {
      const res = await addDesign({ formName: createForm.formName.trim(), remark: createForm.remark });
      createVisible.value = false;
      message.success('表单创建成功，请拖拽组件进行设计');
      router.push({ path: '/vform/designer', query: { id: res.id } });
    } finally {
      creating.value = false;
    }
  }

  // ===== 页面跳转 =====

  /** 进入拖拽设计器 */
  function goDesigner(record: VformDesign) {
    router.push({ path: '/vform/designer', query: { id: record.id } });
  }

  /** 进入填报页 */
  function goRender(record: VformDesign) {
    if (!record.formJson) {
      message.warning('该表单尚未设计任何字段，请先进入「设计」保存表单结构');
      return;
    }
    router.push({ path: '/vform/render', query: { id: record.id } });
  }

  /** 进入填报数据页 */
  function goData(record: VformDesign) {
    router.push({ path: '/vform/data', query: { id: record.id } });
  }

  /** 删除表单 */
  async function handleDelete(record: VformDesign) {
    await deleteDesign(record.id);
    message.success('表单已删除');
    loadData();
  }

  onMounted(loadData);
</script>

<style lang="less" scoped>
  .vform-list-wrap {
    padding: 12px;
  }

  .vform-list-toolbar {
    display: flex;
    justify-content: space-between;
    margin-bottom: 16px;
  }

  .danger-link {
    color: #ff4d4f;
  }
</style>
