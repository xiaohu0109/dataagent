<template>
  <base-layout>
    <div class="user-info-container">
      <el-card class="page-title-card" >
        <template #header>
          <div class="card-header">
            <span class="card-title">用户管理</span>
          </div>
        </template>

        <div>
          <!-- 搜索区域 -->
          <div class="search-section">
            <el-form :inline="true" :model="searchForm" class="search-form">
              <el-form-item label="用户名">
                <el-input v-model="searchForm.username" placeholder="请输入用户名" clearable @keyup.enter="handleSearch"/>
              </el-form-item>
              <el-form-item>
                <el-button type="primary" @click="handleSearch">查询</el-button>
                <el-button @click="handleReset">重置</el-button>
                <el-button type="success" @click="handleAdd">新增用户</el-button>
                <el-button type="danger" :disabled="!multipleSelection.length" @click="handleBatchDelete">
                  批量删除
                </el-button>
              </el-form-item>
            </el-form>
          </div>

          <!-- 用户列表表格 -->
          <el-table v-loading="loading" :data="userList" @selection-change="handleSelectionChange" style="width: 100%;" max-height="350px">
            <el-table-column type="selection" width="55"/>
            <el-table-column type="index" index="" width="80" label="序号"/>
            <el-table-column prop="username" label="用户名" width="150"/>
            <el-table-column prop="avatar" label="头像" width="150">
              <template #default="{ row,$index }">
                <el-image
                    style="width: 100px; height: 100px"
                    :src="row.avatar"
                    :zoom-rate="1.2"
                    :max-scale="7"
                    :min-scale="0.2"
                    show-progress
                    :preview-src-list="srcList"
                    :initial-index="$index"
                    :preview-teleported="true"
                    fit="cover"
                />
              </template>
            </el-table-column>
            <el-table-column prop="email" label="邮箱" width="200"/>
            <el-table-column prop="phone" label="手机号" width="150"/>
            <el-table-column prop="status" label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="row.status === 1 ? 'success' : 'danger'">
                  {{ row.status === 1 ? '启用' : '禁用' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="createTime" label="创建时间" width="180"/>
            <el-table-column prop="updateTime" label="更新时间" width="180"/>
            <el-table-column label="操作" width="200" fixed="right">
              <template #default="{ row }">
                <el-button size="small" @click="handleEdit(row)">编辑</el-button>
                <el-button size="small" :type="row.status === 1 ? 'warning' : 'success'" @click="handleChangeStatus(row)">
                  {{ row.status === 1 ? '禁用' : '启用' }}
                </el-button>
                <el-button size="small" type="danger" @click="handleDelete(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>

          <!-- 分页 -->
          <div class="pagination-container">
            <el-pagination v-model:current-page="pagination.currentPage"
                           v-model:page-size="pagination.pageSize"
                           :page-sizes="[10, 20, 50, 100]" :background="true"
                           layout="total, sizes, prev, pager, next, jumper"
                           :total="pagination.total" @size-change="handleSizeChange"
                           style="margin-left: 35vw"
                           @current-change="handleCurrentChange"/>
          </div>
        </div>
      </el-card>

      <!-- 用户编辑对话框 -->
      <el-dialog v-model="dialogVisible" :title="dialogTitle" width="500px" @close="handleDialogClose">
        <el-form :model="userForm" :rules="userFormRules" ref="userFormRef" label-width="100px">
          <el-form-item label="用户名" prop="username">
            <el-input v-model="userForm.username" :disabled="!!userForm.id" placeholder="请输入用户名"/>
          </el-form-item>

          <el-form-item label="手机号" prop="phone">
            <el-input v-model="userForm.phone" placeholder="请输入手机号"/>
          </el-form-item>
          <el-form-item label="密码" prop="password">
            <el-input v-model="userForm.password" type="password" show-password placeholder="请输入密码"/>
          </el-form-item>
          <el-form-item label="角色" prop="roleIds">
            <el-select v-model="userForm.roleIds" multiple placeholder="请选择用户角色" style="width: 100%">
              <el-option v-for="role in roleList" :key="role.id" :label="role.roleName" :value="role.id"/>
            </el-select>
          </el-form-item>
          <el-form-item label="关联代理" prop="agentIds">
            <el-select v-model="userForm.agentIds" multiple placeholder="请选择关联代理" style="width: 100%">
              <el-option v-for="agent in agentList" :key="agent.id" :label="agent.name" :value="agent.id"/>
            </el-select>
          </el-form-item>
          <el-form-item label="添加部门" prop="deptId">
            <el-tree-select
                v-model="userForm.deptId"
                :data="deptAll"
                :props="{ value: 'deptId', label: 'deptName', children: 'children' }"
                value-key="deptId"
                placeholder="请选择父部门id"
                check-strictly
            />
          </el-form-item>
          <el-form-item label="邮箱" prop="email">
            <el-input v-model="userForm.email" placeholder="请输入邮箱"/>
          </el-form-item>
          <el-form-item label="状态" prop="status">
            <el-radio-group v-model="userForm.status">
              <el-radio :label="1">启用</el-radio>
              <el-radio :label="0">禁用</el-radio>
            </el-radio-group>
          </el-form-item>
          <el-form-item label="头像上传" prop="avatar">
            <el-upload
                v-model:file-list="fileList"
                action="/api/upload/avatar"
                list-type="picture-card"
                :on-preview="handlePictureCardPreview"
                :on-remove="handleRemove"
                :on-success="handleAvatarSuccess"
            >
              <el-icon><Plus /></el-icon>
            </el-upload>
            <el-dialog v-model="dialogVisibles">
              <img w-full :src="dialogImageUrl" alt="Preview Image" />
            </el-dialog>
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
import {ref, reactive, onMounted} from 'vue'
import {ElMessage, ElMessageBox, UploadProps, UploadUserFile} from 'element-plus'
import {getAgents, getDeptAll} from '@/services/dept'
import {
  getUserList,
  createUser,
  updateUser,
  deleteUser,
  batchDeleteUsers,
  updateUserStatus,
  User,
  UserQueryParams,
  UserPageData, getUserRoles, getUserById
} from '@/services/Sysuser'
import {getAllRoleList, Role} from '@/services/role'
import BaseLayout from "@/layouts/BaseLayout.vue";
import * as RsaUtils from "@/utils/RsaUtils";

// 响应式数据
const loading = ref<boolean>(true)
const userList = ref<User[]>([])
const multipleSelection = ref<User[]>([])
const dialogImageUrl = ref('');
const dialogVisibles = ref(false)

const handleRemove: UploadProps['onRemove'] = (uploadFile, uploadFiles) => {
  console.log("uploadFile", uploadFiles)
}
const srcList = [
]
const handleAvatarSuccess: UploadProps['onSuccess'] = (response) => {
  // 根据实际API响应结构调整
  console.log("response", response)
  if (response && response.url) {
    userForm.value.avatar = response.url
    ElMessage.success('头像上传成功')
  }
}
const handlePictureCardPreview: UploadProps['onPreview'] = (uploadFile) => {
  dialogImageUrl.value = uploadFile.url!
  userForm.value.avatar = uploadFile.url!
  console.log(uploadFile.url)
  dialogVisibles.value = true
}
const fileList = ref<UploadUserFile[]>([

])


// 搜索表单
const searchForm = reactive<UserQueryParams>({
  pageNum: 1,
  pageSize: 10,
  username: ''
})

// 分页信息
const pagination = reactive({
  currentPage: 1,
  pageSize: 10,
  total: 0
})

// 对话框相关
const dialogVisible = ref<boolean>(false)
const dialogTitle = ref<string>('新增用户')
const userFormRef = ref()
const userForm = ref<User & { roleIds?: number[], agentIds?: number[] }>({
  id: undefined,
  username: '',
  password: '',
  email: '',
  phone: '',
  status: 1,
  roleIds: [],
  agentIds: [],
  deptId: undefined,
  avatar: ''
})

// 表单验证规则
const userFormRules = {
  username: [
    {required: true, message: '请输入用户名', trigger: 'blur'},
    {min: 3, max: 20, message: '用户名长度应在3-20之间', trigger: 'blur'}
  ],
  password: [
    {required: true, message: '请输入密码', trigger: 'blur'},
    {min: 8, max: 20, message: '密码长度应在8-20之间', trigger: 'blur'},
    {
      pattern: /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[@$!%*?&])[A-Za-z\d@$!%*?&]/,
      message: '密码必须包含大小写字母、数字和特殊字符',
      trigger: 'blur'
    }
  ],
  email: [
    {type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur'}
  ],
  phone: [
    {required: true, message: '请输入手机号', trigger: 'blur'},
    {pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号码', trigger: 'blur'}
  ],
  roleIds: [
    {required: true, message: '请选择用户角色', trigger: 'change'},
    {type: 'array', min: 1, message: '至少需要选择一个角色', trigger: 'change'}
  ],
}

// 获取用户列表
const fetchUserList = async () => {
  try {
    loading.value = true

    // 构造参数，确保username参数正确传递
    const params: UserQueryParams = {
      pageNum: pagination.currentPage,
      pageSize: pagination.pageSize,
      username: searchForm.username || undefined  // 只有当username有值时才传递
    }
    console.log('参数：', params)
    const response = await getUserList(params)
    if (response.data.code === 200) {
      const data: UserPageData = response.data.data
      userList.value = data.records
      pagination.total = data.total

      for (let i = 0; i < data.records.length; i++) {
        srcList.push(data.records[i].avatar)

      }


    } else {
      ElMessage.error(response.data.msg || '获取用户列表失败')
    }
  } catch (error) {
    console.error('获取用户列表失败:', error)
    ElMessage.error('获取用户列表失败')
  } finally {
    loading.value = false
  }
}

// 搜索
const handleSearch = () => {
  pagination.currentPage = 1
  fetchUserList()
}

// 重置搜索条件
const handleReset = () => {
  searchForm.username = ''  // 清空搜索条件
  pagination.currentPage = 1
  fetchUserList()
}

// 处理表格多选
const handleSelectionChange = (val: User[]) => {
  multipleSelection.value = val
}

// 分页大小改变
const handleSizeChange = (size: number) => {
  pagination.pageSize = size
  pagination.currentPage = 1
  fetchUserList()
}

// 当前页改变
const handleCurrentChange = (page: number) => {
  pagination.currentPage = page
  fetchUserList()
}

// 新增用户
const handleAdd = () => {

  dialogTitle.value = '新增用户'
  userForm.value = {
    id: undefined,
    username: '',
    password: '',
    email: '',
    phone: '',
    status: 1,
    roleIds: [],
    deptId: undefined,
    avatar: ''
  }
  dialogVisible.value = true
  getAgentsList()
  getUserDeptAll()
}

// 编辑用户
const handleEdit = (row: User) => {
  dialogTitle.value = '编辑用户'
  // userForm.value = {
  //   ...row,
  //   roleIds: row.id ? [] : [] // 这里需要从后端获取用户的角色信息，暂时设为空数组或稍后从后端获取
  // }
  getUserRoless(row.id);
  getAgentsList();
  getUserDeptAll();
  getUserByIds(row.id);

  dialogVisible.value = true
}
const getUserByIds = (id: number) => {
  fileList.value = []
  getUserById(id).then((response) => {
    if (response.data.code === 200) {
      userForm.value = response.data.data
      userForm.value.password = RsaUtils.decrypt(userForm.value.password)
      fileList.value.push({url: userForm.value.avatar})
    } else {
      ElMessage.error(response.data.msg || '获取用户失败')
    }
  })
}

// 删除用户
const handleDelete = async (row: User) => {
  try {
    await ElMessageBox.confirm(`确认删除用户 "${row.username}" 吗？`, '警告', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    const response = await deleteUser(row.id!)
    if (response.data.code === 200) {
      ElMessage.success(response.data.msg || '删除成功')
      fetchUserList()
    } else {
      ElMessage.error(response.data.msg || '删除失败')
    }
  } catch (error) {
    console.error('删除用户失败:', error)
  }
}

// 批量删除
const handleBatchDelete = async () => {
  if (!multipleSelection.value.length) {
    ElMessage.warning('请至少选择一个用户')
    return
  }

  try {
    const ids = multipleSelection.value.map(item => item.id!)
    await ElMessageBox.confirm(`确认删除选中的 ${multipleSelection.value.length} 个用户吗？`, '警告', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    const response = await batchDeleteUsers(ids)
    if (response.data.code === 200) {
      ElMessage.success(response.data.msg || '批量删除成功')
      fetchUserList()
    } else {
      ElMessage.error(response.data.msg || '批量删除失败')
    }
  } catch (error) {
    console.error('批量删除失败:', error)
  }
}
const roleList = ref<Role[]>([])

// 获取角色列表
const fetchRoleList = async () => {
  try {
    const response = await getAllRoleList()
    if (response.data.code === 200) {
      roleList.value = response.data.data
    } else {
      ElMessage.error(response.data.msg || '获取角色列表失败')
    }
  } catch (error) {
    console.error('获取角色列表失败:', error)
    ElMessage.error('获取角色列表失败')
  } finally {

  }
}
const deptAll = ref([])
const getUserDeptAll = () => {
  getDeptAll().then((response) => {
    if (response.data.code === 200) {
      deptAll.value = response.data.data
    } else {
      ElMessage.error(response.data.msg || '获取角色列表失败')
    }
  })
}
const agentList = ref([])
const getAgentsList = () => {
  getAgents().then((response) => {
    agentList.value = response.data
    console.log(agentList.value)
  })
}

// 修改用户状态
const handleChangeStatus = async (row: User) => {
  try {
    const newStatus = row.status === 1 ? 0 : 1
    const statusText = newStatus === 1 ? '启用' : '禁用'

    await ElMessageBox.confirm(`确认${statusText}用户 "${row.username}" 吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    const response = await updateUserStatus(row.id!, newStatus)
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
    console.error(`${row.status === 1 ? '禁用' : '启用'}用户失败:`, error)
  }
}


// 提交表单
const handleSubmit = async () => {
  try {
    await userFormRef.value.validate()

    let response
    if (userForm.value.id) {
      userForm.value.password = RsaUtils.encrypt(userForm.value.password)
      // 更新用户
      response = await updateUser(userForm.value)
    } else {
      // 创建用户
      userForm.value.password = RsaUtils.encrypt(userForm.value.password)
      response = await createUser(userForm.value)
      // 如果创建用户时需要分配角色，可在创建成功后调用分配角色的API
      if (response.data.code === 200 && userForm.value.id && userForm.value.roleIds && userForm.value.roleIds.length > 0) {
        // await assignUserRole(userForm.value.id, userForm.value.roleIds)
      }
    }
    if (response.data.code === 200) {
      ElMessage.success(response.data.msg || (userForm.value.id ? '更新成功' : '创建成功'))
      dialogVisible.value = false
      await fetchUserList()
    } else {
      ElMessage.error(response.data.msg || (userForm.value.id ? '更新失败' : '创建失败'))
    }

  } catch (error) {
    if (error.name === 'ValidationError' || error.message.includes('validate')) {
      // 明确是表单验证错误
      ElMessage.error('表单验证失败，请检查输入内容')
    }
  }
}

// 关闭对话框
const handleDialogClose = () => {
  userFormRef.value?.clearValidate()
}

/**
 * 获取用户角色
 */

const getUserRoless = async (userId: number) => {
  const response = await getUserRoles(userId)
  if (response.data.code === 200) {
    userForm.value.roleIds = response.data.data.map(item => item.id)
    console.log(userForm.value.roleIds)
  }
}

// 初始化加载数据
onMounted(() => {
  fetchUserList()
  fetchRoleList()

})
</script>

<style scoped>
.user-info-container {
  padding: 20px;
  height: 91vh;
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


.avatar-uploader .el-upload {
  border: 1px dashed var(--el-border-color);
  border-radius: 6px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  transition: var(--el-transition-duration-fast);
}

.avatar-uploader .el-upload:hover {
  border-color: var(--el-color-primary);
}

.el-icon.avatar-uploader-icon {
  font-size: 28px;
  color: #8c939d;
  width: 178px;
  height: 178px;
  text-align: center;
  border: #d9dbde 1px dashed;
}
.avatar-uploader .avatar {
  width: 178px;
  height: 178px;
  display: block;
}
/* 添加到现有的 style 标签中 */


</style>