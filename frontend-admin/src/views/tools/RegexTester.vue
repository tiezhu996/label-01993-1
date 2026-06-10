<template>
  <div class="tool-page">
    <h2 class="page-title">正则测试工具</h2>
    <p class="page-desc">在线测试正则表达式，支持匹配结果展示和捕获分组高亮，常用标志位 g(全局) i(忽略大小写) m(多行) s(点号匹配换行)。</p>

    <div class="page-card">
      <div class="tool-section">
        <div class="section-label">正则表达式</div>
        <div class="regex-input-row">
          <span class="regex-delimiter">/</span>
          <el-input v-model="pattern" placeholder="输入正则表达式..." />
          <span class="regex-delimiter">/</span>
          <el-input v-model="flags" placeholder="flags" class="flags-input" maxlength="4" />
        </div>
      </div>

      <div class="tool-section">
        <div class="section-label">标志位快捷选择</div>
        <el-checkbox-group v-model="flagOptions">
          <el-checkbox label="g">全局匹配 (g)</el-checkbox>
          <el-checkbox label="i">忽略大小写 (i)</el-checkbox>
          <el-checkbox label="m">多行模式 (m)</el-checkbox>
          <el-checkbox label="s">点号匹配换行 (s)</el-checkbox>
        </el-checkbox-group>
      </div>

      <div class="tool-section">
        <div class="section-label">测试文本</div>
        <el-input v-model="testText" type="textarea" :rows="8" placeholder="输入要测试的文本..." />
      </div>

      <div class="action-bar">
        <el-button type="primary" :loading="loading" @click="testRegex">测试匹配</el-button>
        <el-button @click="clearAll">清空</el-button>
        <el-button v-if="result" @click="copyHighlighted">复制高亮文本</el-button>
      </div>

      <div v-if="result" class="result-container">
        <div class="tool-section">
          <div class="section-label">
            匹配结果
            <el-tag size="mini" type="primary" style="margin-left: 8px">共 {{ result.matchCount }} 个匹配</el-tag>
            <el-tag v-if="result.groupCount > 0" size="mini" style="margin-left: 4px">{{ result.groupCount }} 个分组</el-tag>
          </div>
          <div class="highlighted-text result-area" v-html="highlightedText"></div>
        </div>

        <div v-if="result.matches && result.matches.length > 0" class="tool-section">
          <div class="section-label">匹配详情</div>
          <div class="match-list">
            <div v-for="(match, idx) in result.matches" :key="idx" class="match-item">
              <div class="match-header">
                <span class="match-index">匹配 #{{ idx + 1 }}</span>
                <span class="match-pos">位置: {{ match.start }} - {{ match.end }}</span>
              </div>
              <div class="match-content">
                <span class="match-label">完整匹配:</span>
                <code class="match-code match-full">{{ match.match || '(空匹配)' }}</code>
              </div>
              <div v-if="match.groups && match.groups.length > 0" class="groups-container">
                <div v-for="(group, gIdx) in match.groups" :key="gIdx" class="group-item">
                  <span class="group-label" :style="{ backgroundColor: groupColors[gIdx % groupColors.length] }">分组 {{ group.index }}</span>
                  <code class="group-code" :style="{ borderLeftColor: groupColors[gIdx % groupColors.length] }">
                    {{ group.value !== null ? group.value : '(未捕获)' }}
                  </code>
                  <span v-if="group.value !== null" class="group-pos">位置: {{ group.start }} - {{ group.end }}</span>
                </div>
              </div>
            </div>
          </div>
        </div>

        <div v-else class="no-match">
          <i class="el-icon-warning-outline"></i>
          <span>没有找到匹配项</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { regexTest } from '@/api/tools'

