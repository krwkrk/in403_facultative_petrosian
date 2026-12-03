import AuthService from '@/api/services/AuthService'

export default {
  namespaced: true,
  state: () => ({
    user: null,
    checked: false
  }),
  getters: {
    isAuthenticated: state => state.user !== null,
    username: state => (state.user ? state.user.username : ''),
    roles: state => (state.user ? state.user.roles : []),
    isAdmin: (state, getters) => getters.roles.includes('ROLE_Admin'),
    isUser: (state, getters) => getters.roles.includes('ROLE_User')
  },
  mutations: {
    SET_USER(state, user) {
      state.user = user
      state.checked = true
    },
    CLEAR_USER(state) {
      state.user = null
      state.checked = true
    }
  },
  actions: {
    async fetchCurrentUser({ commit }) {
      try {
        const { data } = await AuthService.me()
        if (data && data.username) {
          commit('SET_USER', data)
        } else {
          commit('CLEAR_USER')
        }
      } catch (e) {
        commit('CLEAR_USER')
      }
    },
    async ensureChecked({ state, dispatch }) {
      if (!state.checked) {
        await dispatch('fetchCurrentUser')
      }
    },
    async login({ dispatch, getters }, { username, password }) {
      await AuthService.login(username, password)
      await dispatch('fetchCurrentUser')
      if (!getters.isAuthenticated) {
        throw new Error('Не вдалося отримати дані користувача.')
      }
    },
    async logout({ commit }) {
      try {
        await AuthService.logout()
      } finally {
        commit('CLEAR_USER')
        commit('teachers/RESET', null, { root: true })
        commit('students/RESET', null, { root: true })
        commit('courses/RESET', null, { root: true })
      }
    },
    register(context, { username, password }) {
      return AuthService.register(username, password)
    }
  }
}
