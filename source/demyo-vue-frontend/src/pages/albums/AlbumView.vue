<template>
	<v-container fluid>
		<Teleport v-if="!loading" to="#teleport-appBarAddons">
			<FavouriteButton :model-id="album.id" type="Album" />
		</Teleport>

		<AppTasks v-if="!loading" v-model="appTasksMenu">
			<AppTask
				:label="$t('quickTasks.edit.album')"
				:to="`/albums/${album.id}/edit`"
				icon="mdi-book-open-variant dem-overlay-edit"
			/>
			<AppTask
				:label="$t('quickTasks.add.images.to.album')"
				icon="mdi-camera dem-overlay-add"
				@click="appTasksMenu = false; dndDialog = true"
			/>
			<AppTask
				v-if="!isInReadingList"
				:label="$t('quickTasks.add.album.to.readingList')"
				icon="mdi-library dem-overlay-add"
				@click="appTasksMenu = false; addToReadingList()"
			/>
			<AppTask
				:label="$t('quickTasks.add.derivative.to.album')"
				:to="{ name: 'DerivativeAdd', query: derivativeQuery }"
				icon="mdi-image-frame dem-overlay-add"
			/>
			<AppTask
				v-if="!loading && derivativeCount <= 0"
				:label="$t('quickTasks.delete.album')"
				:confirm="$t('quickTasks.delete.album.confirm')"
				icon="mdi-book-open-variant dem-overlay-delete"
				@cancel="appTasksMenu = false"
				@confirm="deleteModel"
			/>
		</AppTasks>
		<DnDImage
			v-model="dndDialog" main-image-label="field.Album.cover"
			other-images-label="field.Album.images" @save="saveDndImages"
		/>

		<SectionCard :loading="loading" :image="album.cover" :title="album.identifyingName">
			<div class="dem-fieldset">
				<div v-if="album.originalTitle" class="c-AlbumView__originalTitle">
					({{ album.originalTitle }})
				</div>
				<v-row>
					<v-col v-if="album.series.id" cols="12" md="6">
						<FieldValue :label="$t('field.Album.series')">
							<ModelLink :model="album.series" view="SeriesView" />
						</FieldValue>
					</v-col>
					<v-col v-if="album.universe.id" cols="12" md="6">
						<FieldValue :label="$t('field.Album.universe')">
							<ModelLink :model="album.universe" view="UniverseView" />
						</FieldValue>
					</v-col>
				</v-row>
				<v-row>
					<v-col v-if="bookTypeManagement" cols="12" md="6">
						<FieldValue :label="$t('field.Album.bookType')">
							<ModelLink :model="album.bookType" view="BookTypeView" />
						</FieldValue>
					</v-col>
					<v-col v-if="album.genres && album.genres.length > 0" cols="12" md="6">
						<FieldValue :label="$t('field.Taxonomized.genres', album.genres.length)">
							<TaxonLink :model="album.genres" />
						</FieldValue>
					</v-col>
					<v-col v-if="album.tags && album.tags.length > 0" cols="12">
						<FieldValue :label="$t('field.Taxonomized.tags', album.tags.length)">
							<TaxonLink :model="album.tags" />
						</FieldValue>
					</v-col>
				</v-row>
			</div>

			<div class="dem-fieldset">
				<v-row>
					<v-col v-if="album.publisher.id" cols="12" md="6">
						<FieldValue :label="$t('field.Album.publisher', 1)">
							<ModelLink :model="album.publisher" view="PublisherView" />
						</FieldValue>
					</v-col>
					<v-col v-if="album.collection.id" cols="12" md="6">
						<FieldValue :label="$t('field.Album.collection')">
							<ModelLink :model="album.collection" view="CollectionView" />
						</FieldValue>
					</v-col>
				</v-row>
			</div>

			<div v-if="hasAuthors" class="dem-fieldset">
				<v-row>
					<FieldValue
						:value="authorOrigins" label-key="field.Album.origin" type="text"
						cols="12" md="6"
					/>
					<v-col v-if="album.writers && album.writers.length" cols="12" md="6">
						<FieldValue
							:label="$t(`field.Album.writers.${album.bookType.labelType}`, album.writers.length)"
						>
							<ModelLink :model="album.writers" view="AuthorPseudonym" />
						</FieldValue>
					</v-col>
					<v-col v-if="album.artists && album.artists.length" cols="12" md="6">
						<FieldValue
							:label="$t(`field.Album.artists.${album.bookType.labelType}`, album.artists.length)"
						>
							<ModelLink :model="album.artists" view="AuthorPseudonym" />
						</FieldValue>
					</v-col>
					<v-col v-if="album.colorists && album.colorists.length" cols="12" md="6">
						<FieldValue :label="$t('field.Album.colorists', album.colorists.length)">
							<ModelLink :model="album.colorists" view="AuthorPseudonym" />
						</FieldValue>
					</v-col>
					<v-col v-if="album.inkers && album.inkers.length" cols="12" md="6">
						<FieldValue :label="$t('field.Album.inkers', album.inkers.length)">
							<ModelLink :model="album.inkers" view="AuthorPseudonym" />
						</FieldValue>
					</v-col>
					<v-col v-if="album.translators && album.translators.length" cols="12" md="6">
						<FieldValue :label="$t('field.Album.translators', album.translators.length)">
							<ModelLink :model="album.translators" view="AuthorPseudonym" />
						</FieldValue>
					</v-col>
					<v-col v-if="album.coverArtists && album.coverArtists.length" cols="12" md="6">
						<FieldValue :label="$t('field.Album.coverArtists', album.coverArtists.length)">
							<ModelLink :model="album.coverArtists" view="AuthorPseudonym" />
						</FieldValue>
					</v-col>
				</v-row>
			</div>

			<div v-if="album.location" class="dem-fieldset">
				<v-row>
					<FieldValue :value="album.location" :cols="12" type="text" label-key="field.Album.location" />
				</v-row>
			</div>
		</SectionCard>

		<SectionCard
			v-if="hasDateOrIsbn || hasPhysicalData || hasAnyPrice"
			:loading="loading" :subtitle="$t('page.Album.aboutEdition')"
		>
			<div v-if="hasDateOrIsbn" class="dem-fieldset">
				<v-row>
					<v-col v-if="originalPublicationDate" cols="12" md="4">
						<FieldValue :label="$t('field.Album.originalPublicationDate')">
							{{ $d(originalPublicationDate, 'long') }}
						</FieldValue>
					</v-col>
					<v-col v-if="album.firstEditionDate" cols="12" md="4">
						<FieldValue
							v-if="album.currentEditionDate === album.firstEditionDate"
							:label="$t('field.Album.currentEditionDate')"
						>
							{{ $d(new Date(album.firstEditionDate), 'long') }}
							{{ $t(album.markedAsFirstEdition
								? 'field.Album.markedAsFirstEdition.view'
								: 'field.Album.isFirstEdition') }}
						</FieldValue>
						<FieldValue v-else :label="$t('field.Album.firstEditionDate')">
							{{ $d(new Date(album.firstEditionDate), 'long') }}
						</FieldValue>
					</v-col>
					<v-col
						v-if="album.currentEditionDate && album.currentEditionDate !== album.firstEditionDate"
						cols="12" md="4"
					>
						<FieldValue :label="$t('field.Album.currentEditionDate')">
							{{ $d(new Date(album.currentEditionDate), 'long') }}
						</FieldValue>
					</v-col>
					<v-col v-if="album.printingDate" cols="12" md="4">
						<FieldValue :label="$t('field.Album.printingDate')">
							{{ $d(new Date(album.printingDate), 'long') }}
						</FieldValue>
					</v-col>
					<v-col v-if="album.acquisitionDate" cols="12" md="4">
						<FieldValue :label="$t('field.Album.acquisitionDate')">
							{{ $d(new Date(album.acquisitionDate), 'long') }}
						</FieldValue>
					</v-col>
					<v-col v-if="album.wishlist" cols="12" md="4">
						<FieldValue :label="$t('field.Album.wishlist.view')">
							{{ $t('field.Album.wishlist.value.true') }}
						</FieldValue>
					</v-col>
					<v-col v-if="album.isbn" cols="12" md="4">
						<FieldValue :label="$t('field.Album.isbn')">
							{{ album.isbn }}
						</FieldValue>
					</v-col>
				</v-row>
			</div>

			<div v-if="hasPhysicalData" class="dem-fieldset">
				<v-row>
					<v-col cols="12" md="4">
						<FieldValue v-if="album.binding.id" :label="$t('field.Album.binding')">
							<ModelLink :model="album.binding" view="BindingView" />
						</FieldValue>
					</v-col>

					<v-col v-if="sizeSpec" cols="12" md="4">
						<FieldValue :label="$t('field.Album.size')">
							{{ sizeSpec }}
						</FieldValue>
					</v-col>

					<template v-if="!sizeSpec">
						<v-col cols="12" md="4">
							<FieldValue v-if="album.height" :label="$t('field.Album.height')">
								{{ album.height }}
							</FieldValue>
						</v-col>
						<v-col cols="12" md="4">
							<FieldValue v-if="album.width" :label="$t('field.Album.width')">
								{{ album.width }}
							</FieldValue>
						</v-col>
					</template>

					<v-col v-if="album.pages" cols="12" md="4">
						<FieldValue :label="$t(`field.Album.pages.${album.bookType.labelType}`)">
							{{ album.pages }}
						</FieldValue>
					</v-col>
				</v-row>
			</div>

			<div v-if="hasAnyPrice" class="dem-fieldset">
				<v-row>
					<v-col v-if="album.purchasePrice" cols="12" md="6">
						<FieldValue :label="$t('field.Album.purchasePrice')">
							{{ qualifiedPurchasePrice }}
						</FieldValue>
					</v-col>
					<v-col v-if="hasPrices" cols="12" md="6">
						<PriceTable :prices="album.prices" model-name="Album" />
					</v-col>
				</v-row>
			</div>
		</SectionCard>

		<SectionCard v-if="album.summary || album.comment">
			<FieldValue :value="album.summary" type="rich-text" label-key="field.Album.summary" />
			<FieldValue :value="album.comment" type="rich-text" label-key="field.Album.comment" />
		</SectionCard>

		<SectionCard v-if="hasImages" :loading="loading" :title="$t('page.Album.gallery')">
			<GalleryIndex :items="album.images" :keyboard-navigation="false">
				<template #default="slotProps">
					<router-link :to="`/images/${slotProps.item.id}/view`">
						{{ slotProps.item.identifyingName }}
					</router-link>
				</template>
			</GalleryIndex>
		</SectionCard>

		<SectionCard
			v-if="derivativeCount > 0" ref="derivative-section" v-intersect="loadDerivatives"
			:title="$t('field.Album.derivatives')"
		>
			<div v-if="derivativesLoading" class="text-center">
				<v-progress-circular indeterminate color="primary" size="64" />
			</div>
			<!-- @vue-generic {Derivative} -->
			<GalleryIndex
				:items="derivatives" image-path="mainImage" bordered
				:keyboard-navigation="false"
				@page-change="derivativeSection?.$el.scrollIntoView()"
			>
				<template #default="slotProps">
					<router-link :to="`/derivatives/${slotProps.item.id}/view`">
						<div v-if="slotProps.item.album">
							{{ slotProps.item.album.title }}
						</div>
						<div v-if="slotProps.item.source">
							{{ slotProps.item.source.identifyingName }}
						</div>
					</router-link>
				</template>
			</GalleryIndex>
		</SectionCard>

		<Fab v-if="isInReadingList" icon="mdi-library dem-overlay-check" @click="markAsRead" />
	</v-container>
