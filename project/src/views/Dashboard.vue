<template>
  <div class="p-8">
    <h2 class="text-3xl font-bold text-gray-800 mb-8">Dashboard</h2>

    <div v-if="loading" class="text-center py-8">
      <p class="text-gray-600">Se încarcă...</p>
    </div>

    <div v-else>
      <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6 mb-8">
        <div class="bg-white p-6 rounded-lg shadow-md">
          <div class="flex items-center justify-between">
            <div>
              <p class="text-gray-500 text-sm">Total Locuri</p>
              <p class="text-3xl font-bold text-gray-800">{{ stats.totalSpots }}</p>
            </div>
            <div class="text-4xl">🅿️</div>
          </div>
        </div>

        <div class="bg-white p-6 rounded-lg shadow-md">
          <div class="flex items-center justify-between">
            <div>
              <p class="text-gray-500 text-sm">Ocupate</p>
              <p class="text-3xl font-bold text-green-600">{{ stats.occupiedSpots }}</p>
            </div>
            <div class="text-4xl">✅</div>
          </div>
        </div>

        <div class="bg-white p-6 rounded-lg shadow-md">
          <div class="flex items-center justify-between">
            <div>
              <p class="text-gray-500 text-sm">Disponibile</p>
              <p class="text-3xl font-bold text-blue-600">{{ stats.availableSpots }}</p>
            </div>
            <div class="text-4xl">🟢</div>
          </div>
        </div>

        <div class="bg-white p-6 rounded-lg shadow-md">
          <div class="flex items-center justify-between">
            <div>
              <p class="text-gray-500 text-sm">Rezervări Active</p>
              <p class="text-3xl font-bold text-orange-600">{{ stats.activeReservations }}</p>
            </div>
            <div class="text-4xl">📅</div>
          </div>
        </div>
      </div>

      <div class="grid grid-cols-1 lg:grid-cols-2 gap-6">
        <div class="bg-white p-6 rounded-lg shadow-md">
          <h3 class="text-xl font-bold text-gray-800 mb-4">Activitate Recentă</h3>
          <div class="space-y-3">
            <div
              v-for="vehicle in recentVehicles"
              :key="vehicle.id"
              class="flex items-center justify-between p-3 bg-gray-50 rounded"
            >
              <div class="flex items-center gap-3">
                <span class="text-2xl">🚗</span>
                <div>
                  <p class="font-medium text-gray-800">{{ vehicle.plate }}</p>
                  <p class="text-sm text-gray-500">
                    {{ vehicle.inParking ? 'În parcare' : 'Absent' }}
                  </p>
                </div>
              </div>
              <span
                class="px-3 py-1 rounded-full text-sm"
                :class="vehicle.inParking ? 'bg-green-100 text-green-800' : 'bg-gray-100 text-gray-600'"
              >
                {{ vehicle.inParking ? 'Activ' : 'Plecat' }}
              </span>
            </div>
          </div>
        </div>

        <div class="bg-white p-6 rounded-lg shadow-md">
          <h3 class="text-xl font-bold text-gray-800 mb-4">Status Parcare</h3>
          <div class="space-y-4">
            <div>
              <div class="flex justify-between text-sm mb-2">
                <span class="text-gray-600">Rata de ocupare</span>
                <span class="font-semibold text-gray-800">{{ occupancyRate }}%</span>
              </div>
              <div class="w-full bg-gray-200 rounded-full h-3">
                <div
                  class="bg-green-500 h-3 rounded-full transition-all"
                  :style="{ width: occupancyRate + '%' }"
                ></div>
              </div>
            </div>
            <div>
              <div class="flex justify-between text-sm mb-2">
                <span class="text-gray-600">Locuri disponibile</span>
                <span class="font-semibold text-gray-800">{{ availabilityRate }}%</span>
              </div>
              <div class="w-full bg-gray-200 rounded-full h-3">
                <div
                  class="bg-blue-500 h-3 rounded-full transition-all"
                  :style="{ width: availabilityRate + '%' }"
                ></div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import axios from 'axios'

const API_BASE = 'http://localhost:8080/api'

const loading = ref(true)
const parkingSpots = ref<any[]>([])
const vehicles = ref<any[]>([])
const reservations = ref<any[]>([])

const stats = computed(() => {
  const totalSpots = parkingSpots.value.length
  const occupiedSpots = parkingSpots.value.filter(s => s.status === 'occupied').length
  const availableSpots = parkingSpots.value.filter(s => s.status === 'available').length
  const activeReservations = reservations.value.filter(r => r.status === 'active').length

  return {
    totalSpots,
    occupiedSpots,
    availableSpots,
    activeReservations
  }
})

const occupancyRate = computed(() => {
  if (stats.value.totalSpots === 0) return 0
  return Math.round((stats.value.occupiedSpots / stats.value.totalSpots) * 100)
})

const availabilityRate = computed(() => {
  if (stats.value.totalSpots === 0) return 0
  return Math.round((stats.value.availableSpots / stats.value.totalSpots) * 100)
})

const recentVehicles = computed(() => {
  return vehicles.value.slice(0, 5)
})

const loadData = async () => {
  loading.value = true
  try {
    const [spotsRes, vehiclesRes, reservationsRes] = await Promise.all([
      axios.get(`${API_BASE}/parking-spots`),
      axios.get(`${API_BASE}/vehicles`),
      axios.get(`${API_BASE}/reservations`)
    ])

    parkingSpots.value = spotsRes.data
    vehicles.value = vehiclesRes.data
    reservations.value = reservationsRes.data
  } catch (error) {
    console.error('Eroare la încărcarea datelor:', error)
    alert('Eroare la încărcarea datelor. Verifică dacă serverul este pornit.')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadData()
})
</script>