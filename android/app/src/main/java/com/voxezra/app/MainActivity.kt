/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package com.voxezra.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.voxezra.app.ui.CaptureScreen
import com.voxezra.app.ui.theme.VoxEzraTheme

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            VoxEzraTheme {
                Surface {
                    val status by viewModel.status.collectAsState()
                    val vault by viewModel.vault.collectAsState()
                    val save by viewModel.save.collectAsState()
                    val pickVault = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
                        if (uri != null) viewModel.onVaultChosen(uri)
                    }
                    CaptureScreen(
                        status = status,
                        vault = vault,
                        save = save,
                        onChooseVault = { pickVault.launch(null) },
                        onSave = viewModel::saveNote,
                        onResultShown = viewModel::onResultShown,
                    )
                }
            }
        }
    }
}