</template>

<script setup lang="ts">
import GalleryIndex from '@/components/generic/GalleryIndex.vue'
import { useCurrency } from '@/composables/currency'
import { useDndImages } from '@/composables/dnd-images'
import { useSimpleView } from '@/composables/model-view'
import albumService from '@/services/album-service'
import bookTypeService from '@/services/book-type-service'
import derivativeService from '@/services/derivative-service'
import readerService from '@/services/reader-service'
import { useReaderStore } from '@/stores/reader'
import sortedIndexOf from 'lodash/sortedIndexOf'
import { useTemplateRef } from 'vue'
import { useAuthorCountries } from '../../helpers/countries'

const derivativeCount = ref(-1)
const inhibitObserver = ref(true)
const derivativesLoading = ref(false)
const derivatives = ref([] as Derivative[])
const derivativeSection = useTemplateRef<typeof GalleryIndex>('derivative-section')
const bookTypeManagement = ref(false)

async function fetchData(id: number): Promise<Album> {
	const btmP = bookTypeService.isManagementEnabled()
	const dcPromise = albumService.countDerivatives(id)
	const albumP = albumService.findById(id)
	derivativeCount.value = await dcPromise
	bookTypeManagement.value = await btmP

	// If we enable the v-intersect observer immediately, it will be triggered on page load as well
	// Probably because the page fills too slowly
	setTimeout(() => {
		inhibitObserver.value = false
	}, 500)

	return albumP
}

