<template>
  <div class="api-test-container">
    <h2>API接口测试工具</h2>
    <div class="test-panel">
      <div class="left-panel">
        <!-- API接口选择器 -->
        <div class="section">
          <label>选择API接口：</label>
          <select v-model="selectedApi" @change="handleApiChange" class="api-selector">
            <option value="">请选择一个API接口</option>
            <option v-for="api in apiList" :key="api.id" :value="api.id">{{ api.name }}</option>
          </select>
        </div>
        
        <!-- API参数表单 -->
        <div v-if="selectedApi" class="section">
          <label>参数配置：</label>
          <form @submit.prevent="sendRequest" class="param-form">
            <div v-for="param in currentParams" :key="param.name" class="param-item">
              <label>{{ param.name }} ({{ param.required ? '必填' : '可选' }}):</label>
              <input 
                :type="param.type" 
                v-model="paramValues[param.name]"
                :placeholder="param.description"
                :required="param.required"
                class="param-input"
              />
            </div>
            <button type="submit" class="send-btn" :disabled="loading">
              <span v-if="loading">发送中...</span>
              <span v-else>发送请求</span>
            </button>
          </form>
        </div>

        <!-- 批量测试按钮 -->
        <div class="section">
          <button @click="batchTest" class="batch-test-btn" :disabled="loading">批量测试所有接口</button>
        </div>
      </div>
      
      <div class="right-panel">
        <!-- 响应结果展示 -->
        <div class="section">
          <label>响应结果：</label>
          <div class="response-container">
            <pre v-if="responseData" class="response-data">{{ formatResponse(responseData) }}</pre>
            <div v-else-if="loading" class="loading-indicator">正在发送请求...</div>
            <div v-else class="no-response">请选择API接口并发送请求</div>
          </div>
        </div>
        
        <!-- 请求信息展示 -->
        <div v-if="lastRequestInfo" class="section">
          <label>请求信息：</label>
          <div class="request-info">
            <div><strong>URL:</strong> {{ lastRequestInfo.url }}</div>
            <div><strong>方法:</strong> {{ lastRequestInfo.method }}</div>
            <div><strong>参数:</strong> {{ JSON.stringify(lastRequestInfo.params) }}</div>
            <div><strong>状态码:</strong> <span :class="{ 'status-success': lastRequestInfo.status >= 200 && lastRequestInfo.status < 300, 'status-error': lastRequestInfo.status >= 400 }">
              {{ lastRequestInfo.status }}
            </span></div>
            <div><strong>耗时:</strong> {{ lastRequestInfo.time }}ms</div>
          </div>
        </div>

        <!-- 历史记录 -->
        <div class="section history-section">
          <label>历史记录：</label>
          <div class="history-list">
            <div 
              v-for="(record, index) in historyRecords" 
              :key="index"
              class="history-item"
              @click="loadHistory(record)"
            >
              <div class="history-name">{{ getApiNameById(record.apiId) }}</div>
              <div class="history-status" :class="record.status >= 200 && record.status < 300 ? 'success' : 'error'">
                {{ record.status }}
              </div>
            </div>
            <div v-if="historyRecords.length === 0" class="no-history">暂无历史记录</div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import axios from 'axios';

