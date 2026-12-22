/*
 * SPDX-FileCopyrightText: 2021 Aurora OSS
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package com.aurora.store.data.receiver

import android.content.Context
import android.content.Intent
import android.app.NotificationManager
import android.os.Handler
import android.os.Looper
import com.aurora.Constants.NOTIFICATION_CHANNEL_ALERTS
import com.aurora.store.util.PackageUtil
import android.content.pm.PackageManager
import android.util.Log
import com.aurora.Constants.PACKAGE_NAME_APP_GALLERY
import com.aurora.extensions.TAG
import com.huawei.appgallery.coreservice.api.ApiClient
import com.huawei.appgallery.coreservice.api.ApiCode
import com.huawei.appgallery.coreservice.api.IConnectionResult
import com.huawei.appgallery.coreservice.api.PendingCall
import com.huawei.appgallery.coreservice.internal.framework.ipc.transport.data.BaseIPCRequest
import com.huawei.appgallery.coreservice.internal.framework.ipc.transport.data.BaseIPCResponse
import com.huawei.appmarket.service.externalservice.distribution.thirdsilentinstall.SilentInstallRequest
import com.huawei.appmarket.service.externalservice.distribution.thirdsilentinstall.SilentInstallResponse
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class InstallerStatusReceiver : BaseInstallerStatusReceiver() {

    override fun doAppropriatePrompt(context: Context, intent: Intent, sessionId: Int) {
        if (!PackageUtil.hasSupportedAppGallery(context) || !isHuaweiSilentInstallSupported(context)) {
            promptUser(context, intent)
            return
        }

        val pending = goAsync()
        val main = Handler(Looper.getMainLooper())
        var client: ApiClient? = null
        var finished = false

        fun complete(accepted: Boolean, reason: String) {
            main.post {
                if (finished) return@post
                finished = true
                main.removeCallbacksAndMessages(null)
                Log.i(TAG, "AppGallery session=$sessionId accepted=$accepted ($reason)")
                try {
                    runCatching { client?.disconnect() }
                    if (!accepted) {
                        val manager = context.getSystemService(NotificationManager::class.java)
                        val alerts = manager.areNotificationsEnabled() &&
                            (manager.getNotificationChannel(NOTIFICATION_CHANNEL_ALERTS)?.importance
                                ?: NotificationManager.IMPORTANCE_NONE) != NotificationManager.IMPORTANCE_NONE
                        promptUser(context, intent, notifyOnly = alerts)
                    }
                } finally {
                    pending.finish()
                }
            }
        }

        // Keep the receiver alive for the IPC call, within Android's broadcast deadline.
        main.postDelayed({ complete(false, "timeout") }, 7000)
        val callbacks = object : ApiClient.ConnectionCallback {
            override fun onConnected() {
                main.post {
                    if (finished) return@post
                    try {
                        val request = SilentInstallRequest().apply { setSessionId(sessionId) }
                        val call = PendingCall<BaseIPCRequest, BaseIPCResponse>(
                            requireNotNull(client), request
                        )
                        call.setCallback { status ->
                            val result = (status.response as? SilentInstallResponse)?.result
                            complete(
                                status.statusCode == ApiCode.SUCCESS && result == ApiCode.SUCCESS,
                                "status=${status.statusCode}, result=$result"
                            )
                        }
                    } catch (e: Exception) {
                        complete(false, e.javaClass.simpleName)
                    }
                }
            }

            override fun onConnectionSuspended(cause: Int) = complete(false, "suspended $cause")
            override fun onConnectionFailed(result: IConnectionResult?) =
                complete(false, "connection failed")
        }
        try {
            val api = ApiClient.Builder(context.applicationContext)
                .addConnectionCallbacks(callbacks)
                .build()
            client = api
            api.connect()
        } catch (e: Exception) {
            complete(false, e.javaClass.simpleName)
        }
    }

    private fun isHuaweiSilentInstallSupported(context: Context): Boolean = try {
        val applicationInfo = context.packageManager.getApplicationInfo(
            PACKAGE_NAME_APP_GALLERY,
            PackageManager.GET_META_DATA
        )

        val supportFunction = applicationInfo.metaData.getInt("appgallery_support_function")
        Log.i(TAG, "Huawei silent install support function: $supportFunction")

        (supportFunction and (1 shl 5)) != 0
    } catch (_: Exception) {
        false
    }
}
