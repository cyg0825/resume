<template>
  <div class="version-bar">
    <span>当前版本</span>
    <el-select
      :model-value="currentVersionId"
      size="small"
      class="version-select"
      @change="setVersion"
    >
      <el-option
        v-for="item in versions"
        :key="item.id"
        :label="item.versionName"
        :value="item.id"
      />
    </el-select>
  </div>
</template>

<script setup>
import { useVersionScope } from '@/composables/useVersionScope'

const { currentVersionId, versions, setVersion } = useVersionScope()
</script>

<style scoped>
.version-bar {
  display: flex;
  align-items: center;
  gap: 8px;
  padding-right: 12px;
  border-right: 1px solid var(--color-border);
  color: var(--color-text-secondary);
  font-size: 12px;
}

.version-select {
  width: 150px;
}
</style>
