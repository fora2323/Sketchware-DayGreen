package mod.pranav.dependency.resolver

import android.os.Environment

import com.google.gson.Gson
import kotlinx.coroutines.runBlocking
import mod.hey.studios.build.BuildSettings
import mod.hey.studios.util.Helper
import mod.jbk.build.BuiltInLibraries
import org.cosmic.ide.dependency.resolver.api.Artifact
import org.cosmic.ide.dependency.resolver.api.EventReciever
import org.cosmic.ide.dependency.resolver.api.Repository
import org.cosmic.ide.dependency.resolver.eventReciever
import org.cosmic.ide.dependency.resolver.initHost
import org.cosmic.ide.dependency.resolver.okHttpClient
import org.cosmic.ide.dependency.resolver.repositories
import okhttp3.Request
import org.sketchware.daygreen.FileCheckUtils
import pro.sketchware.SketchApplication
import pro.sketchware.utility.FileUtil
import com.android.tools.r8.CompilationMode
import com.android.tools.r8.D8
import com.android.tools.r8.D8Command
import com.android.tools.r8.OutputMode
import java.io.File
import java.io.IOException
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.Paths
import java.util.regex.Pattern
import java.util.zip.ZipFile
import kotlin.io.path.readText
import kotlin.io.path.writeText

