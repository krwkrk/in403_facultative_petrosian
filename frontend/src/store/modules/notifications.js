let nextId = 1

export default {
  namespaced: true,
  state: () => ({
    items: []
  }),
  mutations: {
    ADD(state, item) {
      state.items.push(item)
    },
    REMOVE(state, id) {
      state.items = state.items.filter(item => item.id !== id)
    }
  },
  actions: {
    show({ commit }, { type = 'success', text }) {
      const id = nextId++
      commit('ADD', { id, type, text })
      setTimeout(() => commit('REMOVE', id), 4500)
    },
    success({ dispatch }, text) {
      dispatch('show', { type: 'success', text })
    },
    error({ dispatch }, text) {
      dispatch('show', { type: 'danger', text })
    }
  }
}
