<template>
  <div class="role-manage-page art-full-height">
    <!-- 搜索栏 -->
    <ElCard shadow="never" class="mb-4">
      <ElForm :model="searchParams" inline>
        <ElFormItem label="关键字">
          <ElInput
            v-model="searchParams.keyword"
            placeholder="角色名称/角色编码"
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
              新增角色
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

    <!-- 角色表单对话框 -->
    <RoleFormDialog
      v-model:visible="dialogVisible"
      :type="dialogType"
      :role-data="currentRoleData"
      @submit="handleDialogSubmit"
    />
  </div>
</template>

<script setup lang="ts">
  import ArtButtonTable from '@/components/core/forms/art-button-table/index.vue'
  import { useTable } from '@/composables/useTable'
  import {
    fetchGetRolePage,
    fetchCreateRole,
    fetchUpdateRole,
    fetchDeleteRole
  } from '@/api/system-manage'
  import RoleFormDialog from './modules/role-form-dialog.vue'
  import { ElTag, ElMessageBox, ElMessage } from 'element-plus'

  defineOptions({ name: 'RoleManage' })

  type RoleVO = Api.SystemManage.RoleVO

  // 弹窗相关
  const dialogType = ref<Form.DialogType>('add')
  const dialogVisible = ref(false)
  const currentRoleData = ref<Partial<RoleVO>>({})

  // 选中行
  const selectedRows = ref<RoleVO[]>([])

  // 搜索参数
  const searchParams = ref({
    keyword: '',
    pageNum: 1,
    pageSize: 20
  })

  // 角色状态配置
  const ROLE_STATUS_CONFIG = {
    0: { type: 'danger' as const, text: '禁用' },
    1: { type: 'success' as const, text: '正常' }
  } as const

  /**
   * 获取角色状态配置
   */
  const getRoleStatusConfig = (status: number) => {
    return (
      ROLE_STATUS_CONFIG[status as keyof typeof ROLE_STATUS_CONFIG] || {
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
      apiFn: fetchGetRolePage,
      apiParams: searchParams.value,
      columnsFactory: () => [
        { type: 'selection' },
        { type: 'index', width: 60, label: '序号' },
        {
          prop: 'roleName',
          label: '角色名称',
          minWidth: 120
        },
        {
          prop: 'roleCode',
          label: '角色编码',
          minWidth: 150,
          formatter: (row: RoleVO) => {
            return h(ElTag, { type: 'primary' }, () => row.roleCode)
          }
        },
        {
          prop: 'description',
          label: '描述',
          minWidth: 200,
          showOverflowTooltip: true
        },
        {
          prop: 'status',
          label: '状态',
          width: 100,
          formatter: (row: RoleVO) => {
            const statusConfig = getRoleStatusConfig(row.status)
            return h(ElTag, { type: statusConfig.type }, () => statusConfig.text)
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
          formatter: (row: RoleVO) =>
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
  const handleSelectionChange = (rows: RoleVO[]) => {
    selectedRows.value = rows
  }

  // 新增
  const handleAdd = () => {
    dialogType.value = 'add'
    currentRoleData.value = {}
    dialogVisible.value = true
  }

  // 编辑
  const handleEdit = (row: RoleVO) => {
    dialogType.value = 'edit'
    currentRoleData.value = { ...row }
    dialogVisible.value = true
  }

  // 删除
  const handleDelete = async (row: RoleVO) => {
    try {
      await ElMessageBox.confirm(`确定删除角色 "${row.roleName}" 吗?`, '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      })

      await fetchDeleteRole(row.id)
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
        `确定删除选中的 ${selectedRows.value.length} 个角色吗?`,
        '提示',
        {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }
      )

      await Promise.all(selectedRows.value.map((row: RoleVO) => fetchDeleteRole(row.id)))
      ElMessage.success('批量删除成功')
      refreshData()
    } catch (error: any) {
      if (error !== 'cancel') {
        ElMessage.error(error.message || '批量删除失败')
      }
    }
  }

  // 对话框提交
  const handleDialogSubmit = async (formData: Api.SystemManage.RoleDTO) => {
    try {
      if (dialogType.value === 'add') {
        await fetchCreateRole(formData)
        ElMessage.success('创建成功')
      } else {
        await fetchUpdateRole(currentRoleData.value.id!, formData)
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
  .role-manage-page {
    padding: 16px;
  }
</style>
