<template>
  <!--
    IoT 设备创建/编辑表单

    【功能说明】
    本组件以弹窗（Modal）形式展示，支持新增和编辑两种模式：
    - 新增模式：表单为空，提交后调用 addDevice API
    - 编辑模式：表单预填设备数据，提交后调用 editDevice API

    【双写说明】
    表单中的 "同步到 ThingsBoard" 复选框控制是否将设备同步到 TB 平台。
    编辑模式下，如果设备已同步，则自动更新 TB 中的属性。
  -->
  <BasicModal
    v-bind="$attrs"
    @register="registerModal"
    :title="isUpdate ? '编辑设备' : '新增设备'"
    :width="600"
    @ok="handleSubmit"
    destroyOnClose
  >
    <BasicForm @register="registerForm" />
  </BasicModal>
</template>

<script lang="ts" setup>
  /**
   * 设备表单组件 - 脚本部分
   *
   * 使用 JeecgBoot-Vue3 的 BasicForm 组件构建表单，
   * 通过 formSchema 配置定义表单字段和验证规则。
   */
  import { ref, unref } from 'vue';
  import { BasicModal, useModalInner } from '/@/components/Modal';
  import { BasicForm, useForm } from '/@/components/Form';
  import { useMessage } from '/@/hooks/web/useMessage';
  import { addDevice, editDevice, DeviceSyncVO } from '/@/api/iot/device';

  const emit = defineEmits(['success', 'register']);
  const { createMessage } = useMessage();

  // 是否为编辑模式
  const isUpdate = ref(false);

  // ============================================================================
  // 表单配置
  // ============================================================================

  /**
   * 表单字段定义（formSchema）
   * 每个字段包含：
   * - field: 字段名（对应 DeviceSyncVO 的属性）
   * - label: 显示标签
   * - component: 表单组件类型（Input, Select, InputTextArea, Switch 等）
   * - required: 是否必填
   * - rules: 验证规则
   */
  const formSchema = [
    {
      field: 'name',
      label: '设备名称',
      component: 'Input',
      required: true,
      componentProps: {
        placeholder: '请输入设备名称（如：温度传感器-01）',
      },
      rules: [{ required: true, message: '设备名称不能为空' }],
    },
    {
      field: 'type',
      label: '设备类型',
      component: 'Select',
      required: true,
      componentProps: {
        placeholder: '请选择设备类型',
        options: [
          { label: '温度传感器', value: 'temperature-sensor' },
          { label: '湿度传感器', value: 'humidity-sensor' },
          { label: '压力传感器', value: 'pressure-sensor' },
          { label: '智能网关', value: 'smart-gateway' },
          { label: '其他设备', value: 'other' },
        ],
        showSearch: true,
      },
      rules: [{ required: true, message: '请选择设备类型' }],
    },
    {
      field: 'label',
      label: '设备标签',
      component: 'Input',
      componentProps: {
        placeholder: '设备显示标签（可选）',
      },
    },
    {
      field: 'location',
      label: '安装位置',
      component: 'Input',
      componentProps: {
        placeholder: '如：实验室A-101',
      },
    },
    {
      field: 'owner',
      label: '负责人',
      component: 'Input',
      componentProps: {
        placeholder: '设备负责人姓名',
      },
    },
    {
      field: 'description',
      label: '设备描述',
      component: 'InputTextArea',
      componentProps: {
        placeholder: '设备功能描述（可选）',
        rows: 3,
      },
    },
    {
      field: 'syncToTB',
      label: '同步到 ThingsBoard',
      component: 'Switch',
      defaultValue: true,
      helpMessage: '开启后将同时在 ThingsBoard 平台创建设备',
    },
  ];

  // 使用 JeecgBoot 的 useForm Hook 注册表单
  const [registerForm, { resetFields, setFieldsValue, validate }] = useForm({
    labelWidth: 120,
    schemas: formSchema,
    showActionButtonGroup: false, // 隐藏表单自带的提交/重置按钮（由 Modal 的确定按钮触发）
    baseColProps: { span: 24 },   // 每行一个字段
  });

  // 使用 useModalInner Hook 监听弹窗打开事件
  const [registerModal, { setModalProps, closeModal }] = useModalInner(async (data) => {
    // 重置表单
    await resetFields();
    setModalProps({ confirmLoading: false });
    isUpdate.value = !!data?.isUpdate;

    // 如果是编辑模式，填充设备数据
    if (unref(isUpdate) && data?.record) {
      await setFieldsValue({
        name: data.record.name,
        type: data.record.type,
        label: data.record.label,
        location: data.record.location,
        owner: data.record.owner,
        description: data.record.description,
        syncToTB: data.record.syncStatus === 1,
      });
    }
  });

  // ============================================================================
  // 表单提交
  // ============================================================================

  /**
   * 提交表单（新增或编辑）
   *
   * 流程：
   * 1. 验证表单数据
   * 2. 构造 DeviceSyncVO 请求体
   * 3. 调用 addDevice 或 editDevice API
   * 4. 成功后关闭弹窗并通知父组件刷新列表
   */
  async function handleSubmit() {
    try {
      // 表单验证
      const values = await validate();

      // 设置加载状态
      setModalProps({ confirmLoading: true });

      // 构造请求体
      const syncVO: DeviceSyncVO = {
        name: values.name,
        type: values.type,
        label: values.label,
        location: values.location,
        owner: values.owner,
        description: values.description,
        syncToTB: values.syncToTB,
      };

      // 编辑模式需要传入设备 ID
      if (unref(isUpdate)) {
        // 注意：实际项目中从路由参数或弹窗数据中获取 ID
        syncVO.id = values.id;
        await editDevice(syncVO);
        createMessage.success('设备更新成功');
      } else {
        await addDevice(syncVO);
        createMessage.success('设备创建成功');
      }

      // 关闭弹窗
      closeModal();
      // 通知父组件刷新表格
      emit('success');
    } catch (error: any) {
      createMessage.error(error?.message || '操作失败');
    } finally {
      setModalProps({ confirmLoading: false });
    }
  }
</script>
