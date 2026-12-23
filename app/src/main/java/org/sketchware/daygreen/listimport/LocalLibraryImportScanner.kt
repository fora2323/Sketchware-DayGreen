package org.sketchware.daygreen.listimport

import dev.aldi.sayuti.editor.manage.LocalLibrariesUtil
import java.io.File
import java.util.TreeSet
import java.util.jar.JarFile

object LocalLibraryImportScanner {
    @JvmStatic
    fun getProjectLibraryImports(scId: String?): List<String> {
        if (scId.isNullOrBlank()) {
            return emptyList()
        }
        val result = TreeSet<String>()
        val libraries = try {
            LocalLibrariesUtil.getLocalLibraries(scId)
        } catch (_: Exception) {
            return emptyList()
        }
        if (libraries.isNullOrEmpty()) {
            return emptyList()
        }
        for (lib in libraries) {
            val jarPath = lib["jarPath"]?.toString()?.trim().orEmpty()
            if (jarPath.isNotEmpty()) {
                val jarFile = File(jarPath)
                if (jarFile.exists() && jarFile.isFile) {
                    collectClassesFromJar(jarFile, result)
                }
            }
        }
        return result.toList()
    }

    private fun collectClassesFromJar(file: File, out: MutableSet<String>) {
        try {
            JarFile(file).use { jar ->
                val entries = jar.entries()
                while (entries.hasMoreElements()) {
                    val name = entries.nextElement().name
                    if (!name.endsWith(".class")) continue
                    if (name.contains('$')) continue
                    if (name.startsWith("META-INF/")) continue
                    val simpleName = name.substringAfterLast('/').removeSuffix(".class")
                    if (simpleName == "package-info" || simpleName == "module-info" || simpleName == "R" || simpleName == "BuildConfig") {
                        continue
                    }
                    val className = name.removeSuffix(".class").replace('/', '.')
                    if (className.contains('.')) {
                        out.add(className)
                    }
                }
            }
        } catch (_: Exception) {
        }
    }
}
