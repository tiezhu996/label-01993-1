<template>
  <div class="tool-page">
    <h2 class="page-title">正则表达式测试</h2>
    <p class="page-desc">输入正则表达式和测试文本，查看匹配结果与捕获分组高亮显示。</p>

    <div class="page-card">
      <div class="tool-section">
        <div class="section-label">正则表达式</div>
        <div class="regex-input-row">
          <span class="regex-delimiter">/</span>
          <el-input v-model="pattern" placeholder="请输入正则表达式" @keyup.enter="test" />
          <span class="regex-delimiter">/</span>
          <el-input v-model="flags" placeholder="gi" class="flags-input" @keyup.enter="test" />
        </div>
      </div>

      <div class="tool-section">
        <div class="section-label">匹配标志</div>
        <el-checkbox-group v-model="flagList" @change="onFlagChange">
          <el-checkbox label="g">全局匹配 (g)</el-checkbox>
          <el-checkbox label="i">忽略大小写 (i)</el-checkbox>
          <el-checkbox label="m">多行模式 (m)</el-checkbox>
          <el-checkbox label="s">点号匹配换行 (s)</el-checkbox>
        </el-checkbox-group>
      </div>

      <div class="tool-section">
        <div class="section-label">测试文本</div>
        <el-input v-model="testText" type="textarea" :rows="6" placeholder="请输入要测试的文本..." />
      </div>

      <div class="action-bar">
        <el-button type="primary" :loading="loading" @click="test">测试匹配</el-button>
        <el-button @click="clear">清空</el-button>
      </div>

      <div v-if="errorMsg" class="tool-section">
        <div class="section-label">错误信息</div>
        <el-alert :title="errorMsg" type="error" show-icon :closable="false" />
      </div>

      <div v-if="result && !errorMsg" class="tool-section">
        <div class="section-label">
          匹配结果
          <span class="match-count">共 {{ result.totalMatches }} 个匹配</span>
        </div>
        <div class="highlight-area" v-html="highlightedHtml"></div>
        <div v-if="hasGroups" class="group-legend">
          <span class="legend-label">分组图例：</span>
          <span v-for="i in groupColorCount" :key="i" :class="['legend-item', 'legend-group-' + i]">分组 {{ i }}</span>
        </div>
      </div>

      <div v-if="result && result.matches && result.matches.length > 0 && !errorMsg" class="tool-section">
        <div class="section-label">匹配详情</div>
        <div class="match-detail-list">
          <div v-for="(match, index) in result.matches" :key="index" class="match-detail-item">
            <div class="match-header">
              <span class="match-index">匹配 #{{ index + 1 }}</span>
              <span class="match-position">位置: {{ match.start }} - {{ match.end }}</span>
            </div>
            <div class="match-value">
              <span class="label">完整匹配:</span>
              <span class="value match-full">{{ match.match }}</span>
            </div>
            <div v-if="match.groups && match.groups.length > 0" class="groups-list">
              <div v-for="group in match.groups" :key="group.index" class="group-item">
                <span class="label">分组 {{ group.index }}:</span>
                <span :class="['value', 'group-' + ((group.index - 1) % 5) + 1]">
                  {{ group.value != null ? group.value : '(未匹配)' }}
                </span>
                <span v-if="group.value != null" class="group-pos">
                  [{{ group.start }}, {{ group.end }})
                </span>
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

