<template>
  <div class="flex h-screen bg-gray-50">
    <aside class="w-64 bg-white shadow-lg">
      <div class="p-6 border-b">
        <h1 class="text-2xl font-bold text-gray-800">Parking Manager</h1>
      </div>

      <nav class="p-4">
        <router-link
          v-for="item in menuItems"
          :key="item.name"
          :to="item.path"
          class="flex items-center gap-3 px-4 py-3 mb-2 rounded-lg transition-colors"
          :class="$route.path === item.path ? 'bg-blue-500 text-white' : 'text-gray-700 hover:bg-gray-100'"
        >
          <span class="text-xl">{{ item.icon }}</span>
          <span class="font-medium">{{ item.label }}</span>
        </router-link>
      </nav>
    </aside>

    <main class="flex-1 overflow-y-auto">
      <slot />
    </main>
  </div>
</template>

<script setup lang="ts">
const menuItems = [
  { name: 'dashboard', path: '/', label: 'Dashboard', icon: '📊' },
  { name: 'parking-spots', path: '/parking-spots', label: 'Locuri de Parcare', icon: '🅿️' },
  { name: 'vehicles', path: '/vehicles', label: 'Vehicule', icon: '🚗' },
  { name: 'reservations', path: '/reservations', label: 'Rezervări', icon: '📅' },
  { name: 'reports', path: '/reports', label: 'Rapoarte', icon: '📈' }
]
</script>
