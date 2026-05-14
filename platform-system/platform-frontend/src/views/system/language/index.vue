<template>
  <div class="language-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>{{ t('language.title') }}</span>
        </div>
      </template>

      <div class="language-content">
        <el-form :model="form" label-width="120px">
          <el-form-item :label="t('language.current')">
            <el-tag type="primary" size="large">
              {{ currentLanguageName }}
            </el-tag>
          </el-form-item>

          <el-form-item :label="t('language.selectLanguage')">
            <el-radio-group v-model="form.language" size="large" @change="handleLanguageChange">
              <el-radio label="zh-CN">
                <span style="font-size: 16px">🇨🇳 简体中文</span>
              </el-radio>
              <el-radio label="en-US">
                <span style="font-size: 16px">🇺🇸 English</span>
              </el-radio>
            </el-radio-group>
          </el-form-item>
        </el-form>

        <el-divider />

        <div class="language-preview">
          <h3>预览效果 / Preview</h3>
          <el-descriptions :column="2" border>
            <el-descriptions-item label="仪表板 / Dashboard">
              {{ t('dashboard.welcome') }}
            </el-descriptions-item>
            <el-descriptions-item label="系统管理 / System">
              {{ t('menu.systemUser') }}
            </el-descriptions-item>
            <el-descriptions-item label="主数据 / Master Data">
              {{ t('menu.masterdataProduct') }}
            </el-descriptions-item>
            <el-descriptions-item label="库存 / Inventory">
              {{ t('menu.inventoryStock') }}
            </el-descriptions-item>
          </el-descriptions>
        </div>

        <el-alert
          title="语言切换成功！页面将自动刷新。"
          type="success"
          :closable="false"
          style="margin-top: 20px"
          v-if="showSuccessAlert"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useI18n, setLocale } from '@/locales'
import { ElMessage } from 'element-plus'

const { t, locale } = useI18n()

const form = ref({
  language: 'zh-CN'
})

const showSuccessAlert = ref(false)

const currentLanguageName = computed(() => {
  return form.value.language === 'zh-CN' ? '简体中文' : 'English'
})

const handleLanguageChange = (value: string) => {
  try {
    // 切换语言
    setLocale(value)
    
    // 显示成功提示
    ElMessage.success('语言切换成功！')
    
    showSuccessAlert.value = true
    
    // 刷新页面以应用新语言
    setTimeout(() => {
      window.location.reload()
    }, 1000)
  } catch (error) {
    console.error('Language switch error:', error)
    ElMessage.error('语言切换失败')
  }
}

onMounted(() => {
  // 从 localStorage 读取当前语言
  const savedLanguage = localStorage.getItem('language') || 'zh-CN'
  form.value.language = savedLanguage
})
</script>

<style scoped>
.language-container {
  padding: 0;
}

.card-header {
  font-weight: 600;
  font-size: 18px;
}

.language-content {
  padding: 20px 0;
}

.language-preview {
  margin-top: 30px;
}

.language-preview h3 {
  margin-bottom: 15px;
  font-size: 16px;
  color: #303133;
}

:deep(.el-radio) {
  margin-right: 30px;
  margin-bottom: 15px;
}

:deep(.el-radio__label) {
  font-size: 16px;
}
</style>