const { model: album, loading, appTasksMenu, deleteModel, loadData }
	= useSimpleView(fetchData, albumService,
		'quickTasks.delete.album.confirm.done', 'AlbumIndex',
		a => a.title)

const originAuthors = computed(() => [
	...album.value.writers || [],
	...album.value.artists || [],
	...album.value.colorists || [],
	...album.value.inkers || [],
	...album.value.coverArtists || []
])
const allAuthors = computed(() => [
	...originAuthors.value,
	...album.value.translators || []
])
const hasAuthors = computed(() => allAuthors.value.length > 0)
const authorOrigins = useAuthorCountries(originAuthors)

const hasPrices = computed(() => album.value.prices?.length)
const hasAnyPrice = computed(() => !!hasPrices.value || !!album.value.purchasePrice)
const hasImages = computed(() => album.value.images?.length)

const sizeSpec = computed(() => {
	if (album.value.width && album.value.height) {
		return `${album.value.width} × ${album.value.height}`
	}

	return null
})
const hasPhysicalData = computed(() => !!album.value.binding?.id || !!sizeSpec.value || !!album.value.pages)

const originalPublicationDate = computed(() =>
	album.value.originalPublicationDate ? new Date(album.value.originalPublicationDate + 'T00:00:00') : null)

const hasDateOrIsbn = computed(() =>
	!!originalPublicationDate.value || !!album.value.firstEditionDate || !!album.value.currentEditionDate
	|| album.value.wishlist || !!album.value.acquisitionDate || !!album.value.isbn)

