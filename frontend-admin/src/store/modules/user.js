import { login, getUserInfo, logout } from '@/api/auth'

const TOKEN_KEY = 'toolbox_token'

const state = {
  token: localStorage.getItem(TOKEN_KEY) || '',
  userInfo: null
}

const mutations = {
  SET_TOKEN(state, token) {
    state.token = token
    localStorage.setItem(TOKEN_KEY, token)
  },
  SET_USER_INFO(state, info) {
    state.userInfo = info
  },
  CLEAR_USER(state) {
    state.token = ''
    state.userInfo = null
    localStorage.removeItem(TOKEN_KEY)
  }
}

const actions = {
  async login({ commit }, loginForm) {
    const res = await login(loginForm)
    commit('SET_TOKEN', res.data.token)
    commit('SET_USER_INFO', {
      userId: res.data.userId,
      username: res.data.username,
      nickname: res.data.nickname,
      role: res.data.role
    })
    return res.data
  },
  async getInfo({ commit, state }) {
    if (!state.token) return null
    try {
      const res = await getUserInfo()
      commit('SET_USER_INFO', res.data)
      return res.data
    } catch (e) {
      commit('CLEAR_USER')
      return null
    }
  },
  async logout({ commit }) {
    try { await logout() } catch (e) { /* ignore */ }
    commit('CLEAR_USER')
  }
}

export default {
  namespaced: true,
  state,
  mutations,
  actions
}
