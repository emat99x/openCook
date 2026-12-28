/*
 *  openCook fork. Licensed under the GNU General Public License v3 or later.
 */

package com.food.opencook.share

import androidx.core.content.FileProvider

/** Own class so the fork's provider never clashes with one the original app might add. */
class ForkFileProvider : FileProvider()
