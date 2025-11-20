<template>
  <div class="p-8">
    <div class="flex justify-between items-center mb-8">
      <h2 class="text-3xl font-bold text-gray-800">Rezervări</h2>
      <button
        @click="openAddModal"
        class="bg-blue-500 hover:bg-blue-600 text-white px-6 py-3 rounded-lg font-medium transition-colors"
      >
        + Rezervare Nouă
      </button>
    </div>

    <div class="bg-white rounded-lg shadow-md mb-6 p-4">
      <div class="grid grid-cols-1 md:grid-cols-3 gap-4">
        <input
          v-model="searchQuery"
          type="text"
          placeholder="Caută după vehicul..."
          class="px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
        />
        <input
          v-model="dateFilter"
          type="date"
          class="px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
        />
        <select
          v-model="statusFilter"
          class="px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
        >
          <option value="">Toate statusurile</option>
          <option value="active">Active</option>
          <option value="pending">În așteptare</option>
          <option value="completed">Completate</option>
          <option value="cancelled">Anulate</option>
        </select>
      </div>
    </div>

    <div v-if="loading" class="text-center py-8">
      <p class="text-gray-600">Se încarcă...</p>
    </div>

    <div v-else class="grid grid-cols-1 gap-4">
      <div
        v-for="reservation in filteredReservations"
        :key="reservation.id"
        class="bg-white rounded-lg shadow-md hover:shadow-lg transition-shadow"
      >
        <div class="p-6">
          <div class="flex items-start justify-between">
            <div class="flex-1">
              <div class="flex items-center gap-3 mb-3">
                <span class="text-3xl">🚗</span>
                <div>
                  <h3 class="text-xl font-bold text-gray-800">{{ reservation.vehicle }}</h3>
                  <p class="text-gray-600">Loc: {{ reservation.spot }}</p>
                </div>
              </div>

              <div class="grid grid-cols-1 md:grid-cols-3 gap-4 mb-4">
                <div class="flex items-center gap-2 text-gray-700">
                  <span class="text-xl">👤</span>
                  <div>
                    <p class="text-sm text-gray-500">Proprietar</p>
                    <p class="font-medium">{{ reservation.owner }}</p>
                  </div>
                </div>
                <div class="flex items-center gap-2 text-gray-700">
                  <span class="text-xl">📅</span>
                  <div>
                    <p class="text-sm text-gray-500">Data/Ora intrare</p>
                    <p class="font-medium">{{ reservation.startDate }} • {{ reservation.startTime }}</p>
                  </div>
                </div>
                <div class="flex items-center gap-2 text-gray-700">
                  <span class="text-xl">🕐</span>
                  <div>
                    <p class="text-sm text-gray-500">Data/Ora ieșire</p>
                    <p class="font-medium">{{ reservation.endDate }} • {{ reservation.endTime }}</p>
                  </div>
                </div>
              </div>
            </div>

            <div class="ml-4">
              <span
                class="inline-block px-3 py-1 rounded-full text-sm font-medium whitespace-nowrap"
                :class="getStatusClass(reservation.status)"
              >
                {{ getStatusLabel(reservation.status) }}
              </span>
            </div>
          </div>

          <div class="flex gap-2 mt-4 pt-4 border-t border-gray-200">
            <button
              @click="editReservation(reservation)"
              class="flex-1 bg-blue-100 hover:bg-blue-200 text-blue-700 py-2 rounded-lg font-medium transition-colors"
            >
              Modifică
            </button>
            <button
              v-if="reservation.status === 'pending' || reservation.status === 'active'"
              @click="completeReservation(reservation.id)"
              class="flex-1 bg-green-100 hover:bg-green-200 text-green-700 py-2 rounded-lg font-medium transition-colors"
            >
              Finalizează
            </button>
            <button
              @click="deleteReservation(reservation.id)"
              class="flex-1 bg-red-100 hover:bg-red-200 text-red-700 py-2 rounded-lg font-medium transition-colors"
            >
              {{ reservation.status === 'cancelled' ? 'Șterge' : 'Anulează' }}
            </button>
          </div>
        </div>
      </div>
    </div>

    <!-- Modal Adaugă/Editează -->
    <div
      v-if="showModal"
      class="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50"
      @click.self="closeModal"
    >
      <div class="bg-white rounded-lg p-8 max-w-md w-full mx-4 max-h-[90vh] overflow-y-auto">
        <h3 class="text-2xl font-bold text-gray-800 mb-6">
          {{ isEditing ? 'Editează Rezervare' : 'Rezervare Nouă' }}
        </h3>
        <form @submit.prevent="saveReservation">
          <div class="mb-4">
            <label class="block text-gray-700 font-medium mb-2">Vehicul (număr înmatriculare)</label>
            <input
              v-model="formData.vehicle"
              type="text"
              required
              class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
              placeholder="ex: B-123-ABC"
            />
          </div>

          <div class="mb-4">
            <label class="block text-gray-700 font-medium mb-2">Loc de Parcare</label>
            <input
              v-model="formData.spot"
              type="text"
              required
              class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
              placeholder="ex: A-01"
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
              <label class="block text-gray-700 font-medium mb-2">Data Intrare</label>
              <input
                v-model="formData.startDate"
                type="date"
                required
                class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
              />
            </div>
            <div>
              <label class="block text-gray-700 font-medium mb-2">Ora Intrare</label>
              <input
                v-model="formData.startTime"
                type="time"
                required
                class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
              />
            </div>
          </div>

          <div class="grid grid-cols-2 gap-4 mb-4">
            <div>
              <label class="block text-gray-700 font-medium mb-2">Data Ieșire</label>
              <input
                v-model="formData.endDate"
                type="date"
                required
                class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
              />
            </div>
            <div>
              <label class="block text-gray-700 font-medium mb-2">Ora Ieșire</label>
              <input
                v-model="formData.endTime"
                type="time"
                required
                class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
              />
            </div>
          </div>

          <div class="mb-6">
            <label class="block text-gray-700 font-medium mb-2">Status</label>
            <select
              v-model="formData.status"
              required
              class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
            >
              <option value="pending">În așteptare</option>
              <option value="active">Activ</option>
              <option value="completed">Completat</option>
              <option value="cancelled">Anulat</option>
            </select>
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
              {{ isEditing ? 'Salvează' : 'Creează' }}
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

