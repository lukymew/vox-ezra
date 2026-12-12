/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package com.voxezra.app.vault

import android.content.ContentResolver
import android.net.Uri
import android.provider.DocumentsContract
import android.provider.DocumentsContract.Document
import java.io.IOException

/**
 * Pasta do vault acessada pelo Storage Access Framework, direto com [DocumentsContract]
 * (sem biblioteca extra). Cada instância é uma pasta dentro da árvore [treeUri] escolhida pelo usuário.
 *
 * Só funciona de verdade num aparelho: a JVM dos testes não tem o SAF.
 */
class SafVaultDirectory(
    private val resolver: ContentResolver,
    private val treeUri: Uri,
    private val documentId: String,
) : VaultDirectory {
    private val directoryUri: Uri get() = DocumentsContract.buildDocumentUriUsingTree(treeUri, documentId)

    private data class Child(val id: String, val name: String, val mime: String)

    private fun children(): List<Child> {
        val uri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, documentId)
        val columns = arrayOf(Document.COLUMN_DOCUMENT_ID, Document.COLUMN_DISPLAY_NAME, Document.COLUMN_MIME_TYPE)
        val cursor = resolver.query(uri, columns, null, null, null)
            ?: throw VaultException(SaveFailure.Io("a pasta não pôde ser lida"))
        return cursor.use { c ->
            buildList {
                while (c.moveToNext()) add(Child(c.getString(0) ?: "", c.getString(1) ?: "", c.getString(2) ?: ""))
            }
        }
    }

    override fun childNames(): List<String> = children().map { it.name }

    override fun subdirectory(name: String): VaultDirectory {
        val existing = children().firstOrNull { it.name == name }
        if (existing != null) {
            if (existing.mime != Document.MIME_TYPE_DIR) {
                throw VaultException(SaveFailure.Io("já existe um arquivo chamado \"$name\" no vault"))
            }
            return SafVaultDirectory(resolver, treeUri, existing.id)
        }
        val created = DocumentsContract.createDocument(resolver, directoryUri, Document.MIME_TYPE_DIR, name)
            ?: throw VaultException(SaveFailure.Io("não foi possível criar a pasta \"$name\""))
        return SafVaultDirectory(resolver, treeUri, DocumentsContract.getDocumentId(created))
    }

    override fun createFile(name: String, content: String): String {
        val uri = DocumentsContract.createDocument(resolver, directoryUri, MIME_MARKDOWN, name)
            ?: throw VaultException(SaveFailure.Io("o Android recusou criar o arquivo"))
        try {
            val stream = resolver.openOutputStream(uri, "wt")
                ?: throw IOException("não foi possível abrir o arquivo para escrita")
            stream.bufferedWriter(Charsets.UTF_8).use { it.write(content) }
        } catch (e: Exception) {
            discard(uri)
            throw e
        }
        return finalName(uri, name)
    }

    /** Alguns provedores mudam o nome (por exemplo, acrescentam `.txt`). Tenta devolver o nome pedido. */
    private fun finalName(uri: Uri, wanted: String): String {
        val actual = displayName(resolver, uri) ?: return wanted
        if (actual == wanted) return actual
        val renamed = try {
            DocumentsContract.renameDocument(resolver, uri, wanted)
        } catch (ignored: Exception) {
            null
        }
        return if (renamed != null) displayName(resolver, renamed) ?: wanted else actual
    }

    private fun discard(uri: Uri) {
        try {
            DocumentsContract.deleteDocument(resolver, uri)
        } catch (ignored: Exception) {
            // melhor esforço: o erro original é o que importa
        }
    }

    companion object {
        private const val MIME_MARKDOWN = "text/markdown"

        /** Nome de exibição de um documento, ou null se não der para ler. */
        fun displayName(resolver: ContentResolver, uri: Uri): String? = try {
            resolver.query(uri, arrayOf(Document.COLUMN_DISPLAY_NAME), null, null, null)?.use { c ->
                if (c.moveToFirst()) c.getString(0) else null
            }
        } catch (ignored: Exception) {
            null
        }
    }
}
