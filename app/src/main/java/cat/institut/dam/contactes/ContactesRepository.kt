package cat.institut.dam.contactes

import android.net.Uri
import java.util.Locale

object ContactesRepository {
    private var contactes: List<Contacte> = emptyList()
    private val favorits = mutableSetOf<Int>()
    private val fotos = mutableMapOf<Int, Uri>()

    fun llista(): List<Contacte> = contactes

    fun contacte(id: Int): Contacte? = contactes.firstOrNull { it.id == id }

    fun actualitza(novs: List<Contacte>) {
        contactes = novs.toList()
    }

    fun esFavorit(id: Int): Boolean = id in favorits

    fun alternaFavorit(id: Int) {
        if (!favorits.add(id)) favorits.remove(id)
    }

    fun cerca(texte: String): List<Contacte> {
        val consulta = texte.trim().lowercase(Locale.ROOT)
        if (consulta.isEmpty()) return contactes
        return contactes.filter {
            it.nom.lowercase(Locale.ROOT).contains(consulta) ||
                it.ciutat.lowercase(Locale.ROOT).contains(consulta) ||
                it.email.lowercase(Locale.ROOT).contains(consulta)
        }
    }

    fun desaFoto(id: Int, uri: Uri) {
        fotos[id] = uri
    }

    fun foto(id: Int): Uri? = fotos[id]
}
