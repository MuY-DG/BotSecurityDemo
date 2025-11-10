<template>
  <div class="user-manage-page art-full-height">
    <!-- 搜索栏 -->
    <ElCard shadow="never" class="mb-4">
      <ElForm :model="searchParams" inline>
        <ElFormItem label="关键字">
          <ElInput
            v-model="searchParams.keyword"
            placeholder="用户名/昵称/邮箱/手机号"
            clearable
            style="width: 240px"
            @keyup.enter="handleSearch"
          />
        </ElFormItem>
        <ElFormItem>
          <ElButton type="primary" @click="handleSearch" v-ripple>
            <template #icon><i-ep-search /></template>
            搜索
          </ElButton>
          <ElButton @click="handleReset" v-ripple>
            <template #icon><i-ep-refresh /></template>
            重置
          </ElButton>
        </ElFormItem>
      </ElForm>
    </ElCard>

    <ElCard class="art-table-card" shadow="never">
      <!-- 表格头部 -->
      <ArtTableHeader v-model:columns="columnChecks" :loading="loading" @refresh="refreshData">
        <template #left>
          <ElSpace wrap>
            <ElButton type="primary" @click="handleAdd" v-ripple>
              <template #icon><i-ep-plus /></template>
              新增用户
            </ElButton>
            <ElButton
              type="danger"
              :disabled="selectedRows.length === 0"
              @click="handleBatchDelete"
              v-ripple
            >
              <template #icon><i-ep-delete /></template>
              批量删除
            </ElButton>
          </ElSpace>
        </template>
      </ArtTableHeader>

      <!-- 表格 -->
      <ArtTable
        :loading="loading"
        :data="data"
        :columns="columns"
        :pagination="pagination"
        @selection-change="handleSelectionChange"
        @pagination:size-change="handleSizeChange"
        @pagination:current-change="handleCurrentChange"
      />
    </ElCard>

    <!-- 用户表单对话框 -->
    <UserFormDialog
      v-model:visible="dialogVisible"
      :type="dialogType"
      :user-data="currentUserData"
      @submit="handleDialogSubmit"
    />
  </div>
</template>

