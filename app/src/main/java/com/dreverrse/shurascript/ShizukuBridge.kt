package com.dreverrse.shurascript

import android.content.ComponentName
import android.content.Context
import android.content.ServiceConnection
import android.content.pm.PackageManager
import android.os.IBinder
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import rikka.shizuku.Shizuku

/**
 * Holds the Shizuku permission state and the bound FileService (running as the ADB shell
 * uid). Android 11+ blocks app-on-app writes into Android/data, so shell is the only
 * non-root identity that can still reach MLBB's assets folder.
 */
object ShizukuBridge {
    data class State(
        val available: Boolean = false,
        val granted: Boolean = false,
        val bound: Boolean = false,
        val service: IFileService? = null,
    )

    private const val REQUEST_CODE = 4242

    private val _state = MutableStateFlow(State())
    val state: StateFlow<State> = _state

    private var appCtx: Context? = null
    private var started = false
    private var args: Shizuku.UserServiceArgs? = null

    private val binderReceived = Shizuku.OnBinderReceivedListener { refresh() }

    private val binderDead = Shizuku.OnBinderDeadListener {
        _state.value = State()
        refresh()
    }

    private val permissionListener = Shizuku.OnRequestPermissionResultListener { _, grant ->
        val granted = grant == PackageManager.PERMISSION_GRANTED
        _state.update { it.copy(granted = granted) }
        if (granted) bind()
    }

    private val connection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, binder: IBinder?) {
            val svc = binder?.let { IFileService.Stub.asInterface(it) }
            _state.update { it.copy(service = svc, bound = svc != null) }
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            _state.update { it.copy(service = null, bound = false) }
        }
    }

    fun init(ctx: Context) {
        if (started) return
        started = true
        appCtx = ctx.applicationContext
        Shizuku.addBinderReceivedListenerSticky(binderReceived)
        Shizuku.addBinderDeadListener(binderDead)
        Shizuku.addRequestPermissionResultListener(permissionListener)
        refresh()
    }

    fun refresh() {
        val alive = runCatching { Shizuku.pingBinder() }.getOrDefault(false)
        val granted = alive && runCatching {
            Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED
        }.getOrDefault(false)
        _state.update { it.copy(available = alive, granted = granted) }
        if (granted) bind()
    }

    fun requestPermission() {
        runCatching { Shizuku.requestPermission(REQUEST_CODE) }
    }

    fun openShizuku(ctx: Context): Boolean {
        val intent = ctx.packageManager.getLaunchIntentForPackage("moe.shizuku.manager")
        if (intent == null) return false
        runCatching { ctx.startActivity(intent.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)) }
        return true
    }

    private fun bind() {
        val ctx = appCtx ?: return
        if (_state.value.bound) return
        if (!_state.value.available || !_state.value.granted) return
        val userService = Shizuku.UserServiceArgs(
            ComponentName(ctx.packageName, FileService::class.java.name),
        )
            .daemon(false)
            .processNameSuffix("fs")
            .debuggable(false)
            .version(1)
        args = userService
        runCatching { Shizuku.bindUserService(userService, connection) }
    }

    fun unbind() {
        args?.let { runCatching { Shizuku.unbindUserService(it, connection, true) } }
        _state.update { it.copy(service = null, bound = false) }
        args = null
    }
}