class DependencyResolver(
    private val groupId: String,
    private val artifactId: String,
    private val version: String,
    private val skipDependencies: Boolean,
    private val buildSettings: BuildSettings,
    private val minAPILevel: Int
) {
    private val downloadPath: String =
        FileUtil.getExternalStorageDir() + "/.sketchware/libs/local_libs"

    private val repositoriesJson = Paths.get(
        Environment.getExternalStorageDirectory().absolutePath,
        ".sketchware",
        "libs",
        "repositories.json"
    )

    init {
        if (Files.notExists(repositoriesJson)) {
            Files.createDirectories(repositoriesJson.parent)
            repositoriesJson.writeText(MavenRepositories.DEFAULT_REPOS)
        }
        Gson().fromJson(repositoriesJson.readText(), Helper.TYPE_MAP_LIST).forEach {
            val url: String? = it["url"] as String?
            if (url != null) {
                repositories.add(object : Repository {
                    override fun getName(): String {
                        return it["name"] as String
                    }

                    override fun getURL(): String {
                        return if (url.endsWith("/")) {
                            url.substringBeforeLast("/")
                        } else {
                            url
                        }
                    }
                })
            }
        }
    }

    open class DependencyResolverCallback : EventReciever() {
        override fun artifactFound(artifact: Artifact) {}
        override fun onArtifactNotFound(artifact: Artifact) {}
        override fun onFetchingLatestVersion(artifact: Artifact) {}
        override fun onFetchedLatestVersion(artifact: Artifact, version: String) {}
        override fun onResolving(artifact: Artifact, dependency: Artifact) {}
        override fun onResolutionComplete(artifact: Artifact) {}
        override fun onSkippingResolution(artifact: Artifact) {}
        override fun onVersionNotFound(artifact: Artifact) {}
        override fun onDependenciesNotFound(artifact: Artifact) {}
        override fun onInvalidScope(artifact: Artifact, scope: String) {}
        override fun onInvalidPOM(artifact: Artifact) {}
        override fun onDownloadStart(artifact: Artifact) {}
        override fun onDownloadEnd(artifact: Artifact) {}
        override fun onDownloadError(artifact: Artifact, error: Throwable) {}
        open fun unzipping(artifact: Artifact) {}
        open fun dexing(artifact: Artifact) {}
        open fun onTaskCompleted(artifacts: List<String>) {}
        open fun dexingFailed(artifact: Artifact, e: Exception) {}
        open fun invalidPackaging(artifact: Artifact) {}
    }

    fun resolveDependency(callback: DependencyResolverCallback) = runBlocking {
        eventReciever = callback
        val dependency = initHost(Artifact(groupId, artifactId, version))
            ?: return@runBlocking
        val pom = dependency.getPOM()
        if (pom == null) {
            callback.onArtifactNotFound(dependency)
            return@runBlocking
        }
        val packaging = pom.packaging
        dependency.extension = if (!packaging.isNullOrEmpty() && packaging != "bundle") packaging else "jar"

        if (dependency.extension != "jar" && dependency.extension != "aar") {
            if (dependency.extension.isEmpty() || dependency.extension == "bundle") {
                dependency.extension = "jar"
            } else {
                callback.invalidPackaging(dependency)
                return@runBlocking
            }
        }

        val context = SketchApplication.getContext()
        FileCheckUtils.ensureLegacyAndroidJar(context)

        val libraryJars = mutableListOf<Path>()

        val customAndroidJarPath = buildSettings.getValue(BuildSettings.SETTING_ANDROID_JAR_PATH, "")
        val androidJarFile = if (customAndroidJarPath.isNotEmpty() && File(customAndroidJarPath).exists() && File(customAndroidJarPath).length() > 0) {
            File(customAndroidJarPath)
        } else {
            FileCheckUtils.getDefaultAndroidJar(context)
        }

        if (androidJarFile != null && androidJarFile.exists() && androidJarFile.length() > 0) {
            libraryJars.add(androidJarFile.toPath())
        }

        val coreLambdaStubs = BuiltInLibraries.EXTRACTED_COMPILE_ASSETS_PATH.toPath().resolve("core-lambda-stubs.jar")
        if (Files.isRegularFile(coreLambdaStubs) && Files.size(coreLambdaStubs) > 0) {
            libraryJars.add(coreLambdaStubs)
        }

        val dependencyClasspath = mutableListOf<Path>()

        val classpath = buildSettings.getValue(BuildSettings.SETTING_CLASSPATH, "")
        classpath.split(":").forEach {
            if (it.isEmpty()) return@forEach
            val path = Paths.get(it)
            if (Files.isRegularFile(path) && Files.size(path) > 0) {
                dependencyClasspath.add(path)
            }
        }

        // 1. Download & unzip (kalau aar) artifact utama dulu — TAPI BELUM di-dex
        val targetFile = File(downloadPath + "/${dependency.artifactId}-v${dependency.version}/classes.${dependency.extension}")
        if (!downloadArtifactSafely(dependency, targetFile, callback)) {
            return@runBlocking
        }

        if (dependency.extension == "aar") {
            callback.unzipping(dependency)
            unzip(
                Paths.get(downloadPath, "${dependency.artifactId}-v${dependency.version}", "classes.aar")
            )
            Files.delete(
                Paths.get(downloadPath, "${dependency.artifactId}-v${dependency.version}", "classes.aar")
            )
            val packageName = findPackageName(
                Paths.get(downloadPath, "${dependency.artifactId}-v${dependency.version}")
                    .toAbsolutePath().toString(),
                dependency.groupId
            )
            Paths.get(downloadPath, "${dependency.artifactId}-v${dependency.version}", "config")
                .writeText(packageName)
        }

        val jar = Paths.get(
            downloadPath, "${dependency.artifactId}-v${dependency.version}", "classes.jar"
        )

        // 2. Kalau skip sub-dependency, dex artifact utama sekarang juga & selesai
        if (skipDependencies) {
            callback.dexing(dependency)
            try {
                compileJar(jar, dependencyClasspath, libraryJars)
                callback.onResolutionComplete(dependency)
            } catch (e: Exception) {
                callback.dexingFailed(dependency, e)
                return@runBlocking
            }
            callback.onSkippingResolution(dependency)
            callback.onTaskCompleted(listOf("${dependency.artifactId}-v${dependency.version}"))
            return@runBlocking
        }

        // 3. Resolve & DOWNLOAD semua sub-dependency DULU, isi classpath lengkap
        dependency.resolveDependencyTree()

        dependency.getAllDependencies().forEach { dep ->
            if (dep.extension != "jar" && dep.extension != "aar") {
                callback.invalidPackaging(dep)
                return@forEach
            }

            if (dep.version.isEmpty()) {
                callback.onVersionNotFound(dep)
                return@forEach
            }

            val path = Paths.get(downloadPath, "${dep.artifactId}-v${dep.version}", "classes.${dep.extension}")
            if (!downloadArtifactSafely(dep, path.toFile(), callback)) {
                return@forEach
            }

            if (dep.extension == "aar") {
                callback.unzipping(dep)
                unzip(path)
                Files.delete(path)
                val packageName = findPackageName(path.parent.toAbsolutePath().toString(), dep.groupId)
                path.parent.resolve("config").writeText(packageName)
            }

            val depJar = if (dep.extension == "jar") path else Paths.get(
                downloadPath, "${dep.artifactId}-v${dep.version}", "classes.jar"
            )
            if (Files.notExists(depJar)) {
                callback.onDependenciesNotFound(dep)
                return@forEach
            }

            dependencyClasspath.add(depJar)
        }

        // 4. BARU SEKARANG dex artifact utama — classpath-nya udah lengkap sama semua sub-dependency
        callback.dexing(dependency)
        try {
            compileJar(jar, dependencyClasspath, libraryJars)
            callback.onResolutionComplete(dependency)
        } catch (e: Exception) {
            callback.dexingFailed(dependency, e)
            return@runBlocking
        }

        // 5. Dex tiap sub-dependency (masing-masing pake classpath dari SEMUA jar lain minus dirinya sendiri)
        dependency.getAllDependencies().forEach { dep ->
            val depJar = Paths.get(downloadPath, "${dep.artifactId}-v${dep.version}", "classes.jar")
            if (Files.notExists(depJar)) {
                return@forEach
            }

            callback.dexing(dep)
            try {
                compileJar(
                    depJar, dependencyClasspath.toMutableList().apply { remove(depJar) }, libraryJars
                )
                callback.onResolutionComplete(dep)
            } catch (e: Exception) {
                callback.dexingFailed(dep, e)
                return@forEach
            }
        }

        callback.onTaskCompleted(
            listOf("${dependency.artifactId}-v${dependency.version}") +
                dependency.getAllDependencies().map { "${it.artifactId}-v${it.version}" }
        )
    }

    private fun downloadArtifactSafely(
        artifact: Artifact,
        output: File,
        callback: DependencyResolverCallback
    ): Boolean {
        val repo = artifact.repository
        if (repo == null) {
            callback.onDownloadError(
                artifact,
                IllegalStateException("Repository is not declared for ${artifact.groupId}:${artifact.artifactId}:${artifact.version} during download.")
            )
            return false
        }

        val dependencyUrl = "${repo.getURL()}/${
            artifact.groupId.replace(".", "/")
        }/${artifact.artifactId}/${artifact.version}/${artifact.artifactId}-${artifact.version}.${artifact.extension}"

        callback.onDownloadStart(artifact)
        return try {
            val parent = output.parentFile
            if (parent != null && !parent.exists() && !parent.mkdirs()) {
                throw IOException("Failed to create directory: ${parent.absolutePath}")
            }

            val request = Request.Builder().url(dependencyUrl).build()
            okHttpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    throw IOException("Unexpected code ${response.code} for $dependencyUrl")
                }
                response.body.byteStream().use { input ->
                    output.outputStream().use { out ->
                        input.copyTo(out)
                    }
                }
            }
            callback.onDownloadEnd(artifact)
            true
        } catch (e: Exception) {
            callback.onDownloadError(artifact, e)
            false
        }
    }

    private fun findPackageName(path: String, defaultValue: String): String {
        val manifest = File(path).walk().filter { it.isFile && it.name == "AndroidManifest.xml" }.firstOrNull()
        val content = manifest?.readText() ?: return defaultValue
        val p = Pattern.compile("<manifest.*package=\"(.*?)\"", Pattern.DOTALL)
        val m = p.matcher(content)
        if (m.find()) {
            return m.group(1)!!
        }
        return defaultValue
    }

    private fun unzip(path: Path) {
        val zipFile = ZipFile(path.toFile())
        zipFile.use { zip ->
            zip.entries().asSequence().forEach { entry ->
                val entryDestination = path.parent.resolve(entry.name)
                if (entry.isDirectory) {
                    Files.createDirectories(entryDestination)
                } else {
                    Files.createDirectories(entryDestination.parent)
                    zip.getInputStream(entry).use { input ->
                        Files.newOutputStream(entryDestination).use { output ->
                            input.copyTo(output)
                        }
                    }
                }
            }
        }
    }

    private fun compileJar(jarFile: Path, jars: List<Path>, libraryJars: List<Path>) {
        Files.createDirectories(jarFile.parent)
        val validJars = jars.filter { Files.isRegularFile(it) && Files.size(it) > 0 }
        val validLibraryJars = libraryJars.filter { Files.isRegularFile(it) && Files.size(it) > 0 }

        val builder = D8Command.builder()
            .setIntermediate(true)
            .setMode(CompilationMode.RELEASE)
            .addProgramFiles(jarFile)
            .setMinApiLevel(26)
            .setOutput(jarFile.parent, OutputMode.DexIndexed)

        if (validLibraryJars.isNotEmpty()) {
            builder.addLibraryFiles(validLibraryJars)
        }
        if (validJars.isNotEmpty()) {
            builder.addClasspathFiles(validJars)
        }

        D8.run(builder.build())
    }
}