const derivativeQuery = computed(() => {
	const query: DerivativeQuery = {
		toAlbum: album.value.id
	}
	if (album.value.series) {
		query.toSeries = album.value.series.id
	}
	if (album.value.artists?.length === 1) {
		query.toArtist = album.value.artists[0].id
	}
	return query
})

const { qualifiedPrice: qualifiedPurchasePrice } = useCurrency(computed(() => album.value.purchasePrice))

const readerStore = useReaderStore()
const isInReadingList = computed(() => sortedIndexOf(readerStore.readingList, album.value.id) > -1)

const { dndDialog, saveDndImages } = useDndImages(
	async (data: FilePondData) => albumService.saveFilepondImages(album.value.id, data.mainImage, data.otherImages),
	loadData
)

async function loadDerivatives(): Promise<void> {
	if (inhibitObserver.value || derivativeCount.value <= 0) {
		// The page isn't loaded yet. Don't do anything
		return
	}
	if (derivativesLoading.value || derivatives.value.length > 0) {
		// The page is loading or has loaded. Don't do anything
		return
	}
	derivativesLoading.value = true
	derivatives.value = await derivativeService.findForIndex({ album: album.value.id })
	derivativesLoading.value = false
}

async function addToReadingList(): Promise<void> {
	await readerService.addToReadingList(album.value.id)
}

async function markAsRead(): Promise<void> {
	await readerService.removeFromReadingList(album.value.id)
}
</script>

<style lang="scss">
.c-AlbumView__originalTitle {
	margin-top: -1em;
	margin-bottom: 16px;
	opacity: 0.87;
}
</style>
