<template>
  <AdminLayout>
      <div class="admin-libraries-view">
        <div class="page-header">
            <h2 class="page-title">词库管理</h2>
        </div>

        <!-- 添加词库按钮 -->
        <div class="card-header-actions" style="margin-bottom: 20px;">
          <el-button type="primary" @click="showAddDialog = true">
            <el-icon><Document /></el-icon>
            添加词库
          </el-button>
        </div>

        <!-- 搜索和筛选区域 -->
        <el-card class="search-filter-card">
          <div class="search-filter-content">
            <div class="search-row">
              <el-input
                v-model="searchForm.keyword"
                placeholder="请输入词库名称或描述"
                prefix-icon="el-icon-search"
                style="width: 300px; margin-right: 15px;"
              >
              </el-input>
              <el-select
                v-model="searchForm.status"
                placeholder="选择状态"
                clearable
                style="width: 120px; margin-right: 15px;"
              >
                <el-option label="公开" value="1"></el-option>
                <el-option label="私有" value="0"></el-option>
              </el-select>
              <el-button type="primary" @click="handleSearch">搜索</el-button>
              <el-button @click="resetForm">重置</el-button>
            </div>
          </div>
        </el-card>

        <!-- 词库列表 -->
        <el-card class="data-card">
          <div class="card-header-actions">
            <el-button type="danger" plain @click="batchDelete" :disabled="selectedLibraryIds.length === 0">
              批量删除
            </el-button>
          </div>
          <el-table
            v-loading="loading"
            :data="libraryList"
            @selection-change="handleSelectionChange"
            border
            style="width: 100%"
          >
            <el-table-column type="selection" width="55"></el-table-column>
            <el-table-column prop="libraryId" label="词库ID" width="80" sortable></el-table-column>
            <el-table-column prop="libraryName" label="词库名称" min-width="150">
              <template #default="scope">
                <div class="library-info">
                  <div class="library-icon">
                    <el-icon size="20"><Collection /></el-icon>
                  </div>
                  <span class="library-name" @click="showLibraryDetail(scope.row)">{{ scope.row.libraryName }}</span>
                </div>
              </template>
            </el-table-column>
            <el-table-column prop="description" label="描述" min-width="200"></el-table-column>
            <el-table-column prop="totalWords" label="单词数量" width="100" sortable></el-table-column>
            <el-table-column prop="isPublic" label="状态" width="100">
              <template #default="scope">
                <el-switch
                  v-model.lazy="scope.row.isPublic"
                  :active-value="1"
                  :inactive-value="0"
                  @change="handleStatusChange(scope.row)"
                >
                </el-switch>
              </template>
            </el-table-column>
            <el-table-column prop="popularity" label="热度" width="80" sortable></el-table-column>
            <el-table-column prop="creatorId" label="创建者ID" width="100"></el-table-column>
            <el-table-column prop="createTime" label="创建时间" width="160" sortable></el-table-column>
            <el-table-column label="操作" width="100" fixed="right">
              <template #default="scope">
                <el-button type="danger" link @click="deleteLibrary(scope.row)">
                  删除
                </el-button>
              </template>
            </el-table-column>
          </el-table>

          <!-- 分页 -->
          <div class="pagination-container">
            <el-pagination
              v-model:current-page="pagination.currentPage"
              v-model:page-size="pagination.pageSize"
              :page-sizes="[10, 20, 50, 100]"
              layout="total, sizes, prev, pager, next, jumper"
              :total="pagination.total"
              @size-change="handleSizeChange"
              @current-change="handleCurrentChange"
            />
          </div>
        </el-card>
      </div>
        <!-- 添加词库对话框 -->
        <el-dialog
          v-model="showAddDialog"
          title="添加词库"
          width="600px"
          center
        >
          <el-form
            ref="addFormRef"
            :model="addForm"
            :rules="addRules"
            label-position="top"
          >
            <el-form-item label="词库名称" prop="libraryName">
              <el-input
                v-model="addForm.libraryName"
                placeholder="请输入词库名称"
                maxlength="100"
                show-word-limit
              ></el-input>
            </el-form-item>

            <el-form-item label="描述" prop="description">
              <el-input
                v-model="addForm.description"
                placeholder="请输入词库描述（可选）"
                type="textarea"
                :rows="3"
                maxlength="500"
                show-word-limit
              ></el-input>
            </el-form-item>

            <el-form-item label="词库状态">
              <el-radio-group v-model="addForm.isPublic">
                <el-radio :value="1">公开</el-radio>
                <el-radio :value="0">私有</el-radio>
              </el-radio-group>
            </el-form-item>

            <el-form-item label="单词文件">
              <el-upload
                v-model:file-list="fileList"
                accept=".txt"
                :auto-upload="false"
                :limit="1"
                :on-exceed="handleFileExceed"
                :on-change="handleFileChange"
              >
                <el-button type="primary">点击上传txt文件</el-button>
                <template #tip>
                  <div class="el-upload__tip">
                    请上传txt格式文件，每行一个单词
                  </div>
                </template>
              </el-upload>
              <div v-if="parsedWords.length > 0" class="word-preview">
                <p class="preview-title">解析到 {{ parsedWords.length }} 个单词</p>
                <div class="word-list" v-if="parsedWords.length <= 10">
                  <span v-for="(word, index) in parsedWords" :key="index" class="word-item">
                    {{ word }}
                  </span>
                </div>
                <p v-else class="more-words">... 还有更多单词</p>
              </div>
            </el-form-item>
          </el-form>

          <template #footer>
            <span class="dialog-footer">
              <el-button @click="handleDialogClose">取消</el-button>
              <el-button type="primary" @click="handleAddLibrary">确定</el-button>
            </span>
          </template>
        </el-dialog>
        
        <!-- 词库详情对话框 -->
        <el-dialog
          v-model="showDetailDialog"
          :title="`词库详情 - ${currentLibrary?.libraryName}`"
          width="90%"
          height="90vh"
          center
        >
          <!-- 详情标签页 -->
          <el-tabs v-model="activeTab" type="card">
            <!-- 词汇列表 -->
            <el-tab-pane label="词汇列表" name="words">
              <div class="detail-content">
                <el-table
                  v-loading="wordsLoading"
                  :data="libraryWords.list"
                  border
                  style="width: 100%"
                >
                  <el-table-column prop="wordId" label="单词ID" width="80" sortable></el-table-column>
                  <el-table-column prop="word" label="单词" min-width="100"></el-table-column>
                  <el-table-column prop="phonetic" label="音标" min-width="120"></el-table-column>
                  <el-table-column prop="translation" label="释义" min-width="200"></el-table-column>
                  <el-table-column prop="example" label="例句" min-width="200"></el-table-column>
                  <el-table-column prop="level" label="难度" width="80"></el-table-column>
                </el-table>
                
                <!-- 分页 -->
                <div class="pagination-container">
                  <el-pagination
                    v-model:current-page="wordsPagination.currentPage"
                    v-model:page-size="wordsPagination.pageSize"
                    :page-sizes="[10, 20, 50, 100]"
                    layout="total, sizes, prev, pager, next, jumper"
                    :total="libraryWords.total"
                    @size-change="handleWordsSizeChange"
                    @current-change="handleWordsCurrentChange"
                  />
                </div>
              </div>
            </el-tab-pane>
            
            <!-- 评论管理 -->
            <el-tab-pane label="评论管理" name="comments">
              <div class="detail-content">
                <el-table
                  v-loading="commentsLoading"
                  :data="comments.list"
                  border
                  style="width: 100%"
                >
                  <el-table-column prop="id" label="评论ID" width="80"></el-table-column>
                  <el-table-column prop="userId" label="用户ID" width="120"></el-table-column>
                  <el-table-column prop="content" label="评论内容" min-width="300"></el-table-column>
                  <el-table-column prop="createTime" label="创建时间" width="160"></el-table-column>
                  <el-table-column prop="likeCount" label="点赞数" width="80"></el-table-column>
                  <el-table-column label="操作" width="100" fixed="right">
                    <template #default="scope">
                      <el-button type="danger" link @click="deleteComment(scope.row)">
                        删除
                      </el-button>
                    </template>
                  </el-table-column>
                </el-table>
                
                <!-- 分页 -->
                <div class="pagination-container">
                  <el-pagination
                    v-model:current-page="commentsPagination.currentPage"
                    v-model:page-size="commentsPagination.pageSize"
                    :page-sizes="[10, 20, 50, 100]"
                    layout="total, sizes, prev, pager, next, jumper"
                    :total="comments.total"
                    @size-change="handleCommentsSizeChange"
                    @current-change="handleCommentsCurrentChange"
                  />
                </div>
              </div>
            </el-tab-pane>
            
            <!-- 笔记管理 -->
            <el-tab-pane label="笔记管理" name="notes">
              <div class="detail-content">
                <el-table
                  v-loading="notesLoading"
                  :data="notes.list"
                  border
                  style="width: 100%"
                >
                  <el-table-column prop="noteId" label="笔记ID" width="80"></el-table-column>
                  <el-table-column prop="userId" label="用户ID" width="120"></el-table-column>
                  <el-table-column prop="title" label="标题" min-width="200"></el-table-column>
                  <el-table-column prop="content" label="内容" min-width="300"></el-table-column>
                  <el-table-column prop="createTime" label="创建时间" width="160"></el-table-column>
                  <el-table-column prop="likeCount" label="点赞数" width="80"></el-table-column>
                  <el-table-column label="操作" width="120" fixed="right">
                    <template #default="scope">
                      <el-button type="primary" link @click="editNote(scope.row)" style="margin-right: 10px">
                        编辑
                      </el-button>
                      <el-button type="danger" link @click="deleteNote(scope.row)">
                        删除
                      </el-button>
                    </template>
                  </el-table-column>
                </el-table>
                
                <!-- 分页 -->
                <div class="pagination-container">
                  <el-pagination
                    v-model:current-page="notesPagination.currentPage"
                    v-model:page-size="notesPagination.pageSize"
                    :page-sizes="[10, 20, 50, 100]"
                    layout="total, sizes, prev, pager, next, jumper"
                    :total="notes.total"
                    @size-change="handleNotesSizeChange"
                    @current-change="handleNotesCurrentChange"
                  />
                </div>
              </div>
            </el-tab-pane>
          </el-tabs>
        </el-dialog>
  </AdminLayout>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage, ElMessageBox, ElLoading } from 'element-plus'
