<template>
  <div class="narrow-container">
    <div class="flex justify-between items-end mb-8 mt-4">
      <div>
        <h1 class="header-md-text">Users</h1>
        <div class="text-sm text-gray-500 mt-1">
          Total: {{ users.length }}
        </div>
      </div>
    </div>

    <div v-if="loading" class="text-center py-12">
      <div class="inline-block animate-spin rounded-full h-8 w-8 border-b-2 border-blue-700"></div>
      <p class="mt-2 text-gray-500">Loading...</p>
    </div>

    <div v-else-if="users.length > 0" class="grid grid-cols-1 gap-6">
      <div
          v-for="user in users"
          :key="user.id"
          class="card-container standard-flex-container relative"
      >
        <div class="flex items-start gap-4 w-full">
          <img
              :src="user.avatarUrl || DefaultAvatar"
              alt="avatar"
              class="w-16 h-16 rounded-full object-cover border"
          />

          <div class="flex-1 min-w-0">
            <div class="flex flex-wrap items-center gap-2">
              <h2 class="header-sm-text">@{{ user.username }}</h2>
              <span
                  v-if="isBanned(user)"
                  class="px-2 py-1 text-xs rounded-full bg-red-100 text-red-700"
              >
                BANNED
              </span>
            </div>

            <div class="text-sm text-gray-600 mt-1">
              {{ user.displayName || '—' }} · {{ user.email }}
            </div>

            <div class="mt-4 grid grid-cols-1 md:grid-cols-2 gap-4">
              <label class="block">
                <div class="text-sm text-gray-500 mb-1">Role</div>
                <select
                    v-model="roleDrafts[user.id]"
                    class="w-full border rounded-lg px-3 py-2 bg-white"
                >
                  <option value="EDITOR">EDITOR</option>
                  <option value="MODERATOR">MODERATOR</option>
                  <option value="ADMIN">ADMIN</option>
                </select>
              </label>

              <div class="flex flex-wrap gap-2 md:justify-end md:items-end">
                <BaseButton @click="openUser(user.id)">
                  Open profile
                </BaseButton>

                <BaseButton @click="saveRole(user.id)">
                  Save role
                </BaseButton>

                <BaseButton
                    v-if="!isBanned(user)"
                    @click="banUser(user.id)"
                    class="!bg-red-600 hover:!bg-red-700"
                >
                  Ban
                </BaseButton>

                <BaseButton
                    v-else
                    @click="unbanUser(user.id)"
                >
                  Unban
                </BaseButton>

                <BaseButton
                    @click="removeUser(user.id)"
                    class="!bg-gray-700 hover:!bg-gray-800"
                >
                  Delete
                </BaseButton>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <div v-else class="text-center py-12 bg-gray-50 rounded-lg border-2 border-dashed">
      <p class="text-gray-500">No users found</p>
    </div>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'

import BaseButton from '@/components/BaseButtonComponent.vue'
import DefaultAvatar from '@/assets/images/404.svg'
import type { User } from '@/helpers/http/interfaces'
import { deleteUser, getAllUsers, updateUser } from '@/helpers/http/sessions'

const router = useRouter()

const users = ref<User[]>([])
const loading = ref(true)
const roleDrafts = ref<Record<string, string>>({})

const loadUsers = async () => {
  loading.value = true
  try {
    const data = await getAllUsers()
    users.value = data || []

    for (const user of users.value) {
      if (!roleDrafts.value[user.id]) {
        roleDrafts.value[user.id] = isBanned(user)
            ? 'EDITOR'
            : (user.role || 'EDITOR')
      }
    }
  } finally {
    loading.value = false
  }
}

const isBanned = (user: User) => user.roles?.includes('BANNED') ?? false

const openUser = (id: string) => {
  router.push(`/user/${id}`)
}

const saveRole = async (id: string) => {
  let user = users.value.find(u => u.id === id);

  if (!user) {
    return;
  }

  user.role = roleDrafts.value[id] || 'EDITOR';
  const success = await updateUser(id, user);

  if (success) {
    await loadUsers();
  }
}

const banUser = async (id: string) => {
  await updateUser(id, { roles: ['BANNED'] })
  await loadUsers()
}

const unbanUser = async (id: string) => {
  const restoredRole = roleDrafts.value[id] || 'EDITOR'
  await updateUser(id, { roles: [restoredRole] })
  await loadUsers()
}

const removeUser = async (id: string) => {
  if (!window.confirm('Delete this user?')) return
  await deleteUser(id)
  await loadUsers()
}

onMounted(loadUsers)
</script>