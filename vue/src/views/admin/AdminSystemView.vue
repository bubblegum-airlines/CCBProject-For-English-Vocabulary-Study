<template>
  <AdminLayout>
    <template #content>
        <div class="page-header">
          <h2 class="page-title">系统配置</h2>
          <p class="page-desc">配置系统公告、站点信息等系统级参数。</p>
        </div>

        <!-- 标签页 -->
        <el-tabs v-model="activeTab" type="card">
          <!-- 系统公告设置 -->
        <el-tab-pane label="系统公告" name="announcement">
            <el-card class="settings-card">
              <el-form :model="announcementForm" :rules="announcementRules" ref="announcementFormRef" label-width="80px">
                <el-form-item label="公告标题">
                  <el-input v-model="announcementForm.title" placeholder="请输入公告标题"></el-input>
                </el-form-item>
                <el-form-item label="公告内容">
                  <el-input
                    v-model="announcementForm.content"
                    type="textarea"
                    :rows="8"
                    placeholder="请输入公告内容"
                  ></el-input>
                </el-form-item>
                <el-form-item label="生效状态">
                  <el-switch v-model="announcementForm.active" />
                </el-form-item>
                <el-form-item label="置顶显示">
                  <el-switch v-model="announcementForm.isTop" />
                </el-form-item>
                <el-form-item label="发布时间">
                  <el-date-picker
                    v-model="announcementForm.publishTime"
                    type="datetime"
                    placeholder="选择日期时间"
                    style="width: 100%"
                  />
                </el-form-item>
                <el-form-item label="有效期">
                  <el-date-picker
                    v-model="announcementForm.expireTime"
                    type="datetime"
                    placeholder="选择到期时间"
                    style="width: 100%"
                  />
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" @click="submitAnnouncement">保存设置</el-button>
                  <el-button @click="resetAnnouncementForm">重置表单</el-button>
                </el-form-item>
              </el-form>
            </el-card>
          </el-tab-pane>

          <!-- 站点设置 -->
          <el-tab-pane label="站点设置" name="site">
            <el-card class="settings-card">
              <el-form :model="siteForm" :rules="siteRules" ref="siteFormRef" label-width="80px">
                <el-form-item label="站点名称">
                  <el-input v-model="siteForm.siteName" placeholder="请输入站点名称"></el-input>
                </el-form-item>
                <el-form-item label="站点描述">
                  <el-input
                    v-model="siteForm.siteDescription"
                    type="textarea"
                    :rows="3"
                    placeholder="请输入站点描述"
                  ></el-input>
                </el-form-item>
                <el-form-item label="版权信息">
                  <el-input v-model="siteForm.copyright" placeholder="请输入版权信息"></el-input>
                </el-form-item>
                <el-form-item label="备案号">
                  <el-input v-model="siteForm.license" placeholder="请输入备案号"></el-input>
                </el-form-item>
                <el-form-item label="是否开放注册">
                  <el-switch v-model="siteForm.allowRegister" />
                </el-form-item>
                <el-form-item label="是否需要审核">
                  <el-switch v-model="siteForm.needReview" />
                </el-form-item>
                <el-form-item label="每页显示数">
                  <el-input-number v-model="siteForm.pageSize" :min="5" :max="50"></el-input-number>
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" @click="submitSiteSettings">保存设置</el-button>
                  <el-button @click="resetSiteForm">重置表单</el-button>
                </el-form-item>
              </el-form>
            </el-card>
          </el-tab-pane>

          <!-- 安全设置 -->
          <el-tab-pane label="安全设置" name="security">
            <el-card class="settings-card">
              <el-form :model="securityForm" :rules="securityRules" ref="securityFormRef" label-width="150px">
                <el-form-item label="密码策略">
                  <el-radio-group v-model="securityForm.passwordPolicy">
                    <el-radio value="low">低（至少6位字符）</el-radio>
                    <el-radio value="medium">中（至少8位字符，包含数字和字母）</el-radio>
                    <el-radio value="high">高（至少10位字符，包含大小写字母、数字和特殊字符）</el-radio>
                  </el-radio-group>
                </el-form-item>
                <el-form-item label="登录失败次数限制">
                  <el-input-number v-model="securityForm.maxLoginAttempts" :min="1" :max="10"></el-input-number>
                </el-form-item>
                <el-form-item label="登录失败锁定时间（分钟）">
                  <el-input-number v-model="securityForm.lockoutMinutes" :min="5" :max="120"></el-input-number>
                </el-form-item>
                <el-form-item label="密码过期时间（天）">
                  <el-input-number v-model="securityForm.passwordExpireDays" :min="0" :max="365">
                    <template #append>
                      <span v-if="securityForm.passwordExpireDays === 0">永不过期</span>
                      <span v-else>天</span>
                    </template>
                  </el-input-number>
                </el-form-item>
                <el-form-item label="验证码功能">
                  <el-switch v-model="securityForm.enableCaptcha" />
                </el-form-item>
                <el-form-item label="IP白名单">
                  <el-input
                    v-model="securityForm.ipWhitelist"
                    type="textarea"
                    :rows="3"
                    placeholder="请输入IP地址，多个IP以逗号分隔"
                  ></el-input>
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" @click="submitSecuritySettings">保存设置</el-button>
                  <el-button @click="resetSecurityForm">重置表单</el-button>
                </el-form-item>
              </el-form>
            </el-card>
          </el-tab-pane>
        </el-tabs>
    </template>
  </AdminLayout>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import AdminLayout from '../../components/AdminLayout.vue'

