<template>
  <!--
    VForm 填报数据查看页

    【功能说明】
    根据 URL 参数 id 查询某表单（vform_design）收集到的全部填报记录
    （vform_data 表），支持查看提交内容（JSON）和删除记录。
  -->
  <div class="vform-data-wrap">
    <a-card :title="designName ? '填报数据：' + designName : '填报数据'">
      <a-table
        :columns="columns"
        :data-source="dataSource"
        :loading="loading"
        :pagination="pagination"
        row-key="id"
        @change="handleTableChange"
      >
        <template #bodyCell="{ column, record }">
          <template v-if="column.key === 'formData'">
            <a-tooltip title="点击查看完整数据">
              <span class="data-preview">{{ preview(record.formData) }}</span>
            </a-tooltip>
          </template>
          <template v-if="column.key === 'action'">
            <a-space>
              <a @click="showDetail(record)">查看</a>
              <a-divider type="vertical" />
              <a-popconfirm title="确定删除该条填报数据？" @confirm="handleDelete(record)">
                <a class="danger-link">删除</a>
              </a-popconfirm>
            </a-space>
          </template>
        </template>
      </a-table>
    </a-card>

    <!-- 填报详情弹窗 -->
    <a-modal v-model:open="detailVisible" title="填报数据详情" width="640px" :footer="null">
      <pre class="data-json">{{ detailJson }}</pre>
    </a-modal>
  </div>
</template>

<script lang="ts" setup>
  import { ref, reactive, onMounted } from 'vue';
  import { useRoute } from 'vue-router';
  import { message } from 'ant-design-vue';
  import { getDataList, deleteData, getDesignById, VformData } from '/@/api/vform/index';

  const route = useRoute();

  /** 表单设计 ID（来自表单管理页跳转的 URL 参数） */
  const designId = ref<string>(route.query.id as string);
  const designName = ref('');

  const loading = ref(false);
  const dataSource = ref<VformData[]>([]);
  const pagination = reactive({ current: 1, pageSize: 10, total: 0, showTotal: (total: number) => `共 ${total} 条` });

  /** 表格列定义 */
  const columns = [
    { title: '填报人', dataIndex: 'createBy', key: 'createBy', width: 100 },
    { title: '填报时间', dataIndex: 'createTime', key: 'createTime', width: 170 },
    { title: '填报内容', key: 'formData', ellipsis: true },
    { title: '操作', key: 'action', width: 140 },
  ];

  /** 加载填报数据列表 */
  async function loadData() {
    if (!designId.value) {
      return;
    }
    loading.value = true;
    try {
      const res = await getDataList({
        designId: designId.value,
        pageNo: pagination.current,
        pageSize: pagination.pageSize,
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

  /** 列表预览：截取 JSON 前 60 字符 */
  function preview(json: string) {
    return json && json.length > 60 ? json.substring(0, 60) + '...' : json || '-';
  }

  // ===== 详情弹窗 =====
  const detailVisible = ref(false);
  const detailJson = ref('');

  function showDetail(record: VformData) {
    try {
      detailJson.value = JSON.stringify(JSON.parse(record.formData), null, 2);
    } catch (e) {
      detailJson.value = record.formData;
    }
    detailVisible.value = true;
  }

  /** 删除填报数据 */
  async function handleDelete(record: VformData) {
    await deleteData(record.id);
    message.success('填报数据已删除');
    loadData();
  }

  onMounted(async () => {
    // 加载表单名称用于页面标题
    if (designId.value) {
      try {
        const design = await getDesignById(designId.value);
        designName.value = design?.formName || '';
      } catch (e) {
        // 标题加载失败不影响列表展示
      }
    }
    loadData();
  });
</script>

<style lang="less" scoped>
  .vform-data-wrap {
    padding: 12px;
  }

  .data-preview {
    color: #666;
    cursor: pointer;
  }

  .data-json {
    max-height: 480px;
    margin: 0;
    padding: 12px;
    overflow: auto;
    background: #f6f8fa;
    border-radius: 4px;
    font-size: 12px;
  }

  .danger-link {
    color: #ff4d4f;
  }
</style>