import {
  Collection,
  Document
} from '@element-plus/icons-vue'
import AdminLayout from '@/components/AdminLayout.vue'
import service from '@/axios.config.js'

// 路由和状态
const router = useRouter()
const route = useRoute()
const loading = ref(false)
const adminInfo = ref(null)

// 搜索表单
const searchForm = reactive({
  keyword: '',
  status: ''
})

// 分页参数
const pagination = reactive({
  currentPage: 1,
  pageSize: 10,
  total: 0
})

// 选中的词库ID
const selectedLibraryIds = ref([])

// 词库列表
const libraryList = ref([])

// 添加词库相关数据
const showAddDialog = ref(false)
const addForm = reactive({
  libraryName: '',
  description: '',
  isPublic: 1
})
const addRules = reactive({
  libraryName: [
    { required: true, message: '请输入词库名称', trigger: 'blur' },
    { min: 1, max: 100, message: '词库名称长度应在 1 到 100 个字符之间', trigger: 'blur' }
  ]
})
const fileList = ref([])
const parsedWords = ref([])
const addFormRef = ref(null)

// 词库详情相关数据
const showDetailDialog = ref(false)
const currentLibrary = ref(null)
const activeTab = ref('words')

// 词汇列表数据
const wordsLoading = ref(false)
const libraryWords = ref({
  list: [],
  total: 0
})
const wordsPagination = reactive({
  currentPage: 1,
  pageSize: 20
})