export default {
  name: 'ApiTestView',
  data() {
    return {
      // API接口列表
      apiList: [
        {
          id: 'categoryList',
          name: '获取词库列表 (/api/category/list)',
          url: '/api/category/list',
          method: 'GET',
          params: []
        },
        {
          id: 'availableLibraries',
          name: '获取用户可用词库 (/api/library/available/{userId})',
          url: '/api/library/available/{userId}',
          method: 'GET',
          params: [
            {
              name: 'userId',
              type: 'text',
              required: true,
              description: '用户ID，会被插入到URL路径中',
              inPath: true
            }
          ]
        },
        {
          id: 'userCreatedLibraries',
          name: '获取用户创建词库 (/api/library/created/{userId})',
          url: '/api/library/created/{userId}',
          method: 'GET',
          params: [
            {
              name: 'userId',
              type: 'text',
              required: true,
              description: '用户ID，会被插入到URL路径中',
              inPath: true
            }
          ]
        },
        {
          id: 'getWordCount',
          name: '获取词库单词数量 (/api/library/word-count/{libraryId})',
          url: '/api/library/word-count/{libraryId}',
          method: 'GET',
          params: [
            {
              name: 'libraryId',
              type: 'number',
              required: true,
              description: '词库ID，会被插入到URL路径中',
              inPath: true
            }
          ]
        },
        {
          id: 'getLearnedCount',
          name: '获取已学习单词数量 (/api/library/learned-count/{userId}/{libraryId})',
          url: '/api/library/learned-count/{userId}/{libraryId}',
          method: 'GET',
          params: [
            {
              name: 'userId',
              type: 'text',
              required: true,
              description: '用户ID，会被插入到URL路径中',
              inPath: true
            },
            {
              name: 'libraryId',
              type: 'number',
              required: true,
              description: '词库ID，会被插入到URL路径中',
              inPath: true
            }
          ]
        },
        {
          id: 'getLibraryDetail',
          name: '获取词库详情 (/api/library/detail/{libraryId})',
          url: '/api/library/detail/{libraryId}',
          method: 'GET',
          params: [
            {
              name: 'libraryId',
              type: 'number',
              required: true,
              description: '词库ID，会被插入到URL路径中',
              inPath: true
            }
          ]
        },
        {
          id: 'getUserCategoryProgress',
          name: '获取用户词库进度 (/api/category/progress/{userId})',
          url: '/api/category/progress/{userId}',
          method: 'GET',
          params: [
            {
              name: 'userId',
              type: 'text',
              required: true,
              description: '用户ID，会被插入到URL路径中',
              inPath: true
            }
          ]
        },
        {
          id: 'getCurrentCategory',
          name: '获取当前选中词库 (/api/category/current/{userId})',
          url: '/api/category/current/{userId}',
          method: 'GET',
          params: [
            {
              name: 'userId',
              type: 'text',
              required: true,
              description: '用户ID，会被插入到URL路径中',
              inPath: true
            }
          ]
        },
        {
          id: 'switchCategory',
          name: '切换当前词库 (/api/category/switch)',
          url: '/api/category/switch',
          method: 'POST',
          params: [
            {
              name: 'userId',
              type: 'number',
              required: true,
              description: '用户ID',
              inPath: false
            },
            {
              name: 'categoryId',
              type: 'number',
              required: true,
              description: '词库ID',
              inPath: false
            }
          ]
        },
        {
          id: 'incrementPopularity',
          name: '增加词库热度 (/api/library/increment-popularity/{libraryId})',
          url: '/api/library/increment-popularity/{libraryId}',
          method: 'POST',
          params: [
            {
              name: 'libraryId',
              type: 'number',
              required: true,
              description: '词库ID，会被插入到URL路径中',
              inPath: true
            }
          ]
        },
        {
          id: 'updateCategoryWordCount',
          name: '更新词库单词统计 (/api/category/update-count)',
          url: '/api/category/update-count',
          method: 'POST',
          params: []
        },
        {
          id: 'getTestData',
          name: '测试接口 (/api/test/data)',
          url: '/api/test/data',
          method: 'GET',
          params: []
        },
        {
          id: 'userLogin',
          name: '用户登录 (/user/login)',
          url: '/user/login',
          method: 'POST',
          params: [
            {
              name: 'username',
              type: 'text',
              required: true,
              description: '用户名',
              inPath: false
            },
            {
              name: 'password',
              type: 'password',
              required: true,
              description: '密码',
              inPath: false
            }
          ]
        },
        {
          id: 'userRegister',
          name: '用户注册 (/user/register)',
          url: '/api/user/register',
          method: 'POST',
          params: [
            {
              name: 'username',
              type: 'text',
              required: true,
              description: '用户名',
              inPath: false
            },
            {
              name: 'password',
              type: 'password',
              required: true,
              description: '密码',
              inPath: false
            },
            {
              name: 'email',
              type: 'text',
              required: true,
              description: '邮箱地址',
              inPath: false
            }
          ]
        },
        {
          id: 'getUserInfo',
          name: '获取用户信息 (/user/info)',
          url: '/user/info',
          method: 'GET',
          params: []
        }
      ],
      selectedApi: '',
      paramValues: {},
      responseData: null,
      lastRequestInfo: null,
      loading: false,
      historyRecords: [],
      batchTestResults: []
    };
  },
  computed: {
    // 当前选中的API详情
    currentApi() {
      return this.apiList.find(api => api.id === this.selectedApi) || null;
    },
    // 当前API需要的参数
    currentParams() {
      return this.currentApi ? this.currentApi.params : [];
    }
  },
  methods: {
    // 处理API选择变化
    handleApiChange() {
      this.paramValues = {};
      this.responseData = null;
      
      // 为当前API的参数设置默认值
      if (this.currentParams && this.currentParams.length > 0) {
        this.currentParams.forEach(param => {
          // 设置一些合理的默认值
          if (param.name === 'userId') {
            this.paramValues[param.name] = '1'; // 默认用户ID为1
          } else if (param.name === 'libraryId' || param.name === 'categoryId') {
            this.paramValues[param.name] = '1'; // 默认词库ID为1
          } else if (param.name === 'username') {
            this.paramValues[param.name] = 'test'; // 默认用户名
          } else if (param.name === 'password') {
            this.paramValues[param.name] = '123456'; // 默认密码
          } else if (param.name === 'email') {
            this.paramValues[param.name] = 'test@example.com'; // 默认邮箱
          } else {
            this.paramValues[param.name] = '';
          }
        });
      }
    },
    
    // 发送API请求
    async sendRequest() {
      if (!this.currentApi) return;
      
      this.loading = true;
      const startTime = new Date().getTime();
      
      try {
        // 构建URL，替换路径参数
        let url = this.currentApi.url;
        const pathParams = {};
        
        // 提取路径参数
        this.currentParams.forEach(param => {
          if (param.inPath) {
            pathParams[param.name] = this.paramValues[param.name];
            // 替换URL中的路径参数
            url = url.replace(`{${param.name}}`, this.paramValues[param.name]);
          }
        });
        
        // 构建查询参数或请求体
        const data = {};
        this.currentParams.forEach(param => {
          if (!param.inPath && this.paramValues[param.name] !== undefined && this.paramValues[param.name] !== null && this.paramValues[param.name] !== '') {
            // 尝试将数字类型的参数转换为数字
            if (param.type === 'number') {
              data[param.name] = Number(this.paramValues[param.name]);
            } else {
              data[param.name] = this.paramValues[param.name];
            }
          }
        });
        
        // 准备请求配置
        const config = {
          headers: {
            'Content-Type': 'application/json'
          }
        };

        // 添加token (如果存在)
        const token = localStorage.getItem('token');
        if (token) {
          config.headers['Authorization'] = `Bearer ${token}`;
        }
        
        // 发送请求
        let response;
        
        if (this.currentApi.method === 'GET') {
          response = await axios.get(url, {
            params: data,
            headers: config.headers
          });
        } else if (this.currentApi.method === 'POST') {
          response = await axios.post(url, data, config);
        } else if (this.currentApi.method === 'PUT') {
          response = await axios.put(url, data, config);
        } else if (this.currentApi.method === 'DELETE') {
          response = await axios.delete(url, { 
            params: data,
            headers: config.headers
          });
        }
        
        // 保存响应结果
        this.responseData = response.data;
        
        // 保存请求信息
        const endTime = new Date().getTime();
        const requestInfo = {
          apiId: this.selectedApi,
          url,
          method: this.currentApi.method,
          params: data,
          status: response.status,
          time: endTime - startTime
        };
        
        this.lastRequestInfo = requestInfo;
        
        // 添加到历史记录，限制最多保存10条
        this.historyRecords.unshift(requestInfo);
        if (this.historyRecords.length > 10) {
          this.historyRecords.pop();
        }
      } catch (error) {
        console.error('API请求错误:', error);
        
        // 保存错误信息
        const endTime = new Date().getTime();
        this.responseData = {
          error: true,
          message: error.message || '未知错误',
          status: error.response ? error.response.status : 'N/A',
          details: error.response ? error.response.data : null
        };
        
        const requestInfo = {
          apiId: this.selectedApi,
          url: this.currentApi.url,
          method: this.currentApi.method,
          params: this.paramValues,
          status: error.response ? error.response.status : 0,
          time: endTime - startTime
        };
        
        this.lastRequestInfo = requestInfo;
        
        // 添加到历史记录
        this.historyRecords.unshift(requestInfo);
        if (this.historyRecords.length > 10) {
          this.historyRecords.pop();
        }
      } finally {
        this.loading = false;
      }
    },
    
    // 格式化响应结果
    formatResponse(data) {
      try {
        return JSON.stringify(data, null, 2);
      } catch (e) {
        return String(data);
      }
    },
    
    // 根据API ID获取API名称
    getApiNameById(apiId) {
      const api = this.apiList.find(a => a.id === apiId);
      return api ? api.name : '未知接口';
    },
    
    // 加载历史记录
    loadHistory(record) {
      // 选中对应的API
      this.selectedApi = record.apiId;
      this.handleApiChange(); // 重新设置参数默认值
      
      // 恢复参数值
      if (record.params) {
        Object.keys(record.params).forEach(key => {
          this.paramValues[key] = record.params[key];
        });
      }
      
      // 重新发送请求以获取最新数据
      this.sendRequest();
    },
    
    // 批量测试所有接口
    async batchTest() {
      this.loading = true;
      this.batchTestResults = [];
      
      try {
        // 为每个接口创建一个默认参数对象
        for (const api of this.apiList) {
          const testParamValues = {};
          
          // 设置默认参数值
          if (api.params && api.params.length > 0) {
            api.params.forEach(param => {
              if (param.name === 'userId') {
                testParamValues[param.name] = '1';
              } else if (param.name === 'libraryId' || param.name === 'categoryId') {
                testParamValues[param.name] = '1';
              } else if (param.name === 'username') {
                testParamValues[param.name] = 'test';
              } else if (param.name === 'password') {
                testParamValues[param.name] = '123456';
              } else if (param.name === 'email') {
                testParamValues[param.name] = 'test@example.com';
              } else {
                testParamValues[param.name] = '';
              }
            });
          }
          
          // 尝试发送请求
          try {
            let url = api.url;
            
            // 替换路径参数
            api.params.forEach(param => {
              if (param.inPath && testParamValues[param.name]) {
                url = url.replace(`{${param.name}}`, testParamValues[param.name]);
              }
            });
            
            // 过滤非路径参数
            const data = {};
            api.params.forEach(param => {
              if (!param.inPath && testParamValues[param.name]) {
                if (param.type === 'number') {
                  data[param.name] = Number(testParamValues[param.name]);
                } else {
                  data[param.name] = testParamValues[param.name];
                }
              }
            });
            
            // 准备请求配置
            const config = {
              headers: {
                'Content-Type': 'application/json'
              }
            };

            // 添加token (如果存在)
            const token = localStorage.getItem('token');
            if (token) {
              config.headers['Authorization'] = `Bearer ${token}`;
            }
            
            // 发送请求
            const startTime = new Date().getTime();
            let response;
            
            if (api.method === 'GET') {
              response = await axios.get(url, { 
                params: data,
                headers: config.headers
              });
            } else if (api.method === 'POST') {
              response = await axios.post(url, data, config);
            } else if (api.method === 'PUT') {
              response = await axios.put(url, data, config);
            } else if (api.method === 'DELETE') {
              response = await axios.delete(url, { 
                params: data,
                headers: config.headers
              });
            }
            
            const endTime = new Date().getTime();
            
            // 记录结果
            this.batchTestResults.push({
              apiId: api.id,
              apiName: api.name,
              url,
              status: 'success',
              statusCode: response.status,
              time: endTime - startTime,
              error: null
            });
          } catch (error) {
            // 记录错误
            this.batchTestResults.push({
              apiId: api.id,
              apiName: api.name,
              status: 'error',
              statusCode: error.response ? error.response.status : 'N/A',
              error: error.message || '未知错误'
            });
          }
        }
        
        // 显示批量测试结果
        this.responseData = {
          batchTest: true,
          total: this.apiList.length,
          success: this.batchTestResults.filter(r => r.status === 'success').length,
          error: this.batchTestResults.filter(r => r.status === 'error').length,
          results: this.batchTestResults
        };
      } catch (error) {
        this.responseData = {
          error: true,
          message: '批量测试失败: ' + error.message
        };
      } finally {
        this.loading = false;
      }
    }
  },
  
  created() {
    // 组件创建时初始化参数对象
    this.paramValues = {};
    
    // 自动选择第一个接口并设置默认值
    if (this.apiList.length > 0) {
      this.selectedApi = this.apiList[0].id;
      this.handleApiChange();
    }
  }
};
</script>

