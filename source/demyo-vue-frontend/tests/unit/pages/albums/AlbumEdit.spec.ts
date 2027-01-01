/* eslint-disable @typescript-eslint/no-unsafe-member-access */
/* eslint-disable @typescript-eslint/no-explicit-any */
import AlbumEdit from '@/pages/albums/AlbumEdit.vue'
import type { VueWrapper } from '@vue/test-utils'
import { mount } from '@vue/test-utils'
import { assert, beforeEach, describe, expect, it, vi } from 'vitest'
import { ref } from 'vue'

vi.mock('vue-router', () => ({
	useRoute: (): any => ({})
}))

vi.mock('@/composables/model-edit', () => ({
	useSimpleEdit: (): any => ({
		model: ref({
			id: undefined,
			series: {},
			universe: {},
			publisher: {},
			binding: {},
			collection: {},
			cover: {},
			firstEditionDate: new Date('2024-01-01')
		}),
		save: vi.fn(),
		reset: vi.fn(),
		loadData: vi.fn(),
		formRef: ref(null)
	})
}))

vi.mock('@/components/forms/RichTextEditor.vue', () => ({
	default: {
		render: (): any => '[RichTextEditorStub]',
		inheritAttrs: false
	}
}))

describe('AlbumEdit.vue', () => {
	let wrapper: VueWrapper<unknown, any>

	beforeEach(() => {
		vi.resetAllMocks()

		wrapper = mount(AlbumEdit)
	})

	it('Load the data', () => {
		const html = wrapper.html()
		expect(html).toMatch(/<input [^>]* value="[^"]*Jan 01 2024/)
	})

	it('Edits and clears the original publication date independently', async () => {
		const original = wrapper.findAllComponents({ name: 'VTextField' })
			.find(field => field.props('label') === 'field.Album.originalPublicationDate')
		assert.isDefined(original)
		const input = original.get('input[type="date"]')
		wrapper.vm.album.currentEditionDate = '2023-12-01'
		await input.setValue('1980-02-29')
		expect(wrapper.vm.album.originalPublicationDate).toBe('1980-02-29')
		expect(wrapper.vm.album.currentEditionDate).toBe('2023-12-01')

		await input.setValue('')
		expect(wrapper.vm.album.originalPublicationDate).toBeFalsy()
		expect(wrapper.vm.album.currentEditionDate).toBe('2023-12-01')
	})

	it('Save the form', async () => {
		const saveBtn = wrapper.findComponent('.c-FormActions__submit')
		await saveBtn.trigger('click')
		expect(wrapper.vm.save).toHaveBeenCalled()
	})

	it('Reset the form', async () => {
		const resetBtn = wrapper.findComponent('.c-FormActions__reset')
		await resetBtn.trigger('click')
		expect(wrapper.vm.reset).toHaveBeenCalled()
	})
})
