<template>
  <div class="p-8">
    <h2 class="text-3xl font-bold text-gray-800 mb-8">Rapoarte și Statistici</h2>

    <div class="bg-white rounded-lg shadow-md mb-6 p-4">
      <div class="grid grid-cols-1 md:grid-cols-3 gap-4">
        <select class="px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500">
          <option value="daily">Zilnic</option>
          <option value="weekly">Săptămânal</option>
          <option value="monthly">Lunar</option>
          <option value="yearly">Anual</option>
        </select>
        <input
          type="date"
          class="px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
        />
        <button class="bg-blue-500 hover:bg-blue-600 text-white px-6 py-2 rounded-lg font-medium transition-colors">
          Generează Raport
        </button>
      </div>
    </div>

    <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6 mb-8">
      <div class="bg-gradient-to-br from-blue-500 to-blue-600 text-white p-6 rounded-lg shadow-md">
        <div class="flex items-center justify-between mb-2">
          <p class="text-blue-100 text-sm">Venituri Totale</p>
          <span class="text-3xl">💰</span>
        </div>
        <p class="text-3xl font-bold">12,450 RON</p>
        <p class="text-blue-100 text-sm mt-2">↑ 12% față de luna trecută</p>
      </div>

      <div class="bg-gradient-to-br from-green-500 to-green-600 text-white p-6 rounded-lg shadow-md">
        <div class="flex items-center justify-between mb-2">
          <p class="text-green-100 text-sm">Total Rezervări</p>
          <span class="text-3xl">📊</span>
        </div>
        <p class="text-3xl font-bold">347</p>
        <p class="text-green-100 text-sm mt-2">↑ 8% față de luna trecută</p>
      </div>

      <div class="bg-gradient-to-br from-orange-500 to-orange-600 text-white p-6 rounded-lg shadow-md">
        <div class="flex items-center justify-between mb-2">
          <p class="text-orange-100 text-sm">Timp Mediu Parcare</p>
          <span class="text-3xl">⏱️</span>
        </div>
        <p class="text-3xl font-bold">4.5 ore</p>
        <p class="text-orange-100 text-sm mt-2">→ Constant</p>
      </div>

      <div class="bg-gradient-to-br from-purple-500 to-purple-600 text-white p-6 rounded-lg shadow-md">
        <div class="flex items-center justify-between mb-2">
          <p class="text-purple-100 text-sm">Rata Ocupare Medie</p>
          <span class="text-3xl">📈</span>
        </div>
        <p class="text-3xl font-bold">73%</p>
        <p class="text-purple-100 text-sm mt-2">↑ 5% față de luna trecută</p>
      </div>
    </div>

    <div class="grid grid-cols-1 lg:grid-cols-2 gap-6 mb-6">
      <div class="bg-white p-6 rounded-lg shadow-md">
        <h3 class="text-xl font-bold text-gray-800 mb-4">Ocupare pe Zile</h3>
        <div class="space-y-3">
          <div v-for="day in weeklyOccupancy" :key="day.name">
            <div class="flex justify-between text-sm mb-1">
              <span class="text-gray-700 font-medium">{{ day.name }}</span>
              <span class="text-gray-600">{{ day.percentage }}%</span>
            </div>
            <div class="w-full bg-gray-200 rounded-full h-3">
              <div
                class="h-3 rounded-full transition-all"
                :class="day.percentage > 70 ? 'bg-green-500' : day.percentage > 50 ? 'bg-yellow-500' : 'bg-blue-500'"
                :style="{ width: day.percentage + '%' }"
              ></div>
            </div>
          </div>
        </div>
      </div>

      <div class="bg-white p-6 rounded-lg shadow-md">
        <h3 class="text-xl font-bold text-gray-800 mb-4">Top Vehicule</h3>
        <div class="space-y-3">
          <div
            v-for="(vehicle, index) in topVehicles"
            :key="vehicle.plate"
            class="flex items-center justify-between p-3 bg-gray-50 rounded-lg"
          >
            <div class="flex items-center gap-3">
              <div
                class="w-8 h-8 rounded-full bg-blue-500 text-white flex items-center justify-center font-bold text-sm"
              >
                {{ index + 1 }}
              </div>
              <div>
                <p class="font-medium text-gray-800">{{ vehicle.plate }}</p>
                <p class="text-sm text-gray-500">{{ vehicle.owner }}</p>
              </div>
            </div>
            <div class="text-right">
              <p class="font-bold text-gray-800">{{ vehicle.visits }}</p>
              <p class="text-sm text-gray-500">vizite</p>
            </div>
          </div>
        </div>
      </div>
    </div>

    <div class="bg-white p-6 rounded-lg shadow-md">
      <div class="flex justify-between items-center mb-4">
        <h3 class="text-xl font-bold text-gray-800">Istoric Tranzacții</h3>
        <button class="text-blue-600 hover:text-blue-800 font-medium transition-colors">
          Export Excel
        </button>
      </div>
      <div class="overflow-x-auto">
        <table class="w-full">
          <thead class="bg-gray-50 border-b border-gray-200">
            <tr>
              <th class="px-6 py-3 text-left text-sm font-semibold text-gray-700">Data</th>
              <th class="px-6 py-3 text-left text-sm font-semibold text-gray-700">Vehicul</th>
              <th class="px-6 py-3 text-left text-sm font-semibold text-gray-700">Loc Parcare</th>
              <th class="px-6 py-3 text-left text-sm font-semibold text-gray-700">Durată</th>
              <th class="px-6 py-3 text-left text-sm font-semibold text-gray-700">Sumă</th>
            </tr>
          </thead>
          <tbody class="divide-y divide-gray-200">
            <tr v-for="transaction in transactions" :key="transaction.id" class="hover:bg-gray-50">
              <td class="px-6 py-4 text-gray-700">{{ transaction.date }}</td>
              <td class="px-6 py-4 text-gray-700 font-medium">{{ transaction.vehicle }}</td>
              <td class="px-6 py-4 text-gray-700">{{ transaction.spot }}</td>
              <td class="px-6 py-4 text-gray-700">{{ transaction.duration }}</td>
              <td class="px-6 py-4 text-gray-800 font-semibold">{{ transaction.amount }} RON</td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