export default {
  name: 'RegexTool',
  data() {
    return {
      pattern: '',
      flags: 'g',
      flagList: ['g'],
      testText: '',
      result: null,
      highlightedHtml: '',
      loading: false,
      errorMsg: '',
      groupColorCount: 5
    }
  },
  computed: {
    hasGroups() {
      if (!this.result || !this.result.matches) return false
      return this.result.matches.some(m => m.groups && m.groups.length > 0 && m.groups.some(g => g.value != null))
    }
  },
  methods: {
    onFlagChange(val) {
      this.flags = val.join('')
    },
    async test() {
      if (!this.pattern.trim()) { this.$message.warning('请输入正则表达式'); return }
      if (!this.testText) { this.$message.warning('请输入测试文本'); return }
      this.loading = true
      this.errorMsg = ''
      this.result = null
      this.highlightedHtml = ''
      try {
        const res = await regexTest({
          pattern: this.pattern,
          flags: this.flags,
          text: this.testText
        })
        this.result = res.data
        this.buildHighlightedHtml()
      } catch (e) {
        this.errorMsg = e.response?.data?.message || e.message || '匹配失败'
      }
      this.loading = false
    },
    buildHighlightedHtml() {
      if (!this.result || !this.result.matches || this.result.matches.length === 0) {
        this.highlightedHtml = this.escapeHtml(this.testText).replace(/\n/g, '<br>')
        return
      }
      const text = this.testText
      const matches = this.result.matches
      let html = ''
      let lastIndex = 0

      matches.forEach((match, mIdx) => {
        if (match.start > lastIndex) {
          html += this.escapeHtml(text.substring(lastIndex, match.start))
        }
        const matchClass = 'hl-match hl-match-' + ((mIdx % 5) + 1)
        const innerHtml = this.buildMatchInnerHtml(match)
        html += `<span class="${matchClass}">${innerHtml}</span>`
        lastIndex = match.end
      })

      if (lastIndex < text.length) {
        html += this.escapeHtml(text.substring(lastIndex))
      }

      this.highlightedHtml = html.replace(/\n/g, '<br>')
    },
    buildMatchInnerHtml(match) {
      const matchStart = match.start
      const fullText = this.testText.substring(matchStart, match.end)
      const groups = (match.groups || []).filter(g => g.value != null && g.start >= matchStart && g.end <= match.end)

      if (groups.length === 0) {
        return this.escapeHtml(fullText)
      }

      const events = []
      groups.forEach(group => {
        const relStart = group.start - matchStart
        const relEnd = group.end - matchStart
        if (relStart >= 0 && relEnd <= fullText.length && relStart < relEnd) {
          events.push({ pos: relStart, type: 'start', groupIndex: group.index })
          events.push({ pos: relEnd, type: 'end', groupIndex: group.index })
        }
      })

      events.sort((a, b) => {
        if (a.pos !== b.pos) return a.pos - b.pos
        return a.type === 'end' ? -1 : 1
      })

      let html = ''
      let lastPos = 0
      const activeStack = []

      events.forEach(event => {
        if (event.pos > lastPos) {
          const segmentText = this.escapeHtml(fullText.substring(lastPos, event.pos))
          let wrapped = segmentText
          for (let i = activeStack.length - 1; i >= 0; i--) {
            const gIdx = activeStack[i]
            const colorIdx = ((gIdx - 1) % 5) + 1
            wrapped = `<span class="hl-group hl-group-${colorIdx}" data-group="${gIdx}">${wrapped}</span>`
          }
          html += wrapped
        }

        if (event.type === 'start') {
          activeStack.push(event.groupIndex)
        } else {
          const idx = activeStack.lastIndexOf(event.groupIndex)
          if (idx !== -1) {
            activeStack.splice(idx, 1)
          }
        }

        lastPos = event.pos
      })

      if (lastPos < fullText.length) {
        html += this.escapeHtml(fullText.substring(lastPos))
      }

      return html
    },
    escapeHtml(text) {
      const div = document.createElement('div')
      div.textContent = text
      return div.innerHTML
    },
    clear() {
      this.pattern = ''
      this.flags = 'g'
      this.flagList = ['g']
      this.testText = ''
      this.result = null
      this.highlightedHtml = ''
      this.errorMsg = ''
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
.regex-delimiter {
  font-size: 18px;
  color: var(--text-secondary);
  font-family: "SF Mono", "Fira Code", "Consolas", monospace;
}
.flags-input {
  width: 80px;
}
.match-count {
  font-size: 12px;
  color: var(--color-primary);
  font-weight: normal;
  margin-left: 8px;
}
.highlight-area {
  background: #FAFAF8;
  border: 1px solid var(--border-color);
  border-radius: var(--radius);
  padding: 16px;
  min-height: 80px;
  word-break: break-all;
  font-family: "SF Mono", "Fira Code", "Consolas", monospace;
  font-size: 13px;
  color: var(--text-primary);
  line-height: 1.8;
  white-space: pre-wrap;
}
.hl-match {
  padding: 1px 2px;
  border-radius: 3px;
  font-weight: 500;
}
.hl-match-1 { background: #FFF1E0; color: #8B4513; }
.hl-match-2 { background: #E8F6F8; color: #006666; }
.hl-match-3 { background: #F3E8F5; color: #663399; }
.hl-match-4 { background: #E8F8E8; color: #006400; }
.hl-match-5 { background: #FFE8EC; color: #8B0000; }

.hl-group {
  display: inline;
  border-radius: 2px;
}
.hl-group-1 { background-color: rgba(255, 165, 0, 0.35); box-shadow: inset 0 -2px 0 rgba(255, 140, 0, 0.6); }
.hl-group-2 { background-color: rgba(0, 191, 255, 0.3); box-shadow: inset 0 -2px 0 rgba(0, 139, 139, 0.6); }
.hl-group-3 { background-color: rgba(186, 85, 211, 0.3); box-shadow: inset 0 -2px 0 rgba(75, 0, 130, 0.6); }
.hl-group-4 { background-color: rgba(50, 205, 50, 0.3); box-shadow: inset 0 -2px 0 rgba(0, 100, 0, 0.6); }
.hl-group-5 { background-color: rgba(255, 105, 180, 0.3); box-shadow: inset 0 -2px 0 rgba(199, 21, 133, 0.6); }

.group-legend {
  margin-top: 12px;
  padding-top: 12px;
  border-top: 1px dashed var(--border-color);
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 10px;
}
.legend-label {
  font-size: 12px;
  color: var(--text-secondary);
}
.legend-item {
  font-size: 12px;
  padding: 2px 8px;
  border-radius: 3px;
  font-family: "SF Mono", "Fira Code", "Consolas", monospace;
}
.legend-group-1 { background: rgba(255, 165, 0, 0.35); color: #8B4513; }
.legend-group-2 { background: rgba(0, 191, 255, 0.3); color: #006666; }
.legend-group-3 { background: rgba(186, 85, 211, 0.3); color: #663399; }
.legend-group-4 { background: rgba(50, 205, 50, 0.3); color: #006400; }
.legend-group-5 { background: rgba(255, 105, 180, 0.3); color: #8B0000; }

.match-detail-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
  max-height: 400px;
  overflow-y: auto;
}
.match-detail-item {
  background: #FAFAF8;
  border: 1px solid var(--border-color);
  border-radius: var(--radius);
  padding: 12px 16px;
}
.match-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
  padding-bottom: 8px;
  border-bottom: 1px dashed var(--border-color);
}
.match-index {
  font-weight: 600;
  color: var(--text-primary);
  font-size: 13px;
}
.match-position {
  font-size: 12px;
  color: var(--text-secondary);
  font-family: "SF Mono", "Fira Code", "Consolas", monospace;
}
.match-value, .group-item {
  display: flex;
  align-items: center;
  gap: 10px;
  margin: 4px 0;
  font-size: 13px;
  flex-wrap: wrap;
}
.match-value .label, .group-item .label {
  color: var(--text-secondary);
  min-width: 70px;
  flex-shrink: 0;
}
.match-value .value, .group-item .value {
  font-family: "SF Mono", "Fira Code", "Consolas", monospace;
  padding: 1px 6px;
  border-radius: 3px;
  word-break: break-all;
}
.match-full { background: #F5F0EC; color: var(--text-primary); border: 1px solid var(--border-color); }
.group-1 { background: rgba(255, 165, 0, 0.35); color: #8B4513; }
.group-2 { background: rgba(0, 191, 255, 0.3); color: #006666; }
.group-3 { background: rgba(186, 85, 211, 0.3); color: #663399; }
.group-4 { background: rgba(50, 205, 50, 0.3); color: #006400; }
.group-5 { background: rgba(255, 105, 180, 0.3); color: #8B0000; }
.group-pos {
  font-size: 11px;
  color: var(--text-secondary);
  font-family: "SF Mono", "Fira Code", "Consolas", monospace;
  margin-left: auto;
}
.groups-list {
  margin-top: 6px;
  padding-left: 12px;
  border-left: 2px solid var(--border-color);
}
</style>
