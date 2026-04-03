<template>
  <BaseLayout>
    <el-card style="width: 88vw;margin: 13px;height: 87vh;overflow: hidden;">
      <template #header>
        <span>部门管理</span>
      </template>
      <div class="app-container" style="height: calc(87vh - 60px); overflow-y: auto;">
        <el-form :model="queryParams" ref="queryRef" :inline="true" v-show="showSearch" label-width="68px">
          <el-form-item label="部门名称" prop="deptName">
            <el-input
                v-model="queryParams.deptName"
                placeholder="请输入部门名称"
                clearable
                @keyup.enter="handleQuery"
            />
          </el-form-item>
          <el-form-item label="部门状态" prop="status">
            <el-select v-model="queryParams.status" placeholder="部门状态" clearable style="width: 10vw">
              <el-option label="正常" value="0" />
              <el-option label="停用" value="1" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" icon="Search" @click="handleQuery">搜索</el-button>
            <el-button icon="Refresh" @click="resetQuery">重置</el-button>
          </el-form-item>
        </el-form>

        <el-row :gutter="10" class="mb8">
          <el-col :span="1.5">
            <el-button
                type="primary"
                plain
                icon="Plus"
                @click="handleAdd"
                v-hasPermi="['system:dept:add']"
            >新增</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button
                type="danger"
                plain
                icon="Delete"
                @click="handleBatchDelete"
                v-hasPermi="['system:dept:remove']"
                :disabled="multiple"
            >删除</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button
                type="info"
                plain
                icon="Sort"
                @click="toggleExpandAll"
            >展开/折叠</el-button>
          </el-col>
          <right-toolbar v-model:showSearch="showSearch" @queryTable="getList"></right-toolbar>
        </el-row>

        <el-table
            v-if="refreshTable"
            v-loading="loading"
            :data="deptList"
            row-key="deptId"
            :default-expand-all="isExpandAll"
            :tree-props="{children: 'children', hasChildren: 'hasChildren'}"
            max-height="350px"
            @selection-change="handleSelectionChange"
        >
          <el-table-column type="selection" width="55" align="center" />
          <el-table-column label="父部门id" prop="parentId" />
          <el-table-column label="部门名称" align="center" prop="deptName" />
          <el-table-column label="显示顺序" align="center" prop="orderNum" />
          <el-table-column label="部门状态" align="center" prop="status">
            <template #default="scope">
              <el-switch
                  v-model="scope.row.status"
                  :active-value="'0'"
                  :inactive-value="'1'"
                  @change="handleStatusChange(scope.row)"
              ></el-switch>
            </template>
          </el-table-column>
          <el-table-column label="创建时间" align="center" prop="createTime" width="180">
            <template #default="scope">
              <span>{{ formatDateTime(scope.row.createTime) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
            <template #default="scope">
              <el-button link type="primary" icon="Edit" @click="handleUpdate(scope.row)" v-hasPermi="['system:dept:edit']">修改</el-button>
              <el-button link type="primary" icon="Plus" @click="handleAdd(scope.row)" v-hasPermi="['system:dept:add']">新增</el-button>
              <el-button link type="primary" icon="Delete" @click="handleDelete(scope.row)" v-hasPermi="['system:dept:remove']">删除</el-button>
            </template>
          </el-table-column>
        </el-table>

        <el-pagination
            v-model:current-page="queryParams.pageNum"
            v-model:page-size="queryParams.pageSize"
            :page-sizes="[10, 20, 100, 200]"
            layout="total, sizes, prev, pager, next, jumper"
            :total="total"
            @change="handleCurrentChange"
            style="margin-top: 10px;margin-left: 50vw;"
        />
        <!-- 添加或修改部门对话框 -->
        <el-dialog :title="title" v-model="open" width="500px" append-to-body>
          <el-form ref="deptRef" :model="form" :rules="rules" label-width="120px">
            <el-form-item label="父部门" prop="parentId" v-if="form.parentId !== 0">
              <el-tree-select
                  v-model="form.parentId"
                  :data="AllDept"
                  :props="{ value: 'deptId', label: 'deptName', children: 'children' }"
                  value-key="deptId"
                  placeholder="请选择父部门id"
                  check-strictly
              />
            </el-form-item>
            <el-form-item label="部门名称" prop="deptName">
              <el-input v-model="form.deptName" placeholder="请输入部门名称" />
            </el-form-item>
            <el-form-item label="部门负责人" prop="manager" >
              <el-input v-model="form.manager" placeholder="请输入负责人名字" />
            </el-form-item>
            <el-form-item label="联系电话" prop="phone">
              <el-input v-model="form.phone" placeholder="请输入联系电话" />
            </el-form-item>
              <el-form-item label="显示顺序" prop="orderNum">
              <el-input v-model="form.orderNum" placeholder="请输入显示顺序" />
            </el-form-item>
            <el-form-item label="邮箱" prop="email">
              <el-input v-model="form.email" placeholder="请输入邮箱" />
            </el-form-item>
          </el-form>
          <template #footer>
            <div class="dialog-footer">
              <el-button type="primary" @click="submitForm">确 定</el-button>
              <el-button @click="cancel">取 消</el-button>
            </div>
          </template>
        </el-dialog>
      </div>

    </el-card>

  </BaseLayout>
</template>

<script setup name="Dept">
import { listDept, getDept, delDept, addDept, updateDept, batchDelDept, updateDeptStatus,getDeptAll } from "@/services/dept"
import BaseLayout from "@/layouts/BaseLayout.vue";
import {getCurrentInstance, nextTick, reactive, ref, toRefs} from "vue";
import {parseTime} from "element-plus/es/components/time-select/src/utils";

// 时间格式化函数
function formatDateTime(dateTimeString) {
  if (!dateTimeString) return '';
  const date = new Date(dateTimeString);
  const year = date.getFullYear();
  const month = String(date.getMonth() + 1).padStart(2, '0');
  const day = String(date.getDate()).padStart(2, '0');
  const hours = String(date.getHours()).padStart(2, '0');
  const minutes = String(date.getMinutes()).padStart(2, '0');
  const seconds = String(date.getSeconds()).padStart(2, '0');
  // return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`;
  return `${year}-${month}-${day}`;
}
import {ElMessage, ElMessageBox} from "element-plus";

const { proxy } = getCurrentInstance()

const deptList = ref([])
const open = ref(false)
const loading = ref(true)
const showSearch = ref(true)
const title = ref("")
const isExpandAll = ref(true)
const refreshTable = ref(true)
const multiple = ref(true)
const ids = ref([])
const total = ref(0)
const data = reactive({
  form: {},
  queryParams: {
    deptName: null,
    status: null,
    pageNum: null,
    pageSize: null
  },
  rules: {
    parentId: [
      { required: true, message: '请选择父部门', trigger: 'change' }
    ],
    deptName: [
      { required: true, message: '请输入部门名称', trigger: 'blur' }
    ],
    manager: [
      { required: true, message: '请输入负责人名字', trigger: 'blur' }
    ],
    phone: [
      { required: true, message: '请输入联系电话', trigger: 'blur' }
    ]
  }
})

const { queryParams, form, rules } = toRefs(data)
const handleCurrentChange = ()=>{
  getList()
}
/** 查询部门列表 */
function getList() {
    loading.value = true;
  listDept(queryParams.value).then(response => {
    console.log(response.data.data.records)
    deptList.value = response.data.data.records
    total.value = response.data.data.total
    loading.value = false
  }).catch(error => {
    loading.value = false
  })
}


// 取消按钮
function cancel() {
  open.value = false
  reset()
}

// 表单重置
function reset() {
  form.value = {
    deptId: null,
    parentId: null,
    ancestors: null,
    deptName: null,
    orderNum: null,
    manager: null,
    leader: null,
    phone: null,
    email: null,
    status: null,
    delFlag: null,
    createBy: null,
    createTime: null,
    updateBy: null,
    updateTime: null
  }
}

/** 搜索按钮操作 */
function handleQuery() {
  getList()
}

/** 重置按钮操作 */
function resetQuery() {
  queryParams.value.status = null;
  queryParams.value.deptName = null;
  handleQuery()
}

/** 新增按钮操作 */
function handleAdd() {
  reset()
  // if (row != null && row.deptId) {
  //   form.value.parentId = row.deptId
  // } else {
  //   form.value.parentId = 0
  // }
  getDeptAlls()
  open.value = true
  title.value = "添加部门"
}
const AllDept = ref()


/** 展开/折叠操作 */
function toggleExpandAll() {
  refreshTable.value = false
  isExpandAll.value = !isExpandAll.value
  nextTick(() => {
    refreshTable.value = true
  })
}

/** 修改按钮操作 */
async function handleUpdate(row) {
  reset()
  if (row != null) {
    form.value.parentId = row.parentId
  }
  getDeptAlls()
  getDept(row.deptId).then(response => {
    form.value = response.data.data
    open.value = true
    title.value = "修改部门"
  })
}

/** 提交按钮 */
function submitForm() {
  proxy.$refs["deptRef"].validate(valid => {
    if (valid) {
      if (form.value.deptId != null) {
        updateDept(form.value).then(response => {
          console.log(response.data)
         if (response.data.code === 200) {
          ElMessage.success("修改成功")
         }else{
          ElMessage.error("修改失败")
         }
          open.value = false
          getList()
        })
      } else {
        addDept(form.value).then(response => {
           console.log(response.data)
        if (response.data.code === 200) {
          ElMessage.success("修改成功")
         }else{
          ElMessage.error("修改失败")
         }
          open.value = false
          getList()
        })
      }
    }
  })
}

/** 删除按钮操作 */
function handleDelete(row) {
  ElMessageBox.confirm('是否确认删除部门编号为"' + row.deptId + '"的数据项？', '警告', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(function() {
    return delDept(row.deptId)
  }).then(() => {
    getList()
    ElMessage.success("删除成功")
  }).catch(() => {})
}

/** 多选框选中数据 */
function handleSelectionChange(selection) {
  ids.value = selection.map(item => item.deptId)
  multiple.value = !selection.length
}

/** 批量删除按钮操作 */
function handleBatchDelete() {
  const deptIds = ids.value
  if (!deptIds || deptIds.length === 0) {
    ElMessage.error("请至少选择一条记录")
    return
  }
  ElMessageBox.confirm('是否确认删除选中的' + deptIds.length + '条数据？', '警告', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(function() {
    return batchDelDept(deptIds)
  }).then(() => {
    getList()
    ElMessage.success("批量删除成功")
  }).catch(() => {})
}

/** 切换部门状态 */
function handleStatusChange(row) {
  updateDeptStatus(row.deptId).then(response => {
    if (response.code === 200){
      ElMessage.success("状态修改成功")
      row.status = row.status === '0' ? '1' : '0'
    }

  }).catch(error => {
    // 如果请求失败，回滚状态
    row.status = row.status === '0' ? '1' : '0'
    ElMessage.error("状态修改失败")
  })
}


function getDeptAlls(){
  getDeptAll().then(res=>{
    if (res.data.code===200){
      AllDept.value = res.data.data
    }
  }).catch(error=>{
  })
}

getList()
</script>
<style>

</style>