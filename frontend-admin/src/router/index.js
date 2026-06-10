import Vue from 'vue'
import VueRouter from 'vue-router'

Vue.use(VueRouter)

const routes = [
  {
    path: '/',
    component: () => import('@/views/Layout.vue'),
    redirect: '/home',
    children: [
      {
        path: 'home',
        name: 'Home',
        component: () => import('@/views/Home.vue'),
        meta: { title: '首页' }
      },
      {
        path: 'tools/case-convert',
        name: 'CaseConvert',
        component: () => import('@/views/tools/CaseConvert.vue'),
        meta: { title: '大小写转换' }
      },
      {
        path: 'tools/base64',
        name: 'Base64',
        component: () => import('@/views/tools/Base64Tool.vue'),
        meta: { title: 'Base64 编解码' }
      },
      {
        path: 'tools/url-encode',
        name: 'UrlEncode',
        component: () => import('@/views/tools/UrlEncode.vue'),
        meta: { title: 'URL 编解码' }
      },
      {
        path: 'tools/hash',
        name: 'Hash',
        component: () => import('@/views/tools/HashTool.vue'),
        meta: { title: '哈希生成器' }
      },
      {
        path: 'tools/regex-tester',
        name: 'RegexTester',
        component: () => import('@/views/tools/RegexTester.vue'),
        meta: { title: '正则测试' }
      },
      {
        path: 'tools/word-to-pdf',
        name: 'WordToPdf',
        component: () => import('@/views/tools/WordToPdf.vue'),
        meta: { title: 'Word 转 PDF' }
      },
      {
        path: 'tools/aes',
        name: 'AES',
        component: () => import('@/views/tools/AesTool.vue'),
        meta: { title: 'AES 加解密' }
      },
      {
        path: 'tools/des',
        name: 'DES',
        component: () => import('@/views/tools/DesTool.vue'),
        meta: { title: 'DES 加解密' }
      },
      {
        path: 'tools/md5',
        name: 'MD5',
        component: () => import('@/views/tools/Md5Tool.vue'),
        meta: { title: 'MD5 摘要' }
      }
    ]
  }
]

const router = new VueRouter({
  routes
})

router.beforeEach((to, from, next) => {
  document.title = (to.meta.title || '在线工具箱') + ' - 在线工具箱'
  next()
})

export default router
