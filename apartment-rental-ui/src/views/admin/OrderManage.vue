<template>
  <div class="page-box">
    <h3>全平台订单监管</h3>

    <el-table :data="list" border stripe style="width: 100%">
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="orderNo" label="订单号" width="180" />
      <el-table-column prop="houseTitle" label="房源标题" show-overflow-tooltip />
      <el-table-column prop="landlordName" label="房东" width="100" />
      <el-table-column prop="userName" label="租客" width="100" />
      <el-table-column prop="amount" label="租金" width="100">
        <template #default="{row}">¥{{ row.amount }}</template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="100">
        <template #default="{row}">
          <el-tag :type="getStatusType(row.status)">{{ getStatusText(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="合同操作" width="120">
        <template #default="{row}">
          <el-button v-if="row.contractUrl" type="primary" link size="small" @click="viewContract(row.contractUrl)">
            查看合同
          </el-button>
          <span v-else style="color:#ccc; font-size:12px">未签署</span>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="visible" title="电子租赁合同" width="800px">
      <div v-html="content" class="contract-preview"></div>
      <template #footer>
        <el-button @click="visible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import axios from 'axios'
import { ElMessage } from 'element-plus'

const list = ref([])
const visible = ref(false)
const content = ref('')

// 获取所有订单
const fetchData = async () => {
  try {
    const res = await axios.get('/api/orders/admin/list')
    if (res.data.code === 200) {
      list.value = res.data.data
    }
  } catch (e) {
    console.error(e)
  }
}

// 查看合同
const viewContract = (html) => {
  if (!html) return ElMessage.warning('暂无合同内容')
  content.value = html
  visible.value = true
}

// 状态辅助函数
const getStatusType = (status) => {
  if (status === 0) return 'warning'
  if (status === 1) return 'success'
  if (status === 2) return 'info'
  return 'danger'
}

const getStatusText = (status) => {
  const map = {
    0: '待确认',
    1: '租赁中',
    2: '已完成',
    3: '已取消'
  }
  return map[status] || '未知'
}

onMounted(fetchData)
</script>

<style scoped>
.page-box {
  background: white;
  padding: 20px;
  border-radius: 8px;
  min-height: 500px;
}
.contract-preview {
  background: #fdfbf7;
  padding: 20px;
  border: 1px solid #eee;
  max-height: 60vh;
  overflow-y: auto;
}
</style>