<template>
  <HeaderNav @toggle-auth-form="toggleAuthForm"/>
  <MainContent @toggle-auth-modal="toggleAuthForm"/>
  <AuthComponent v-if="showAuth" @close="toggleAuthForm"/>
</template>

<script lang="ts" setup>
import {ref} from 'vue'
import HeaderNav from '@/components/HeaderNavComponent.vue'
import MainContent from '@/components/MainContentComponent.vue'
import AuthComponent from '@/components/AuthComponent.vue'

const showAuth = ref(false)

const toggleAuthForm = () => {
  showAuth.value = !showAuth.value
}
</script>