// 评论列表数据
const commentsLoading = ref(false)
const comments = ref({
  list: [],
  total: 0
})
const commentsPagination = reactive({
  currentPage: 1,
  pageSize: 20
})

// 笔记列表数据
const notesLoading = ref(false)
const notes = ref({
  list: [],
  total: 0
})
const notesPagination = reactive({
  currentPage: 1,
  pageSize: 20
})

// 初始化
onMounted(() => {
  const storedAdminInfo = localStorage.getItem('adminInfo')
  if (storedAdminInfo) {
    adminInfo.value = JSON.parse(storedAdminInfo)
    loadLibrariesData()
  } else {
    // 如果没有管理员信息，跳转到登录页
    router.push('/admin/login')
  }
})

// 加载词库数据
const loadLibrariesData = () => {
  loading.value = true
  
  // 调用后端API获取所有词库
      service.get('/library/admin/list')
    .then(response => {
      if (response.data.code === 0) {
        let filteredData = response.data.data
        
        // 本地搜索和筛选
        if (searchForm.keyword) {
          const keyword = searchForm.keyword.toLowerCase()
          filteredData = filteredData.filter(item => 
            item.libraryName.toLowerCase().includes(keyword) || 
            (item.description && item.description.toLowerCase().includes(keyword))
          )
        }
        
        if (searchForm.status !== '') {
          filteredData = filteredData.filter(item => item.isPublic === parseInt(searchForm.status))
        }
        
        pagination.total = filteredData.length
        
        // 分页
        const start = (pagination.currentPage - 1) * pagination.pageSize
        const end = start + pagination.pageSize
        libraryList.value = filteredData.slice(start, end)
      } else {
        ElMessage.error('获取词库列表失败：' + response.data.message)
      }
    })
    .catch(error => {
      console.error('获取词库列表失败：', error)
      ElMessage.error('获取词库列表失败，请检查网络连接')
    })
    .finally(() => {
      loading.value = false
    })
}

