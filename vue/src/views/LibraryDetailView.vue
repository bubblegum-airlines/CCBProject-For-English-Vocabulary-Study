<template>
  <div class="library-detail-container">
    <header class="header">
      <div class="header-left">
        <button class="back-btn" @click="goBack">&larr;</button>
        <h2>词库详情</h2>
      </div>
      <div class="header-right">
        <el-button type="primary" @click="selectAsCurrentLibrary" v-if="!isCurrentLibrary">
          设为当前词库
        </el-button>
        <el-button type="primary" plain @click="startLearning">
          开始学习
        </el-button>
      </div>
    </header>
    
    <main class="library-detail-content">
      <!-- 词库基本信息 -->
      <div class="library-info-section">
        <el-card class="library-info-card" shadow="hover">
          <div class="library-main-info">
            <h3>{{ library.libraryName }}</h3>
            <div class="library-tags">
              <el-tag size="small" v-if="library.isPublic === 1">官方</el-tag>
              <el-tag size="small" type="info" v-else>私有</el-tag>
              <el-tag size="small" v-if="isCreator">创建者</el-tag>
            </div>
            <div class="library-meta">
              <div class="meta-item">
                <span class="meta-label">单词数量</span>
                <span class="meta-value">{{ library.totalWords }}</span>
              </div>
              <div class="meta-item">
                <span class="meta-label">创建时间</span>
                <span class="meta-value">{{ formatDate(library.createTime) }}</span>
              </div>
              <div class="meta-item">
                <span class="meta-label">热门程度</span>
                <div class="popularity-stars">
                  <el-rate 
                    v-model="starRating" 
                    disabled 
                    :max="5"
                    size="small"
                  />
                </div>
              </div>
            </div>
            <div v-if="library.description" class="library-description">
              {{ library.description }}
            </div>
          </div>
        </el-card>
      </div>
      
      <!-- 交流功能选项卡 -->
      <el-tabs v-model="activeTab">
        <!-- 学习笔记 -->
        <el-tab-pane label="学习笔记" name="notes">
          <div class="note-section">
            <div class="section-header">
              <h3>学习笔记</h3>
              <el-button type="primary" @click="showAddNoteDialog = true">
                <i class="el-icon-edit"></i> 添加笔记
              </el-button>
            </div>
            
            <div v-if="notes.length === 0" class="empty-state">
              <p>暂无学习笔记</p>
            </div>
            
            <div v-else class="note-list">
              <el-card 
                v-for="note in notes" 
                :key="note.noteId"
                class="note-card"
                shadow="hover"
              >
                <div class="note-header">
                  <div class="note-author">
                    <el-avatar 
                      :src="note.avatar || ''" 
                      :alt="note.username"
                      :size="32"
                      class="author-avatar"
                    >
                      {{ note.username ? note.username.charAt(0).toUpperCase() : 'U' }}
                    </el-avatar>
                    <span class="author-name">{{ note.username }}</span>
                    <span class="note-time">{{ formatDate(note.createTime) }}</span>
                  </div>
                  <div v-if="isCreator || note.userId === currentUserId" class="note-actions">
                    <el-button type="text" @click="deleteNote(note.noteId)">
                      <i class="el-icon-delete"></i> 删除
                    </el-button>
                  </div>
                </div>
                <div class="note-content">{{ note.content }}</div>
                <div class="note-footer">
                  <div class="note-actions">
                    <div 
                      class="like-button"
                      :class="{ 'liked': note.isLiked }"
                      @click="toggleLike(note)"
                    >
                      <svg class="like-icon" viewBox="0 0 16 16" xmlns="http://www.w3.org/2000/svg">
                        <path 
                          :d="note.isLiked ? heartFilledPath : heartOutlinePath"
                          fill="currentColor"
                        />
                      </svg>
                      <span class="like-count">{{ note.likeCount }}</span>
                    </div>
                    <el-button size="small" @click="showNoteDetail(note)">
                      <i class="el-icon-chat-dot-round"></i> 详情
                    </el-button>
                  </div>
                </div>
              </el-card>
              
              <div class="pagination-container">
                <el-pagination
                  layout="prev, pager, next"
                  :total="totalNotes"
                  :page-size="pageSize"
                  :current-page="currentPage"
                  @current-change="handlePageChange"
                />
              </div>
            </div>
          </div>
        </el-tab-pane>
        
        <!-- 词库评论 -->
        <el-tab-pane label="词库评论" name="comments">
          <div class="comment-section">
            <div class="section-header">
              <h3>词库评论</h3>
            </div>
            
            <!-- 添加评论 -->
            <div class="add-comment-section">
              <el-input
                v-model="newComment"
                type="textarea"
                :rows="3"
                placeholder="写下你的想法..."
                maxlength="500"
                show-word-limit
              ></el-input>
              <el-button 
                type="primary" 
                class="submit-comment-btn"
                @click="submitComment"
                :disabled="!newComment.trim()"
              >
                发表评论
              </el-button>
            </div>
            
            <div v-if="comments.length === 0" class="empty-state">
              <p>暂无评论，来发表第一条评论吧</p>
            </div>
            
            <div v-else class="comment-list">
              <el-card 
                v-for="comment in comments" 
                :key="comment.id"
                class="comment-card"
                shadow="hover"
              >
                <div class="comment-header">
                  <div class="comment-author">
                    <span class="author-name">{{ comment.username }}</span>
                    <span class="comment-time">{{ formatDate(comment.createTime) }}</span>
                  </div>
                  <div v-if="isCreator || comment.userId === currentUserId" class="comment-actions">
                    <el-button type="text" @click="deleteComment(comment.id)">
                      <i class="el-icon-delete"></i> 删除
                    </el-button>
                  </div>
                </div>
                <div class="comment-content">{{ comment.content }}</div>
                <div class="comment-footer">
                  <div 
                    class="like-button"
                    :class="{ 'liked': comment.isLiked }"
                    @click="toggleCommentLike(comment)"
                  >
                    <svg class="like-icon" viewBox="0 0 16 16" xmlns="http://www.w3.org/2000/svg">
                      <path 
                        :d="comment.isLiked ? heartFilledPath : heartOutlinePath"
                        fill="currentColor"
                      />
                    </svg>
                    <span class="like-count">{{ comment.likeCount }}</span>
                  </div>
                </div>
              </el-card>
              
              <div class="pagination-container">
                <el-pagination
                  layout="prev, pager, next"
                  :total="totalComments"
                  :page-size="pageSize"
                  :current-page="commentCurrentPage"
                  @current-change="handleCommentPageChange"
                />
              </div>
            </div>
          </div>
        </el-tab-pane>
      </el-tabs>
    </main>
    
    <!-- 添加笔记对话框 -->
    <el-dialog
      title="添加学习笔记"
      v-model="showAddNoteDialog"
      width="600px"
      :before-close="handleAddNoteClose"
    >
      <el-form :model="noteForm" :rules="noteRules" ref="noteFormRef" label-width="80px">
        <el-form-item label="笔记内容" prop="content">
          <el-input
            v-model="noteForm.content"
            type="textarea"
            :rows="8"
            placeholder="写下你对这个词库的学习心得或建议..."
            maxlength="1000"
            show-word-limit
          ></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="handleAddNoteClose">取消</el-button>
          <el-button type="primary" @click="handleAddNote">确定</el-button>
        </span>
      </template>
    </el-dialog>
    
    <!-- 笔记详情对话框 -->
    <el-dialog
      title="笔记详情"
      v-model="showNoteDetailDialog"
      width="700px"
      :before-close="handleNoteDetailClose"
    >
      <div v-if="selectedNote" class="note-detail-content">
        <div class="note-detail-header">
          <div class="note-author">
            <span class="author-name">{{ selectedNote.username }}</span>
            <span class="note-time">{{ formatDate(selectedNote.createTime) }}</span>
          </div>
          <div class="note-stats">
            <span class="like-count">{{ selectedNote.likeCount }} 点赞</span>
          </div>
        </div>
        <div class="note-detail-body">
          {{ selectedNote.content }}
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script>
export default {
  name: 'LibraryDetailView',
  data() {
    return {
      libraryId: null,
      library: {},
      starRating: 5,
      isCurrentLibrary: false,
      currentUserId: null,
      isCreator: false,
      
      // 选项卡
      activeTab: 'notes',
      
      // 笔记相关
      notes: [],
      totalNotes: 0,
      currentPage: 1,
      pageSize: 10,
      showAddNoteDialog: false,
      showNoteDetailDialog: false,
      selectedNote: null,
      noteForm: {
        content: ''
      },
      noteRules: {
        content: [
          { required: true, message: '请输入笔记内容', trigger: 'blur' },
          { min: 10, max: 1000, message: '笔记内容长度应在 10 到 1000 个字符之间', trigger: 'blur' }
        ]
      },
      
      // 评论相关
      comments: [],
      totalComments: 0,
      commentCurrentPage: 1,
      newComment: '',
      
      // 爱心图标路径
      heartFilledPath: 'M 9.28343 2.03031 C 9.09547 2.00839 8.92133 2.09014 8.82817 2.19912 C 8.42463 2.67113 8.33213 3.36495 8.02933 3.90125 C 7.63063 4.60745 7.25883 5.03449 6.80087 5.43601 C 6.42382 5.76657 6.0422 5.98796 5.66667 6.09112 L 5.66667 13.1497 C 6.19062 13.1611 6.75197 13.1683 7.33333 13.1683 C 8.83123 13.1683 10.1019 13.1208 10.9582 13.0767 C 11.5651 13.0454 12.092 12.7451 12.3665 12.2567 C 12.7516 11.5716 13.2264 10.5669 13.5142 9.3835 C 13.7823 8.2808 13.9046 7.37433 13.9595 6.735 C 13.9849 6.43865 13.7504 6.16669 13.3867 6.16669 L 10.0651 6.16669 C 9.89843 6.16669 9.74267 6.08362 9.64983 5.94517 C 9.53607 5.77549 9.56003 5.58285 9.6312 5.40335 C 9.78397 5.01385 9.98393 4.43285 10.0628 3.90454 C 10.1406 3.38301 10.1216 2.96395 9.91713 2.57626 C 9.6974 2.15969 9.44827 2.04953 9.28343 2.03031 Z M 10.7734 5.16669 L 13.3867 5.16669 C 14.2691 5.16669 15.037 5.87527 14.9558 6.8206 C 14.897 7.50553 14.7672 8.46273 14.4858 9.6198 C 14.1703 10.9172 13.6532 12.0085 13.2382 12.7468 C 12.7729 13.5744 11.9103 14.029 11.0096 14.0754 C 10.14 14.1202 8.85177 14.1683 7.33333 14.1683 C 5.86221 14.1683 4.51776 14.1231 3.56517 14.0796 C 2.49323 14.0307 1.594 13.2345 1.47866 12.1435 C 1.4028 11.4261 1.33333 10.4978 1.33333 9.50167 C 1.33333 8.58897 1.39165 7.76123 1.4599 7.10447 C 1.57917 5.95696 2.5641 5.16669 3.67169 5.16669 L 5.16667 5.16669 C 5.37931 5.16669 5.70921 5.06319 6.14161 4.68408 C 6.51673 4.35519 6.81637 4.01567 7.15853 3.40961 C 7.5023 2.80073 7.6041 2.09201 8.06807 1.54932 C 8.37213 1.19365 8.8718 0.975533 9.39923 1.03704 C 9.94987 1.10124 10.4577 1.45779 10.8016 2.10971 C 11.1489 2.76799 11.1438 3.43566 11.0518 4.05209 C 10.9939 4.44022 10.8754 4.85236 10.7734 5.16669 Z M 4.66667 13.1222 L 4.66667 6.16669 L 3.67169 6.16669 C 3.02961 6.16669 2.51615 6.61505 2.45455 7.20783 C 2.38906 7.83793 2.33333 8.63043 2.33333 9.50167 C 2.33333 10.4534 2.39983 11.3453 2.47311 12.0383 C 2.53399 12.6141 3.00835 13.0532 3.61075 13.0807 C 3.92281 13.0949 4.27817 13.1093 4.66667 13.1222 Z',
      heartOutlinePath: 'M 9.28343 2.03031 C 9.09547 2.00839 8.92133 2.09014 8.82817 2.19912 C 8.42463 2.67113 8.33213 3.36495 8.02933 3.90125 C 7.63063 4.60745 7.25883 5.03449 6.80087 5.43601 C 6.42382 5.76657 6.0422 5.98796 5.66667 6.09112 L 5.66667 13.1497 C 6.19062 13.1611 6.75197 13.1683 7.33333 13.1683 C 8.83123 13.1683 10.1019 13.1208 10.9582 13.0767 C 11.5651 13.0454 12.092 12.7451 12.3665 12.2567 C 12.7516 11.5716 13.2264 10.5669 13.5142 9.3835 C 13.7823 8.2808 13.9046 7.37433 13.9595 6.735 C 13.9849 6.43865 13.7504 6.16669 13.3867 6.16669 L 10.0651 6.16669 C 9.89843 6.16669 9.74267 6.08362 9.64983 5.94517 C 9.53607 5.77549 9.56003 5.58285 9.6312 5.40335 C 9.78397 5.01385 9.98393 4.43285 10.0628 3.90454 C 10.1406 3.38301 10.1216 2.96395 9.91713 2.57626 C 9.6974 2.15969 9.44827 2.04953 9.28343 2.03031 Z M 10.7734 5.16669 L 13.3867 5.16669 C 14.2691 5.16669 15.037 5.87527 14.9558 6.8206 C 14.897 7.50553 14.7672 8.46273 14.4858 9.6198 C 14.1703 10.9172 13.6532 12.0085 13.2382 12.7468 C 12.7729 13.5744 11.9103 14.029 11.0096 14.0754 C 10.14 14.1202 8.85177 14.1683 7.33333 14.1683 C 5.86221 14.1683 4.51776 14.1231 3.56517 14.0796 C 2.49323 14.0307 1.594 13.2345 1.47866 12.1435 C 1.4028 11.4261 1.33333 10.4978 1.33333 9.50167 C 1.33333 8.58897 1.39165 7.76123 1.4599 7.10447 C 1.57917 5.95696 2.5641 5.16669 3.67169 5.16669 L 5.16667 5.16669 C 5.37931 5.16669 5.70921 5.06319 6.14161 4.68408 C 6.51673 4.35519 6.81637 4.01567 7.15853 3.40961 C 7.5023 2.80073 7.6041 2.09201 8.06807 1.54932 C 8.37213 1.19365 8.8718 0.975533 9.39923 1.03704 C 9.94987 1.10124 10.4577 1.45779 10.8016 2.10971 C 11.1489 2.76799 11.1438 3.43566 11.0518 4.05209 C 10.9939 4.44022 10.8754 4.85236 10.7734 5.16669 Z M 4.66667 13.1222 L 4.66667 6.16669 L 3.67169 6.16669 C 3.02961 6.16669 2.51615 6.61505 2.45455 7.20783 C 2.38906 7.83793 2.33333 8.63043 2.33333 9.50167 C 2.33333 10.4534 2.39983 11.3453 2.47311 12.0383 C 2.53399 12.6141 3.00835 13.0532 3.61075 13.0807 C 3.92281 13.0949 4.27817 13.1093 4.66667 13.1222 Z'
    }
  },
  mounted() {
    this.libraryId = this.$route.params.id
    this.currentUserId = JSON.parse(localStorage.getItem('userInfo') || '{}').userId || '1'
    this.loadLibraryDetail()
    this.checkIfCurrentLibrary()
  },
  methods: {
    goBack() {
      this.$router.push('/libraries')
    },
    
    async loadLibraryDetail() {
      try {
        // 加载词库详情
        const response = await this.$axios.get(`/library/detail/${this.libraryId}`)
        const data = response.data.data
        
        // 转换下划线命名为驼峰命名
        this.library = {
          libraryId: data.library_id || data.libraryId,
          libraryName: data.library_name || data.libraryName,
          description: data.description,
          creatorId: data.creator_id || data.creatorId,
          isPublic: data.is_public || data.isPublic,
          totalWords: data.total_words || data.totalWords,
          createTime: data.create_time || data.createTime,
          popularity: data.hot_level || data.popularity, // 修正：添加hot_level到popularity的转换
          creatorNickname: data.creator_nickname || data.creatorNickname,
          learnedUsersCount: data.learned_users_count || data.learnedUsersCount,
          noteCount: data.note_count || data.noteCount,
          commentCount: data.comment_count || data.commentCount
        }
        
        // 将popularity值(0-200)映射到1-5的星级范围，限制最大值为5
        this.starRating = Math.min(Math.floor((this.library.popularity || 50) / 20), 5)
        
        // 检查是否是创建者
        this.isCreator = this.library.creatorId === parseInt(this.currentUserId)
        
        // 加载笔记和评论
        this.loadNotes()
        this.loadComments()
      } catch (error) {
        console.error('加载词库详情失败:', error)
        this.$message.error('加载词库详情失败，请稍后重试')
      }
    },
    
    async checkIfCurrentLibrary() {
      try {
        const userLibraryKey = `currentLibraryId_${this.currentUserId}`;
        const currentLibraryId = localStorage.getItem(userLibraryKey);
        this.isCurrentLibrary = currentLibraryId === String(this.libraryId);
      } catch (error) {
        console.error('检查当前词库失败:', error)
      }
    },
    
    async selectAsCurrentLibrary() {
      try {
        localStorage.setItem(`currentLibraryId_${this.currentUserId}`, String(this.libraryId));
        localStorage.setItem(`currentLibraryName_${this.currentUserId}`, this.library.libraryName);
        try {
          await this.$axios.put(`/user/update-category`, {
            categoryId: this.libraryId
          });
          
          this.isCurrentLibrary = true;
          this.$message.success(`已将 ${this.library.libraryName} 设为当前词库`)
        } catch (error) {
          console.error('设置当前词库失败:', error)
          this.$message.error('设置当前词库失败，请稍后重试')
        }
      } catch (error) {
        console.error('本地存储词库信息失败:', error)
      }
    },
    
    startLearning() {
      this.$router.push('/learn')
    },
    
    formatDate(dateStr) {
      if (!dateStr) return ''
      const date = new Date(dateStr)
      return date.toLocaleString('zh-CN', {
        year: 'numeric',
        month: '2-digit',
        day: '2-digit',
        hour: '2-digit',
        minute: '2-digit'
      })
    },
    
    // 笔记相关方法
    // 获取用户公开信息的方法
    async getUserPublicInfo(userId) {
      try {
        console.log('获取用户ID:', userId, '的公开信息')
        const response = await this.$axios.get(`/user/${userId}/public-info`, {
          // 添加时间戳防止缓存
          params: { _t: new Date().getTime() },
          headers: { 'Cache-Control': 'no-cache, no-store, must-revalidate' }
        })
        
        console.log('用户公开信息响应:', response.data)
        if (response.data && (response.data.code === 200 || response.data.code === 0)) {
          return response.data.data;
        }
        return null;
      } catch (error) {
        console.error(`获取用户ID: ${userId} 的公开信息失败:`, error)
        return null;
      }
    },
    
    // 为笔记数组丰富用户信息
    async enrichNotesWithUserInfo(notesArray) {
      if (!Array.isArray(notesArray) || notesArray.length === 0) {
        return [];
      }
      
      // 创建用户ID到笔记索引的映射，以便批量处理
      const userIdMap = {};
      notesArray.forEach((note, index) => {
        // 为笔记添加默认的点赞状态和计数
        if (note.isLiked === undefined || note.isLiked === null) {
          note.isLiked = false;
        }
        if (note.likeCount === undefined || note.likeCount === null || isNaN(note.likeCount)) {
          note.likeCount = 0;
        }
        
        if (note.userId) {
          if (!userIdMap[note.userId]) {
            userIdMap[note.userId] = [];
          }
          userIdMap[note.userId].push(index);
        }
      });
      
      // 为每个用户ID获取公开信息
      for (const userId in userIdMap) {
        const userInfo = await this.getUserPublicInfo(userId);
        if (userInfo) {
          // 更新所有该用户ID对应的笔记
          userIdMap[userId].forEach(index => {
            notesArray[index].username = userInfo.username || notesArray[index].username;
            notesArray[index].avatar = userInfo.avatar || notesArray[index].avatar;
          });
        }
      }
      
      return notesArray;
    },
    
    async loadNotes() {
      try {
        console.log('开始加载笔记，当前页码:', this.currentPage, '，词库ID:', this.libraryId)
        // 添加时间戳防止缓存
        const timestamp = new Date().getTime();
        const response = await this.$axios.get(`/note/list/${this.libraryId}?_t=${timestamp}`, {
          params: {
            pageNum: this.currentPage,
            pageSize: this.pageSize
          },
          // 强制不使用缓存
          headers: {
            'Cache-Control': 'no-cache, no-store, must-revalidate'
          }
        })
        console.log('笔记API响应数据:', response.data)
        
        // 修复数据格式处理 - 适配后端实际返回的数据结构
        const responseData = response.data || {};
        // 适配code为0或200的情况，因为后端返回code=0表示成功
        if ((responseData.code === 200 || responseData.code === 0) && responseData.data) {
          // 检查返回数据是否符合预期结构，尝试多种可能的格式
          const data = responseData.data;
          console.log('原始data:', data, '类型:', typeof data, '是否为数组:', Array.isArray(data))
          console.log('data.records:', data.records, 'data.total:', data.total, 'data.list:', data.list)
          
          // 尝试多种数据格式，现在支持data.list结构
          let notesArray = [];
          if (Array.isArray(data)) {
            notesArray = data;
          } else if (data.records) {
            notesArray = Array.isArray(data.records) ? data.records : [];
          } else if (data.list) {
            notesArray = Array.isArray(data.list) ? data.list : [];
          } else if (data.rows) {
            notesArray = Array.isArray(data.rows) ? data.rows : [];
          }
          
          // 丰富笔记数据中的用户信息
          const enrichedNotes = await this.enrichNotesWithUserInfo(notesArray);
          
          // 强制更新数据
          console.log('准备赋值的notes数组:', enrichedNotes)
          this.notes = []; // 清空现有数组
          this.$nextTick(() => {
            this.notes = [...enrichedNotes]; // 使用展开运算符创建新数组，强制触发视图更新
            this.totalNotes = data.total || data.count || 0;
            console.log('笔记赋值完成后，notes数量:', this.notes.length, '，总数量:', this.totalNotes)
          });
        } else {
          // 如果响应格式不符合预期，确保notes为空数组
          console.warn('笔记API返回数据格式不符合预期', responseData)
          this.notes = [];
          this.totalNotes = 0;
        }
        console.log('笔记列表加载完成，最终笔记数量:', this.notes.length, '，总数量:', this.totalNotes)
      } catch (error) {
        console.error('加载笔记失败:', error)
        this.$message.error('加载笔记失败，请稍后重试')
        // 确保notes始终是数组，避免渲染错误
        this.notes = []
        this.totalNotes = 0
      }
    },
    
    handlePageChange(page) {
      this.currentPage = page
      this.loadNotes()
    },
    
    handleAddNoteClose() {
      if (this.$refs.noteFormRef) {
        this.$refs.noteFormRef.resetFields()
      }
      this.noteForm.content = ''
      this.showAddNoteDialog = false
    },
    
    async handleAddNote() {
      this.$refs.noteFormRef.validate(async (valid) => {
        if (valid) {
          try {
            // 发送添加笔记请求
            console.log('发送添加笔记请求:', {libraryId: this.libraryId})
            const result = await this.$axios.post('/note/add', {
              libraryId: this.libraryId,
              content: this.noteForm.content
            })
            console.log('添加笔记请求响应:', result.data)
            
            // 重置表单
            this.handleAddNoteClose()
            
            // 使用强制刷新的方式 - 关闭对话框后再加载数据
            console.log('开始刷新笔记列表')
            this.currentPage = 1 // 确保回到第一页
            
            // 强制组件更新的方式
            this.$forceUpdate() // 强制组件更新
            await this.$nextTick() // 等待DOM更新完成
            
            // 重新加载数据
            await this.loadNotes()
            
            // 显示成功消息
            this.$message.success('笔记添加成功')
          } catch (error) {
            console.error('添加笔记失败:', error)
            this.$message.error('添加笔记失败，请稍后重试')
          }
        }
      })
    },
    
    async deleteNote(noteId) {
      this.$confirm('确定要删除这条笔记吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(async () => {
        try {
          await this.$axios.delete(`/note/delete/${noteId}`)
          this.$message.success('笔记删除成功')
          this.loadNotes() // 刷新笔记列表
        } catch (error) {
          console.error('删除笔记失败:', error)
          this.$message.error('删除笔记失败，请稍后重试')
        }
      }).catch(() => {
        // 取消删除
      })
    },
    
    async toggleLike(note) {
      try {
        // 确保likeCount是数字类型
        if (note.likeCount === undefined || note.likeCount === null || isNaN(note.likeCount)) {
          note.likeCount = 0;
        } else {
          note.likeCount = Number(note.likeCount);
        }
        
        if (note.isLiked) {
            await this.$axios.post(`/note/unlike/${note.noteId}`)
            note.likeCount--
            note.isLiked = false
          } else {
            await this.$axios.post(`/note/like/${note.noteId}`)
            note.likeCount++
            note.isLiked = true
          }
      } catch (error) {
        console.error('点赞/取消点赞失败:', error)
        this.$message.error('操作失败，请稍后重试')
      }
    },
    
    showNoteDetail(note) {
      this.selectedNote = { ...note }
      this.showNoteDetailDialog = true
      
      // 获取笔记详情
      try {
        this.$axios.get(`/note/detail/${note.noteId}`).catch(err => {
          console.error('获取笔记详情失败:', err)
        })
      } catch (error) {
        console.error('获取笔记详情失败:', error)
      }
    },
    
    handleNoteDetailClose() {
      this.selectedNote = null
      this.showNoteDetailDialog = false
    },
    
    // 评论相关方法
    async loadComments() {
      try {
        const response = await this.$axios.get(`/comment/list/${this.libraryId}`, {
          params: {
            pageNum: this.commentCurrentPage,
            pageSize: this.pageSize
          }
        })
        const data = response.data.data
        let commentsArray = data?.list || data?.records || []
        
        // 丰富评论数据中的用户信息
        if (Array.isArray(commentsArray) && commentsArray.length > 0) {
          const enrichedComments = await this.enrichCommentsWithUserInfo(commentsArray)
          this.comments = enrichedComments
        } else {
          this.comments = []
        }
        
        this.totalComments = data?.total || 0
      } catch (error) {
        console.error('加载评论失败:', error)
        this.comments = []
        this.totalComments = 0
        this.$message.error('加载评论失败，请稍后重试')
      }
    },
    
    async enrichCommentsWithUserInfo(commentsArray) {
      if (!Array.isArray(commentsArray) || commentsArray.length === 0) {
        return [];
      }
      
      // 创建用户ID到评论索引的映射
      const userIdMap = {};
      commentsArray.forEach((comment, index) => {
        // 为评论添加默认的点赞状态和计数
        if (comment.isLiked === undefined || comment.isLiked === null) {
          comment.isLiked = false;
        }
        if (comment.likeCount === undefined || comment.likeCount === null || isNaN(comment.likeCount)) {
          comment.likeCount = 0;
        }
        
        if (comment.userId) {
          if (!userIdMap[comment.userId]) {
            userIdMap[comment.userId] = [];
          }
          userIdMap[comment.userId].push(index);
        }
      });
      
      // 为每个用户ID获取公开信息
      for (const userId in userIdMap) {
        const userInfo = await this.getUserPublicInfo(userId);
        if (userInfo) {
          // 更新所有该用户ID对应的评论
          userIdMap[userId].forEach(index => {
            commentsArray[index].username = userInfo.username || commentsArray[index].username;
            commentsArray[index].avatar = userInfo.avatar || commentsArray[index].avatar;
          });
        }
      }
      
      return commentsArray;
    },
    
    handleCommentPageChange(page) {
      this.commentCurrentPage = page
      this.loadComments()
    },
    
    async submitComment() {
      if (!this.newComment.trim()) return
      
      try {
        await this.$axios.post('/comment/add', {
          libraryId: this.libraryId,
          content: this.newComment.trim()
        })
        
        this.$message.success('评论发表成功')
        this.newComment = ''
        this.loadComments() // 刷新评论列表
      } catch (error) {
        console.error('发表评论失败:', error)
        this.$message.error('发表评论失败，请稍后重试')
      }
    },
    
    async deleteComment(commentId) {
      this.$confirm('确定要删除这条评论吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(async () => {
        try {
          await this.$axios.delete(`/comment/delete/${commentId}`)
          this.$message.success('评论删除成功')
          this.loadComments() // 刷新评论列表
        } catch (error) {
          console.error('删除评论失败:', error)
          this.$message.error('删除评论失败，请稍后重试')
        }
      }).catch(() => {
        // 取消删除
      })
    },
    
    async toggleCommentLike(comment) {
      try {
        // 确保likeCount是数字类型
        if (comment.likeCount === undefined || comment.likeCount === null || isNaN(comment.likeCount)) {
          comment.likeCount = 0;
        } else {
          comment.likeCount = Number(comment.likeCount);
        }
        
        if (comment.isLiked) {
            await this.$axios.post(`/comment/unlike/${comment.id}`)
            comment.likeCount--
            comment.isLiked = false
          } else {
            await this.$axios.post(`/comment/like/${comment.id}`)
            comment.likeCount++
            comment.isLiked = true
          }
      } catch (error) {
        console.error('点赞/取消点赞失败:', error)
        this.$message.error('操作失败，请稍后重试')
      }
    }
  }
}
</script>

