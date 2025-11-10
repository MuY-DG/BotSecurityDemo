<template>
  <div class="permission-manage-page art-full-height">
    <!-- 搜索栏 -->
    <ElCard shadow="never" class="mb-4">
      <ElForm :model="searchParams" inline>
        <ElFormItem label="关键字">
          <ElInput
            v-model="searchParams.keyword"
            placeholder="权限名称/权限编码"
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
              新增权限
            </ElButton>
            <ElButton @click="toggleExpand" v-ripple>
              <template #icon><i-ep-sort /></template>
              {{ isExpanded ? '折叠' : '展开' }}
            </ElButton>
          </ElSpace>
        </template>
      </ArtTableHeader>

      <!-- 表格 -->
      <ArtTable
        :loading="loading"
        :data="data"
        :columns="columns"
        row-key="id"
        :tree-props="{ children: 'children', hasChildren: 'hasChildren' }"
        :default-expand-all="isExpanded"
      />
    </ElCard>

    <!-- 权限表单对话框 -->
    <PermissionFormDialog
      v-model:visible="dialogVisible"
      :type="dialogType"
      :permission-data="currentPermissionData"
      @submit="handleDialogSubmit"
    />
  </div>
</template>

<script setup lang="ts">
  import ArtButtonTable from '@/components/core/forms/art-button-table/index.vue'
  import {
    fetchGetPermissionTree,
    fetchCreatePermission,
    fetchUpdatePermission,
    fetchDeletePermission
  } from '@/api/system-manage'
  import PermissionFormDialog from './modules/permission-form-dialog.vue'
  import { ElTag, ElMessageBox, ElMessage } from 'element-plus'

  defineOptions({ name: 'PermissionManage' })

  type PermissionVO = Api.SystemManage.PermissionVO

  // 弹窗相关
  const dialogType = ref<Form.DialogType>('add')
  const dialogVisible = ref(false)
  const currentPermissionData = ref<Partial<PermissionVO>>({})

  // 展开/折叠状态
  const isExpanded = ref(true)

  // 搜索参数
  const searchParams = ref({
    keyword: ''
  })

  // 表格数据
  const data = ref<PermissionVO[]>([])
  const loading = ref(false)

  // 资源类型配置
  const RESOURCE_TYPE_CONFIG = {
    menu: { type: 'primary' as const, text: '菜单' },
    button: { type: 'success' as const, text: '按钮' },
    api: { type: 'warning' as const, text: '接口' }
  } as const

  // 权限状态配置
  const PERMISSION_STATUS_CONFIG = {
    0: { type: 'danger' as const, text: '禁用' },
    1: { type: 'success' as const, text: '正常' }
  } as const

  /**
   * 获取资源类型配置
   */
  const getResourceTypeConfig = (type?: string) => {
    if (!type) return { type: 'info' as const, text: '未知' }
    return (
      RESOURCE_TYPE_CONFIG[type as keyof typeof RESOURCE_TYPE_CONFIG] || {
        type: 'info' as const,
        text: '未知'
      }
    )
  }

  /**
   * 获取权限状态配置
   */
  const getPermissionStatusConfig = (status: number) => {
    return (
      PERMISSION_STATUS_CONFIG[status as keyof typeof PERMISSION_STATUS_CONFIG] || {
        type: 'info' as const,
        text: '未知'
      }
    )
  }

  // 表格列配置
  const columnChecks = ref([])
  const columns = ref([
    { type: 'index', width: 60, label: '序号' },
    {
      prop: 'permissionName',
      label: '权限名称',
      minWidth: 200
    },
    {
      prop: 'permissionCode',
      label: '权限编码',
      minWidth: 200,
      formatter: (row: PermissionVO) => {
        return h(ElTag, { type: 'info', size: 'small' }, () => row.permissionCode)
      }
    },
    {
      prop: 'resourceType',
      label: '资源类型',
      width: 120,
      formatter: (row: PermissionVO) => {
        const typeConfig = getResourceTypeConfig(row.resourceType)
        return h(ElTag, { type: typeConfig.type, size: 'small' }, () => typeConfig.text)
      }
    },
    {
      prop: 'url',
      label: 'URL路径',
      minWidth: 180,
      showOverflowTooltip: true
    },
    {
      prop: 'method',
      label: '请求方法',
      width: 100,
      formatter: (row: PermissionVO) => {
        if (!row.method) return '-'
        const methodColors: Record<string, any> = {
          GET: 'success',
          POST: 'primary',
          PUT: 'warning',
          DELETE: 'danger'
        }
        return h(
          ElTag,
          { type: methodColors[row.method] || 'info', size: 'small' },
          () => row.method
        )
      }
    },
    {
      prop: 'sortOrder',
      label: '排序',
      width: 80
    },
    {
      prop: 'status',
      label: '状态',
      width: 100,
      formatter: (row: PermissionVO) => {
        const statusConfig = getPermissionStatusConfig(row.status)
        return h(ElTag, { type: statusConfig.type, size: 'small' }, () => statusConfig.text)
      }
    },
    {
      prop: 'operation',
      label: '操作',
      width: 180,
      fixed: 'right',
      formatter: (row: PermissionVO) =>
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
  ])

  // 加载数据
  const loadData = async () => {
    loading.value = true
    try {
      const result = await fetchGetPermissionTree()
      data.value = result
    } catch (error: any) {
      ElMessage.error(error.message || '加载失败')
    } finally {
      loading.value = false
    }
  }

  // 初始加载
  onMounted(() => {
    loadData()
  })

  // 搜索
  const handleSearch = () => {
    loadData()
  }

  // 重置
  const handleReset = () => {
    searchParams.value = {
      keyword: ''
    }
    loadData()
  }

  // 刷新数据
  const refreshData = () => {
    loadData()
  }

  // 切换展开/折叠
  const toggleExpand = () => {
    isExpanded.value = !isExpanded.value
  }

  // 新增
  const handleAdd = () => {
    dialogType.value = 'add'
    currentPermissionData.value = {}
    dialogVisible.value = true
  }

  // 编辑
  const handleEdit = (row: PermissionVO) => {
    dialogType.value = 'edit'
    currentPermissionData.value = { ...row }
    dialogVisible.value = true
  }

  // 删除
  const handleDelete = async (row: PermissionVO) => {
    try {
      await ElMessageBox.confirm(`确定删除权限 "${row.permissionName}" 吗?`, '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      })

      await fetchDeletePermission(row.id)
      ElMessage.success('删除成功')
      refreshData()
    } catch (error: any) {
      if (error !== 'cancel') {
        ElMessage.error(error.message || '删除失败')
      }
    }
  }

  // 对话框提交
  const handleDialogSubmit = async (formData: Api.SystemManage.PermissionDTO) => {
    try {
      if (dialogType.value === 'add') {
        await fetchCreatePermission(formData)
        ElMessage.success('创建成功')
      } else {
        await fetchUpdatePermission(currentPermissionData.value.id!, formData)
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
  .permission-manage-page {
    padding: 16px;
  }
</style>
