package es.nekomori

/** Estado del gato. Mismos campos que la tabla `mascota` (valores 0-100). */
data class Mascota(
    var nombre: String,
    var hambre: Int = 50,   // 0 = saciado, 100 = hambriento
    var higiene: Int = 50,
    var animo: Int = 50,
    var monedas: Int = 0
) {
    private fun lim(v: Int) = v.coerceIn(0, 100)

    fun alimentar(reduccion: Int) { hambre = lim(hambre - reduccion) }
    fun limpiar(aumento: Int) { higiene = lim(higiene + aumento) }
    fun jugar(aumento: Int) { animo = lim(animo + aumento) }
}