export default {
  name: 'RegexTester',
  data() {
    return {
      pattern: '',
      flags: '',
      flagOptions: ['g'],
      testText: '',
      result: null,
      highlightedText: '',
      loading: false,
      groupColors: ['#B99E8D', '#96B8A7', '#D4A574', '#A7B8C9', '#C9A7B8', '#B8C9A7', '#C9B8A7']
    }
  },
  watch: {
    flagOptions: {
      handler(val) {
        this.flags = val.join('')
      },
      immediate: true
    },
    flags(val) {
      const opts = []
      if (val.includes('g')) opts.push('g')
      if (val.includes('i')) opts.push('i')
      if (val.includes('m')) opts.push('m')
      if (val.includes('s')) opts.push('s')
      this.flagOptions = opts
    }
  },
  methods: {
    async testRegex() {
      if (!this.pattern.trim()) {
        this.$message.warning('请输入正则表达式')
        return
      }
      this.loading = true
      try {
        const res = await regexTest({
          pattern: this.pattern,
          text: this.testText,
          flags: this.flags
        })
        this.result = res.data
        this.buildHighlightedText()
      } catch (e) {
        this.result = null
      }
      this.loading = false
    },
    buildHighlightedText() {
      if (!this.result || !this.result.matches || this.result.matches.length === 0) {
        this.highlightedText = this.escapeHtml(this.testText)
        return
      }

      const text = this.testText
      const allSegments = []

      for (const match of this.result.matches) {
        if (match.start !== match.end) {
          allSegments.push({
            start: match.start,
            end: match.end,
            type: 'full'
          })
        }
        if (match.groups) {
          for (const group of match.groups) {
            if (group.value !== null && group.start !== group.end) {
              const colorIdx = (group.index - 1) % this.groupColors.length
              allSegments.push({
                start: group.start,
                end: group.end,
                type: 'group',
                color: this.groupColors[colorIdx],
                groupIdx: group.index
              })
            }
          }
        }
      }

      const events = []
      allSegments.forEach(seg => {
        events.push({ pos: seg.start, type: 'open', seg })
        events.push({ pos: seg.end, type: 'close', seg })
      })

      events.sort((a, b) => {
        if (a.pos !== b.pos) return a.pos - b.pos
        if (a.type === 'close' && b.type === 'open') return -1
        if (a.type === 'open' && b.type === 'close') return 1
        return 0
      })

      let html = ''
      let cursor = 0
      const activeStack = []

      for (const evt of events) {
        if (evt.pos > cursor && evt.pos <= text.length) {
          html += this.escapeHtml(text.substring(cursor, evt.pos))
        }

        if (evt.type === 'open') {
          if (evt.pos < text.length) {
            if (evt.seg.type === 'full') {
              html += '<mark class="hl-match">'
            } else {
              html += `<span class="hl-group" style="background-color: ${evt.seg.color}60; border-bottom: 2px solid ${evt.seg.color};">`
            }
            activeStack.push(evt.seg)
          }
        } else {
          const tempStack = []
          let found = null
          while (activeStack.length > 0) {
            const top = activeStack.pop()
            if (top === evt.seg) {
              found = top
              break
            } else {
              tempStack.push(top)
              html += top.type === 'full' ? '</mark>' : '</span>'
            }
          }
          if (found) {
            html += found.type === 'full' ? '</mark>' : '</span>'
          }
          while (tempStack.length > 0) {
            const seg = tempStack.pop()
            if (seg.type === 'full') {
              html += '<mark class="hl-match">'
            } else {
              html += `<span class="hl-group" style="background-color: ${seg.color}60; border-bottom: 2px solid ${seg.color};">`
            }
            activeStack.push(seg)
          }
        }

        if (evt.pos <= text.length) {
          cursor = evt.pos
        }
      }

      if (cursor < text.length) {
        html += this.escapeHtml(text.substring(cursor))
      }

      this.highlightedText = html
    },
    escapeHtml(str) {
      if (!str) return ''
      return str
        .replace(/&/g, '&amp;')
        .replace(/</g, '&lt;')
        .replace(/>/g, '&gt;')
        .replace(/"/g, '&quot;')
        .replace(/'/g, '&#039;')
        .replace(/\n/g, '<br>')
    },
    clearAll() {
      this.pattern = ''
      this.testText = ''
      this.result = null
      this.highlightedText = ''
    },
    copyHighlighted() {
      const text = this.testText
      navigator.clipboard.writeText(text).then(() => {
        this.$message.success('文本已复制')
      })
    }
  }
}
</script>

<style scoped>
.regex-input-row {
  display: flex;
  align-items: center;
  gap: 8px;
}
.regex-delimiter {
  font-family: "SF Mono", "Fira Code", "Consolas", monospace;
  font-size: 18px;
  color: var(--color-primary);
  font-weight: 600;
}
.flags-input {
  width: 100px !important;
  flex-shrink: 0;
}
.result-container {
  margin-top: 8px;
}
.highlighted-text {
  white-space: pre-wrap;
  word-break: break-all;
}
.hl-match {
  background-color: rgba(185, 158, 141, 0.18);
  border-radius: 2px;
  padding: 1px 0;
}
.hl-group {
  border-radius: 2px;
  padding: 1px 2px;
  margin: 0 -2px;
}
.match-list {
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
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}
.match-index {
  font-weight: 600;
  color: var(--color-primary);
  font-size: 13px;
}
.match-pos {
  font-size: 12px;
  color: var(--text-secondary);
  font-family: "SF Mono", "Fira Code", "Consolas", monospace;
}
.match-content {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  margin-bottom: 8px;
}
.match-label {
  font-size: 13px;
  color: var(--text-secondary);
  flex-shrink: 0;
}
.match-code {
  font-family: "SF Mono", "Fira Code", "Consolas", monospace;
  font-size: 13px;
  padding: 2px 6px;
  background: #fff;
  border: 1px solid var(--border-color);
  border-radius: 4px;
  word-break: break-all;
}
.match-full {
  background: rgba(185, 158, 141, 0.15);
  border-color: rgba(185, 158, 141, 0.4);
}
.groups-container {
  display: flex;
  flex-direction: column;
  gap: 6px;
  padding-left: 12px;
  border-left: 2px solid var(--border-color);
  margin-top: 8px;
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
}
.group-code {
  font-family: "SF Mono", "Fira Code", "Consolas", monospace;
  font-size: 12px;
  padding: 1px 8px;
  background: #fff;
  border: 1px solid var(--border-color);
  border-left-width: 3px;
  border-radius: 0 4px 4px 0;
}
.group-pos {
  font-size: 11px;
  color: var(--text-secondary);
  font-family: "SF Mono", "Fira Code", "Consolas", monospace;
}
.no-match {
  text-align: center;
  padding: 32px;
  color: var(--text-secondary);
}
.no-match i {
  font-size: 24px;
  margin-right: 8px;
}
</style>
