<template>
  <div class="library-select-container">
    <header class="header">
      <div class="header-left">
        <button class="back-btn" @click="goBack">&larr;</button>
        <h2>选择词库</h2>
      </div>
      <div class="header-right">
        <el-button type="primary" @click="showImportDialog = true">
          导入词库
        </el-button>
      </div>
    </header>
    
    <main class="library-content">
      <div class="current-library" v-if="currentLibrary">
        <el-card class="current-card" shadow="hover">
          <div class="library-info">
            <h3>当前词库</h3>
            <div class="library-name">{{ currentLibrary.libraryName }}</div>
            <div class="library-stats">
              <span>{{ currentLibrary.totalWords }} 个单词</span>
              <span>已学习: {{ currentLibrary.currentLearnedCount }} 个</span>
            </div>
          </div>
        </el-card>
      </div>
      
      <div class="section-title">
        <h3>可用词库</h3>
        <p>选择一个词库开始学习</p>
      </div>
      
      <div class="library-list">
        <el-card 
                    v-for="library in libraries" 
                    :key="library.libraryId"
                    class="library-card"
                    shadow="hover"
                  >
                    <div class="library-card-content">
                      <div class="library-header">
                        <h4>{{ library.libraryName }}</h4>
                        <span v-if="library.isPublic === 1" class="public-tag">官方</span>
                        <span v-else class="private-tag">私有</span>
                      </div>
                      <div class="library-details">
                        <div class="word-count">
                          <span class="label">单词数量</span>
                          <span class="value">{{ library.totalWords }}</span>
                        </div>
                        <div class="popularity">
                          <span class="label">热门程度</span>
                          <div class="popularity-stars">
                            <el-rate 
                              v-model="library.starRating" 
                              disabled 
                              :max="5"
                              size="small"
                            />
                          </div>
                        </div>
                        <div v-if="library.description" class="description">
                          {{ library.description }}
                        </div>
                      </div>
                      <div class="library-actions">
                        <el-button type="primary" size="small" @click.stop="selectLibrary(library)">选择词库</el-button>
                        <el-button type="info" size="small" @click.stop="viewLibraryDetail(library.libraryId)">查看详情</el-button>
                      </div>
                    </div>
                  </el-card>
      </div>
      
      <div class="empty-state" v-if="libraries.length === 0">
        <p>暂无可用词库</p>
      </div>
    </main>

    <!-- 导入词库对话框 -->
    <el-dialog
      title="导入词库"
      v-model="showImportDialog"
      width="90%"
      max-width="500px"
      :before-close="handleDialogClose"
    >
      <el-form :model="importForm" :rules="importRules" ref="importFormRef" label-width="80px">
        <el-form-item label="词库名称" prop="libraryName">
          <el-input v-model="importForm.libraryName" placeholder="请输入词库名称" />
        </el-form-item>
        <el-form-item label="词库描述" prop="description">
          <el-input
            v-model="importForm.description"
            type="textarea"
            :rows="3"
            placeholder="请输入词库描述（可选）"
          />
        </el-form-item>
        <el-form-item label="是否公开" prop="isPublic">
          <el-radio-group v-model="importForm.isPublic">
          <el-radio :value="1">公开</el-radio>
          <el-radio :value="0">私有</el-radio>
        </el-radio-group>
        </el-form-item>
        <el-form-item label="单词文件" prop="file">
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
          <el-button type="primary" @click="handleImport">导入</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script>
