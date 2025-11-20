<template>
  <div class="p-8">
    <div class="flex justify-between items-center mb-8">
      <h2 class="text-3xl font-bold text-gray-800">Vehicule</h2>
      <button
        @click="openAddModal"
        class="bg-blue-500 hover:bg-blue-600 text-white px-6 py-3 rounded-lg font-medium transition-colors"
      >
        + Adaugă Vehicul
      </button>
    </div>

    <div class="bg-white rounded-lg shadow-md mb-6 p-4">
      <div class="flex gap-4">
        <input
          v-model="searchQuery"
          type="text"
          placeholder="Caută după număr înmatriculare..."
          class="flex-1 px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
        />
        <select
          v-model="statusFilter"
          class="px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
        >
          <option value="">Toate statusurile</option>
          <option value="true">În parcare</option>
          <option value="false">Absent</option>
        </select>
      </div>
    </div>

    <div v-if="loading" class="text-center py-8">
      <p class="text-gray-600">Se încarcă...</p>
    </div>

    <div v-else class="bg-white rounded-lg shadow-md overflow-hidden">
      <table class="w-full">
        <thead class="bg-gray-50 border-b border-gray-200">
          <tr>
            <th class="px-6 py-4 text-left text-sm font-semibold text-gray-700">Număr Înmatriculare</th>
            <th class="px-6 py-4 text-left text-sm font-semibold text-gray-700">Proprietar</th>
            <th class="px-6 py-4 text-left text-sm font-semibold text-gray-700">Marcă/Model</th>
            <th class="px-6 py-4 text-left text-sm font-semibold text-gray-700">Culoare</th>
            <th class="px-6 py-4 text-left text-sm font-semibold text-gray-700">Status</th>
            <th class="px-6 py-4 text-left text-sm font-semibold text-gray-700">Acțiuni</th>
          </tr>
        </thead>
        <tbody class="divide-y divide-gray-200">
          <tr v-for="vehicle in filteredVehicles" :key="vehicle.id" class="hover:bg-gray-50 transition-colors">
            <td class="px-6 py-4">
              <div class="flex items-center gap-2">
                <span class="text-2xl">🚗</span>
                <span class="font-medium text-gray-800">{{ vehicle.plate }}</span>
              </div>
            </td>
            <td class="px-6 py-4 text-gray-700">{{ vehicle.owner }}</td>
            <td class="px-6 py-4 text-gray-700">{{ vehicle.make }} {{ vehicle.model }}</td>
            <td class="px-6 py-4">
              <div class="flex items-center gap-2">
                <div
                  class="w-4 h-4 rounded-full border border-gray-300"
                  :style="{ backgroundColor: vehicle.color }"
                ></div>
                <span class="text-gray-700">{{ vehicle.colorName }}</span>
              </div>
            </td>
            <td class="px-6 py-4">
              <span
                class="inline-block px-3 py-1 rounded-full text-sm font-medium"
                :class="vehicle.inParking ? 'bg-green-100 text-green-800' : 'bg-gray-100 text-gray-600'"
              >
                {{ vehicle.inParking ? 'În parcare' : 'Absent' }}
              </span>
            </td>
            <td class="px-6 py-4">
              <div class="flex gap-2">
                <button
                  @click="editVehicle(vehicle)"
                  class="text-blue-600 hover:text-blue-800 font-medium transition-colors"
                >
                  Editează
                </button>
                <button
                  @click="deleteVehicle(vehicle.id)"
                  class="text-red-600 hover:text-red-800 font-medium transition-colors"
                >
                  Șterge
                </button>
              </div>
            </td>
          </tr>
        </tbody>
      </table>
    </div>

    <!-- Modal Adaugă/Editează -->
    <div
      v-if="showModal"
      class="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50"
      @click.self="closeModal"
    >
      <div class="bg-white rounded-lg p-8 max-w-md w-full mx-4 max-h-[90vh] overflow-y-auto">
        <h3 class="text-2xl font-bold text-gray-800 mb-6">
          {{ isEditing ? 'Editează Vehicul' : 'Adaugă Vehicul Nou' }}
        </h3>
        <form @submit.prevent="saveVehicle">
          <div class="mb-4">
            <label class="block text-gray-700 font-medium mb-2">Număr Înmatriculare</label>
            <input
              v-model="formData.plate"
              type="text"
              required
              class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
              placeholder="ex: B-123-ABC"
            />
          </div>

          <div class="mb-4">
            <label class="block text-gray-700 font-medium mb-2">Proprietar</label>
            <input
              v-model="formData.owner"
              type="text"
              required
              class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
              placeholder="ex: Popescu Ion"
            />
          </div>

          <div class="grid grid-cols-2 gap-4 mb-4">
            <div>
              <label class="block text-gray-700 font-medium mb-2">Marcă</label>
              <input
                v-model="formData.make"
                type="text"
                required
                class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
                placeholder="ex: Dacia"
              />
            </div>
            <div>
              <label class="block text-gray-700 font-medium mb-2">Model</label>
              <input
                v-model="formData.model"
                type="text"
                required
                class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
                placeholder="ex: Logan"
              />
            </div>
          </div>

          <div class="grid grid-cols-2 gap-4 mb-4">
            <div>
              <label class="block text-gray-700 font-medium mb-2">Culoare</label>
              <input
                v-model="formData.color"
                type="color"
                class="w-full h-10 border border-gray-300 rounded-lg cursor-pointer"
              />
            </div>
            <div>
              <label class="block text-gray-700 font-medium mb-2">Nume Culoare</label>
              <input
                v-model="formData.colorName"
                type="text"
                required
                class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
                placeholder="ex: Albastru"
              />
            </div>
          </div>

          <div class="mb-6">
            <label class="flex items-center gap-2 cursor-pointer">
              <input
                v-model="formData.inParking"
                type="checkbox"
                class="w-5 h-5 text-blue-600 border-gray-300 rounded focus:ring-blue-500"
              />
              <span class="text-gray-700 font-medium">Vehicul în parcare</span>
            </label>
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
              {{ isEditing ? 'Salvează' : 'Adaugă' }}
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

