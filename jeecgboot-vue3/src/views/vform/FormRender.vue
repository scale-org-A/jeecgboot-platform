<template>
  <!--
    VForm3 表单填报页

    【功能说明】
    根据 URL 参数 id 从数据库加载表单设计（vform_design 表），
    将设计 JSON 渲染为可填写的表单；提交时数据写入 vform_data 表，
    实现设计态 -> 运行态的完整闭环，可在「填报数据」页查看全部提交。
  -->
  <div class="vform-render-wrap">
    <a-card :title="designName ? '填报：' + designName : '表单填报'" v-if="formJson">
      <v-form-render ref="renderRef" :form-json="formJson" :form-data="formData" />
      <div style="text-align: center; margin-top: 24px">
        <a-button type="primary" :loading="submitting" @click="handleSubmit">提交表单</a-button>
      </div>
    </a-card>

    <a-empty v-else description="未找到表单设计，请从「表单管理」页面进入填报" />
  </div>
</template>

<script lang="ts" setup>
  import { ref, onMounted } from 'vue';
  import { useRoute } from 'vue-router';
  import { message } from 'ant-design-vue';
  import { getDesignById, addData } from '/@/api/vform/index';

  const route = useRoute();

  /**
   * 校验 formJson 结构完整性：VForm 渲染时要求每个组件节点必须带 options，
   * 否则内部读取 field.options.name 会抛 TypeError 导致页面崩溃。
   * 递归检查 widgetList（含 grid/tab 等容器内嵌的子组件）。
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

  const formJson = ref<any>(null);
  const formData = ref({});
  const renderRef = ref<any>(null);
  const submitting = ref(false);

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
          formJson.value = parsed;
        } else {
          message.warning('该表单设计数据不完整，请重新进入「设计」保存后再填报');
        }
      }
    } catch (e) {
      console.warn('加载表单设计失败', e);
    }
  });

  /** 校验通过后提交入库 */
  async function handleSubmit() {
    try {
      const data = await renderRef.value?.getFormData();
      submitting.value = true;
      await addData({ designId: designId.value, formData: data });
      message.success('填报提交成功，数据已入库，可在「填报数据」页查看');
      // 提交成功后清空表单，方便连续填报
      renderRef.value?.resetForm?.();
    } catch (e) {
      // 校验失败时 VForm 会自动标红并提示，此处无需处理
    } finally {
      submitting.value = false;
    }
  }
</script>

<style lang="less" scoped>
  .vform-render-wrap {
    padding: 16px;
    background: #fff;
    min-height: calc(100vh - 120px);
  }
</style>