export default {
  name: 'LibrarySelectView',
  data() {
    return {
      libraries: [],
      currentLibrary: null,
      // 导入词库相关数据
      showImportDialog: false,
      importForm: {
        libraryName: '',
        description: '',
        isPublic: 1
      },
      importRules: {
        libraryName: [
          { required: true, message: '请输入词库名称', trigger: 'blur' },
          { min: 1, max: 100, message: '词库名称长度应在 1 到 100 个字符之间', trigger: 'blur' }
        ]
      },
      fileList: [],
      parsedWords: []
    }
  },
  mounted() {
    this.loadLibraries()
    this.loadCurrentLibrary()
  },
  methods: {
    goBack() {
      this.$router.push('/home')
    },
    // 现有方法保持不变
    async loadLibraries() {
      try {
        // 使用完整API路径，适配后端控制器的@RequestMapping配置
        const response = await this.$axios.get('/category/list')
        this.libraries = response.data.data.map(library => ({
          ...library,
          popularity: library.popularity || 50,
          starRating: Math.floor((library.popularity || 50) / 20)
        }))
        const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}');
        const userId = userInfo.userId;
        if (userId && userId !== 'default_user' && localStorage.getItem(`currentLibraryId_${userId}`)) {
          this.loadCurrentLibrary()
        }
      } catch (error) {
        console.error('加载词库失败:', error)
        this.$message.error('加载词库失败，请稍后重试')
      }
    },
    async loadCurrentLibrary() {
      try {
        const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}');
        const userId = userInfo.userId;
        
        if (!userId || userId === 'default_user') {
          return;
        }
        
        const userLibraryKey = `currentLibraryId_${userId}`;
        const currentLibraryId = localStorage.getItem(userLibraryKey);
        if (currentLibraryId) {
          const library = this.libraries.find(l => l.libraryId === parseInt(currentLibraryId));
          if (library) {
            try {
              // 使用正确的API路径，userId从token中获取
              const learnedCountResponse = await this.$axios.get(`/library/learned-count/${currentLibraryId}`)
              const learnedCount = learnedCountResponse.data.data || 0;
              this.currentLibrary = {
                libraryId: library.libraryId,
                libraryName: library.libraryName,
                totalWords: library.totalWords,
                currentLearnedCount: learnedCount
              }
            } catch (countError) {
              this.currentLibrary = {
                libraryId: library.libraryId,
                libraryName: library.libraryName,
                totalWords: library.totalWords,
                currentLearnedCount: 0
              }
            }
          }
        }
      } catch (error) {
        console.error('加载当前词库失败:', error)
      }
    },
    async selectLibrary(library) {
      try {
        const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}');
        const userId = userInfo.userId;
        
        // 检查用户是否已登录
        if (!userId || userId === 'default_user') {
          this.$message.warning('请先登录后再选择词库');
          this.$router.push('/login');
          return;
        }
        
        const libraryIdStr = String(library.libraryId);
        localStorage.setItem(`currentLibraryId_${userId}`, libraryIdStr);
        localStorage.setItem(`currentLibraryName_${userId}`, library.libraryName);
        console.log('词库已选择并保存:', { libraryId: library.libraryId, libraryName: library.libraryName });
        
        try {
          // 同时更新current_category_id和current_total_words
          // 使用正确的API路径：/user/update-category（不带/api前缀）
          const response = await this.$axios.put(`/user/update-category`, {
            userId: userId,
            categoryId: library.libraryId,
            totalWords: library.totalWords // 添加totalWords参数更新current_total_words
          });
          
          // 检查响应状态，确保更新成功
          if (response.data && (response.data.code === 0 || response.data.success)) {
            console.log('数据库中的current_category_id和current_total_words已成功更新');
          } else {
            console.warn('更新操作未返回成功标识:', response.data);
          }
        } catch (dbError) {
          console.error('更新数据库字段失败:', dbError);
          this.$message.warning('更新用户词库记录失败，但本地选择已保存');
        }
        
        this.$message.success(`已选择 ${library.libraryName}`)
        
        try {

          const learnedCountResponse = await this.$axios.get(`/library/learned-count/${library.libraryId}`)
          const learnedCount = learnedCountResponse.data.data || 0;
          this.currentLibrary = {
            libraryId: library.libraryId,
            libraryName: library.libraryName,
            totalWords: library.totalWords,
            currentLearnedCount: learnedCount
          }
        } catch (countError) {
          console.error('获取已学习单词数量失败:', countError);
          this.currentLibrary = {
            libraryId: library.libraryId,
            libraryName: library.libraryName,
            totalWords: library.totalWords,
            currentLearnedCount: 0
          }
        }
        
        // 异步更新热门程度，不影响主流程
        this.incrementPopularity(library.libraryId).catch(err => {
          console.error('更新热门程度失败:', err);
        });
      } catch (error) {
        console.error('选择词库失败:', error);
        this.$message.error('选择词库失败，请稍后重试');
      }
    },
    async incrementPopularity(libraryId) {
      try {
        await this.$axios.post(`/library/increment-popularity/${libraryId}`);
        console.log('词库热门程度更新成功:', libraryId);
      } catch (error) {
        console.error('更新热门程度失败:', error);
        throw error; // 重新抛出错误以便调用者可以捕获
      }
    },
    
    viewLibraryDetail(libraryId) {
      this.$router.push(`/libraries/${libraryId}`)
    },
    
    // 导入词库相关方法
    handleFileExceed(files, fileList) {
      this.$message.warning('只能上传一个文件')
    },
    handleFileChange(file, fileList) {
      if (file) {
        this.parseTxtFile(file.raw)
      }
    },
    parseTxtFile(file) {
      const reader = new FileReader()
      reader.onload = (e) => {
        const content = e.target.result
        // 按换行符分割，过滤空行和重复单词
        const words = content
          .split(/[\r\n]+/)
          .map(word => word.trim())
          .filter(word => word.length > 0)
          .filter((word, index, self) => self.indexOf(word) === index)
        
        this.parsedWords = words
      }
      reader.readAsText(file, 'utf-8')
    },
    handleDialogClose() {
      this.resetImportForm()
      this.showImportDialog = false
    },
    resetImportForm() {
      this.$refs.importFormRef?.resetFields()
      this.fileList = []
      this.parsedWords = []
      this.importForm = {
        libraryName: '',
        description: '',
        isPublic: 1
      }
    },
    handleImport() {
      this.$refs.importFormRef.validate(async (valid) => {
        if (valid) {
          if (this.parsedWords.length === 0) {
            this.$message.error('请上传有效的单词文件')
            return
          }
          
          try {
            const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}');
            const userId = userInfo.userId;
            
            if (!userId || userId === 'default_user') {
              this.$message.warning('请先登录后再导入词库');
              this.$router.push('/login');
              return;
            }
            
            const loading = this.$loading({
              lock: true,
              text: '正在导入词库，请稍候...',
              spinner: 'el-icon-loading',
              background: 'rgba(0, 0, 0, 0.7)'
            });
            
            // 发送导入词库请求到后端
            const response = await this.$axios.post('/library/import', {
              creatorId: userId,
              libraryName: this.importForm.libraryName,
              description: this.importForm.description || '',
              isPublic: this.importForm.isPublic,
              words: this.parsedWords.join('\n') // 转换为换行分隔的字符串
            });
            
            loading.close();
            
            // 处理导入结果
            if (response.data && response.data.success) {
              this.$message.success('词库导入成功！');
              
              // 如果有无法识别的单词，显示给用户
              if (response.data.data && response.data.data.length > 0) {
                const unrecognizedCount = response.data.data.length;
                const unrecognizedWordsText = response.data.data.slice(0, 10).join(', ');
                const moreText = response.data.data.length > 10 
                  ? `... 等共${unrecognizedCount}个单词` 
                  : '';
                  
                this.$alert(
                  `有${unrecognizedCount}个单词无法识别：\n${unrecognizedWordsText}${moreText}`,
                  '词库导入结果',
                  {
                    confirmButtonText: '确定',
                    dangerouslyUseHTMLString: false
                  }
                );
              }
              
              // 刷新词库列表
              this.loadLibraries();
              // 关闭对话框
              this.handleDialogClose();
            } else {
              this.$message.error(response.data?.message || '词库导入失败，请稍后重试');
            }
          } catch (error) {
            console.error('导入词库失败:', error);
            this.$message.error('导入失败，服务器错误');
          }
        }
      })
    }
  }
}
</script>

