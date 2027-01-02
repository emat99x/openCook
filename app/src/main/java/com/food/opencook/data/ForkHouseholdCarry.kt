/*
 *  openCook fork. Licensed under the GNU General Public License v3 or later.
 */

package com.food.opencook.data

import com.food.opencook.data.local.OpenCookDatabase
import com.food.opencook.data.local.entity.MessageEntity
import com.food.opencook.data.settings.SettingsRepository
import com.food.opencook.sync.Hlc
import com.food.opencook.sync.SyncClock
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Takes the recipes kept from a left household into the next one.
 *
 * A server stores every message once, under its timestamp. Sent again with the old timestamps,
 * a second household on the same server would never receive the recipes. So when the phone
 * joins a household other than the one it left, the log is stamped anew (in its old order).
 * Rejoining the same household keeps the stamps, so newer changes made there still win.
 */
@Singleton
class ForkHouseholdCarry @Inject constructor(
    private val database: OpenCookDatabase,
    private val settings: SettingsRepository,
    private val syncClock: SyncClock,
) {
    /** Call before the new household is stored: no sync must run in between. */
    suspend fun beforeJoining(householdId: String) {
        val left = settings.leftHouseholdIdOnce() ?: return
        if (left != householdId) {
            val start = syncClock.stamp()
            val log = restamp(database.messageDao().all(), start)
            if (log.isNotEmpty()) {
                database.forkHouseholdDao().replaceMessages(log)
                syncClock.observe(Hlc.parse(log.last().timestamp))
            }
            // The new household has none of the photos yet.
            database.recipeDao().resetRemoteNamesForReupload()
        }
        settings.clearLeftHouseholdId()
    }
}

/** New, ascending timestamps after [start] for a log that is already sorted by time. */
internal fun restamp(log: List<MessageEntity>, start: Hlc): List<MessageEntity> =
    log.mapIndexed { index, message ->
        val position = start.counter + 1L + index
        val stamp = Hlc(
            millis = start.millis + position / (Hlc.MAX_COUNTER + 1),
            counter = (position % (Hlc.MAX_COUNTER + 1)).toInt(),
            node = start.node,
        )
        message.copy(timestamp = stamp.pack())
    }
