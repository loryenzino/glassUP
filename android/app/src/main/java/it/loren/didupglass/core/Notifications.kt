package it.loren.didupglass.core

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.Worker
import androidx.work.WorkerParameters
import it.loren.didupglass.MainActivity
import it.loren.didupglass.R
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import java.time.Duration
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.concurrent.TimeUnit

/**
 * Notifiche locali: la sera prima controlla cosa c'è il giorno dopo
 * (compiti, verifiche, promemoria, assenze da giustificare…) e avvisa.
 */
object Notifiche {

    const val CHANNEL = "didup_promemoria"
    private const val WORK = "didup_controllo_eventi"

    fun creaCanale(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        if (manager.getNotificationChannel(CHANNEL) != null) return
        val channel = NotificationChannel(
            CHANNEL,
            "Promemoria del giorno dopo",
            NotificationManager.IMPORTANCE_DEFAULT,
        ).apply {
            description = "Compiti, verifiche e impegni di domani"
        }
        manager.createNotificationChannel(channel)
    }

    /** Programma il controllo quotidiano all'ora scelta (default 18:00). */
    fun programma(context: Context, ora: Int) {
        creaCanale(context)
        val adesso = LocalDateTime.now()
        var prossimo = LocalDateTime.of(adesso.toLocalDate(), LocalTime.of(ora.coerceIn(0, 23), 0))
        if (!prossimo.isAfter(adesso)) prossimo = prossimo.plusDays(1)
        val ritardo = Duration.between(adesso, prossimo).toMinutes().coerceAtLeast(1)

        val request = OneTimeWorkRequestBuilder<EventiWorker>()
            .setInitialDelay(ritardo, TimeUnit.MINUTES)
            .build()

        WorkManager.getInstance(context)
            .enqueueUniqueWork(WORK, ExistingWorkPolicy.REPLACE, request)
    }

    fun annulla(context: Context) {
        WorkManager.getInstance(context).cancelUniqueWork(WORK)
    }

    fun mostra(context: Context, eventi: List<EventoAgenda>) {
        if (eventi.isEmpty()) return
        creaCanale(context)
        val testo = if (eventi.size == 1) {
            eventi.first().titolo
        } else {
            "${eventi.size} impegni: " + eventi.take(2).joinToString(", ") { it.titolo }
        }
        val dettaglio = eventi.take(8).joinToString("\n") { e ->
            "${e.tipo.emoji} ${e.titolo}" + if (e.dettaglio.isNotBlank()) " — ${e.dettaglio.take(70)}" else ""
        }

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pending = PendingIntent.getActivity(
            context,
            1001,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val notifica = NotificationCompat.Builder(context, CHANNEL)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("Domani: $testo")
            .setContentText("Tocca per vedere tutti gli impegni di domani")
            .setStyle(NotificationCompat.BigTextStyle().bigText(dettaglio))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(pending)
            .build()

        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        manager.notify(2001, notifica)
    }
}

class EventiWorker(
    appContext: Context,
    params: WorkerParameters,
) : Worker(appContext, params) {

    override fun doWork(): Result {
        val prefs = PrefsStore(applicationContext)
        val settings = runBlocking { prefs.settings.first() }
        if (!settings.notifiche) return Result.success()

        val eventi = EventiCache.carica(applicationContext)
        val domani = eventiDiDomani(eventi)
        if (domani.isNotEmpty()) {
            Notifiche.mostra(applicationContext, domani)
        }

        // Riprogramma per il giorno successivo alla stessa ora.
        Notifiche.programma(applicationContext, settings.notificheOra)
        return Result.success()
    }
}
