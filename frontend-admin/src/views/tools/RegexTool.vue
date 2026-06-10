<template>
  <div class="tool-page">
    <h2 class="page-title">正则测试</h2>
    <p class="page-desc">输入正则表达式与文本，查看匹配结果并对捕获分组进行高亮显示。</p>

    <div class="page-card">
      <div class="tool-section">
        <div class="section-label">正则表达式</div>
        <el-input v-model="pattern" placeholder="例如：(\d{4})-(\d{2})-(\d{2})" />
      </div>

      <div class="tool-section">
        <div class="section-label">修饰符 (flags)</div>
        <el-checkbox-group v-model="flagList">
          <el-checkbox label="g">全局匹配 (g)</el-checkbox>
          <el-checkbox label="i">忽略大小写 (i)</el-checkbox>
          <el-checkbox label="m">多行模式 (m)</el-checkbox>
          <el-checkbox label="s">点匹配换行 (s)</el-checkbox>
        </el-checkbox-group>
      </div>

      <div class="tool-section">
        <div class="section-label">测试文本</div>
        <el-input v-model="inputText" type="textarea" :rows="6" placeholder="请输入要匹配的文本..." />
      </div>

      <div class="action-bar">
        <el-button type="primary" :loading="loading" @click="run">测试匹配</el-button>
        <el-button @click="clear">清空</el-button>
      </div>

      <div v-if="resultLoaded" class="tool-section">
        <div class="section-label">
          匹配结果
          <span class="match-summary">{{ matched ? `共 ${count} 处匹配` : '无匹配' }}</span>
        </div>
        <div class="result-area highlight-area" v-html="highlightedHtml"></div>
      </div>

      <div v-if="resultLoaded && matches.length" class="tool-section">
        <div class="section-label">分组详情</div>
        <div class="match-list">
          <div v-for="(m, idx) in matches" :key="idx" class="match-item">
            <div class="match-header">
              <span class="match-index">#{{ idx + 1 }}</span>
              <span class="match-text">{{ m.match }}</span>
              <span class="match-pos">[{{ m.start }}, {{ m.end }})</span>
            </div>
            <div v-if="m.groups && m.groups.length" class="group-list">
              <div v-for="g in m.groups" :key="g.index" class="group-item">
                <span class="group-label" :style="{ background: groupColor(g.index) }">分组 {{ g.index }}</span>
                <span class="group-value">{{ g.value === null ? '(未匹配)' : g.value }}</span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { regexTest } from '@/api/tools'

const GROUP_COLORS = ['#FFE4B5', '#C8E6C9', '#BBDEFB', '#F8BBD0', '#D1C4E9', '#FFCCBC', '#B2DFDB']

function escapeHtml(str) {
  return String(str)
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;')
    .replace(/'/g, '&#39;')
    .replace(/\n/g, '<br/>')
}

export default {
  name: 'RegexTool',
  data() {
    return {
      pattern: '',
      inputText: '',
      flagList: ['g'],
      loading: false,
      resultLoaded: false,
      matched: false,
      count: 0,
      matches: []
    }
  },
  computed: {
    flags() {
      return this.flagList.join('')
    },
    highlightedHtml() {
      if (!this.matches.length) {
        return escapeHtml(this.inputText) || '<span style="color:#888">无匹配</span>'
      }
      const text = this.inputText
      let html = ''
      let cursor = 0
      this.matches.forEach((m, idx) => {
        if (m.start > cursor) {
          html += escapeHtml(text.substring(cursor, m.start))
        }
        // For each position in [m.start, m.end), find the innermost group covering it.
        // This handles nested / overlapping groups without duplicating text.
        const validGroups = (m.groups || [])
          .filter(g => g.start >= 0 && g.end > g.start && g.start >= m.start && g.end <= m.end)
        const ownerAt = (pos) => {
          let pick = null
          for (const g of validGroups) {
            if (g.start <= pos && pos < g.end) {
              if (
                pick === null ||
                (g.end - g.start) < (pick.end - pick.start) ||
                ((g.end - g.start) === (pick.end - pick.start) && g.start > pick.start)
              ) {
                pick = g
              }
            }
          }
          return pick
        }
        let inner = ''
        let segStart = m.start
        let segOwner = ownerAt(m.start)
        for (let p = m.start + 1; p <= m.end; p++) {
          const owner = p < m.end ? ownerAt(p) : null
          const ownerKey = owner ? owner.index : null
          const segKey = segOwner ? segOwner.index : null
          if (p === m.end || ownerKey !== segKey) {
            const chunk = escapeHtml(text.substring(segStart, p))
            if (segOwner) {
              inner += `<span class="group-hl" title="分组 ${segOwner.index}" style="background:${this.groupColor(segOwner.index)}">${chunk}</span>`
            } else {
              inner += chunk
            }
            segStart = p
            segOwner = owner
          }
        }
        html += `<span class="match-hl" title="匹配 #${idx + 1}">${inner}</span>`
        cursor = m.end
      })
      if (cursor < text.length) {
        html += escapeHtml(text.substring(cursor))
      }
      return html
    }
  },
  methods: {
    groupColor(index) {
      return GROUP_COLORS[(index - 1) % GROUP_COLORS.length]
    },
    async run() {
      if (!this.pattern.trim()) { this.$message.warning('请输入正则表达式'); return }
      this.loading = true
      try {
        const res = await regexTest({
          pattern: this.pattern,
          text: this.inputText,
          flags: this.flags
        })
        const data = res.data || {}
        this.matched = !!data.matched
        this.count = data.count || 0
        this.matches = data.matches || []
        this.resultLoaded = true
      } catch (e) { /* handled */ }
      this.loading = false
    },
    clear() {
      this.pattern = ''
      this.inputText = ''
      this.matched = false
      this.count = 0
      this.matches = []
      this.resultLoaded = false
    }
  }
}
</script>

<style scoped>
.match-summary {
  margin-left: 8px;
  font-size: 12px;
  color: var(--text-secondary);
  font-weight: normal;
}
.highlight-area {
  white-space: pre-wrap;
  word-break: break-word;
}
.highlight-area >>> .match-hl {
  outline: 2px solid var(--color-primary);
  border-radius: 3px;
  padding: 0 1px;
}
.highlight-area >>> .group-hl {
  border-radius: 3px;
  padding: 0 1px;
}
.match-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}
.match-item {
  border: 1px solid var(--border-color);
  border-radius: var(--radius);
  padding: 12px 16px;
  background: #FAFAF8;
}
.match-header {
  display: flex;
  align-items: center;
  gap: 12px;
  font-family: "SF Mono", "Fira Code", "Consolas", monospace;
  font-size: 13px;
  margin-bottom: 8px;
}
.match-index {
  color: var(--color-primary);
  font-weight: 600;
}
.match-text {
  flex: 1;
  word-break: break-all;
  color: var(--text-primary);
}
.match-pos {
  color: var(--text-secondary);
  font-size: 12px;
}
.group-list {
  display: flex;
  flex-direction: column;
  gap: 6px;
  padding-left: 12px;
}
.group-item {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
}
.group-label {
  display: inline-block;
  padding: 2px 8px;
  border-radius: 10px;
  font-size: 12px;
  color: #3D3D3D;
}
.group-value {
  font-family: "SF Mono", "Fira Code", "Consolas", monospace;
  word-break: break-all;
  color: var(--text-primary);
}
</style>