const API_URL = 'http://localhost:8080/api/reservations'

const reservations = ref<any[]>([])
const loading = ref(false)
const searchQuery = ref('')
const dateFilter = ref('')
const statusFilter = ref('')
const showModal = ref(false)
const isEditing = ref(false)

const formData = ref({
  id: null,
  vehicle: '',
  spot: '',
  owner: '',
  startDate: '',
  startTime: '',
  endDate: '',
  endTime: '',
  status: 'pending'
})

const filteredReservations = computed(() => {
  let filtered = reservations.value

  if (searchQuery.value) {
    filtered = filtered.filter(r =>
      r.vehicle.toLowerCase().includes(searchQuery.value.toLowerCase())
    )
  }

  if (dateFilter.value) {
    filtered = filtered.filter(r =>
      r.startDate === dateFilter.value || r.endDate === dateFilter.value
    )
  }

  if (statusFilter.value) {
    filtered = filtered.filter(r => r.status === statusFilter.value)
  }

  return filtered
})

const loadReservations = async () => {
  loading.value = true
  try {
    const response = await axios.get(API_URL)
    reservations.value = response.data
  } catch (error) {
    console.error('Eroare la încărcarea rezervărilor:', error)
    alert('Eroare la încărcarea datelor. Verifică dacă serverul este pornit.')
  } finally {
    loading.value = false
  }
}

const openAddModal = () => {
  isEditing.value = false
  const today = new Date().toISOString().split('T')[0]
  formData.value = {
    id: null,
    vehicle: '',
    spot: '',
    owner: '',
    startDate: today,
    startTime: '09:00',
    endDate: today,
    endTime: '17:00',
    status: 'pending'
  }
  showModal.value = true
}

const editReservation = (reservation: any) => {
  isEditing.value = true
  formData.value = { ...reservation }
  showModal.value = true
}

const saveReservation = async () => {
  try {
    if (isEditing.value && formData.value.id) {
      await axios.put(`${API_URL}/${formData.value.id}`, formData.value)
    } else {
      await axios.post(API_URL, formData.value)
    }
    await loadReservations()
    closeModal()
  } catch (error) {
    console.error('Eroare la salvare:', error)
    alert('Eroare la salvare!')
  }
}

const completeReservation = async (id: number) => {
  if (confirm('Finalizezi această rezervare?')) {
    try {
      await axios.patch(`${API_URL}/${id}/status`, { status: 'completed' })
      await loadReservations()
    } catch (error) {
      console.error('Eroare la actualizare:', error)
      alert('Eroare la actualizare!')
    }
  }
}

const deleteReservation = async (id: number) => {
  const reservation = reservations.value.find(r => r.id === id)
  const message = reservation?.status === 'cancelled'
    ? 'Sigur dorești să ștergi această rezervare?'
    : 'Sigur dorești să anulezi această rezervare?'

  if (confirm(message)) {
    try {
      if (reservation?.status === 'cancelled') {
        await axios.delete(`${API_URL}/${id}`)
      } else {
        await axios.patch(`${API_URL}/${id}/status`, { status: 'cancelled' })
      }
      await loadReservations()
    } catch (error) {
      console.error('Eroare:', error)
      alert('Eroare la procesare!')
    }
  }
}

const closeModal = () => {
  showModal.value = false
}

const getStatusClass = (status: string) => {
  const classes = {
    active: 'bg-green-100 text-green-800',
    pending: 'bg-yellow-100 text-yellow-800',
    completed: 'bg-blue-100 text-blue-800',
    cancelled: 'bg-red-100 text-red-800'
  }
  return classes[status as keyof typeof classes]
}

const getStatusLabel = (status: string) => {
  const labels = {
    active: 'Activ',
    pending: 'În așteptare',
    completed: 'Completat',
    cancelled: 'Anulat'
  }
  return labels[status as keyof typeof labels]
}

onMounted(() => {
  loadReservations()
})
</script>