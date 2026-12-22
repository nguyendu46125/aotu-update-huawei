// SPDX-License-Identifier: GPL-3.0-or-later
package com.aurora.store.compose.composable

import android.content.ActivityNotFoundException
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.aurora.extensions.toast
import com.aurora.store.R
import com.aurora.store.data.installer.AppInstaller
import com.aurora.store.data.model.Installer
import com.aurora.store.util.PackageUtil

/** Resume only the action that opened Settings, while its originating screen is alive. */
@Composable
fun rememberInstallAccess(): (() -> Unit) -> Unit {
    val context = LocalContext.current
    var pending by remember { mutableStateOf<(() -> Unit)?>(null) }
    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        val action = pending
        pending = null
        if (PackageUtil.canRequestPackageInstalls(context)) action?.invoke()
        else context.toast(R.string.permissions_denied)
    }
    return { action ->
        if (AppInstaller.getCurrentInstaller(context) != Installer.SESSION ||
            PackageUtil.canRequestPackageInstalls(context)
        ) {
            action()
        } else if (pending == null) {
            pending = action
            try {
                launcher.launch(PackageUtil.getInstallUnknownAppsIntent())
            } catch (_: ActivityNotFoundException) {
                pending = null
                context.toast(R.string.onboarding_permission_installer_desc)
            }
        }
    }
}
