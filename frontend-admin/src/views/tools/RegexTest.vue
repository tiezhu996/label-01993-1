<template>
  <div class="tool-page">
    <h2 class="page-title">正则表达式测试</h2>
    <p class="page-desc">输入正则表达式和测试文本，查看匹配结果与分组高亮。支持 i/m/s/u/x 标志位。</p>

    <div class="page-card">
      <div class="tool-section">
        <div class="section-label">正则表达式</div>
        <div class="regex-input-row">
          <span class="regex-slash">/</span>
          <el-input v-model="pattern" placeholder="输入正则表达式，如 \d+" class="regex-field" />
          <span class="regex-slash">/</span>
          <el-input v-model="flags" placeholder="标志" class="flags-field" />
        </div>
      </div>

      <div class="tool-section">
        <div class="section-label">测试文本</div>
        <el-input v-model="testText" type="textarea" :rows="6" placeholder="输入待测试的文本..." />
      </div>

      <div class="action-bar">
        <el-button type="primary" :loading="loading" @click="testRegex">测试匹配</el-button>
        <el-button @click="clear">清空</el-button>
      </div>

      <div v-if="result" class="tool-section">
        <div class="section-label">匹配结果 <span class="match-summary">共 {{ result.matchCount }} 处匹配，{{ result.groupCount }} 个分组</span></div>

        <div v-if="result.matchCount === 0" class="result-area no-match">未找到匹配项</div>

        <div v-else class="highlight-area">
          <div class="highlighted-text" v-html="highlightedHtml"></div>
        </div>

        <div v-if="result.matchCount > 0" class="matches-detail">
          <div v-for="(m, idx) in result.matches" :key="idx" class="match-item">
            <div class="match-header">
              <el-tag size="small" type="primary">匹配 {{ idx + 1 }}</el-tag>
              <span class="match-pos">位置 {{ m.start }}-{{ m.end }}</span>
              <code class="match-value">{{ m.match }}</code>
            </div>
            <div v-if="m.groups && m.groups.length" class="groups-list">
              <div v-for="g in m.groups" :key="g.groupIndex" class="group-item">
                <span class="group-label" :style="{ background: groupColors[(g.groupIndex - 1) % groupColors.length] }">分组 {{ g.groupIndex }}</span>
                <code class="group-value">{{ g.value !== null ? g.value : '(未匹配)' }}</code>
                <span class="group-pos">位置 {{ g.start }}-{{ g.end }}</span>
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

const GROUP_COLORS = [
  'rgba(185, 158, 141, 0.35)',
  'rgba(150, 184, 167, 0.35)',
  'rgba(255, 122, 69, 0.25)',
  'rgba(155, 123, 67, 0.30)',
  'rgba(82, 196, 26, 0.25)',
  'rgba(89, 126, 170, 0.30)'
]

const GROUP_BORDER_COLORS = [
  '#B99E8D',
  '#96B8A7',
  '#FF7A45',
  '#9B7B43',
  '#52C41A',
  '#597EAA'
]

