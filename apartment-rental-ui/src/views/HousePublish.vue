<template>
  <div class="publish-container">
    <div class="form-card soft-shadow">
      <h2 class="form-title">{{ isEdit ? '编辑房源' : '发布新房源' }}</h2>

      <el-form :model="form" label-width="110px" size="large">

        <el-form-item label="房源标题" required>
          <el-input v-model="form.title" placeholder="例如：整租南向大一居，近地铁..." />
        </el-form-item>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="每月租金" required>
              <el-input v-model="form.rentPrice" type="number" placeholder="单位：元">
                <template #append>元/月</template>
              </el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="户型结构" required>
              <el-input v-model="form.houseType" placeholder="例如：1室1厅1卫" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="详细地址" required>
          <el-input v-model="form.address" placeholder="小区名 + 楼栋号" />
        </el-form-item>

        <el-form-item label="房产资质" required>
          <el-upload
              class="avatar-uploader"
              action="/api/file/upload"
              :show-file-list="false"
              :on-success="handleCertSuccess"
              :before-upload="beforeUpload"
              name="file"
          >
            <img v-if="form.certificateImage" :src="getImageUrl(form.certificateImage)" class="avatar" />
            <el-icon v-else class="avatar-uploader-icon"><Plus /></el-icon>
          </el-upload>
          <div class="tip-text">请点击+号上传房产证或经营许可，管理员审核通过后才会上架。</div>
        </el-form-item>

        <el-form-item label="封面图片" required>
          <el-upload
              class="avatar-uploader"
              action="/api/file/upload"
              :show-file-list="false"
              :on-success="handleCoverSuccess"
              :before-upload="beforeUpload"
              name="file"
          >
            <img v-if="form.coverImage" :src="getImageUrl(form.coverImage)" class="avatar" />
            <el-icon v-else class="avatar-uploader-icon"><Plus /></el-icon>
          </el-upload>
          <div class="tip-text">展示在列表页的首图</div>
        </el-form-item>

        <el-form-item label="更多详情图">
          <el-upload
              v-model:file-list="fileList"
              action="/api/file/upload"
              list-type="picture-card"
              :on-success="handleGallerySuccess"
              :on-remove="handleRemove"
              name="file"
          >
            <el-icon><Plus /></el-icon>
          </el-upload>
          <div class="tip-text">上传房间内饰图，展示给租客看</div>
        </el-form-item>

        <el-form-item label="房源标签">
          <el-input v-model="form.tags" placeholder="例如：近地铁,精装修,随时看房 (用逗号分隔)" />
        </el-form-item>

        <el-form-item label="详细描述">
          <el-input v-model="form.description" type="textarea" rows="5" placeholder="介绍一下房子的亮点、周边环境等..." />
        </el-form-item>

        <el-form-item>
          <el-button type="primary" class="submit-btn" @click="submitForm">{{ isEdit ? '保存修改' : '立即发布' }}</el-button>
          <el-button @click="$router.back()">取消</el-button>
        </el-form-item>

      </el-form>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import axios from 'axios'
import { ElMessage } from 'element-plus'

const router = useRouter()
const route = useRoute()
const isEdit = ref(false)
const user = ref({})

// 照片墙的文件列表
const fileList = ref([])

const form = reactive({
  id: null,
  landlordId: null,
  title: '',
  rentPrice: '',
  houseType: '',
  address: '',
  coverImage: '',
  certificateImage: '',
  imageUrls: '',
  tags: '',
  description: ''
})

// 辅助函数：处理图片路径
// 如果是 /images/ 开头的相对路径，加上后端基础地址；如果是 http 开头的，直接用
const getImageUrl = (url) => {
  if (!url) return ''
  if (url.startsWith('http')) return url
  return 'http://localhost:8081' + url
}

onMounted(() => {
  const userStr = localStorage.getItem('user')
  if (userStr) {
    user.value = JSON.parse(userStr)
    form.landlordId = user.value.id
  } else {
    ElMessage.warning('请先登录')
    router.push('/login')
  }

  if (route.query.id) {
    isEdit.value = true
    loadHouse(route.query.id)
  }
})

