<template>
  <div class="create-portfolio-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>新建成长档案</span>
          <el-button-group>
            <el-button @click="goBack">返回列表</el-button>
            <el-button type="primary" @click="handleSave">保存草稿</el-button>
            <el-button type="success" @click="handleSubmit">提交审核</el-button>
          </el-button-group>
        </div>
      </template>
      
      <el-steps :active="currentStep" align-center style="margin-bottom: 40px">
        <el-step title="基本信息" />
        <el-step title="添加材料" />
        <el-step title="确认提交" />
      </el-steps>
      
      <div v-show="currentStep === 0">
        <el-form
          ref="basicFormRef"
          :model="basicForm"
          :rules="basicRules"
          label-width="100px"
          style="max-width: 800px; margin: 0 auto"
        >
          <el-form-item label="档案标题" prop="title">
            <el-input
              v-model="basicForm.title"
              placeholder="请输入档案标题"
              maxlength="200"
              show-word-limit
            />
          </el-form-item>
          
          <el-form-item label="档案描述" prop="description">
            <el-input
              v-model="basicForm.description"
              type="textarea"
              placeholder="请输入档案描述"
              :rows="4"
              maxlength="1000"
              show-word-limit
            />
          </el-form-item>
          
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="分类" prop="category">
                <el-select v-model="basicForm.category" placeholder="请选择分类" style="width: 100%">
                  <el-option label="学业" :value="1" />
                  <el-option label="德育" :value="2" />
                  <el-option label="艺术" :value="3" />
                  <el-option label="体育" :value="4" />
                  <el-option label="社会实践" :value="5" />
                  <el-option label="其他" :value="6" />
                </el-select>
              </el-form-item>
            </el-col>
          </el-row>
          
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="学年" prop="academicYear">
                <el-select v-model="basicForm.academicYear" placeholder="请选择学年" style="width: 100%">
                  <el-option label="2024-2025学年" value="2024-2025" />
                  <el-option label="2023-2024学年" value="2023-2024" />
                  <el-option label="2022-2023学年" value="2022-2023" />
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="学期" prop="semester">
                <el-radio-group v-model="basicForm.semester">
                  <el-radio :value="1">上学期</el-radio>
                  <el-radio :value="2">下学期</el-radio>
                </el-radio-group>
              </el-form-item>
            </el-col>
          </el-row>
          
          <el-form-item style="margin-top: 40px">
            <el-button type="primary" @click="nextStep">下一步</el-button>
          </el-form-item>
        </el-form>
      </div>
      
      <div v-show="currentStep === 1">
        <div class="material-section">
          <div class="section-header">
            <span>成长材料</span>
            <el-button type="primary" @click="showMaterialDialog = true">
              <el-icon><Plus /></el-icon>
              添加材料
            </el-button>
          </div>
          
          <el-table :data="materialList" v-if="materialList.length > 0" style="margin-top: 20px">
            <el-table-column prop="materialName" label="材料名称" />
            <el-table-column prop="materialType" label="类型" width="120">
              <template #default="scope">
                <el-tag size="small">{{ scope.row.materialType || '文档' }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="description" label="描述" show-overflow-tooltip />
            <el-table-column label="操作" width="150">
              <template #default="scope">
                <el-button type="primary" link size="small" @click="editMaterial(scope.row)">编辑</el-button>
                <el-button type="danger" link size="small" @click="removeMaterial(scope.$index)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
          
          <el-empty v-else description="暂无材料，请添加成长材料" />
          
          <div style="margin-top: 40px; text-align: center">
            <el-button @click="prevStep">上一步</el-button>
            <el-button type="primary" @click="nextStep">下一步</el-button>
          </div>
        </div>
      </div>
      
      <div v-show="currentStep === 2">
        <el-descriptions title="档案信息确认" :column="2" border>
          <el-descriptions-item label="标题">{{ basicForm.title }}</el-descriptions-item>
          <el-descriptions-item label="分类">{{ getCategoryName(basicForm.category) }}</el-descriptions-item>
          <el-descriptions-item label="学年">{{ basicForm.academicYear }}</el-descriptions-item>
          <el-descriptions-item label="学期">{{ basicForm.semester === 1 ? '上学期' : '下学期' }}</el-descriptions-item>
          <el-descriptions-item label="描述" :span="2">{{ basicForm.description || '暂无' }}</el-descriptions-item>
          <el-descriptions-item label="材料数量">{{ materialList.length }} 份</el-descriptions-item>
        </el-descriptions>
        
        <div style="margin-top: 40px; text-align: center">
          <el-button @click="prevStep">上一步</el-button>
          <el-button type="primary" @click="handleSubmit">确认提交</el-button>
        </div>
      </div>
    </el-card>
    
    <el-dialog
      v-model="showMaterialDialog"
      title="添加材料"
      width="600px"
      :close-on-click-modal="false"
    >
      <el-form
        ref="materialFormRef"
        :model="materialForm"
        :rules="materialRules"
        label-width="80px"
      >
        <el-form-item label="材料名称" prop="materialName">
          <el-input v-model="materialForm.materialName" placeholder="请输入材料名称" />
        </el-form-item>
        
        <el-form-item label="材料类型" prop="materialType">
          <el-select v-model="materialForm.materialType" placeholder="请选择类型" style="width: 100%">
            <el-option label="文档" value="document" />
            <el-option label="图片" value="image" />
            <el-option label="视频" value="video" />
            <el-option label="证书" value="certificate" />
            <el-option label="其他" value="other" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="文件上传">
          <el-upload
            class="upload-demo"
            drag
            multiple
            :limit="3"
            :on-exceed="handleExceed"
            :auto-upload="false"
          >
            <el-icon class="el-icon--upload"><UploadFilled /></el-icon>
            <div class="el-upload__text">
              将文件拖到此处，或<em>点击上传</em>
            </div>
            <template #tip>
              <div class="el-upload__tip">只能上传jpg/png/pdf文件，且不超过50MB</div>
            </template>
          </el-upload>
        </el-form-item>
        
        <el-form-item label="文本内容">
          <el-input
            v-model="materialForm.textContent"
            type="textarea"
            placeholder="请输入文本内容（用于NLP分析）"
            :rows="4"
          />
          <div style="margin-top: 8px; font-size: 12px; color: #909399">
            <el-icon><InfoFilled /></el-icon>
            文本内容将用于自动分类和关键词提取
          </div>
        </el-form-item>
        
        <el-form-item label="描述">
          <el-input
            v-model="materialForm.description"
            type="textarea"
            placeholder="请输入材料描述"
            :rows="2"
          />
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="showMaterialDialog = false">取消</el-button>
        <el-button type="primary" @click="saveMaterial">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'

const router = useRouter()

const currentStep = ref(0)
const basicFormRef = ref(null)
const materialFormRef = ref(null)
const showMaterialDialog = ref(false)
const editingIndex = ref(-1)

const basicForm = reactive({
  title: '',
  description: '',
  category: null,
  academicYear: '',
  semester: 1
})

const basicRules = {
  title: [{ required: true, message: '请输入档案标题', trigger: 'blur' }],
  category: [{ required: true, message: '请选择分类', trigger: 'change' }],
  academicYear: [{ required: true, message: '请选择学年', trigger: 'change' }]
}

const materialList = ref([])

const materialForm = reactive({
  materialName: '',
  materialType: '',
  textContent: '',
  description: ''
})

const materialRules = {
  materialName: [{ required: true, message: '请输入材料名称', trigger: 'blur' }]
}

const categories = {
  1: '学业',
  2: '德育',
  3: '艺术',
  4: '体育',
  5: '社会实践',
  6: '其他'
}

function getCategoryName(category) {
  return categories[category] || '其他'
}

function goBack() {
  router.push('/portfolio')
}

function nextStep() {
  if (currentStep.value === 0) {
    basicFormRef.value?.validate((valid) => {
      if (valid) {
        currentStep.value++
      }
    })
  } else if (currentStep.value === 1) {
    currentStep.value++
  }
}

function prevStep() {
  if (currentStep.value > 0) {
    currentStep.value--
  }
}

function editMaterial(row) {
  const index = materialList.value.indexOf(row)
  editingIndex.value = index
  materialForm.materialName = row.materialName
  materialForm.materialType = row.materialType
  materialForm.textContent = row.textContent || ''
  materialForm.description = row.description || ''
  showMaterialDialog.value = true
}

function removeMaterial(index) {
  materialList.value.splice(index, 1)
  ElMessage.success('删除成功')
}

function saveMaterial() {
  materialFormRef.value?.validate((valid) => {
    if (valid) {
      const material = { ...materialForm }
      
      if (editingIndex.value >= 0) {
        materialList.value[editingIndex.value] = material
        ElMessage.success('更新成功')
      } else {
        materialList.value.push(material)
        ElMessage.success('添加成功')
      }
      
      resetMaterialForm()
      showMaterialDialog.value = false
    }
  })
}

function resetMaterialForm() {
  materialForm.materialName = ''
  materialForm.materialType = ''
  materialForm.textContent = ''
  materialForm.description = ''
  editingIndex.value = -1
}

function handleExceed(files, fileList) {
  ElMessage.warning(`最多只能上传3个文件`)
}

async function handleSave() {
  ElMessage.success('保存草稿成功')
}

async function handleSubmit() {
  try {
    ElMessage.success('提交成功，等待审核')
    router.push('/portfolio')
  } catch (e) {
    ElMessage.error('提交失败')
  }
}
</script>

<style lang="scss" scoped>
.create-portfolio-container {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  .material-section {
    .section-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      font-size: 16px;
      font-weight: 600;
    }
  }

  .upload-demo {
    width: 100%;
    
    :deep(.el-upload-dragger) {
      width: 100%;
    }
  }
}
</style>
