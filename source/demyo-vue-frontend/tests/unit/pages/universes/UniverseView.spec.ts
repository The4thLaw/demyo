import { axiosGet } from '@/helpers/axios'
import UniverseView from '@/pages/universes/UniverseView.vue'
import { flushPromises, shallowMount } from '@vue/test-utils'
import { describe, expect, it, vi } from 'vitest'
import type { Component } from 'vue'
import { createMemoryHistory, createRouter } from 'vue-router'
import { VAlert, VBtn } from 'vuetify/components'

vi.mock('@/helpers/axios')

describe('UniverseView.vue', () => {
	it.each([-1, 0, 4])('Shows the filtered link only when there are derivatives (count %i)', async count => {
		const router = createRouter({
			history: createMemoryHistory(),
			routes: [{ path: '/universes/:id/view', component: UniverseView as Component }]
		})
		await router.push('/universes/18/view')
		vi.mocked(axiosGet).mockReset()
			.mockResolvedValueOnce({ id: 18 })
			.mockResolvedValueOnce([])
			.mockResolvedValueOnce(count)

		const wrapper = shallowMount(UniverseView, { global: { plugins: [router], renderStubDefaultSlot: true } })
		await flushPromises()
		expect(axiosGet).toHaveBeenCalledWith('universes/18/derivatives/count', -1)
		const link = wrapper.findComponent(VBtn)
		expect(link.exists()).toBe(count > 0)
		expect(wrapper.findComponent(VAlert).exists()).toBe(count === 0)
		if (count > 0) {
			expect(link.props('to')).toEqual({ name: 'DerivativeIndex', query: { withUniverse: 18 } })
		}
	})
})
