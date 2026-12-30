package com.food.opencook

import com.food.opencook.data.recipeimport.JsonLdExtractor
import com.food.opencook.data.recipeimport.WebRecipeFields
import java.io.File
import kotlinx.serialization.json.Json
import org.junit.Test

class ZzProbeTest {
    @Test fun probe() {
        val dir = File(System.getenv("PROBE_DIR") ?: return)
        val out = StringBuilder()
        dir.listFiles()!!.sorted().forEach { f ->
            val d = JsonLdExtractor.extractFirstRecipe(f.readText(), Json { ignoreUnknownKeys = true })
                ?.dto?.let(WebRecipeFields::fill)
            out.appendLine("RESULT ${f.name}: servings=${d?.openCookServings} unit=${d?.openCookServingsUnit} oven=${d?.openCookOvenTemperature}/${d?.openCookOvenMode} cook=${d?.cookTime}")
        }
        File(dir.parentFile, "probe.txt").writeText(out.toString())
    }
}
