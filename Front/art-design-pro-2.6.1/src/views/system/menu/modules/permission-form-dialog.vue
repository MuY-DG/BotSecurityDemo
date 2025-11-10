<template>
  <ElDialog
    v-model="dialogVisible"
    :title="dialogTitle"
    width="700px"
    :close-on-click-modal="false"
    @closed="handleClosed"
  >
    <ElForm
      ref="formRef"
      :model="formData"
      :rules="formRules"
      label-width="100px"
    >
      <ElRow :gutter="20">
        <ElCol :span="12">
          <ElFormItem label="权限名称" prop="permissionName">
            <ElInput
              v-model="formData.permissionName"
              placeholder="请输入权限名称"
              clearable
            />
          </ElFormItem>
        </ElCol>

        <ElCol :span="12">
          <ElFormItem label="权限编码" prop="permissionCode">
            <ElInput
              v-model="formData.permissionCode"
              placeholder="请输入权限编码"
              :disabled="type === 'edit'"
              clearable
            />
          </ElFormItem>
        </ElCol>

        <ElCol :span="12">
          <ElFormItem label="资源类型" prop="resourceType">
            <ElSelect
              v-model="formData.resourceType"
              placeholder="请选择资源类型"
              clearable
              style="width: 100%"
            >
              <ElOption label="菜单" value="menu" />
              <ElOption label="按钮" value="button" />
              <ElOption label="接口" value="api" />
            </ElSelect>
          </ElFormItem>
        </ElCol>

        <ElCol :span="12">
          <ElFormItem label="父权限" prop="parentId">
            <ElTreeSelect
              v-model="formData.parentId"
              :data="permissionTree"
              :props="{ label: 'permissionName', value: 'id', children: 'children' }"
              placeholder="请选择父权限"
              clearable
              check-strictly
              style="width: 100%"
            />
          </ElFormItem>
        </ElCol>

        <ElCol :span="12">
          <ElFormItem label="URL路径" prop="url">
            <ElInput
              v-model="formData.url"
              placeholder="请输入URL路径"
              clearable
            />
          </ElFormItem>
        </ElCol>

        <ElCol :span="12">
          <ElFormItem label="请求方法" prop="method">
            <ElSelect
              v-model="formData.method"
              placeholder="请选择请求方法"
              clearable
              style="width: 100%"
            >
              <ElOption label="GET" value="GET" />
              <ElOption label="POST" value="POST" />
              <ElOption label="PUT" value="PUT" />
              <ElOption label="DELETE" value="DELETE" />
            </ElSelect>
          </ElFormItem>
        </ElCol>

        <ElCol :span="12">
          <ElFormItem label="图标" prop="icon">
            <ElInput
              v-model="formData.icon"
              placeholder="请输入图标"
              clearable
            />
          </ElFormItem>
        </ElCol>

        <ElCol :span="12">
          <ElFormItem label="排序" prop="sortOrder">
            <ElInputNumber
              v-model="formData.sortOrder"
              :min="0"
              :max="9999"
              style="width: 100%"
            />
          </ElFormItem>
        </ElCol>

        <ElCol :span="12">
          <ElFormItem label="状态" prop="status">
            <ElRadioGroup v-model="formData.status">
              <ElRadio :label="1">正常</ElRadio>
              <ElRadio :label="0">禁用</ElRadio>
            </ElRadioGroup>
          </ElFormItem>
        </ElCol>

        <ElCol :span="24">
          <ElFormItem label="描述" prop="description">
            <ElInput
              v-model="formData.description"
              type="textarea"
              placeholder="请输入描述"
              :rows="3"
              clearable
            />
          </ElFormItem>
        </ElCol>
      </ElRow>
    </ElForm>

    <template #footer>
      <ElButton @click="dialogVisible = false">取消</ElButton>
      <ElButton type="primary" @click="handleConfirm" :loading="loading">
        确定
      </ElButton>
    </template>
  </ElDialog>
</template>

<script setup lang="ts">
  import { ElMessage } from 'element-plus'
  import { fetchGetPermissionTree } from '@/api/system-manage'

  defineOptions({ name: 'PermissionFormDialog' })

  interface Props {
    visible: boolean
    type: Form.DialogType
    permissionData?: Partial<Api.SystemManage.PermissionVO>
  }

  interface Emits {
    (e: 'update:visible', visible: boolean): void
    (e: 'submit', formData: Api.SystemManage.PermissionDTO): void
  }

  const props = withDefaults(defineProps<Props>(), {
    visible: false,
    type: 'add',
    permissionData: () => ({})
  })

  const emit = defineEmits<Emits>()

  const dialogVisible = computed({
    get: () => props.visible,
    set: (val: boolean) => emit('update:visible', val)
  })

  const dialogTitle = computed(() => {
    return props.type === 'add' ? '新增权限' : '编辑权限'
  })

  const formRef = ref()
  const loading = ref(false)
  const permissionTree = ref<Api.SystemManage.PermissionVO[]>([])

  const formData = reactive<Api.SystemManage.PermissionDTO>({
    permissionName: '',
    permissionCode: '',
    resourceType: 'menu',
    url: '',
    method: '',
    parentId: 0,
    sortOrder: 0,
    icon: '',
    description: '',
    status: 1
  })

  // 表单验证规则
  const formRules = {
    permissionName: [
      { required: true, message: '请输入权限名称', trigger: 'blur' }
    ],
    permissionCode: [
      { required: true, message: '请输入权限编码', trigger: 'blur' },
      { pattern: /^[a-z:_]+$/, message: '权限编码只能包含小写字母、冒号和下划线', trigger: 'blur' }
    ],
    resourceType: [
      { required: true, message: '请选择资源类型', trigger: 'change' }
    ]
  }

  // 监听对话框显示,初始化数据
  watch(
    () => props.visible,
    async (val: boolean) => {
      if (val) {
        await loadPermissionTree()
        if (props.type === 'edit' && props.permissionData) {
          Object.assign(formData, props.permissionData)
        }
      }
    }
  )

  // 加载权限树
  const loadPermissionTree = async () => {
    try {
      permissionTree.value = await fetchGetPermissionTree()
      // 添加根节点选项
      permissionTree.value.unshift({
        id: 0,
        permissionName: '根节点',
        permissionCode: 'root',
        status: 1
      })
    } catch (error) {
      ElMessage.error('加载权限树失败')
    }
  }

  // 确认提交
  const handleConfirm = async () => {
    try {
      await formRef.value?.validate()
      loading.value = true
      emit('submit', { ...formData })
    } catch (error) {
      console.error('表单验证失败', error)
    } finally {
      loading.value = false
    }
  }

  // 关闭对话框时重置表单
  const handleClosed = () => {
    formRef.value?.resetFields()
    Object.assign(formData, {
      permissionName: '',
      permissionCode: '',
      resourceType: 'menu',
      url: '',
      method: '',
      parentId: 0,
      sortOrder: 0,
      icon: '',
      description: '',
      status: 1
    })
  }
</script>
