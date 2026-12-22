/*
 * SPDX-FileCopyrightText: 2021 Aurora OSS
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package com.aurora.store.data.providers

import android.content.Context
import com.aurora.store.util.Preferences
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.serialization.json.Json

@Singleton
class BlacklistProvider @Inject constructor(
    private val json: Json,
    @ApplicationContext val context: Context
) {

    companion object {
        private const val PREFERENCE_BLACKLIST = "PREFERENCE_BLACKLIST"
    }

    var blacklist: MutableSet<String>
        set(value) = Preferences.putString(
            context,
            PREFERENCE_BLACKLIST,
            json.encodeToString(value)
        )
        get() {
            return try {
                val rawBlacklist = Preferences.getString(context, PREFERENCE_BLACKLIST)
                if (rawBlacklist.isNullOrEmpty()) {
                    mutableSetOf()
                } else {
                    json.decodeFromString<MutableSet<String>>(rawBlacklist)
                }
            } catch (_: Exception) {
                mutableSetOf()
            }
        }

    fun isBlacklisted(packageName: String): Boolean = blacklist.contains(packageName)

    fun blacklist(packageName: String) {
        blacklist = blacklist.apply {
            add(packageName)
        }
    }

    fun whitelist(packageName: String) {
        blacklist = blacklist.apply {
            remove(packageName)
        }
    }
}