// 搜索
const handleSearch = () => {
  pagination.currentPage = 1
  loadLibrariesData()
}

// 重置表单
const resetForm = () => {
  searchForm.keyword = ''
  searchForm.status = ''
  pagination.currentPage = 1
  loadLibrariesData()
}

// 处理表格选择变化
const handleSelectionChange = (selection) => {
  selectedLibraryIds.value = selection.map(item => item.libraryId)
}

// 批量删除
const batchDelete = () => {
  if (selectedLibraryIds.value.length === 0) {
    ElMessage.warning('请选择要删除的词库')
    return
  }
  
  ElMessageBox.confirm(
    `确定要删除选中的 ${selectedLibraryIds.value.length} 个词库吗？`,
    '确认删除',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  )
    .then(() => {
      // 批量删除，这里简单处理，实际可以优化为批量请求
      const deletePromises = selectedLibraryIds.value.map(libraryId => {
        return service.delete(`/library/admin/delete/${libraryId}`)
      })
      
      Promise.all(deletePromises)
        .then(() => {
          ElMessage.success('批量删除成功')
          selectedLibraryIds.value = []
          loadLibrariesData()
        })
        .catch(error => {
          console.error('批量删除失败：', error)
          ElMessage.error('批量删除失败，请重试')
        })
    })
    .catch(() => {
      // 取消删除
    })
}

// 删除单个词库
const deleteLibrary = (row) => {
  ElMessageBox.confirm(
    `确定要删除词库「${row.libraryName}」吗？`,
    '确认删除',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  )
    .then(() => {
      service.delete(`/library/admin/delete/${row.libraryId}`)
        .then(response => {
          if (response.data.code === 0) {
            ElMessage.success('词库删除成功')
            loadLibrariesData()
          } else {
            ElMessage.error('词库删除失败：' + response.data.message)
          }
        })
        .catch(error => {
          console.error('词库删除失败：', error)
          ElMessage.error('词库删除失败，请重试')
        })
    })
    .catch(() => {
      // 取消删除
    })
}