const loadHouse = async (id) => {
  const res = await axios.get(`/api/house/detail/${id}`)
  if (res.data.code === 200) {
    const data = res.data.data
    Object.keys(form).forEach(key => form[key] = data[key])

    // 还原照片墙列表
    if (form.imageUrls) {
      fileList.value = form.imageUrls.split(',').map((url, index) => ({
        name: 'img' + index,
        url: getImageUrl(url), // 回显时也要处理路径
        response: { code: 200, data: url } // 保存原始相对路径
      }))
    }
  }
}

// === 上传回调 ===

const handleCertSuccess = (res) => {
  if (res.code === 200) {
    form.certificateImage = res.data // 保存相对路径 /images/xxx.jpg
    ElMessage.success('上传成功')
  } else {
    ElMessage.error('上传失败')
  }
}

const handleCoverSuccess = (res) => {
  if (res.code === 200) {
    form.coverImage = res.data
    ElMessage.success('上传成功')
  }
}

const handleGallerySuccess = (res, file, fileListRes) => {
  if (res.code === 200) {
    // 将后端返回的 url 赋值给 file.url 以便预览，但我们最终要存的是 res.data
    file.url = getImageUrl(res.data)
    updateImageUrls(fileListRes)
  }
}

const handleRemove = (uploadFile, uploadFiles) => {
  updateImageUrls(uploadFiles)
}

const updateImageUrls = (files) => {
  const urls = files.map(f => {
    // 如果是刚上传的，路径在 response.data
    if (f.response && f.response.code === 200) {
      return f.response.data
    }
    // 如果是回显的，路径可能处理过，我们需要还原或保留
    // 简单起见，如果 response 不存在，说明是回显图，尝试从 url 获取
    // 但回显图的 url 已经是完整路径了，这里简单处理，尽量存相对路径
    let url = f.url
    if (url.includes('localhost:8081')) {
      url = url.replace('http://localhost:8081', '')
    }
    return url
  })
  form.imageUrls = urls.join(',')
}

const beforeUpload = (rawFile) => {
  if (rawFile.type !== 'image/jpeg' && rawFile.type !== 'image/png') {
    ElMessage.error('图片必须是 JPG 或 PNG 格式!')
    return false
  } else if (rawFile.size / 1024 / 1024 > 10) {
    ElMessage.error('图片大小不能超过 10MB!')
    return false
  }
  return true
}

const submitForm = async () => {
  // 确保多图字段是最新的
  if(fileList.value.length > 0 && !form.imageUrls) {
    updateImageUrls(fileList.value)
  }

  if (!form.title || !form.rentPrice || !form.coverImage || !form.certificateImage) {
    ElMessage.warning('请填写必填项（包括房产资质和封面）')
    return
  }

  const res = await axios.post('/api/house/save', form)
  if (res.data.code === 200) {
    ElMessage.success(isEdit.value ? '修改成功，等待审核' : '发布成功，等待审核')
    router.push('/profile')
  } else {
    ElMessage.error(res.data.message || '操作失败')
  }
}
</script>

<style scoped>
.publish-container { max-width: 800px; margin: 40px auto; padding: 0 20px; }
.form-card { background: white; padding: 40px; border-radius: 16px; }
.form-title { text-align: center; color: #4a5c3a; margin-bottom: 30px; font-size: 24px; }
.submit-btn { width: 150px; background-color: #9caf88; border-color: #9caf88; font-weight: bold; }
.submit-btn:hover { background-color: #8a9e75; border-color: #8a9e75; }
.tip-text { font-size: 12px; color: #e6a23c; margin-top: 5px; line-height: 1.5; }
.soft-shadow { box-shadow: 0 10px 30px rgba(0,0,0,0.03); border: 1px solid rgba(0,0,0,0.02); }

/* 覆盖 Element Upload 样式 */
.avatar-uploader .el-upload {
  border: 1px dashed #d9d9d9;
  border-radius: 6px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  transition: var(--el-transition-duration-fast);
}
.avatar-uploader .el-upload:hover {
  border-color: #9caf88;
}
.avatar-uploader-icon {
  font-size: 28px;
  color: #8c939d;
  width: 178px;
  height: 178px;
  text-align: center;
  display: flex;
  align-items: center;
  justify-content: center;
}
.avatar {
  width: 178px;
  height: 178px;
  display: block;
  object-fit: cover;
}
</style>