<style scoped>
.library-select-container {
  min-height: 100vh;
  background-color: #f5f5f5;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 24px;
  background-color: white;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.header-right {
  display: flex;
  gap: 10px;
}

.back-btn {
  background: none;
  border: none;
  font-size: 24px;
  cursor: pointer;
  color: #666;
  padding: 8px;
  border-radius: 4px;
  transition: background-color 0.3s;
}

.back-btn:hover {
  background-color: #f0f0f0;
}

.header-left h2 {
  color: #333;
  margin: 0;
}

.library-content {
  padding: 30px;
  max-width: 1200px;
  margin: 0 auto;
}

.current-library {
  margin-bottom: 30px;
}

.current-card {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

.library-info h3 {
  margin-bottom: 10px;
  opacity: 0.9;
  font-size: 16px;
}

.library-name {
  font-size: 24px;
  font-weight: bold;
  margin-bottom: 10px;
}

.library-stats {
  display: flex;
  gap: 20px;
  font-size: 14px;
  opacity: 0.8;
}

.section-title {
  margin-bottom: 20px;
}

.section-title h3 {
  color: #333;
  margin-bottom: 5px;
}

.section-title p {
  color: #666;
  font-size: 14px;
}

.library-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(350px, 1fr));
  gap: 20px;
}