<script setup lang="ts">
  import ArtButtonTable from '@/components/core/forms/art-button-table/index.vue'
  import { useTable } from '@/composables/useTable'
  import {
    fetchGetUserPage,
    fetchCreateUser,
    fetchUpdateUser,
    fetchDeleteUser
  } from '@/api/system-manage'
  import UserFormDialog from './modules/user-form-dialog.vue'
  import { ElTag, ElMessageBox, ElMessage } from 'element-plus'

  defineOptions({ name: 'UserManage' })

  type UserVO = Api.SystemManage.UserVO

  // 弹窗相关
  const dialogType = ref<Form.DialogType>('add')
  const dialogVisible = ref(false)
  const currentUserData = ref<Partial<UserVO>>({})

  // 选中行
  const selectedRows = ref<UserVO[]>([])

  // 搜索参数
  const searchParams = ref({
    keyword: '',
    pageNum: 1,
    pageSize: 20
  })

  // 用户状态配置
  const USER_STATUS_CONFIG = {
    0: { type: 'danger' as const, text: '禁用' },
    1: { type: 'success' as const, text: '正常' }
  } as const

  /**
   * 获取用户状态配置
   */
  const getUserStatusConfig = (status: number) => {
    return (
      USER_STATUS_CONFIG[status as keyof typeof USER_STATUS_CONFIG] || {
        type: 'info' as const,
        text: '未知'
      }
    )
  }

  const {
    columns,
    columnChecks,
    data,
    loading,
    pagination,
    getData,
    resetSearchParams,
    handleSizeChange,
    handleCurrentChange,
    refreshData
  } = useTable({
    // 核心配置
    core: {
      apiFn: fetchGetUserPage,
      apiParams: searchParams.value,
      columnsFactory: () => [
        { type: 'selection' },
        { type: 'index', width: 60, label: '序号' },
        {
          prop: 'username',
          label: '用户名',
          minWidth: 120
        },
        {
          prop: 'nickname',
          label: '昵称',
          minWidth: 120
        },
        {
          prop: 'email',
          label: '邮箱',
          minWidth: 180
        },
        {
          prop: 'phone',
          label: '手机号',
          minWidth: 120
        },
        {
          prop: 'status',
          label: '状态',
          width: 100,
          formatter: (row: UserVO) => {
            const statusConfig = getUserStatusConfig(row.status)
            return h(ElTag, { type: statusConfig.type }, () => statusConfig.text)
          }
        },
        {
          prop: 'roles',
          label: '角色',
          minWidth: 150,
          formatter: (row: UserVO) => {
            if (!row.roles || row.roles.length === 0) {
              return h(ElTag, { type: 'info', size: 'small' }, () => '未分配')
            }
            return h(
              'div',
              { style: 'display: flex; gap: 4px; flex-wrap: wrap' },
              row.roles.map((role) =>
                h(ElTag, { type: 'primary', size: 'small', key: role.id }, () => role.roleName)
              )
            )
          }
        },
        {
          prop: 'createTime',
          label: '创建时间',
          minWidth: 180,
          sortable: true
        },
        {
          prop: 'operation',
          label: '操作',
          width: 180,
          fixed: 'right',
          formatter: (row: UserVO) =>
            h('div', { style: 'display: flex; gap: 8px' }, [
              h(ArtButtonTable, {
                type: 'edit',
                onClick: () => handleEdit(row)
              }),
              h(ArtButtonTable, {
                type: 'delete',
                onClick: () => handleDelete(row)
              })
            ])
        }
      ]
    }
  })

  // 搜索
  const handleSearch = () => {
    searchParams.value.pageNum = 1
    getData()
  }

  // 重置
  const handleReset = () => {
    searchParams.value = {
      keyword: '',
      pageNum: 1,
      pageSize: 20
    }
    getData()
  }

  // 选择变化
  const handleSelectionChange = (rows: UserVO[]) => {
    selectedRows.value = rows
  }

  // 新增
  const handleAdd = () => {
    dialogType.value = 'add'
    currentUserData.value = {}
    dialogVisible.value = true
  }

  // 编辑
  const handleEdit = (row: UserVO) => {
    dialogType.value = 'edit'
    currentUserData.value = { ...row }
    dialogVisible.value = true
  }

  // 删除
  const handleDelete = async (row: UserVO) => {
    try {
      await ElMessageBox.confirm(`确定删除用户 "${row.username}" 吗?`, '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      })

      await fetchDeleteUser(row.id)
      ElMessage.success('删除成功')
      refreshData()
    } catch (error: any) {
      if (error !== 'cancel') {
        ElMessage.error(error.message || '删除失败')
      }
    }
  }

  // 批量删除
  const handleBatchDelete = async () => {
    try {
      await ElMessageBox.confirm(
        `确定删除选中的 ${selectedRows.value.length} 个用户吗?`,
        '提示',
        {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }
      )

      await Promise.all(selectedRows.value.map((row: UserVO) => fetchDeleteUser(row.id)))
      ElMessage.success('批量删除成功')
      refreshData()
    } catch (error: any) {
      if (error !== 'cancel') {
        ElMessage.error(error.message || '批量删除失败')
      }
    }
  }

  // 对话框提交
  const handleDialogSubmit = async (formData: Api.SystemManage.UserDTO) => {
    try {
      if (dialogType.value === 'add') {
        await fetchCreateUser(formData)
        ElMessage.success('创建成功')
      } else {
        await fetchUpdateUser(currentUserData.value.id!, formData)
        ElMessage.success('更新成功')
      }
      dialogVisible.value = false
      refreshData()
    } catch (error: any) {
      ElMessage.error(error.message || '操作失败')
    }
  }
</script>

<style scoped lang="scss">
  .user-manage-page {
    padding: 16px;
  }
</style>
