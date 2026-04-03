<template>
  <base-layout>
    <div class="role-info-container">
      <el-card class="page-title-card">
        <template #header>
          <div class="card-header">
            <span class="card-title">角色管理</span>
          </div>
        </template>

        <!-- 搜索区域 -->
        <div class="search-section">
          <el-form :inline="true" :model="searchForm" class="search-form">
            <el-form-item label="角色名">
              <el-input
                  v-model="searchForm.roleName"
                  placeholder="请输入角色名"
                  clearable
                  @keyup.enter="handleSearch"
              />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleSearch">查询</el-button>
              <el-button @click="handleReset">重置</el-button>
              <el-button type="success" @click="handleAdd">新增角色</el-button>
              <el-button
                  type="danger"
                  :disabled="!multipleSelection.length"
                  @click="handleBatchDelete"
              >
                批量删除
              </el-button>
            </el-form-item>
          </el-form>
        </div>

        <!-- 角色列表表格 -->
        <el-table
            v-loading="loading"
            :data="roleList"
            @selection-change="handleSelectionChange"
            max-height="350px"
            style="width: 100%"
        >
          <el-table-column type="selection" width="55" />
          <el-table-column prop="id" label="ID" width="80" />
          <el-table-column prop="roleName" label="角色名" width="120" />
          <el-table-column prop="roleCode" label="角色编码" width="120" />
          <el-table-column prop="description" label="描述" width="200" />
          <el-table-column prop="dataScope" label="数据范围" width="100">
            <template #default="{ row }">
              <span>{{ dataScopeText(row.dataScope) }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="status" label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="row.status === 1 ? 'success' : 'danger'">
                {{ row.status === 1 ? '启用' : '禁用' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="createTime" label="创建时间" width="180" />
          <el-table-column prop="updateTime" label="更新时间" width="180" />
          <el-table-column label="操作" width="250" fixed="right">
            <template #default="{ row }">
              <el-button size="small" @click="handleEdit(row)">编辑</el-button>
              <el-button
                  size="small"
                  :type="row.status === 1 ? 'warning' : 'success'"
                  @click="handleChangeStatus(row)"
              >
                {{ row.status === 1 ? '禁用' : '启用' }}
              </el-button>
              <el-button size="small" type="danger" @click="handleDelete(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>

        <!-- 分页 -->
        <div class="pagination-container">
          <el-pagination
              v-model:current-page="pagination.currentPage"
              v-model:page-size="pagination.pageSize"
              :page-sizes="[10, 20, 50, 100]"
              :background="true"
              layout="total, sizes, prev, pager, next, jumper"
              :total="pagination.total"
              @size-change="handleSizeChange"
              @current-change="handleCurrentChange"
          />
        </div>
      </el-card>

      <!-- 角色编辑对话框 -->
      <el-dialog
          v-model="dialogVisible"
          :title="dialogTitle"
          width="600px"
          @close="handleDialogClose"
      >
        <el-form
            :model="roleForm"
            :rules="roleFormRules"
            ref="roleFormRef"
            label-width="100px"
        >
          <el-form-item label="角色名" prop="roleName">
            <el-input
                v-model="roleForm.roleName"
                :disabled="!!roleForm.id"
                placeholder="请输入角色名"
            />
          </el-form-item>
          <el-form-item label="角色编码" prop="roleCode">
            <el-input
                v-model="roleForm.roleCode"
                placeholder="请输入角色编码"
            />
          </el-form-item>
          <el-form-item label="描述" prop="description">
            <el-input
                v-model="roleForm.description"
                type="textarea"
                :rows="3"
                placeholder="请输入角色描述"
            />
          </el-form-item>
          <el-form-item label="数据范围" prop="dataScope">
            <el-select v-model="roleForm.dataScope" placeholder="请选择数据范围">
              <el-option label="全部数据" :value="1" />
              <el-option label="自定义数据" :value="2" />
            </el-select>
          </el-form-item>
          <el-form-item label="状态" prop="status">
            <el-radio-group v-model="roleForm.status">
              <el-radio :label="1">启用</el-radio>
              <el-radio :label="0">禁用</el-radio>
            </el-radio-group>
          </el-form-item>
        </el-form>
        <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSubmit">确定</el-button>
        </span>
        </template>
      </el-dialog>
    </div>
  </base-layout>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  getRoleList, 
  createRole, 
  updateRole, 
  deleteRole,
  batchDeleteRoles, 
  updateRoleStatus,
  Role,
  RoleQueryParams,
  RolePageData
} from '@/services/role'
import BaseLayout from "@/layouts/BaseLayout.vue";

// 响应式数据
const loading = ref<boolean>(true)
const roleList = ref<Role[]>([])
const multipleSelection = ref<Role[]>([])

// 搜索表单
const searchForm = reactive<RoleQueryParams>({
  pageNum: 1,
  pageSize: 10,
  roleName: ''
})

// 分页信息
const pagination = reactive({
  currentPage: 1,
  pageSize: 10,
  total: 0
})

// 对话框相关
const dialogVisible = ref<boolean>(false)
const dialogTitle = ref<string>('新增角色')
const roleFormRef = ref()
const roleForm = ref<Role>({
  id: undefined,
  roleName: '',
  roleCode: '',
  description: '',
  dataScope: 2,
  status: 1
})

// 表单验证规则
const roleFormRules = {
  roleName: [
    { required: true, message: '请输入角色名', trigger: 'blur' },
    { min: 2, max: 20, message: '角色名长度应在2-20之间', trigger: 'blur' }
  ],
  roleCode: [
    { required: true, message: '请输入角色编码', trigger: 'blur' },
    { min: 2, max: 20, message: '角色编码长度应在2-20之间', trigger: 'blur' }
  ]
}

// 数据范围文本映射
const dataScopeText = (scope: number | undefined) => {
  if (scope === 1) return '全部数据';
  if (scope === 2) return '自定义数据';
  return '';
};

// 获取角色列表
const fetchRoleList = async () => {
  try {
    loading.value = true
    
    // 构造参数，确保roleName参数正确传递
    const params: RoleQueryParams = {
      pageNum: pagination.currentPage,
      pageSize: pagination.pageSize,
      roleName: searchForm.roleName || undefined  // 只有当roleName有值时才传递
    }
    
    const response = await getRoleList(params)
    if (response.data.code === 200) {
      const data: RolePageData = response.data.data
      roleList.value = data.records
      pagination.total = data.total
    } else {
      ElMessage.error(response.data.msg || '获取角色列表失败')
    }
  } catch (error) {
    console.error('获取角色列表失败:', error)
    ElMessage.error('获取角色列表失败')
  } finally {
    loading.value = false
  }
}

// 搜索
const handleSearch = () => {
  pagination.currentPage = 1
  fetchRoleList()
}

// 重置搜索条件
const handleReset = () => {
  searchForm.roleName = ''
  pagination.currentPage = 1
  fetchRoleList()
}

// 处理表格多选
const handleSelectionChange = (val: Role[]) => {
  multipleSelection.value = val
}

// 分页大小改变
const handleSizeChange = (size: number) => {
  pagination.pageSize = size
  pagination.currentPage = 1
  fetchRoleList()
}

// 当前页改变
const handleCurrentChange = (page: number) => {
  pagination.currentPage = page
  fetchRoleList()
}

// 新增角色
const handleAdd = () => {
  dialogTitle.value = '新增角色'
  roleForm.value = {
    id: undefined,
    roleName: '',
    roleCode: '',
    description: '',
    dataScope: 2,
    status: 1
  }
  dialogVisible.value = true
}

// 编辑角色
const handleEdit = (row: Role) => {
  dialogTitle.value = '编辑角色'
  roleForm.value = { ...row }
  dialogVisible.value = true
}

// 删除角色
const handleDelete = async (row: Role) => {
  try {
    await ElMessageBox.confirm(`确认删除角色 "${row.roleName}" 吗？`, '警告', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    const response = await deleteRole(row.id!)
    if (response.data.code === 200) {
      ElMessage.success(response.data.msg || '删除成功')
      fetchRoleList()
    } else {
      ElMessage.error(response.data.msg || '删除失败')
    }
  } catch (error) {
    console.error('删除角色失败:', error)
  }
}

// 批量删除
const handleBatchDelete = async () => {
  if (!multipleSelection.value.length) {
    ElMessage.warning('请至少选择一个角色')
    return
  }

  try {
    const ids = multipleSelection.value.map(item => item.id!)
    await ElMessageBox.confirm(`确认删除选中的 ${multipleSelection.value.length} 个角色吗？`, '警告', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    const response = await batchDeleteRoles(ids)
    if (response.data.code === 200) {
      ElMessage.success(response.data.msg || '批量删除成功')
      fetchRoleList()
    } else {
      ElMessage.error(response.data.msg || '批量删除失败')
    }
  } catch (error) {
    console.error('批量删除失败:', error)
  }
}

// 修改角色状态
const handleChangeStatus = async (row: Role) => {
  try {
    const newStatus = row.status === 1 ? 0 : 1
    const statusText = newStatus === 1 ? '启用' : '禁用'
    
    await ElMessageBox.confirm(`确认${statusText}角色 "${row.roleName}" 吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    const response = await updateRoleStatus(row.id!)
    if (response.data.code === 200) {
      ElMessage.success(response.data.msg || `${statusText}成功`)
      // 更新本地数据状态
      row.status = newStatus
    } else {
      ElMessage.error(response.data.msg || `${statusText}失败`)
      // 如果操作失败，恢复原状态
      row.status = 1 - newStatus
    }
  } catch (error) {
    console.error(`${row.status === 1 ? '禁用' : '启用'}角色失败:`, error)
  }
}

// 提交表单
const handleSubmit = async () => {
  try {
    await roleFormRef.value.validate()
    
    let response
    if (roleForm.value.id) {
      // 更新角色
      response = await updateRole(roleForm.value)
    } else {
      // 创建角色
      response = await createRole(roleForm.value)
    }
    
    if (response.data.code === 200) {
      ElMessage.success(response.data.msg || (roleForm.value.id ? '更新成功' : '创建成功'))
      dialogVisible.value = false
      fetchRoleList()
    } else {
      ElMessage.error(response.data.msg || (roleForm.value.id ? '更新失败' : '创建失败'))
    }
  } catch (error) {
    console.error('提交失败:', error)
    ElMessage.error('表单验证失败')
  }
}

// 关闭对话框
const handleDialogClose = () => {
  roleFormRef.value?.clearValidate()
}

// 初始化加载数据
onMounted(() => {
  fetchRoleList()
})
</script>

<style scoped>
.role-info-container {
  padding: 20px;
  height: 90vh;
  width: 90vw;
}

.page-title-card {
  margin-bottom: 20px;
  height: 100%;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: #ffffff;
}

.card-title {
  font-size: 18px;
  font-weight: bold;
}

.search-section {
  margin-bottom: 20px;
}

.search-form .el-form-item {
  margin-right: 20px;
  margin-bottom: 0;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: center;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}
</style>