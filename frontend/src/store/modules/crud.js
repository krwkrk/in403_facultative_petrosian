export default function createCrudModule(service) {
  return {
    namespaced: true,
    state: () => ({
      items: [],
      loading: false,
      loaded: false
    }),
    getters: {
      items: state => state.items,
      byId: state => id => state.items.find(item => item.id === Number(id)) || null,
      count: state => state.items.length
    },
    mutations: {
      SET_LOADING(state, value) {
        state.loading = value
      },
      SET_ITEMS(state, items) {
        state.items = items
        state.loaded = true
      },
      UPSERT(state, item) {
        const index = state.items.findIndex(existing => existing.id === item.id)
        if (index === -1) {
          state.items.push(item)
        } else {
          state.items.splice(index, 1, item)
        }
      },
      REMOVE(state, id) {
        state.items = state.items.filter(item => item.id !== id)
      },
      RESET(state) {
        state.items = []
        state.loaded = false
        state.loading = false
      }
    },
    actions: {
      async fetchAll({ commit, state }, { force = false } = {}) {
        if (state.loaded && !force) {
          return state.items
        }
        commit('SET_LOADING', true)
        try {
          const { data } = await service.findAll()
          const items = Array.isArray(data) ? data : []
          commit('SET_ITEMS', items.sort((a, b) => a.id - b.id))
          return items
        } finally {
          commit('SET_LOADING', false)
        }
      },
      async fetchOne({ commit }, id) {
        const { data } = await service.findById(id)
        if (data && data.id) {
          commit('UPSERT', data)
          return data
        }
        return null
      },
      async create({ commit }, payload) {
        const { data } = await service.save(payload)
        commit('UPSERT', data)
        return data
      },
      async update({ commit }, { id, payload }) {
        const { data } = await service.update(id, payload)
        if (!data || !data.id) {
          throw new Error('Запис не знайдено.')
        }
        commit('UPSERT', data)
        return data
      },
      async remove({ commit }, id) {
        await service.delete(id)
        commit('REMOVE', id)
      }
    }
  }
}
