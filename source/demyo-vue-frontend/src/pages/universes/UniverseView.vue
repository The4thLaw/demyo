<template>
	<v-container>
		<AppTasks v-if="!loading" v-model="appTasksMenu">
			<AppTask
				:label="$t('quickTasks.edit.universe')" :to="`/universes/${universe.id}/edit`"
				icon="mdi-earth dem-overlay-edit"
			/>
			<AppTask
				:label="$t('quickTasks.add.images.to.universe')"
				icon="mdi-camera dem-overlay-add"
				@click="appTasksMenu = false; dndDialog = true"
			/>
			<AppTask
				:label="$t('quickTasks.delete.universe')"
				:confirm="$t('quickTasks.delete.universe.confirm')"
				icon="mdi-earth dem-overlay-delete"
				@cancel="appTasksMenu = false"
				@confirm="deleteModel"
			/>
		</AppTasks>
		<DnDImage
			v-model="dndDialog" main-image-label="field.Universe.logo"
			other-images-label="field.Universe.images" @save="saveDndImages"
		/>

		<SectionCard :loading="loading" :image="universe.logo" :title="universe.identifyingName">
			<FieldValue :value="universe.website" label-key="field.Universe.website" type="url" />
			<FieldValue :value="universe.description" label-key="field.Universe.description" type="rich-text" />
			<v-btn
				v-if="universe.id && derivativeCount > 0"
				:to="{ name: 'DerivativeIndex', query: { withUniverse: universe.id } }"
				prepend-icon="mdi-image-frame" color="secondary" variant="outlined"
				class="mt-1 h-auto" min-height="44" max-width="100%"
			>
				<span class="text-high-emphasis text-wrap">
					{{ $t('page.Universe.viewDerivatives', derivativeCount) }}
				</span>
			</v-btn>
			<v-alert
				v-if="derivativeCount === 0"
				border="start" type="info" class="mt-1" variant="outlined"
			>
				<span class="text-high-emphasis">{{ $t('page.Universe.noDerivatives') }}</span>
			</v-alert>
		</SectionCard>

		<SectionCard
			v-if="loading || albumCount > 0"
			:loading="loading"
			:title="$t('page.Universe.content', albumCount)"
		>
			<AlbumTextList :albums="albums" />
		</SectionCard>

		<SectionCard v-if="hasImages" :loading="loading" :title="$t('page.Universe.gallery')">
			<GalleryIndex :items="universe.images" :keyboard-navigation="false">
				<template #default="slotProps">
					<router-link :to="`/images/${slotProps.item.id}/view`">
						{{ slotProps.item.identifyingName }}
					</router-link>
				</template>
			</GalleryIndex>
		</SectionCard>
	</v-container>
</template>

<script setup lang="ts">
import { useDndImages } from '@/composables/dnd-images'
import { useSimpleView } from '@/composables/model-view'
import universeService from '@/services/universe-service'

const albums = ref([] as Album[])
const derivativeCount = ref(-1)

async function fetchData(id: number): Promise<Universe> {
	const [model, contents, count] = await Promise.all([
		universeService.findById(id),
		universeService.getUniverseContents(id),
		universeService.countDerivatives(id)
	])
	albums.value = contents
	derivativeCount.value = count
	return model
}

const { model: universe, loading, loadData, appTasksMenu, deleteModel } = useSimpleView(fetchData, universeService,
	'quickTasks.delete.universe.confirm.done', 'UniverseIndex')

const hasImages = computed(() => universe.value.images?.length)
const albumCount = computed(() => albums.value.length)

const { dndDialog, saveDndImages } = useDndImages(
	async (data: FilePondData) => universeService.saveFilepondImages(
		universe.value.id, data.mainImage, data.otherImages),
	loadData
)
</script>