// 表单引用
const adminInfo = ref(null)

// 表单引用
const announcementFormRef = ref(null)
const siteFormRef = ref(null)
const securityFormRef = ref(null)

// 当前活动标签
const activeTab = ref('announcement')

// 公告表单
const announcementForm = reactive({
  title: '',
  content: '',
  active: false,
  isTop: false,
  publishTime: new Date(),
  expireTime: null
})

// 站点设置表单
const siteForm = reactive({
  siteName: 'WordCCB',
  siteDescription: '个人词库管理系统',
  copyright: '© 2024 WordCCB. All rights reserved.',
  license: '',
  allowRegister: true,
  needReview: false,
  pageSize: 10
})

// 安全设置表单
const securityForm = reactive({
  passwordPolicy: 'medium',
  maxLoginAttempts: 5,
  lockoutMinutes: 30,
  passwordExpireDays: 90,
  enableCaptcha: false,
  ipWhitelist: ''
})

// 表单验证规则
const announcementRules = {
  title: [
    { required: true, message: '请输入公告标题', trigger: 'blur' },
    { min: 1, max: 100, message: '标题长度应在 1 到 100 个字符之间', trigger: 'blur' }
  ],
  content: [
    { required: true, message: '请输入公告内容', trigger: 'blur' },
    { min: 1, message: '内容不能为空', trigger: 'blur' }
  ]
}

const siteRules = {
  siteName: [
    { required: true, message: '请输入站点名称', trigger: 'blur' },
    { min: 1, max: 50, message: '站点名称长度应在 1 到 50 个字符之间', trigger: 'blur' }
  ]
}

const securityRules = {
  maxLoginAttempts: [
    { type: 'number', required: true, message: '请设置登录失败次数限制', trigger: 'blur' }
  ],
  lockoutMinutes: [
    { type: 'number', required: true, message: '请设置锁定时间', trigger: 'blur' }
  ]
}

// 加载系统配置
const loadSystemSettings = () => {
  // 这里应该从后端API加载配置，现在使用默认值
  // 模拟从localStorage加载保存的配置
  const savedSiteSettings = localStorage.getItem('siteSettings')
  if (savedSiteSettings) {
    Object.assign(siteForm, JSON.parse(savedSiteSettings))
  }
  
  const savedSecuritySettings = localStorage.getItem('securitySettings')
  if (savedSecuritySettings) {
    Object.assign(securityForm, JSON.parse(savedSecuritySettings))
  }
  
  const savedAnnouncement = localStorage.getItem('systemAnnouncement')
  if (savedAnnouncement) {
    Object.assign(announcementForm, JSON.parse(savedAnnouncement))
  }
}

// 初始化
onMounted(() => {
  // 加载系统配置
  loadSystemSettings()
})

// 提交公告设置
const submitAnnouncement = () => {
  if (!announcementFormRef.value) return
  
  announcementFormRef.value.validate((valid) => {
    if (valid) {
      // 模拟保存公告设置
      localStorage.setItem('systemAnnouncement', JSON.stringify(announcementForm))
      ElMessage.success('公告设置保存成功')
    } else {
      ElMessage.error('请完整填写表单信息')
      return false
    }
  })
}

// 重置公告表单
const resetAnnouncementForm = () => {
  if (!announcementFormRef.value) return
  
  announcementFormRef.value.resetFields()
}

// 提交站点设置
const submitSiteSettings = () => {
  if (!siteFormRef.value) return
  
  siteFormRef.value.validate((valid) => {
    if (valid) {
      // 模拟保存站点设置
      localStorage.setItem('siteSettings', JSON.stringify(siteForm))
      ElMessage.success('站点设置保存成功')
    } else {
      ElMessage.error('请完整填写表单信息')
      return false
    }
  })
}

// 重置站点表单
const resetSiteForm = () => {
  if (!siteFormRef.value) return
  
  siteFormRef.value.resetFields()
}

// 提交安全设置
const submitSecuritySettings = () => {
  if (!securityFormRef.value) return
  
  securityFormRef.value.validate((valid) => {
    if (valid) {
      // 模拟保存安全设置
      localStorage.setItem('securitySettings', JSON.stringify(securityForm))
      ElMessage.success('安全设置保存成功')
    } else {
      ElMessage.error('请完整填写表单信息')
      return false
    }
  })
}

// 重置安全表单
const resetSecurityForm = () => {
  if (!securityFormRef.value) return
  
  securityFormRef.value.resetFields()
}
</script>

<style scoped>
/* 样式与AdminDashboard.vue相同，这里省略重复样式 */
.settings-card {
  margin-bottom: 20px;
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
</style>