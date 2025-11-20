<template>
  <div class="p-8">
    <div class="flex justify-between items-center mb-8">
      <h2 class="text-3xl font-bold text-gray-800">Locuri de Parcare</h2>
      <button
        @click="openAddModal"
        class="bg-blue-500 hover:bg-blue-600 text-white px-6 py-3 rounded-lg font-medium transition-colors"
      >
        + Adaugă Loc Nou
      </button>
    </div>

    <div class="bg-white rounded-lg shadow-md mb-6 p-4">
      <div class="flex gap-4">
        <input
          v-model="searchQuery"
          type="text"
          placeholder="Caută după număr..."
          class="flex-1 px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
        />
        <select
          v-model="statusFilter"
          @change="loadParkingSpots"
          class="px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
        >
          <option value="">Toate statusurile</option>
          <option value="available">Disponibil</option>
          <option value="occupied">Ocupat</option>
          <option value="reserved">Rezervat</option>
          <option value="maintenance">Mentenanță</option>
        </select>
      </div>
    </div>

    <div v-if="loading" class="text-center py-8">
      <p class="text-gray-600">Se încarcă...</p>
    </div>

    <div v-else class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-4">
      <div
        v-for="spot in filteredSpots"
        :key="spot.id"
        class="bg-white p-6 rounded-lg shadow-md hover:shadow-lg transition-shadow cursor-pointer border-2"
        :class="getStatusClass(spot.status)"
      >
        <div class="flex items-center justify-between mb-3">
          <span class="text-2xl font-bold text-gray-800">{{ spot.number }}</span>
          <span class="text-3xl">{{ getStatusIcon(spot.status) }}</span>
        </div>
        <div class="mb-3">
          <span
            class="inline-block px-3 py-1 rounded-full text-sm font-medium"
            :class="getStatusBadge(spot.status)"
          >
            {{ getStatusLabel(spot.status) }}
          </span>
        </div>
        <div v-if="spot.vehicle" class="text-sm text-gray-600 mb-4">
          <p>🚗 {{ spot.vehicle }}</p>
        </div>
        <div class="mt-4 flex gap-2">
          <button
            @click="editSpot(spot)"
            class="flex-1 bg-blue-100 hover:bg-blue-200 text-blue-700 py-2 rounded transition-colors"
          >
            Editează
          </button>
          <button
            @click="deleteSpot(spot.id)"
            class="flex-1 bg-red-100 hover:bg-red-200 text-red-700 py-2 rounded transition-colors"
          >
            Șterge
          </button>
        </div>
      </div>
    </div>

    <!-- Modal Adaugă/Editează -->
    <div
      v-if="showModal"
      class="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50"
      @click.self="closeModal"
    >
      <div class="bg-white rounded-lg p-8 max-w-md w-full mx-4">
        <h3 class="text-2xl font-bold text-gray-800 mb-6">
          {{ isEditing ? 'Editează Loc' : 'Loc Nou' }}
        </h3>
        <form @submit.prevent="saveSpot">
          <div class="mb-4">
            <label class="block text-gray-700 font-medium mb-2">Număr Loc</label>
            <input
              v-model="formData.number"
              type="text"
              required
              class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
              placeholder="ex: A-01"
            />
          </div>
          <div class="mb-4">
            <label class="block text-gray-700 font-medium mb-2">Status</label>
            <select
              v-model="formData.status"
              required
              class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
            >
              <option value="available">Disponibil</option>
              <option value="occupied">Ocupat</option>
              <option value="reserved">Rezervat</option>
              <option value="maintenance">Mentenanță</option>
            </select>
          </div>
          <div v-if="formData.status === 'occupied'" class="mb-4">
            <label class="block text-gray-700 font-medium mb-2">Vehicul</label>
            <input
              v-model="formData.vehicle"
              type="text"
              class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
              placeholder="ex: B-123-ABC"
            />
          </div>
          <div class="flex gap-3">
            <button
              type="button"
              @click="closeModal"
              class="flex-1 bg-gray-200 hover:bg-gray-300 text-gray-700 py-2 rounded-lg font-medium transition-colors"
            >
              Anulează
            </button>
            <button
              type="submit"
              class="flex-1 bg-blue-500 hover:bg-blue-600 text-white py-2 rounded-lg font-medium transition-colors"
            >
              Salvează
            </button>
          </div>
        </form>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import axios from 'axios'

const API_URL = 'http://localhost:8080/api/parking-spots'

const parkingSpots = ref<any[]>([])
const loading = ref(false)
const searchQuery = ref('')
const statusFilter = ref('')
const showModal = ref(false)
const isEditing = ref(false)

const formData = ref({
  id: null,
  number: '',
  status: 'available',
  vehicle: null
})

const filteredSpots = computed(() => {
  return parkingSpots.value.filter(spot =>
    spot.number.toLowerCase().includes(searchQuery.value.toLowerCase())
  )
})

const loadParkingSpots = async () => {
  loading.value = true
  try {
    const params = statusFilter.value ? { status: statusFilter.value } : {}
    const response = await axios.get(API_URL, { params })
    parkingSpots.value = response.data
  } catch (error) {
    console.error('Eroare la încărcarea locurilor:', error)
    alert('Eroare la încărcarea datelor. Verifică dacă serverul este pornit.')
  } finally {
    loading.value = false
  }
}

const openAddModal = () => {
  isEditing.value = false
  formData.value = {
    id: null,
    number: '',
    status: 'available',
    vehicle: null
  }
  showModal.value = true
}

const editSpot = (spot: any) => {
  isEditing.value = true
  formData.value = { ...spot }
  showModal.value = true
}

const saveSpot = async () => {
  try {
    if (isEditing.value && formData.value.id) {
      await axios.put(`${API_URL}/${formData.value.id}`, formData.value)
    } else {
      await axios.post(API_URL, formData.value)
    }
    await loadParkingSpots()
    closeModal()
  } catch (error) {
    console.error('Eroare la salvare:', error)
    alert('Eroare la salvare!')
  }
}

const deleteSpot = async (id: number) => {
  if (confirm('Sigur dorești să ștergi acest loc?')) {
    try {
      await axios.delete(`${API_URL}/${id}`)
      await loadParkingSpots()
    } catch (error) {
      console.error('Eroare la ștergere:', error)
      alert('Eroare la ștergere!')
    }
  }
}

const closeModal = () => {
  showModal.value = false
  formData.value = {
    id: null,
    number: '',
    status: 'available',
    vehicle: null
  }
}

const getStatusClass = (status: string) => {
  const classes = {
    available: 'border-green-300',
    occupied: 'border-red-300',
    reserved: 'border-yellow-300',
    maintenance: 'border-gray-300'
  }
  return classes[status as keyof typeof classes]
}

const getStatusIcon = (status: string) => {
  const icons = {
    available: '🟢',
    occupied: '🔴',
    reserved: '🟡',
    maintenance: '🔧'
  }
  return icons[status as keyof typeof icons]
}

const getStatusBadge = (status: string) => {
  const badges = {
    available: 'bg-green-100 text-green-800',
    occupied: 'bg-red-100 text-red-800',
    reserved: 'bg-yellow-100 text-yellow-800',
    maintenance: 'bg-gray-100 text-gray-800'
  }
  return badges[status as keyof typeof badges]
}

const getStatusLabel = (status: string) => {
  const labels = {
    available: 'Disponibil',
    occupied: 'Ocupat',
    reserved: 'Rezervat',
    maintenance: 'Mentenanță'
  }
  return labels[status as keyof typeof labels]
}

onMounted(() => {
  loadParkingSpots()
})
</script>