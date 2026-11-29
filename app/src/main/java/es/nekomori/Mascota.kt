package es.nekomori

/**
 * Estado de la mascota tal como lo devuelve la API (GET /api/mascota).
 * Solo guarda datos: las reglas (límites 0-100, desgaste, recompensas)
 * viven en MascotaService del backend.
 *  - hambre: 0 = saciado, 100 = hambriento
 *  - higiene y ánimo: 100 = mejor estado
 */
data class Mascota(
    val nombre: String,
    val hambre: Int,
    val higiene: Int,
    val animo: Int,
    val monedas: Int
)
