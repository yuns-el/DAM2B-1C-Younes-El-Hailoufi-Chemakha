package cat.institut.dam.contactes

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.widget.doAfterTextChanged
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import org.json.JSONException
import java.io.IOException

/**
 * MainActivity — la llista de contactes.
 *
 * Gestiona la llista, la cerca, la càrrega de dades i l'obertura del detall.
 */
class MainActivity : AppCompatActivity() {

    companion object {
        /** Codi de la petició de permís de notificacions. */
        private const val REQUEST_NOTIFICACIONS = 100
    }

    private lateinit var etCerca: EditText
    private lateinit var btnActualitza: Button
    private lateinit var pbCarga: ProgressBar
    private lateinit var txtBuit: TextView
    private lateinit var txtAvis: TextView
    private lateinit var rvContactes: RecyclerView
    private lateinit var adapter: ContacteAdapter
    private val handler = Handler(Looper.getMainLooper())
    private var nombreContactesCarregats = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        Finestres.aplica(this, findViewById<View>(R.id.arrel))

        etCerca = findViewById(R.id.etCerca)
        btnActualitza = findViewById(R.id.btnActualitza)
        pbCarga = findViewById(R.id.pbCarga)
        txtBuit = findViewById(R.id.txtBuit)
        txtAvis = findViewById(R.id.txtAvis)
        rvContactes = findViewById(R.id.rvContactes)

        adapter = ContacteAdapter(
            onContacteClick = { contacte ->
                startActivity(
                    Intent(this, ContacteDetallActivity::class.java)
                        .putExtra(ContacteDetallActivity.EXTRA_ID, contacte.id)
                )
            },
            onFavoritClick = { contacte ->
                ContactesRepository.alternaFavorit(contacte.id)
            }
        )
        rvContactes.layoutManager = LinearLayoutManager(this)
        rvContactes.adapter = adapter

        etCerca.doAfterTextChanged { text ->
            mostraContactes(ContactesRepository.cerca(text?.toString().orEmpty()))
        }
        btnActualitza.setOnClickListener { carrega() }
        carrega()
    }

    private fun carrega() {
        pbCarga.visibility = View.VISIBLE
        btnActualitza.isEnabled = false
        txtAvis.visibility = View.GONE

        Thread {
            try {
                val contactes = try {
                    ContactesService.desDeXarxa() to false
                } catch (_: IOException) {
                    ContactesService.desDeRecurs(this) to true
                }
                handler.post {
                    ContactesRepository.actualitza(contactes.first)
                    mostraContactes(ContactesRepository.cerca(etCerca.text.toString()))
                    txtAvis.visibility = if (contactes.second) View.VISIBLE else View.GONE
                    if (contactes.second) txtAvis.setText(R.string.avis_dades_locals)
                    nombreContactesCarregats = contactes.first.size
                    demanaPermisNotificacions()
                    pbCarga.visibility = View.GONE
                    btnActualitza.isEnabled = true
                }
            } catch (_: IOException) {
                mostraErrorCarrega()
            } catch (_: JSONException) {
                mostraErrorCarrega()
            }
        }.start()
    }

    private fun mostraContactes(contactes: List<Contacte>) {
        adapter.actualitza(contactes)
        if (contactes.isEmpty()) {
            txtBuit.setText(
                if (etCerca.text.isNullOrBlank()) R.string.txt_buit else R.string.txt_buit_cerca
            )
            txtBuit.visibility = View.VISIBLE
        } else {
            txtBuit.visibility = View.GONE
        }
    }

    private fun mostraErrorCarrega() {
        handler.post {
            pbCarga.visibility = View.GONE
            btnActualitza.isEnabled = true
            Toast.makeText(this, R.string.error_carrega, Toast.LENGTH_SHORT).show()
        }
    }

    /**
     * A partir d'Android 13 (API 33) cal demanar permís en temps d'execució
     * per poder mostrar notificacions. En versions anteriors el permís no
     * existeix i no cal demanar-lo.
     */
    private fun demanaPermisNotificacions() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            Notificacions.mostra(this, nombreContactesCarregats)
            return
        }
        val permissio = Manifest.permission.POST_NOTIFICATIONS
        if (ContextCompat.checkSelfPermission(this, permissio) == PackageManager.PERMISSION_GRANTED) {
            Notificacions.mostra(this, nombreContactesCarregats)
            return
        }
        requestPermissions(arrayOf(permissio), REQUEST_NOTIFICACIONS)
    }

    /**
     * Resposta de l'usuari a la petició de permís: si el denega, avisa'l amb
     * un Toast.
     */
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQUEST_NOTIFICACIONS) {
            val concedit = grantResults.isNotEmpty() &&
                grantResults[0] == PackageManager.PERMISSION_GRANTED
            if (concedit) {
                Notificacions.mostra(this, nombreContactesCarregats)
            } else {
                Toast.makeText(this, R.string.permis_denegada, Toast.LENGTH_LONG).show()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (::adapter.isInitialized) {
            mostraContactes(ContactesRepository.cerca(etCerca.text.toString()))
        }
    }
}
