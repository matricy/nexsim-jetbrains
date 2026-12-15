package dev.nexsim.vhdl

import com.intellij.execution.configurations.GeneralCommandLine
import com.intellij.openapi.components.service
import com.intellij.openapi.project.Project
import com.intellij.openapi.util.IconLoader
import com.intellij.openapi.vfs.VirtualFile
import com.intellij.platform.lsp.api.LspClient
import com.intellij.platform.lsp.api.LspIntegrationProvider
import com.intellij.platform.lsp.api.ProjectWideLspClientDescriptor
import com.intellij.platform.lsp.api.lsWidget.LspClientWidgetItem
import java.nio.charset.StandardCharsets

internal fun isVhdlFile(file: VirtualFile): Boolean {
    val ext = file.extension?.lowercase() ?: return false
    return ext == "vhd" || ext == "vhdl"
}

class NexLspIntegrationProvider : LspIntegrationProvider {

    override fun fileOpened(
        project: Project,
        file: VirtualFile,
        clientStarter: LspIntegrationProvider.LspClientStarter,
    ) {
        if (!isVhdlFile(file)) return

        project.service<NexLspBinaryService>().ensureBinaryAndStart { executable ->
            clientStarter.ensureClientStarted(NexLspClientDescriptor(project, executable))
        }
    }

    override fun createWidgetItem(lspClient: LspClient, currentFile: VirtualFile?): LspClientWidgetItem =
        LspClientWidgetItem(
            lspClient,
            currentFile,
            ICON,
            NexsimConfigurable::class.java,
        )

    companion object {
        private val ICON = IconLoader.getIcon("/icons/nexsim.svg", NexLspIntegrationProvider::class.java)
    }
}

private class NexLspClientDescriptor(
    project: Project,
    private val executable: String,
) : ProjectWideLspClientDescriptor(project, "Nexsim VHDL") {

    override fun isSupportedFile(file: VirtualFile): Boolean = isVhdlFile(file)

    override fun createCommandLine(): GeneralCommandLine =
        GeneralCommandLine(executable).apply {
            charset = StandardCharsets.UTF_8
            project.basePath?.let { withWorkDirectory(it) }
        }
}
