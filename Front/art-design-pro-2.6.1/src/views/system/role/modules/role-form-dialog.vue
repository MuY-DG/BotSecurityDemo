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
          <ElFormItem label="角色名称" prop="roleName">
            <ElInput
              v-model="formData.roleName"
              placeholder="请输入角色名称"
              clearable
            />
          </ElFormItem>
        </ElCol>

        <ElCol :span="12">
          <ElFormItem label="角色编码" prop="roleCode">
            <ElInput
              v-model="formData.roleCode"
              placeholder="请输入角色编码"
              :disabled="type === 'edit'"
              clearable
            />
          </ElFormItem>
        </ElCol>

        <ElCol :span="24">
          <ElFormItem label="角色描述" prop="description">
            <ElInput
              v-model="formData.description"
              type="textarea"
              placeholder="请输入角色描述"
              :rows="3"
              clearable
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
          <ElFormItem label="分配权限" prop="permissionIds">
            <ElTree
              ref="treeRef"
              :data="permissionTree"
              show-checkbox
              node-key="id"
              :default-checked-keys="formData.permissionIds"
              :props="{ label: 'permissionName', children: 'children' }"
              style="width: 100%"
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
  import { ElMessage, ElTree } from 'element-plus'
  import { fetchGetPermissionTree, fetchGetRolePermissions } from '@/api/system-manage'

  defineOptions({ name: 'RoleFormDialog' })

  interface Props {
    visible: boolean
    type: Form.DialogType
    roleData?: Partial<Api.SystemManage.RoleVO>
  }

  interface Emits {
    (e: 'update:visible', visible: boolean): void
    (e: 'submit', formData: Api.SystemManage.RoleDTO): void
  }

  const props = withDefaults(defineProps<Props>(), {
    visible: false,
    type: 'add',
    roleData: () => ({})
  })

  const emit = defineEmits<Emits>()

  const dialogVisible = computed({
    get: () => props.visible,
    set: (val: boolean) => emit('update:visible', val)
  })

  const dialogTitle = computed(() => {
    return props.type === 'add' ? '新增角色' : '编辑角色'
  })

  const formRef = ref()
  const treeRef = ref<InstanceType<typeof ElTree>>()
  const loading = ref(false)
  const permissionTree = ref<Api.SystemManage.PermissionVO[]>([])

  const formData = reactive<Api.SystemManage.RoleDTO>({
    roleName: '',
    roleCode: '',
    description: '',
    status: 1,
    permissionIds: []
  })

  // 表单验证规则
  const formRules = {
    roleName: [
      { required: true, message: '请输入角色名称', trigger: 'blur' }
    ],
    roleCode: [
      { required: true, message: '请输入角色编码', trigger: 'blur' },
      { pattern: /^[A-Z_]+$/, message: '角色编码只能包含大写字母和下划线', trigger: 'blur' }
    ]
  }

  // 监听对话框显示,初始化数据
  watch(
    () => props.visible,
    async (val: boolean) => {
      if (val) {
        await loadPermissionTree()
        if (props.type === 'edit' && props.roleData?.id) {
          Object.assign(formData, props.roleData)
          // 加载角色已有权限
          const permissionIds = await fetchGetRolePermissions(props.roleData.id)
          formData.permissionIds = permissionIds
          // 延迟设置选中节点,等树渲染完成
          nextTick(() => {
            treeRef.value?.setCheckedKeys(permissionIds, false)
          })
        }
      }
    }
  )

  // 加载权限树
  const loadPermissionTree = async () => {
    try {
      permissionTree.value = await fetchGetPermissionTree()
    } catch (error) {
      ElMessage.error('加载权限树失败')
    }
  }

  // 确认提交
  const handleConfirm = async () => {
    try {
      await formRef.value?.validate()
      
      // 获取选中的权限ID(包括半选中的父节点)
      const checkedKeys = treeRef.value?.getCheckedKeys() || []
      const halfCheckedKeys = treeRef.value?.getHalfCheckedKeys() || []
      formData.permissionIds = [...checkedKeys, ...halfCheckedKeys] as number[]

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
    treeRef.value?.setCheckedKeys([], false)
    Object.assign(formData, {
      roleName: '',
      roleCode: '',
      description: '',
      status: 1,
      permissionIds: []
    })
  }
</script>