const weeklyOccupancy = [
  { name: 'Luni', percentage: 78 },
  { name: 'Marți', percentage: 82 },
  { name: 'Miercuri', percentage: 75 },
  { name: 'Joi', percentage: 88 },
  { name: 'Vineri', percentage: 92 },
  { name: 'Sâmbătă', percentage: 45 },
  { name: 'Duminică', percentage: 38 }
]

const topVehicles = [
  { plate: 'B-123-ABC', owner: 'Popescu Ion', visits: 45 },
  { plate: 'B-789-DEF', owner: 'Vasilescu Andrei', visits: 38 },
  { plate: 'B-321-GHI', owner: 'Georgescu Elena', visits: 32 },
  { plate: 'B-987-MNO', owner: 'Dumitrescu Ana', visits: 28 },
  { plate: 'B-258-STU', owner: 'Constantinescu Laura', visits: 25 }
]

const transactions = [
  { id: 1, date: '18.11.2025', vehicle: 'B-123-ABC', spot: 'A-02', duration: '5h 30m', amount: '35' },
  { id: 2, date: '18.11.2025', vehicle: 'B-789-DEF', spot: 'A-06', duration: '4h 15m', amount: '28' },
  { id: 3, date: '18.11.2025', vehicle: 'B-321-GHI', spot: 'B-12', duration: '3h 45m', amount: '25' },
  { id: 4, date: '17.11.2025', vehicle: 'B-456-XYZ', spot: 'C-05', duration: '6h 00m', amount: '40' },
  { id: 5, date: '17.11.2025', vehicle: 'B-987-MNO', spot: 'D-08', duration: '2h 30m', amount: '18' }
]
</script>
