<template>
  <ElDialog
    v-model="dialogVisible"
    :title="dialogTitle"
    width="600px"
    :close-on-click-modal="false"
    @closed="handleClosed"
  >
    <ElForm
      ref="formRef"
      :model="formData"
      :rules="formRules"
      label-width="100px"
    >
      <ElFormItem label="用户名" prop="username">
        <ElInput
          v-model="formData.username"
          placeholder="请输入用户名"
          :disabled="type === 'edit'"
          clearable
        />
      </ElFormItem>

      <ElFormItem label="密码" prop="password" v-if="type === 'add'">
        <ElInput
          v-model="formData.password"
          type="password"
          placeholder="请输入密码"
          show-password
          clearable
        />
      </ElFormItem>

      <ElFormItem label="昵称" prop="nickname">
        <ElInput
          v-model="formData.nickname"
          placeholder="请输入昵称"
          clearable
        />
      </ElFormItem>

      <ElFormItem label="邮箱" prop="email">
        <ElInput
          v-model="formData.email"
          placeholder="请输入邮箱"
          clearable
        />
      </ElFormItem>

      <ElFormItem label="手机号" prop="phone">
        <ElInput
          v-model="formData.phone"
          placeholder="请输入手机号"
          maxlength="11"
          clearable
        />
      </ElFormItem>

      <ElFormItem label="状态" prop="status">
        <ElRadioGroup v-model="formData.status">
          <ElRadio :label="1">正常</ElRadio>
          <ElRadio :label="0">禁用</ElRadio>
        </ElRadioGroup>
      </ElFormItem>

      <ElFormItem label="分配角色" prop="roleIds">
        <ElSelect
          v-model="formData.roleIds"
          placeholder="请选择角色"
          multiple
          clearable
          style="width: 100%"
        >
          <ElOption
            v-for="role in roleList"
            :key="role.id"
            :label="role.roleName"
            :value="role.id"
          />
        </ElSelect>
      </ElFormItem>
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
  import { fetchGetAllRoles } from '@/api/system-manage'

  defineOptions({ name: 'UserFormDialog' })

  interface Props {
    visible: boolean
    type: Form.DialogType
    userData?: Partial<Api.SystemManage.UserVO>
  }

  interface Emits {
    (e: 'update:visible', visible: boolean): void
    (e: 'submit', formData: Api.SystemManage.UserDTO): void
  }

  const props = withDefaults(defineProps<Props>(), {
    visible: false,
    type: 'add',
    userData: () => ({})
  })

  const emit = defineEmits<Emits>()

  const dialogVisible = computed({
    get: () => props.visible,
    set: (val: boolean) => emit('update:visible', val)
  })

  const dialogTitle = computed(() => {
    return props.type === 'add' ? '新增用户' : '编辑用户'
  })

  const formRef = ref()
  const loading = ref(false)
  const roleList = ref<Api.SystemManage.RoleVO[]>([])

  const formData = reactive<Api.SystemManage.UserDTO>({
    username: '',
    password: '',
    nickname: '',
    email: '',
    phone: '',
    status: 1,
    roleIds: []
  })

  // 表单验证规则
  const formRules = {
    username: [
      { required: true, message: '请输入用户名', trigger: 'blur' },
      { min: 3, max: 20, message: '用户名长度在 3 到 20 个字符', trigger: 'blur' }
    ],
    password: [
      { required: true, message: '请输入密码', trigger: 'blur' },
      { min: 6, max: 20, message: '密码长度在 6 到 20 个字符', trigger: 'blur' }
    ],
    email: [
      { type: 'email' as const, message: '请输入正确的邮箱地址', trigger: 'blur' }
    ],
    phone: [
      { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
    ]
  }

  // 监听对话框显示,初始化数据
  watch(
    () => props.visible,
    async (val: boolean) => {
      if (val) {
        await loadRoles()
        if (props.type === 'edit' && props.userData) {
          Object.assign(formData, {
            ...props.userData,
            roleIds: props.userData.roles?.map((r: Api.SystemManage.RoleVO) => r.id) || []
          })
        }
      }
    }
  )

  // 加载角色列表
  const loadRoles = async () => {
    try {
      roleList.value = await fetchGetAllRoles()
    } catch (error) {
      ElMessage.error('加载角色列表失败')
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
      username: '',
      password: '',
      nickname: '',
      email: '',
      phone: '',
      status: 1,
      roleIds: []
    })
  }
</script>
