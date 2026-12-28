<template>
  <!--
    VForm3 可视化拖拽表单设计器

    【功能说明】
    - 左侧组件面板：拖拽基础字段/布局容器到中间画布
    - 中间画布：自由拖拽、排序、嵌套布局
    - 右侧属性面板：配置字段属性、校验规则、事件
    - 顶部工具栏：保存（写入数据库）、预览、导出 JSON、清空

    【数据来源】
    页面通过 URL 参数 id 加载对应的表单设计（vform_design 表），
    保存时将设计 JSON 提交后端持久化，全平台用户共享。
  -->
  <div class="vform-designer-wrap">
    <div class="vform-toolbar">
      <a-space>
        <a-button type="primary" :loading="saving" :disabled="!designId" @click="handleSave">
          <template #icon><SaveOutlined /></template>
          保存表单
        </a-button>
        <a-button @click="handlePreview">
          <template #icon><EyeOutlined /></template>
          预览
        </a-button>
        <a-button @click="handleExportJson">
          <template #icon><DownloadOutlined /></template>
          导出JSON
        </a-button>
        <a-button danger @click="handleClear">
          <template #icon><DeleteOutlined /></template>
          清空画布
        </a-button>
      </a-space>
      <span class="vform-toolbar-tip">
        <template v-if="designName">当前表单：{{ designName }}</template>
        <template v-else>从左侧拖拽组件到中间画布，点击组件可在右侧配置属性</template>
      </span>
    </div>

    <!-- 未携带表单 ID 时提示从表单管理页进入 -->
    <a-result v-if="!designId" status="warning" title="请从「表单管理」页面进入设计器"
      sub-title="表单需先在「表单管理」中新建，再进入设计器编辑，保存后数据将持久化到数据库" />

    <v-form-designer v-else ref="designerRef" class="vform-designer"></v-form-designer>

    <!-- 预览弹窗 -->
    <a-modal
      v-model:open="previewVisible"
      title="表单预览"
      width="800px"
      :footer="null"
      destroyOnClose
    >
      <v-form-render ref="renderRef" :form-json="previewJson" :form-data="previewData" />
      <div style="text-align: right; margin-top: 16px">
        <a-button type="primary" @click="handlePreviewSubmit">提交测试</a-button>
      </div>
    </a-modal>
  </div>
</template>

<script lang="ts" setup>
  import { ref, onMounted } from 'vue';
  import { useRoute } from 'vue-router';
  import { message } from 'ant-design-vue';
  import { SaveOutlined, EyeOutlined, DownloadOutlined, DeleteOutlined } from '@ant-design/icons-vue';
  import { getDesignById, editDesign } from '/@/api/vform/index';

  const route = useRoute();

  /**
   * 校验 formJson 结构完整性：每个组件节点必须带 options，
   * 否则 VForm 内部读取 field.options.name 会抛 TypeError 导致页面崩溃。
   */
  function isValidFormJson(json: any): boolean {
    if (!json || !Array.isArray(json.widgetList)) {
      return false;
    }
    const checkList = (list: any[]): boolean =>
      list.every((w) => {
        if (!w || !w.options) {
          return false;
        }
        // grid 容器：cols[].widgetList；tab 容器：tabs[].widgetList
        const subLists = [...(w.cols || []).map((c: any) => c?.widgetList), ...(w.tabs || []).map((t: any) => t?.widgetList)];
        return subLists.every((sub) => !Array.isArray(sub) || checkList(sub));
      });
    return checkList(json.widgetList);
  }

  /** 表单设计 ID（来自表单管理页跳转的 URL 参数） */
  const designId = ref<string>(route.query.id as string);
  const designName = ref('');
  const saving = ref(false);

  const designerRef = ref<any>(null);
  const renderRef = ref<any>(null);
  const previewVisible = ref(false);
  const previewJson = ref<any>(null);
  const previewData = ref({});

  // 进入页面时从数据库加载表单设计
  onMounted(async () => {
    if (!designId.value) {
      return;
    }
    try {
      const design = await getDesignById(designId.value);
      designName.value = design?.formName || '';
      if (design?.formJson) {
        const parsed = JSON.parse(design.formJson);
        if (isValidFormJson(parsed)) {
          designerRef.value?.setFormJson(parsed);
        } else {
          message.warning('已保存的表单数据不完整，请重新拖拽组件并保存');
        }
      }
    } catch (e) {
      console.warn('加载表单设计失败', e);
    }
  });

  /** 保存表单设计到数据库 */
  async function handleSave() {
    const json = designerRef.value?.getFormJson();
    if (!json || !json.widgetList?.length) {
      message.warning('画布为空，请先拖拽组件');
      return;
    }
    saving.value = true;
    try {
      await editDesign({ id: designId.value, formJson: JSON.stringify(json) });
      message.success('表单设计已保存到数据库，可在「填报」入口进行填写测试');
    } finally {
      saving.value = false;
    }
  }

  /** 弹窗预览 */
  function handlePreview() {
    const json = designerRef.value?.getFormJson();
    if (!json || !json.widgetList?.length) {
      message.warning('画布为空，请先拖拽组件');
      return;
    }
    previewJson.value = json;
    previewData.value = {};
    previewVisible.value = true;
  }

  /** 预览弹窗中的提交测试 */
  async function handlePreviewSubmit() {
    try {
      const formData = await renderRef.value?.getFormData();
      message.success('校验通过，表单数据：' + JSON.stringify(formData));
    } catch (e) {
      // 校验失败时 VForm 会自动提示
    }
  }

  /** 导出 JSON 文件 */
  function handleExportJson() {
    const json = designerRef.value?.getFormJson();
    const blob = new Blob([JSON.stringify(json, null, 2)], { type: 'application/json' });
    const url = URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = (designName.value || 'form-design') + '.json';
    a.click();
    URL.revokeObjectURL(url);
  }

  /** 清空画布 */
  function handleClear() {
    designerRef.value?.clearDesigner();
    message.info('画布已清空');
  }
</script>

<style lang="less" scoped>
  .vform-designer-wrap {
    display: flex;
    flex-direction: column;
    height: calc(100vh - 120px);
    background: #fff;
  }

  .vform-toolbar {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 8px 16px;
    border-bottom: 1px solid #f0f0f0;

    .vform-toolbar-tip {
      color: #999;
      font-size: 12px;
    }
  }

  .vform-designer {
    flex: 1;
    min-height: 0;
  }
</style>

<!-- 全局样式（不加 scoped）：修复 select 组件选中后遮挡右侧属性面板的问题 -->
<style lang="less">
  /*
   * 问题：选中画布中的 select 组件时，Element Plus 的下拉选项浮层会挂载到 body，
   * 默认 z-index 从 2000 起递增，可能横向溢出遮挡右侧「组件设置」属性面板。
   * 修复：
   * 1. 限制 select/cascader/日期等下拉浮层的 z-index 上限
   * 2. 提升设计器左右侧面板的堆叠层级，保证面板内容始终可见可操作
   */
  .el-select__popper,
  .el-cascader__popper,
  .el-picker__popper {
    z-index: 1500 !important;
  }

  .vform-designer-wrap .side-panel {
    position: relative;
    z-index: 1600;
    background: #fff;
  }
</style>