// 处理状态变化
const handleStatusChange = (row) => {
  // 获取当前要设置的状态值（注意：row.isPublic已经被el-switch更新为新值）
  const newStatus = row.isPublic
  
  service.put(`/library/admin/set-status/${row.libraryId}`, null, {
    params: { isPublic: newStatus }
  })
    .then(response => {
      if (response.data.code === 0) {
        ElMessage.success(`词库 ${row.libraryName} ${newStatus === 1 ? '已设为公开' : '已设为私有'}`)
      } else {
        ElMessage.error('状态切换失败：' + response.data.message)
        // 恢复原状态
        row.isPublic = newStatus === 1 ? 0 : 1
      }
    })
    .catch(error => {
      console.error('状态切换失败：', error)
      ElMessage.error('状态切换失败，请重试')
      // 恢复原状态
      row.isPublic = newStatus === 1 ? 0 : 1
    })
}

// 添加词库相关方法
// 处理文件超出限制
const handleFileExceed = (files, fileList) => {
  ElMessage.warning('只能上传一个文件')
}

// 处理文件选择变化
const handleFileChange = (file, fileList) => {
  if (file) {
    parseTxtFile(file.raw)
  }
}

// 解析txt文件
const parseTxtFile = (file) => {
  const reader = new FileReader()
  reader.onload = (e) => {
    const content = e.target.result
    // 按换行符分割，过滤空行和重复单词
    const words = content
      .split(/[\r\n]+/)
      .map(word => word.trim())
      .filter(word => word.length > 0)
      .filter((word, index, self) => self.indexOf(word) === index)
    
    parsedWords.value = words
  }
  reader.readAsText(file, 'utf-8')
}

// 关闭对话框
const handleDialogClose = () => {
  resetAddForm()
  showAddDialog.value = false
}

// 重置添加词库表单
const resetAddForm = () => {
  if (addFormRef.value) {
    addFormRef.value.resetFields()
  }
  fileList.value = []
  parsedWords.value = []
  addForm.libraryName = ''
  addForm.description = ''
  addForm.isPublic = 1
}

// 处理添加词库
const handleAddLibrary = () => {
  addFormRef.value.validate((valid) => {
    if (valid) {
      if (parsedWords.value.length === 0) {
        ElMessage.error('请上传有效的单词文件')
        return
      }
      
      try {
        // 管理员添加词库时，使用当前登录管理员的ID
        const userId = adminInfo.value.admin_id
        
        const loading = ElLoading.service({
          lock: true,
          text: '正在添加词库，请稍候...',
          spinner: 'el-icon-loading',
          background: 'rgba(0, 0, 0, 0.7)'
        })
        
        // 发送添加词库请求到后端
        service.post('/library/import', {
          creatorId: userId,
          libraryName: addForm.libraryName,
          description: addForm.description || '',
          isPublic: addForm.isPublic,
          words: parsedWords.value.join('\n') // 转换为换行分隔的字符串
        })
          .then(response => {
            loading.close()
            
            // 处理添加结果
            if (response.data.code === 0) {
              ElMessage.success('词库添加成功！')
              
              // 如果有无法识别的单词，显示给用户
              if (response.data.data && response.data.data.length > 0) {
                const unrecognizedCount = response.data.data.length
                const unrecognizedWordsText = response.data.data.slice(0, 10).join(', ')
                const moreText = response.data.data.length > 10 
                  ? `... 等共${unrecognizedCount}个单词` 
                  : ''
                  
                ElMessageBox.alert(
                  `有${unrecognizedCount}个单词无法识别：\n${unrecognizedWordsText}${moreText}`,
                  '词库添加结果',
                  {
                    confirmButtonText: '确定',
                    dangerouslyUseHTMLString: false
                  }
                )
              }
              
              // 刷新词库列表
              loadLibrariesData()
              // 关闭对话框
              handleDialogClose()
            } else {
              ElMessage.error(response.data?.message || '词库添加失败，请稍后重试')
            }
          })
          .catch(error => {
            loading.close()
            console.error('添加词库失败:', error)
            ElMessage.error('添加失败，服务器错误')
          })
      } catch (error) {
        console.error('添加词库失败:', error)
        ElMessage.error('添加失败，发生错误')
      }
    }
  })
}

