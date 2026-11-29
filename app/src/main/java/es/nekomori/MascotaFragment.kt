package es.nekomori

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment

/**
 * Pantalla de la mascota (RF-07 a RF-10).
 * Muestra el estado y lanza las acciones. La lógica la hace el backend,
 * así que la app solo pinta lo que devuelve la API.
 *
 * TODO cuando esté la API (Manuel):
 *  - cargar el estado con GET /api/mascota
 *  - alimentar -> POST /api/mascota/acciones/alimentar (409 = sin existencias)
 *  - acariciar -> POST /api/mascota/acciones/acariciar
 *  - limpiar   -> POST /api/mascota/acciones/limpiar
 *  - nombre (capítulo 1) -> PUT /api/mascota/nombre
 */
class MascotaFragment : Fragment(R.layout.fragment_mascota) {

    // Datos de prueba hasta conectar con la API
    private var mascota = Mascota(nombre = "Neko", hambre = 50, higiene = 50, animo = 50, monedas = 20)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        view.findViewById<Button>(R.id.btnAlimentar).setOnClickListener { accion("alimentar") }
        view.findViewById<Button>(R.id.btnAcariciar).setOnClickListener { accion("acariciar") }
        view.findViewById<Button>(R.id.btnLimpiar).setOnClickListener { accion("limpiar") }

        pintar(view, mascota)
    }

    private fun accion(nombre: String) {
        // Aquí irá la llamada a la API; por ahora solo avisa
        Toast.makeText(requireContext(), "Pendiente de conectar: $nombre", Toast.LENGTH_SHORT).show()
    }

    private fun pintar(v: View, m: Mascota) {
        v.findViewById<TextView>(R.id.tvNombre).text = m.nombre
        v.findViewById<TextView>(R.id.tvMonedas).text = "${m.monedas} monedas"
        v.findViewById<ProgressBar>(R.id.barHambre).progress = m.hambre
        v.findViewById<ProgressBar>(R.id.barHigiene).progress = m.higiene
        v.findViewById<ProgressBar>(R.id.barAnimo).progress = m.animo
    }
}
