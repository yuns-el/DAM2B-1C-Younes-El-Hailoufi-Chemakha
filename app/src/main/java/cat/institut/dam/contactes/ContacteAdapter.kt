package cat.institut.dam.contactes

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class ContacteAdapter(
    private val onContacteClick: (Contacte) -> Unit,
    private val onFavoritClick: (Contacte) -> Unit
) : RecyclerView.Adapter<ContacteAdapter.ContacteViewHolder>() {

    private var contactes: List<Contacte> = emptyList()

    fun actualitza(novs: List<Contacte>) {
        contactes = novs
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ContacteViewHolder {
        val vista = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_contacte, parent, false)
        return ContacteViewHolder(vista)
    }

    override fun onBindViewHolder(holder: ContacteViewHolder, position: Int) {
        holder.bind(contactes[position])
    }

    override fun getItemCount(): Int = contactes.size

    inner class ContacteViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val inicials: TextView = itemView.findViewById(R.id.tvInicials)
        private val nom: TextView = itemView.findViewById(R.id.tvNom)
        private val ciutat: TextView = itemView.findViewById(R.id.tvCiutat)
        private val correu: TextView = itemView.findViewById(R.id.tvCorreu)
        private val favorit: CheckBox = itemView.findViewById(R.id.chkFavorit)

        fun bind(contacte: Contacte) {
            inicials.text = contacte.inicials
            nom.text = contacte.nom
            ciutat.text = contacte.ciutat
            correu.text = contacte.email

            favorit.setOnCheckedChangeListener(null)
            favorit.isChecked = ContactesRepository.esFavorit(contacte.id)
            favorit.setOnCheckedChangeListener { _, _ -> onFavoritClick(contacte) }

            itemView.setOnClickListener { onContacteClick(contacte) }
        }
    }
}
