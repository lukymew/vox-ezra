/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package com.voxezra.app.ui

import com.voxezra.app.vault.SaveFailure

/** Texto, em português, para o motivo de a nota não ter sido salva. */
fun SaveFailure.message(): String = when (this) {
    SaveFailure.InvalidPath -> "O caminho da nota é inválido. Nada foi gravado."
    SaveFailure.PermissionLost -> "O app perdeu o acesso à pasta do vault. Escolha a pasta de novo."
    is SaveFailure.Io -> "Não foi possível salvar a nota: $detail"
}