// 分页相关方法
const handleSizeChange = (size) => {
  pagination.pageSize = size
  loadLibrariesData()
}

const handleCurrentChange = (current) => {
  pagination.currentPage = current
  loadLibrariesData()
}

// 词库详情相关方法
// 显示词库详情对话框
const showLibraryDetail = (library) => {
  currentLibrary.value = library
  showDetailDialog.value = true
  activeTab.value = 'words'
  
  // 重置分页参数
  wordsPagination.currentPage = 1
  commentsPagination.currentPage = 1
  notesPagination.currentPage = 1
  
  // 加载词汇列表
  loadLibraryWords(library.libraryId)
  // 加载评论列表
  loadComments(library.libraryId)
  // 加载笔记列表
  loadNotes(library.libraryId)
}

// 加载词库单词列表
const loadLibraryWords = (libraryId) => {
  wordsLoading.value = true
  service.get(`/library/words/${libraryId}`, {
    params: {
      pageNum: wordsPagination.currentPage,
      pageSize: wordsPagination.pageSize
    }
  })
  .then(response => {
    if (response.data.code === 0) {
      libraryWords.value = response.data.data
    } else {
      ElMessage.error('获取词汇列表失败：' + response.data.message)
      libraryWords.value = { list: [], total: 0 }
    }
  })
  .catch(error => {
    console.error('获取词汇列表失败：', error)
    ElMessage.error('获取词汇列表失败，请重试')
    libraryWords.value = { list: [], total: 0 }
  })
  .finally(() => {
    wordsLoading.value = false
  })
}

// 加载评论列表
const loadComments = (libraryId) => {
  commentsLoading.value = true
  service.get(`/comment/list/${libraryId}`, {
    params: {
      pageNum: commentsPagination.currentPage,
      pageSize: commentsPagination.pageSize
    }
  })
  .then(response => {
    if (response.data.code === 0) {
      comments.value = response.data.data
    } else {
      ElMessage.error('获取评论列表失败：' + response.data.message)
      comments.value = { list: [], total: 0 }
    }
  })
  .catch(error => {
    console.error('获取评论列表失败：', error)
    ElMessage.error('获取评论列表失败，请重试')
    comments.value = { list: [], total: 0 }
  })
  .finally(() => {
    commentsLoading.value = false
  })
}

// 加载笔记列表
const loadNotes = (libraryId) => {
  notesLoading.value = true
  service.get(`/note/list/${libraryId}`, {
    params: {
      pageNum: notesPagination.currentPage,
      pageSize: notesPagination.pageSize
    }
  })
  .then(response => {
    if (response.data.code === 0) {
      notes.value = response.data.data
    } else {
      ElMessage.error('获取笔记列表失败：' + response.data.message)
      notes.value = { list: [], total: 0 }
    }
  })
  .catch(error => {
    console.error('获取笔记列表失败：', error)
    ElMessage.error('获取笔记列表失败，请重试')
    notes.value = { list: [], total: 0 }
  })
  .finally(() => {
    notesLoading.value = false
  })
}

// 词汇列表分页相关方法
const handleWordsSizeChange = (size) => {
  wordsPagination.pageSize = size
  loadLibraryWords(currentLibrary.value.libraryId)
}

const handleWordsCurrentChange = (current) => {
  wordsPagination.currentPage = current
  loadLibraryWords(currentLibrary.value.libraryId)
}

// 评论列表分页相关方法
const handleCommentsSizeChange = (size) => {
  commentsPagination.pageSize = size
  loadComments(currentLibrary.value.libraryId)
}

const handleCommentsCurrentChange = (current) => {
  commentsPagination.currentPage = current
  loadComments(currentLibrary.value.libraryId)
}

