package cat.institut.dam.contactes

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat

object Notificacions {
    private const val ID_CANAL = "contactes_carregats"
    private const val ID_NOTIFICACIO = 1

    fun mostra(context: Context, nombreContactes: Int) {
        val gestorSistema = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            gestorSistema.createNotificationChannel(
                NotificationChannel(
                    ID_CANAL,
                    context.getString(R.string.canal_notificacions),
                    NotificationManager.IMPORTANCE_DEFAULT
                )
            )
        }

        val notificacio = NotificationCompat.Builder(context, ID_CANAL)
            .setSmallIcon(R.drawable.ic_notificacio)
            .setContentTitle(context.getString(R.string.notificacio_titol))
            .setContentText(context.getString(R.string.notificacio_text, nombreContactes))
            .setAutoCancel(true)
            .build()
        NotificationManagerCompat.from(context).notify(ID_NOTIFICACIO, notificacio)
    }
}
