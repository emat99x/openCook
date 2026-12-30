/*
 *  openCook fork. Licensed under the GNU General Public License v3 or later.
 */

package com.food.opencook.ui.recipes

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp
import com.food.opencook.R

/**
 * A symbol a collection folder can carry instead of the plain folder. Outlined line drawings
 * on a 24 x 24 grid, matching the Material folder; [key] is what gets stored.
 */
internal class FolderSymbol(val key: String, @StringRes val label: Int, private val path: String) {
    val icon: ImageVector by lazy {
        ImageVector.Builder(
            name = key,
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).addPath(
            pathData = addPathNodes(path),
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 1.7f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ).build()
    }
}

internal val FOLDER_SYMBOLS = listOf(
    FolderSymbol(
        "bread", R.string.folder_icon_bread,
        "M4 10.5C4 7.5 7.5 6 12 6s8 1.5 8 4.5c0 1.1-.6 1.9-1.5 2.3V18a1 1 0 0 1-1 1h-11a1 1 0 0 1-1-1v-5.2C4.6 12.4 4 11.6 4 10.5zM9.5 9l-1.2 2.2M13 9l-1.2 2.2M16.5 9l-1.2 2.2",
    ),
    FolderSymbol(
        "croissant", R.string.folder_icon_croissant,
        "M9 8.5C10.9 7.8 13.1 7.8 15 8.5L13.8 15h-3.6zM9 8.5C7.4 9.1 6.1 10.4 5.2 12l2.9 4 2.1-1M15 8.5c1.6.6 2.9 1.9 3.8 3.5l-2.9 4-2.1-1M5.2 12C3.7 13.2 3 15.2 3 17.5c1.9.3 3.8-.2 5.1-1.5M18.8 12c1.5 1.2 2.2 3.2 2.2 5.5-1.9.3-3.8-.2-5.1-1.5",
    ),
    FolderSymbol(
        "cake_slice", R.string.folder_icon_cake_slice,
        "M3 11.5L14 6c4 .8 7 2.8 7 5.5zM3 11.5V19h18v-7.5M3 15.2h18M13.1 4a1.4 1.4 0 1 0 2.8 0a1.4 1.4 0 1 0 -2.8 0",
    ),
    FolderSymbol(
        "cake", R.string.folder_icon_cake,
        "M4 20v-7a2 2 0 0 1 2-2h12a2 2 0 0 1 2 2v7M3 20h18M4 14.5c1.3 1.6 2.7 1.6 4 0 1.3 1.6 2.7 1.6 4 0 1.3 1.6 2.7 1.6 4 0 1.3 1.6 2.7 1.6 4 0M12 11V8M12 3.2c1.2 1.3 1.2 2.6 0 2.6s-1.2-1.3 0-2.6z",
    ),
    FolderSymbol(
        "cupcake", R.string.folder_icon_cupcake,
        "M6 12h12l-1.6 8H7.6zM6 12c-1.8-.5-1.5-3.6 1.3-3.8C7.3 5.6 9.4 4 12 4s4.7 1.6 4.7 4.2c2.8.2 3.1 3.3 1.3 3.8M10 12.5l.5 7M14 12.5l-.5 7",
    ),
    FolderSymbol(
        "waffle", R.string.folder_icon_waffle,
        "M6 4h12a2 2 0 0 1 2 2v12a2 2 0 0 1-2 2H6a2 2 0 0 1-2-2V6a2 2 0 0 1 2-2zM9.3 4v16M14.7 4v16M4 9.3h16M4 14.7h16",
    ),
    FolderSymbol(
        "ice_cream", R.string.folder_icon_ice_cream,
        "M7 11a5 5 0 0 1 10 0zM8 11l4 10 4-10M9.7 15.2h4.6",
    ),
    FolderSymbol(
        "cookie", R.string.folder_icon_cookie,
        "M3.5 12a8.5 8.5 0 1 0 17.0 0a8.5 8.5 0 1 0 -17.0 0M9 8.5h.01M15 9.5h.01M8.5 14h.01M13 12.5h.01M14.5 16h.01",
    ),
    FolderSymbol(
        "cookie_bitten", R.string.folder_icon_cookie_bitten,
        "M12 3.5A8.5 8.5 0 1 0 20.5 12a3 3 0 0 1-4.2-4.3a3 3 0 0 1-4.3-4.2zM9 9h.01M8.500 14h.01M13 12.500h.01M13.500 17h.01",
    ),
    FolderSymbol(
        "pot", R.string.folder_icon_pot,
        "M5 10h14v7a3 3 0 0 1-3 3H8a3 3 0 0 1-3-3zM3 10h18M2.5 13.5H5M19 13.5h2.5M9.5 7c-.9-1.2.9-2 0-3.2M14.5 7c-.9-1.2.9-2 0-3.2",
    ),
    FolderSymbol(
        "pan", R.string.folder_icon_pan,
        "M2.5 11.5h13.5v1.5a4 4 0 0 1-4 4H6.5a4 4 0 0 1-4-4zM16 12.8l6-2.3M7 8.5c-.8-1 .8-1.8 0-2.8M11.5 8.5c-.8-1 .8-1.8 0-2.8",
    ),
    FolderSymbol(
        "oven", R.string.folder_icon_oven,
        "M5 3h14a1 1 0 0 1 1 1v16a1 1 0 0 1-1 1H5a1 1 0 0 1-1-1V4a1 1 0 0 1 1-1zM4 8h16M7.5 5.5h.01M10.5 5.5h.01M15 5.5h1.5M7 11h10v7H7zM9.5 13h5",
    ),
    FolderSymbol(
        "grill", R.string.folder_icon_grill,
        "M3.5 10h17a8.5 6.5 0 0 1-17 0zM8.500 15.800L6 21M15.500 15.800L18 21M7.200 18.500h9.600M8.500 7c-.9-1.200.9-2 0-3.500M12 7c-.9-1.200.9-2 0-3.500M15.500 7c-.9-1.200.9-2 0-3.500",
    ),
    FolderSymbol(
        "soup", R.string.folder_icon_soup,
        "M3 12h18a9 8 0 0 1-18 0zM8.5 8.5c-1-1.3 1-2.200 0-3.700M12 8.5c-1-1.3 1-2.200 0-3.700M15.5 8.5c-1-1.3 1-2.200 0-3.700",
    ),
    FolderSymbol(
        "pasta", R.string.folder_icon_pasta,
        "M3 13h18a9 7.5 0 0 1-18 0zM5.5 13c0-3.5 2.8-6 6.5-6s6.5 2.5 6.5 6M8.5 13c0-1.900 1.5-3.200 3.5-3.200s3.5 1.3 3.5 3.200M13.5 8.5L19 3.5",
    ),
    FolderSymbol(
        "salad", R.string.folder_icon_salad,
        "M3 12h18a9 8 0 0 1-18 0zM7 12c-2-2.5-.8-5.5 2.5-5.5.3-3 5-3.5 6-.8 3-.5 4.5 3.5 1.5 6.3M12 12V8",
    ),
    FolderSymbol(
        "pizza", R.string.folder_icon_pizza,
        "M4 6.5c5-3.3 11-3.3 16 0L12 21zM5.5 9.3c4-2.3 9-2.3 13 0M10 11.5h.01M14 12.5h.01M11.8 15.5h.01",
    ),
    FolderSymbol(
        "burger", R.string.folder_icon_burger,
        "M4 10c0-3.8 3.5-6 8-6s8 2.200 8 6zM3 13.5h18M4 17h16v1a2 2 0 0 1-2 2H6a2 2 0 0 1-2-2zM9 7h.01M13 6.5h.01",
    ),
    FolderSymbol(
        "meat", R.string.folder_icon_meat,
        "M14.5 3.5c3.5 0 6 2.700 6 6 0 3.5-3 6-6.5 6-1.200 0-2.3-.3-3.200-.9L8 17.400c.5 1.400-.4 2.900-1.900 2.900-1 0-1.600-.6-1.8-1.400-.8-.2-1.400-.9-1.4-1.8 0-1.5 1.600-2.400 3-1.900l2.8-2.8c-.5-.9-.7-1.900-.7-2.900 0-3.400 3-6 6.5-6z",
    ),
    FolderSymbol(
        "fish", R.string.folder_icon_fish,
        "M3 12c3.5-5.5 10-7 14.5-2.5L21.5 6v12l-4-3.5C13 19 6.5 17.5 3 12zM7.5 11h.01",
    ),
    FolderSymbol(
        "jar", R.string.folder_icon_jar,
        "M8 3h8v3H8zM7.5 6h9L18 8.5V19a2 2 0 0 1-2 2H8a2 2 0 0 1-2-2V8.5zM6 12h12M6 17h12",
    ),
    FolderSymbol(
        "cocktail", R.string.folder_icon_cocktail,
        "M4 6h16l-8 8.5zM12 14.5V20M8 20h8M14.5 10l3.5-7",
    ),
    FolderSymbol(
        "coffee", R.string.folder_icon_coffee,
        "M4 9.5h12V15a4 4 0 0 1-4 4H8a4 4 0 0 1-4-4zM16 11h1.5a2.700 2.700 0 0 1 0 5.400H16M8 3.5v3M12 3.5v3",
    ),
    FolderSymbol(
        "fries", R.string.folder_icon_fries,
        "M5.5 11c2 2 11 2 13 0L17 21H7zM8 12V5.5h2.3v7M10.3 12.5V3.5h2.8v9M13.1 12.5V6h2.6v6.2",
    ),
    FolderSymbol(
        "sauce", R.string.folder_icon_sauce,
        "M2.5 8C5 10 7.5 10.5 10 10.5h8c0 3.8-2.8 6.5-6.5 6.5S6 14.5 5.5 12.5C5 10.8 4 9.5 2.5 8zM18 11.2c2-.7 3.5.2 3.5 1.6 0 1.6-2 2.5-4.6 1.900M11.5 17v3M7.5 20h8",
    ),
    FolderSymbol(
        "dough", R.string.folder_icon_dough,
        "M3 17c0-4.5 4-7.5 9-7.5s9 3 9 7.5c0 1-.8 1.5-2 1.5H5c-1.2 0-2-.5-2-1.5zM8 13.5c1-1 2.2-1.500 3.5-1.6M8.5 4.5h7a1.5 1.5 0 0 1 0 3h-7a1.5 1.5 0 0 1 0-3zM7 6H3.5M17 6h3.5",
    ),
    FolderSymbol(
        "snacks", R.string.folder_icon_snacks,
        "M12 20c-5 0-9-3-9-8 0-3.5 2-6 4.8-6 2.5 0 4.2 1.8 4.2 4 0 2.5-2.5 5.5-6 7.5M12 20c5 0 9-3 9-8 0-3.5-2-6-4.8-6-2.5 0-4.2 1.8-4.2 4 0 2.5 2.5 5.5 6 7.5",
    ),
    FolderSymbol(
        "dips", R.string.folder_icon_dips,
        "M3 13h18c0 4.4-4 7-9 7s-9-2.6-9-7zM9.5 13L8 4.5 17 7l-3.5 6M7 16c2 1 3-1 5 0s3-1 5 0",
    ),
    FolderSymbol(
        "star", R.string.folder_icon_star,
        "M12 3.5l2.600 5.400 5.900.8-4.3 4.100 1 5.8L12 16.8l-5.200 2.8 1-5.8-4.3-4.100 5.900-.8z",
    ),
    FolderSymbol(
        "heart", R.string.folder_icon_heart,
        "M12 20C6 16 3 12.5 3 9a4.5 4.5 0 0 1 9-1.5A4.5 4.5 0 0 1 21 9c0 3.5-3 7-9 11z",
    ),
)

/** The icon stored as [key]; the plain folder for null or a key this version doesn't know. */
internal fun folderIcon(key: String?): ImageVector =
    FOLDER_SYMBOLS.firstOrNull { it.key == key }?.icon ?: Icons.Outlined.Folder