.library-card {
  cursor: default;
  transition: transform 0.3s;
}

.library-actions {
  display: flex;
  justify-content: space-between;
  margin-top: 15px;
}

.library-actions .el-button {
  margin: 0 5px;
}

.library-card:hover {
  transform: translateY(-5px);
}

.library-card-content {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.library-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.library-header h4 {
  margin: 0;
  color: #333;
}

.public-tag {
  background-color: #e6f7ff;
  color: #1890ff;
  padding: 2px 8px;
  border-radius: 12px;
  font-size: 12px;
}

.private-tag {
  background-color: #fff2e8;
  color: #fa8c16;
  padding: 2px 8px;
  border-radius: 12px;
  font-size: 12px;
}

.library-details {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.word-count,
.popularity {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.label {
  color: #666;
  font-size: 14px;
}

.value {
  font-weight: bold;
  color: #333;
}

.popularity-stars {
  display: flex;
  align-items: center;
}

.description {
  color: #666;
  font-size: 14px;
  line-height: 1.4;
  margin-top: 5px;
}

.select-action {
  display: flex;
  justify-content: flex-end;
  margin-top: 15px;
}

.empty-state {
  text-align: center;
  padding: 60px 20px;
  color: #999;
}

/* 导入词库相关样式 */
.word-preview {
  margin-top: 15px;
  padding: 10px;
  background-color: #f5f5f5;
  border-radius: 4px;
}

.preview-title {
  margin: 0 0 10px 0;
  color: #67c23a;
  font-size: 14px;
}

.word-list {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.word-item {
  display: inline-block;
  padding: 2px 8px;
  background-color: #e6f7ff;
  color: #1890ff;
  border-radius: 12px;
  font-size: 12px;
}

.more-words {
  margin: 5px 0 0 0;
  color: #909399;
  font-size: 12px;
}

@media (max-width: 768px) {
  .library-content {
    padding: 20px;
  }
  
  .library-list {
    grid-template-columns: 1fr;
  }
  
  .current-card {
    text-align: center;
  }
  
  .library-stats {
    justify-content: center;
    flex-direction: column;
    gap: 5px;
  }
  
  .header {
    flex-direction: column;
    gap: 10px;
    align-items: flex-start;
  }
  
  .header-right {
    width: 100%;
    justify-content: flex-end;
  }
  
  /* 导入词库对话框移动端样式 */
  :deep(.el-dialog__body) {
    padding: 20px;
  }
  
  :deep(.el-form) {
    width: 100%;
  }
  
  :deep(.el-form-item__label) {
    font-size: 14px;
    padding-right: 10px;
  }
  
  :deep(.el-input),
  :deep(.el-textarea) {
    width: 100%;
  }
  
  :deep(.el-dialog__footer) {
    padding: 10px 20px 20px;
    text-align: center;
  }
  
  :deep(.dialog-footer) {
    width: 100%;
    display: flex;
    justify-content: center;
    gap: 15px;
  }
  
  :deep(.dialog-footer .el-button) {
    flex: 1;
    max-width: 120px;
  }
}
</style>