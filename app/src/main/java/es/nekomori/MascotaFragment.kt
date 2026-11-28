package es.nekomori

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import androidx.fragment.app.Fragment

/** Pantalla de la mascota. De momento con datos locales; luego se cargará desde la API. */
class MascotaFragment : Fragment(R.layout.fragment_mascota) {

    private val mascota = Mascota(nombre = "Neko", monedas = 10)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        view.findViewById<Button>(R.id.btnAlimentar).setOnClickListener { mascota.alimentar(20); pintar(view) }
        view.findViewById<Button>(R.id.btnLimpiar).setOnClickListener { mascota.limpiar(30); pintar(view) }
        view.findViewById<Button>(R.id.btnJugar).setOnClickListener { mascota.jugar(20); pintar(view) }

        pintar(view)
    }

    private fun pintar(v: View) {
        v.findViewById<TextView>(R.id.tvNombre).text = mascota.nombre
        v.findViewById<TextView>(R.id.tvMonedas).text = "${mascota.monedas} monedas"
        v.findViewById<ProgressBar>(R.id.barHambre).progress = mascota.hambre
        v.findViewById<ProgressBar>(R.id.barHigiene).progress = mascota.higiene
        v.findViewById<ProgressBar>(R.id.barAnimo).progress = mascota.animo
    }
}
