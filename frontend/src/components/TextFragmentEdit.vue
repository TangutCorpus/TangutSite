<template>
  <div v-if="fragment">
    <h1 class="header-semibold-text text-center">{{ $t('TextFragmentEdit.page') }} #{{ fragment.pageNumber }}</h1>
    <label class="header-semibold-text">{{ $t('TextFragmentEdit.textId') }}</label>
    <ImageUpload :images="fragment.images" :single="false" class="mb-4" @update:images="updateImages"/>
    <TranslationListEdit
        :pureText="fragment.pureText"
        :glossedText="fragment.glossedTextXML"
        :translations="fragment.translationsXML"
        @update:pureText="fragment.pureText = $event"
        @update:glossedText="fragment.glossedTextXML = $event"
        @update:translations="fragment.translationsXML = $event"
    />
  </div>
  <div v-else>
    <NotFoundPage/>
  </div>
</template>

<script setup lang="ts">
import ImageUpload from '@/components/ImageUpload.vue';
import TranslationListEdit from '@/components/TranslationListEdit.vue';
import NotFoundPage from "@/pages/NotFoundPage/NotFoundPage.vue";

const props = defineProps({
  fragment: Object,
});

const emit = defineEmits(['update:fragment']);

const updateImages = (newImages) => {
  emit('update:fragment', {...props.fragment, images: newImages});
};

</script>