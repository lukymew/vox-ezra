/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package com.voxezra.app.vault

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.DocumentsContract

/** Situação da pasta do vault. */
sealed interface VaultState {
    data object NotChosen : VaultState

    /** Havia uma pasta escolhida, mas o Android não garante mais o acesso. */
    data object PermissionLost : VaultState

    data class Ready(val name: String) : VaultState
}

/** Guarda a pasta escolhida (URI + permissão persistente) e entrega o [VaultStorage]. Bloqueante. */
class VaultAccess(private val context: Context) {
    private val resolver get() = context.contentResolver
    private val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    private fun savedUri(): Uri? = prefs.getString(KEY_TREE_URI, null)?.let(Uri::parse)

    fun state(): VaultState {
        val uri = savedUri() ?: return VaultState.NotChosen
        val granted = resolver.persistedUriPermissions.any {
            it.uri == uri && it.isReadPermission && it.isWritePermission
        }
        if (!granted) return VaultState.PermissionLost
        val folder = DocumentsContract.buildDocumentUriUsingTree(uri, DocumentsContract.getTreeDocumentId(uri))
        val name = SafVaultDirectory.displayName(resolver, folder)
            ?: uri.lastPathSegment?.substringAfterLast(':')?.ifEmpty { null }
            ?: "vault"
        return VaultState.Ready(name)
    }

    /** Guarda a pasta escolhida e a permissão. Lança [SecurityException] se o Android não permitir. */
    fun choose(uri: Uri) {
        resolver.takePersistableUriPermission(uri, FLAGS)
        val previous = savedUri()
        prefs.edit().putString(KEY_TREE_URI, uri.toString()).apply()
        if (previous != null && previous != uri) {
            try {
                resolver.releasePersistableUriPermission(previous, FLAGS)
            } catch (ignored: SecurityException) {
                // já não tínhamos essa permissão
            }
        }
    }

    /** O armazenamento do vault, ou null se nenhuma pasta foi escolhida. */
    fun storage(): VaultStorage? {
        val uri = savedUri() ?: return null
        return NoteSaver(SafVaultDirectory(resolver, uri, DocumentsContract.getTreeDocumentId(uri)))
    }

    private companion object {
        const val PREFS = "vault"
        const val KEY_TREE_URI = "tree_uri"
        const val FLAGS = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
    }
}