<style scoped>
.api-test-container {
  max-width: 1000px;
  margin: 0 auto;
  padding: 20px;
  font-family: Arial, sans-serif;
}

h2 {
  color: #333;
  margin-bottom: 20px;
  border-bottom: 1px solid #ddd;
  padding-bottom: 10px;
}

.test-panel {
  display: flex;
  gap: 20px;
}

.left-panel, .right-panel {
  flex: 1;
  min-width: 0;
}

.section {
  margin-bottom: 20px;
  padding: 15px;
  background-color: #f9f9f9;
  border-radius: 6px;
  box-shadow: 0 2px 4px rgba(0,0,0,0.1);
}

.section label {
  display: block;
  font-weight: bold;
  margin-bottom: 8px;
  color: #555;
}

.api-selector {
  width: 100%;
  padding: 10px;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 14px;
  background-color: white;
}

.param-form {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.param-item {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.param-input {
  padding: 8px;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 14px;
}

.send-btn {
  padding: 10px 16px;
  background-color: #4CAF50;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 16px;
  margin-top: 8px;
}

.send-btn:hover {
  background-color: #45a049;
}

.send-btn:disabled {
  background-color: #cccccc;
  cursor: not-allowed;
}

.batch-test-btn {
  width: 100%;
  padding: 12px;
  background-color: #2196F3;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 16px;
}

.batch-test-btn:hover {
  background-color: #1976D2;
}

.batch-test-btn:disabled {
  background-color: #cccccc;
  cursor: not-allowed;
}

.response-container {
  border: 1px solid #ddd;
  border-radius: 4px;
  background-color: #f5f5f5;
  min-height: 200px;
  position: relative;
}

.response-data {
  margin: 0;
  padding: 12px;
  font-family: monospace;
  white-space: pre-wrap;
  word-break: break-all;
  max-height: 400px;
  overflow-y: auto;
}

.no-response {
  color: #999;
  text-align: center;
  padding: 20px;
}

.loading-indicator {
  color: #666;
  text-align: center;
  padding: 20px;
}

.request-info {
  font-size: 14px;
  line-height: 1.6;
  background-color: #fff;
  padding: 10px;
  border-radius: 4px;
  border: 1px solid #eee;
}

.status-success {
  color: #4CAF50;
}

.status-error {
  color: #f44336;
}

.history-section {
  margin-top: 30px;
}

.history-list {
  max-height: 200px;
  overflow-y: auto;
  border: 1px solid #ddd;
  border-radius: 4px;
  background-color: white;
}

.history-item {
  padding: 8px 12px;
  border-bottom: 1px solid #eee;
  cursor: pointer;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.history-item:hover {
  background-color: #f5f5f5;
}

.history-name {
  font-size: 12px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  max-width: 80%;
}

.history-status {
  font-size: 12px;
  padding: 2px 6px;
  border-radius: 10px;
}

.history-status.success {
  background-color: #e8f5e9;
  color: #2e7d32;
}

.history-status.error {
  background-color: #ffebee;
  color: #c62828;
}

.no-history {
  padding: 15px;
  text-align: center;
  color: #999;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .test-panel {
    flex-direction: column;
  }
  
  .left-panel, .right-panel {
    width: 100%;
  }
}
</style>