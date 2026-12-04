package cat.institut.dam.contactes

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.AlarmClock
import android.widget.Button
import android.widget.CheckBox
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity

class ContacteDetallActivity : AppCompatActivity() {
    companion object {
        const val EXTRA_ID = "cat.institut.dam.contactes.EXTRA_ID"
    }

    private lateinit var contacte: Contacte
    private lateinit var ivFoto: ImageView
    private val selectorFoto = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) mostraFotoTriada(uri)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detall)
        Finestres.aplica(this, findViewById(R.id.arrel))

        val id = intent.getIntExtra(EXTRA_ID, -1)
        val contacteTrobat = ContactesRepository.contacte(id)
        if (contacteTrobat == null) {
            Toast.makeText(this, R.string.error_contacte, Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        contacte = contacteTrobat
        ivFoto = findViewById(R.id.ivFoto)
        mostraDades()
        configuraAccions()
    }

    override fun onResume() {
        super.onResume()
        if (::contacte.isInitialized && ::ivFoto.isInitialized) {
            findViewById<CheckBox>(R.id.chkFavorit).apply {
                setOnCheckedChangeListener(null)
                isChecked = ContactesRepository.esFavorit(contacte.id)
                setOnCheckedChangeListener { _, _ -> ContactesRepository.alternaFavorit(contacte.id) }
            }
        }
    }

    private fun mostraDades() {
        findViewById<TextView>(R.id.tvNom).text = contacte.nom
        findViewById<TextView>(R.id.tvEmail).text =
            getString(R.string.lbl_email) + ": ${contacte.email}"
        findViewById<TextView>(R.id.tvTelefon).text =
            getString(R.string.lbl_telefon) + ": ${contacte.telefon}"
        findViewById<TextView>(R.id.tvAdreca).text =
            getString(R.string.lbl_adreca) + ": ${contacte.adrecaCompleta}"
        findViewById<TextView>(R.id.tvWeb).text =
            getString(R.string.lbl_web) + ": ${contacte.web}"

        ivFoto.setImageResource(R.drawable.ic_contacte)
        val fotoTriada = ContactesRepository.foto(contacte.id)
        if (fotoTriada != null) {
            ivFoto.setImageURI(fotoTriada)
        } else {
            descarregaAvatar()
        }

        val favorit = findViewById<CheckBox>(R.id.chkFavorit)
        favorit.text = getString(R.string.lbl_favorit)
        favorit.isChecked = ContactesRepository.esFavorit(contacte.id)
        favorit.setOnCheckedChangeListener { _, _ ->
            ContactesRepository.alternaFavorit(contacte.id)
        }
    }

    private fun configuraAccions() {
        findViewById<Button>(R.id.btnTrucar).setOnClickListener {
            obre(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${contacte.telefon}")))
        }
        findViewById<Button>(R.id.btnCorreu).setOnClickListener {
            obre(Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:${contacte.email}")))
        }
        findViewById<Button>(R.id.btnMapa).setOnClickListener {
            val etiqueta = Uri.encode(contacte.nom)
            val ubicacio = "${contacte.latitud},${contacte.longitud}"
            obre(Intent(Intent.ACTION_VIEW, Uri.parse("geo:$ubicacio?q=$ubicacio($etiqueta)")))
        }
        findViewById<Button>(R.id.btnWeb).setOnClickListener {
            val url = if (contacte.web.startsWith("http://") || contacte.web.startsWith("https://")) {
                contacte.web
            } else {
                "https://${contacte.web}"
            }
            obre(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        }
        findViewById<Button>(R.id.btnAlarma).setOnClickListener {
            obre(
                Intent(AlarmClock.ACTION_SET_ALARM)
                    .putExtra(AlarmClock.EXTRA_HOUR, 9)
                    .putExtra(AlarmClock.EXTRA_MINUTES, 0)
                    .putExtra(AlarmClock.EXTRA_MESSAGE, getString(R.string.alarma_missatge, contacte.nom))
            )
        }
        findViewById<Button>(R.id.btnGaleria).setOnClickListener {
            selectorFoto.launch(arrayOf("image/*"))
        }
    }

    private fun descarregaAvatar() {
        Thread {
            val bitmap = ContactesService.baixaImatge(contacte.urlAvatar)
            if (bitmap != null) {
                runOnUiThread {
                    if (
                        !isFinishing &&
                        !isDestroyed &&
                        ContactesRepository.foto(contacte.id) == null
                    ) {
                        ivFoto.setImageBitmap(bitmap)
                    }
                }
            }
        }.start()
    }

    private fun mostraFotoTriada(uri: Uri) {
        try {
            contentResolver.takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        } catch (_: SecurityException) {
            // Alguns selectors no ofereixen permís persistent, però la URI és vàlida en aquesta sessió.
        }
        ContactesRepository.desaFoto(contacte.id, uri)
        ivFoto.setImageURI(uri)
    }

    private fun obre(intent: Intent) {
        try {
            startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(this, R.string.error_app_no_disponible, Toast.LENGTH_SHORT).show()
        }
    }
}
