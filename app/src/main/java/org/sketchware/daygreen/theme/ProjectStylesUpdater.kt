package org.sketchware.daygreen.theme

import a.a.a.jC
import a.a.a.wq
import a.a.a.yq
import android.content.Context
import com.besome.sketch.beans.ProjectLibraryBean
import pro.sketchware.utility.FileUtil

object ProjectStylesUpdater {

    @JvmStatic
    @JvmOverloads
    fun syncStylesXml(
        context: Context,
        scId: String?,
        compatBean: ProjectLibraryBean? = null
    ) {
        if (scId.isNullOrEmpty()) return
        try {
            val libManager = jC.c(scId)
            val previousCompat = libManager.c()
            if (compatBean != null) {
                libManager.b(compatBean)
            }
            val baseDir = wq.b(scId) + "/files/resource/values/"
            val stylesPath = baseDir + "styles.xml"
            FileUtil.makeDir(baseDir)

            val generator = yq(context.applicationContext, scId)
            generator.a(libManager, jC.b(scId), jC.a(scId))
            FileUtil.writeFile(stylesPath, generator.getXMLStyle())

            if (compatBean != null) {
                // Restore previous in-memory bean if caller hasn't committed yet
                libManager.b(previousCompat)
            }
        } catch (_: Exception) {
        }
    }
}
