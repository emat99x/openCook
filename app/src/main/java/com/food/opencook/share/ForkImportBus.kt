/*
 *  openCook fork. Licensed under the GNU General Public License v3 or later.
 */

package com.food.opencook.share

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

/** A recipe file handed to the app. [ask]: opened with openCook, so confirm before importing. */
class IncomingFile(val bytes: ByteArray, val ask: Boolean)

/** Holds it until the main screen is there, also across the first start. */
@Singleton
class ForkImportBus @Inject constructor() {
    private val _file = MutableStateFlow<IncomingFile?>(null)
    val file = _file.asStateFlow()

    fun submit(file: IncomingFile) { _file.value = file }
    fun clear() { _file.value = null }
}