<style scoped>
.library-detail-container {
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

.library-detail-content {
  padding: 30px;
  max-width: 1200px;
  margin: 0 auto;
}

.library-info-section {
  margin-bottom: 30px;
}

.library-info-card {
  background-color: #fff;
}

.library-main-info h3 {
  color: #333;
  margin-top: 0;
  margin-bottom: 10px;
  font-size: 24px;
}

.library-tags {
  margin-bottom: 15px;
}

.library-tags .el-tag {
  margin-right: 8px;
}

.library-meta {
  display: flex;
  gap: 30px;
  margin-bottom: 15px;
  flex-wrap: wrap;
}

.meta-item {
  display: flex;
  gap: 5px;
  align-items: center;
}

.meta-label {
  color: #666;
  font-size: 14px;
}

.meta-value {
  color: #333;
  font-weight: 500;
}

.library-description {
  color: #666;
  line-height: 1.6;
  margin-top: 15px;
  padding-top: 15px;
  border-top: 1px solid #eee;
}

/* 选项卡样式 */
.el-tabs {
  background-color: #fff;
  border-radius: 4px;
  overflow: hidden;
}

/* 笔记样式 */
.note-section, .comment-section {
  padding: 20px;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.section-header h3 {
  color: #333;
  margin: 0;
}

.note-card, .comment-card {
  margin-bottom: 20px;
}

.note-header, .comment-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 10px;
    }
    
    .note-author, .comment-author {
      display: flex;
      gap: 15px;
      align-items: center;
    }
    
    .author-avatar {
      margin-right: 8px;
    }
    
    .author-name {
      font-weight: 500;
      color: #333;
    }

.note-time, .comment-time {
  color: #999;
  font-size: 12px;
}

.note-content, .comment-content {
  color: #333;
  line-height: 1.6;
  margin-bottom: 15px;
  white-space: pre-wrap;
}

.note-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  color: #999;
  font-size: 14px;
}