const API_URL = 'http://localhost:8080/api/vehicles'

const vehicles = ref<any[]>([])
const loading = ref(false)
const searchQuery = ref('')
const statusFilter = ref('')
const showModal = ref(false)
const isEditing = ref(false)

const formData = ref({
  id: null,
  plate: '',
  owner: '',
  make: '',
  model: '',
  color: '#0000FF',
  colorName: '',
  inParking: false
})

const filteredVehicles = computed(() => {
  let filtered = vehicles.value

  // Filtrare după search
  if (searchQuery.value) {
    filtered = filtered.filter(v =>
      v.plate.toLowerCase().includes(searchQuery.value.toLowerCase())
    )
  }

  // Filtrare după status
  if (statusFilter.value) {
    const inParking = statusFilter.value === 'true'
    filtered = filtered.filter(v => v.inParking === inParking)
  }

  return filtered
})

const loadVehicles = async () => {
  loading.value = true
  try {
    const response = await axios.get(API_URL)
    vehicles.value = response.data
  } catch (error) {
    console.error('Eroare la încărcarea vehiculelor:', error)
    alert('Eroare la încărcarea datelor. Verifică dacă serverul este pornit.')
  } finally {
    loading.value = false
  }
}

const openAddModal = () => {
  isEditing.value = false
  formData.value = {
    id: null,
    plate: '',
    owner: '',
    make: '',
    model: '',
    color: '#0000FF',
    colorName: '',
    inParking: false
  }
  showModal.value = true
}

const editVehicle = (vehicle: any) => {
  isEditing.value = true
  formData.value = { ...vehicle }
  showModal.value = true
}

const saveVehicle = async () => {
  try {
    if (isEditing.value && formData.value.id) {
      await axios.put(`${API_URL}/${formData.value.id}`, formData.value)
    } else {
      await axios.post(API_URL, formData.value)
    }
    await loadVehicles()
    closeModal()
  } catch (error) {
    console.error('Eroare la salvare:', error)
    alert('Eroare la salvare!')
  }
}

const deleteVehicle = async (id: number) => {
  if (confirm('Sigur dorești să ștergi acest vehicul?')) {
    try {
      await axios.delete(`${API_URL}/${id}`)
      await loadVehicles()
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
    plate: '',
    owner: '',
    make: '',
    model: '',
    color: '#0000FF',
    colorName: '',
    inParking: false
  }
}

onMounted(() => {
  loadVehicles()
})
</script>