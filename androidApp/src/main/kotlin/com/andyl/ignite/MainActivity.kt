package com.andyl.ignite

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import com.andyl.ignite.data.db.AndroidContextHolder
import com.andyl.ignite.di.initKoin
import com.andyl.ignite.domain.ReceiverController
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch
import org.koin.core.context.GlobalContext

class MainActivity : ComponentActivity() {

    private val activityScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { _ -> startTransferService() }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        // IgniteApplication ya inicializó Koin; runCatching hace idempotente el segundo init.
        AndroidContextHolder.context = applicationContext
        initKoin()
        ensureNotificationPermissionAndStartService()
        observeReceiverPower()

        setContent {
            App()
        }
    }

    override fun onDestroy() {
        activityScope.cancel()
        // No detenemos el servicio aquí: debe sobrevivir si hay transferencias
        // activas. El sistema lo matará si hace falta. Si se quiere stop
        // explícito al salir, descomentar la línea de abajo.
        // TransferForegroundService.stop(this)
        super.onDestroy()
    }

    private fun ensureNotificationPermissionAndStartService() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            when (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)) {
                PackageManager.PERMISSION_GRANTED -> startTransferService()
                else -> notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        } else {
            startTransferService()
        }
    }

    private fun startTransferService() {
        // Si está pausado (⏻), no hay notificación: ReceiverController manda.
        val controller = runCatching {
            GlobalContext.get().get<ReceiverController>()
        }.getOrNull()
        if (controller?.active?.value == false) return
        // El nombre real se actualizará cuando HomeViewModel llame a notifier.onIdle()
        TransferForegroundService.start(this)
    }

    /**
     * Arranca/detiene el FGS desde una Activity visible: Android 12+ restringe
     * iniciar foreground services desde background y Play exige que el uso sea
     * iniciado por el usuario. La primera emisión la maneja
     * [ensureNotificationPermissionAndStartService] para respetar el flujo de
     * permiso de notificaciones.
     */
    private fun observeReceiverPower() {
        activityScope.launch {
            val controller = runCatching {
                GlobalContext.get().get<ReceiverController>()
            }.getOrNull() ?: return@launch
            controller.active.drop(1).collect { active ->
                if (active) {
                    TransferForegroundService.start(this@MainActivity)
                } else {
                    TransferForegroundService.stop(this@MainActivity)
                }
            }
        }
    }
}