.note-stats {
  display: flex;
  gap: 15px;
}

.view-count {
  display: flex;
  gap: 5px;
  align-items: center;
}

/* 添加评论样式 */
.add-comment-section {
  background-color: #f9f9f9;
  padding: 20px;
  border-radius: 4px;
  margin-bottom: 30px;
}

.submit-comment-btn {
  margin-top: 10px;
  float: right;
}

/* 分页样式 */
.pagination-container {
  text-align: center;
  margin-top: 30px;
}

/* 对话框样式 */
.note-detail-content {
  padding: 10px;
}

.note-detail-header {
  margin-bottom: 20px;
}

.note-detail-body {
  color: #333;
  line-height: 1.8;
  white-space: pre-wrap;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .library-detail-content {
    padding: 20px;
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
  
  .library-meta {
    flex-direction: column;
    gap: 10px;
  }
  
  .section-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }
  
  .note-header, .comment-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }
  
  .note-footer {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }
  
  .submit-comment-btn {
    width: 100%;
    margin-top: 15px;
  }
}

/* 点赞按钮样式 */
.like-button {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  padding: 6px 12px;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  cursor: pointer;
  font-size: 14px;
  transition: all 0.3s ease;
  color: #909399;
  background-color: #ffffff;
}

.like-button:hover {
  border-color: #c6e2ff;
  background-color: #ecf5ff;
}

.like-button.liked {
  color: #409eff;
  border-color: #409eff;
  background-color: #ecf5ff;
}

.like-icon {
  width: 16px;
  height: 16px;
}

.like-count {
  font-size: 14px;
}
</style>