// 笔记列表分页相关方法
const handleNotesSizeChange = (size) => {
  notesPagination.pageSize = size
  loadNotes(currentLibrary.value.libraryId)
}

const handleNotesCurrentChange = (current) => {
  notesPagination.currentPage = current
  loadNotes(currentLibrary.value.libraryId)
}

// 管理评论方法
const deleteComment = (comment) => {
  console.log('adminInfo:', adminInfo.value)
  console.log('comment:', comment)
  
  ElMessageBox.confirm(
    `确定要删除评论「${comment.content}」吗？`,
    '确认删除',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  )
  .then(() => {
    // 检查adminInfo是否有值
    if (!adminInfo.value || !adminInfo.value.admin_id) {
      ElMessage.error('管理员信息获取失败，请重新登录')
      return
    }
    
    service.delete(`/comment/delete/${comment.id}`, {
      params: { userId: adminInfo.value.admin_id } // 使用当前登录管理员的ID
    })
    .then(response => {
      if (response.data.code === 0) {
        ElMessage.success('评论删除成功')
        loadComments(currentLibrary.value.libraryId)
      } else {
        ElMessage.error('评论删除失败：' + response.data.message)
      }
    })
    .catch(error => {
      console.error('评论删除失败：', error)
      ElMessage.error('评论删除失败，请重试')
    })
  })
  .catch(() => {
    // 取消删除
  })
}

// 管理笔记方法
const editNote = (note) => {
  // 这里可以实现编辑笔记的功能，打开编辑对话框
  ElMessage.info('编辑笔记功能待实现')
}

const deleteNote = (note) => {
  console.log('adminInfo:', adminInfo.value)
  console.log('note:', note)
  
  ElMessageBox.confirm(
    `确定要删除笔记「${note.title}」吗？`,
    '确认删除',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  )
  .then(() => {
    // 检查adminInfo是否有值
    if (!adminInfo.value || !adminInfo.value.admin_id) {
      ElMessage.error('管理员信息获取失败，请重新登录')
      return
    }
    
    service.delete(`/note/delete/${note.noteId}`, {
      params: { userId: adminInfo.value.admin_id } // 使用当前登录管理员的ID
    })
    .then(response => {
      if (response.data.code === 0) {
        ElMessage.success('笔记删除成功')
        loadNotes(currentLibrary.value.libraryId)
      } else {
        ElMessage.error('笔记删除失败：' + response.data.message)
      }
    })
    .catch(error => {
      console.error('笔记删除失败：', error)
      ElMessage.error('笔记删除失败，请重试')
    })
  })
  .catch(() => {
    // 取消删除
  })
}
</script>

<style scoped>
.admin-libraries-view {
  width: 100%;
}

.search-filter-card {
  margin-bottom: 20px;
}

.search-filter-content {
  padding: 15px;
}

.search-row {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 15px;
}

.data-card {
  margin-bottom: 20px;
}

.card-header-actions {
  display: flex;
  justify-content: flex-end;
  margin-bottom: 15px;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.page-header {
  margin-bottom: 30px;
}

.page-title {
  font-size: 24px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 10px 0;
}

.page-desc {
  font-size: 14px;
  color: #909399;
  margin: 0;
}

.library-info {
  display: flex;
  align-items: center;
}

.library-icon {
  margin-right: 8px;
  color: #409eff;
}

.library-name {
  font-weight: 500;
}

/* 添加词库相关样式 */
.word-preview {
  margin-top: 15px;
  padding: 10px;
  background-color: #f5f5f5;
  border-radius: 4px;
}

.preview-title {
  margin: 0 0 10px 0;
  color: #606266;
  font-size: 14px;
}

.word-list {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.word-item {
  background-color: #e6f7ff;
  color: #1890ff;
  padding: 2px 8px;
  border-radius: 10px;
  font-size: 12px;
}

.more-words {
  margin: 0;
  color: #909399;
  font-size: 12px;
}
</style>