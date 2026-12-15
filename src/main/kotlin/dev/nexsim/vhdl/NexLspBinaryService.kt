package dev.nexsim.vhdl

import com.intellij.notification.NotificationGroupManager
import com.intellij.notification.NotificationType
import com.intellij.openapi.application.PathManager
import com.intellij.openapi.components.Service
import com.intellij.openapi.diagnostic.logger
import com.intellij.openapi.progress.coroutineToIndicator
import com.intellij.openapi.project.Project
import com.intellij.openapi.util.SystemInfo
import com.intellij.platform.ide.progress.withBackgroundProgress
import com.intellij.platform.lsp.api.LspClientManager
import com.intellij.util.io.HttpRequests
import com.intellij.util.system.CpuArch
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption
import java.nio.file.attribute.PosixFilePermission

@Service(Service.Level.PROJECT)
class NexLspBinaryService(
    private val project: Project,
    private val cs: CoroutineScope,
) {
    private val log = logger<NexLspBinaryService>()
    private val downloadMutex = Mutex()

    fun managedBinaryPath(): Path {
        val binaryName = if (SystemInfo.isWindows) "nex-lsp.exe" else "nex-lsp"
        return Path.of(PathManager.getSystemPath(), "nexsim-vhdl", "bin", binaryName)
    }

    fun isManagedBinaryAvailable(): Boolean {
        val path = managedBinaryPath()
        return Files.isRegularFile(path) && (SystemInfo.isWindows || Files.isExecutable(path))
    }

    fun resolveReadyExecutable(): String? {
        NexsimSettings.getInstance().findConfiguredOrPathExecutable()?.let { return it }
        if (isManagedBinaryAvailable()) {
            return managedBinaryPath().toAbsolutePath().toString()
        }
        return null
    }

    fun ensureBinaryAndStart(onReady: (String) -> Unit) {
        resolveReadyExecutable()?.let {
            onReady(it)
            return
        }

        if (!NexsimSettings.getInstance().autoDownload) {
            return
        }

        cs.launch {
            val downloaded = try {
                downloadBinary(force = false)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                log.warn("Failed to download nex-lsp", e)
                notify(
                    "Failed to Download nex-lsp",
                    "Could not download nex-lsp automatically: ${e.message ?: "Unknown error"}. " +
                        "Install nex-lsp manually or set its path in Settings -> Tools -> Nexsim VHDL.",
                    NotificationType.ERROR,
                )
                return@launch
            }

            if (!project.isDisposed) {
                onReady(downloaded.toAbsolutePath().toString())
            }
        }
    }

    fun downloadOrUpdateAndRestart() {
        cs.launch {
            val downloaded = try {
                downloadBinary(force = true)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                log.warn("Failed to update nex-lsp", e)
                notify(
                    "Failed to Download nex-lsp",
                    e.message ?: "Unknown error",
                    NotificationType.ERROR,
                )
                return@launch
            }

            if (!project.isDisposed) {
                notify(
                    "Nexsim VHDL Language Server Ready",
                    "Downloaded latest nex-lsp to ${downloaded.toAbsolutePath()}.",
                    NotificationType.INFORMATION,
                )
                LspClientManager.getInstance(project)
                    .stopAndRestartClientsIfNeeded(NexLspIntegrationProvider::class.java)
            }
        }
    }

    private suspend fun downloadBinary(force: Boolean): Path = downloadMutex.withLock {
        val targetPath = managedBinaryPath()
        if (!force && isManagedBinaryAvailable()) {
            return@withLock targetPath
        }

        val assetName = resolveAssetName()
        val downloadUrl = "$RELEASES_LATEST_DOWNLOAD_BASE/$assetName"

        return@withLock withBackgroundProgress(project, "Downloading nex-lsp ($assetName)...") {
            withContext(Dispatchers.IO) {
                Files.createDirectories(targetPath.parent)
                val tempFile = Files.createTempFile(targetPath.parent, "nex-lsp-", ".download")
                try {
                    coroutineToIndicator { indicator ->
                        HttpRequests.request(downloadUrl)
                            .productNameAsUserAgent()
                            .saveToFile(tempFile, indicator)
                    }

                    if (!SystemInfo.isWindows) {
                        val perms = Files.getPosixFilePermissions(tempFile).toMutableSet()
                        perms.add(PosixFilePermission.OWNER_EXECUTE)
                        perms.add(PosixFilePermission.GROUP_EXECUTE)
                        perms.add(PosixFilePermission.OTHERS_EXECUTE)
                        Files.setPosixFilePermissions(tempFile, perms)
                    }

                    try {
                        Files.move(
                            tempFile,
                            targetPath,
                            StandardCopyOption.REPLACE_EXISTING,
                            StandardCopyOption.ATOMIC_MOVE,
                        )
                    } catch (_: Exception) {
                        Files.move(
                            tempFile,
                            targetPath,
                            StandardCopyOption.REPLACE_EXISTING,
                        )
                    }
                    targetPath
                } catch (e: Exception) {
                    Files.deleteIfExists(tempFile)
                    throw e
                }
            }
        }
    }

    private fun resolveAssetName(): String = when {
        SystemInfo.isMac && CpuArch.isArm64() -> "nex-lsp-darwin-arm64"
        SystemInfo.isMac && CpuArch.isIntel64() -> "nex-lsp-darwin-x64"
        SystemInfo.isLinux && CpuArch.isIntel64() -> "nex-lsp-linux-x64"
        SystemInfo.isWindows && CpuArch.isIntel64() -> "nex-lsp-windows-x64.exe"
        else -> error(
            "No prebuilt nex-lsp binary available for ${System.getProperty("os.name")} (${System.getProperty("os.arch")}).",
        )
    }

    private fun notify(title: String, content: String, type: NotificationType) {
        NotificationGroupManager.getInstance()
            .getNotificationGroup(NOTIFICATION_GROUP_ID)
            .createNotification(title, content, type)
            .notify(project)
    }

    companion object {
        private const val RELEASES_LATEST_DOWNLOAD_BASE =
            "https://github.com/matricy/nexsim-releases/releases/latest/download"
        private const val NOTIFICATION_GROUP_ID = "Nexsim VHDL"
    }
}
