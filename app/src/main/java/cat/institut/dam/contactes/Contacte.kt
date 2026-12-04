package cat.institut.dam.contactes

import org.json.JSONObject

data class Contacte(
    val id: Int,
    val nom: String,
    val username: String,
    val email: String,
    val telefon: String,
    val web: String,
    val carrer: String,
    val ciutat: String,
    val codiPostal: String,
    val latitud: Double,
    val longitud: Double
) {
    val inicials: String
        get() = nom.trim()
            .split(Regex("\\s+"))
            .filter(String::isNotBlank)
            .take(2)
            .mapNotNull { it.firstOrNull()?.uppercaseChar() }
            .joinToString("")

    val adrecaCompleta: String
        get() = listOf(carrer, ciutat, codiPostal)
            .filter(String::isNotBlank)
            .joinToString(", ")

    val urlAvatar: String
        get() = "https://i.pravatar.cc/300?u=$username"

    companion object {
        fun desDeJson(json: JSONObject): Contacte {
            val adreca = json.getJSONObject("address")
            val geo = adreca.getJSONObject("geo")
            return Contacte(
                id = json.getInt("id"),
                nom = json.getString("name"),
                username = json.getString("username"),
                email = json.getString("email"),
                telefon = json.getString("phone"),
                web = json.getString("website"),
                carrer = adreca.getString("street"),
                ciutat = adreca.getString("city"),
                codiPostal = adreca.getString("zipcode"),
                latitud = geo.getString("lat").toDouble(),
                longitud = geo.getString("lng").toDouble()
            )
        }
    }
}