export default {
  name: 'RegexTest',
  data() {
    return {
      pattern: '',
      flags: '',
      testText: '',
      result: null,
      loading: false,
      groupColors: GROUP_COLORS
    }
  },
  computed: {
    highlightedHtml() {
      if (!this.result || !this.result.matches || this.result.matches.length === 0) return ''
      const text = this.testText
      const segments = []
      let lastEnd = 0

      this.result.matches.forEach(m => {
        if (m.start > lastEnd) {
          segments.push({ type: 'text', content: this.escapeHtml(text.substring(lastEnd, m.start)) })
        }

        const matchStr = text.substring(m.start, m.end)
        if (m.groups && m.groups.length > 0) {
          let pos = m.start
          let innerParts = ''
          m.groups.forEach((g, gi) => {
            if (g.start > pos) {
              innerParts += this.escapeHtml(text.substring(pos, g.start))
            }
            const color = GROUP_COLORS[gi % GROUP_COLORS.length]
            const borderColor = GROUP_BORDER_COLORS[gi % GROUP_BORDER_COLORS.length]
            innerParts += `<span class="hl-group" style="background:${color};border-bottom:2px solid ${borderColor}" title="分组 ${g.groupIndex}">${this.escapeHtml(g.value !== null ? g.value : '')}</span>`
            pos = g.end
          })
          if (pos < m.end) {
            innerParts += this.escapeHtml(text.substring(pos, m.end))
          }
          segments.push({ type: 'match', content: innerParts })
        } else {
          segments.push({
            type: 'match',
            content: `<span class="hl-group" style="background:rgba(185,158,141,0.35);border-bottom:2px solid #B99E8D">${this.escapeHtml(matchStr)}</span>`
          })
        }
        lastEnd = m.end
      })

      if (lastEnd < text.length) {
        segments.push({ type: 'text', content: this.escapeHtml(text.substring(lastEnd)) })
      }

      return segments.map(s => {
        if (s.type === 'text') return s.content
        return `<span class="hl-match">${s.content}</span>`
      }).join('')
    }
  },
  methods: {
    async testRegex() {
      if (!this.pattern.trim()) { this.$message.warning('请输入正则表达式'); return }
      if (!this.testText.trim()) { this.$message.warning('请输入测试文本'); return }
      this.loading = true
      try {
        const res = await regexTest({ pattern: this.pattern, text: this.testText, flags: this.flags })
        this.result = res.data
      } catch (e) { /* handled */ }
      this.loading = false
    },
    clear() {
      this.pattern = ''
      this.flags = ''
      this.testText = ''
      this.result = null
    },
    escapeHtml(str) {
      return str.replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;').replace(/"/g, '&quot;')
    }
  }
}
</script>

<style scoped>
.regex-input-row {
  display: flex;
  align-items: center;
  gap: 4px;
}
.regex-slash {
  font-size: 20px;
  font-weight: 600;
  color: var(--color-primary);
  font-family: "SF Mono", "Fira Code", "Consolas", monospace;
  flex-shrink: 0;
}
.regex-field {
  flex: 1;
}
.flags-field {
  width: 80px;
  flex-shrink: 0;
}
.match-summary {
  font-size: 12px;
  color: var(--text-secondary);
  font-weight: 400;
  margin-left: 8px;
}
.highlight-area {
  background: #FAFAF8;
  border: 1px solid var(--border-color);
  border-radius: var(--radius);
  padding: 16px;
  margin-bottom: 16px;
  font-family: "SF Mono", "Fira Code", "Consolas", monospace;
  font-size: 13px;
  line-height: 1.8;
  word-break: break-all;
  white-space: pre-wrap;
}
.highlighted-text >>> .hl-match {
  border-radius: 3px;
  padding: 1px 0;
}
.highlighted-text >>> .hl-group {
  border-radius: 3px;
  padding: 1px 2px;
  margin: 0 1px;
}
.no-match {
  color: var(--text-secondary);
  text-align: center;
  padding: 24px;
}
.matches-detail {
  display: flex;
  flex-direction: column;
  gap: 12px;
}
.match-item {
  background: #FAFAF8;
  border: 1px solid var(--border-color);
  border-radius: var(--radius);
  padding: 12px 16px;
}
.match-header {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 8px;
  flex-wrap: wrap;
}
.match-pos {
  font-size: 12px;
  color: var(--text-secondary);
}
.match-value {
  font-family: "SF Mono", "Fira Code", "Consolas", monospace;
  font-size: 13px;
  background: #F0EBE6;
  padding: 2px 8px;
  border-radius: 4px;
  color: var(--text-primary);
}
.groups-list {
  display: flex;
  flex-direction: column;
  gap: 6px;
  padding-left: 12px;
  border-left: 2px solid var(--border-color);
}
.group-item {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
}
.group-label {
  font-size: 11px;
  color: #fff;
  padding: 1px 8px;
  border-radius: 10px;
  font-weight: 500;
  flex-shrink: 0;
}
.group-value {
  font-family: "SF Mono", "Fira Code", "Consolas", monospace;
  font-size: 13px;
  color: var(--text-primary);
}
.group-pos {
  font-size: 11px;
  color: var(--text-secondary);
}
</style>
