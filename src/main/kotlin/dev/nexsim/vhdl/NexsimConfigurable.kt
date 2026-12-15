package dev.nexsim.vhdl

import com.intellij.openapi.fileChooser.FileChooserDescriptorFactory
import com.intellij.openapi.options.Configurable
import com.intellij.openapi.project.ProjectManager
import com.intellij.openapi.ui.TextFieldWithBrowseButton
import com.intellij.platform.lsp.api.LspClientManager
import com.intellij.ui.components.JBCheckBox
import com.intellij.util.ui.FormBuilder
import javax.swing.JComponent
import javax.swing.JLabel
import javax.swing.JPanel

class NexsimConfigurable : Configurable {

    private var pathField: TextFieldWithBrowseButton? = null
    private var autoDownloadCheckBox: JBCheckBox? = null

    override fun getDisplayName(): String = "Nexsim VHDL"

    override fun createComponent(): JComponent {
        val settings = NexsimSettings.getInstance()

        val field = TextFieldWithBrowseButton()
        field.addBrowseFolderListener(
            null,
            FileChooserDescriptorFactory.createSingleFileNoJarsDescriptor()
                .withTitle("Select nex-lsp Executable")
                .withDescription("Choose the nex-lsp binary, or leave empty to use PATH or automatic download."),
        )
        field.text = settings.lspPath
        pathField = field

        val checkBox = JBCheckBox(
            "Automatically download nex-lsp from GitHub Releases when not found on PATH",
            settings.autoDownload,
        )
        autoDownloadCheckBox = checkBox

        return FormBuilder.createFormBuilder()
            .addLabeledComponent(JLabel("nex-lsp executable:"), field, 1, false)
            .addComponentToRightColumn(
                JLabel("<html><font color='gray'>Leave empty to use <code>nex-lsp</code> on PATH or download automatically.</font></html>"),
            )
            .addComponent(checkBox, 8)
            .addComponentFillVertically(JPanel(), 0)
            .panel
    }

    override fun isModified(): Boolean {
        val settings = NexsimSettings.getInstance()
        val currentPath = pathField?.text?.trim() ?: return false
        val currentAutoDownload = autoDownloadCheckBox?.isSelected ?: return false
        return currentPath != settings.lspPath || currentAutoDownload != settings.autoDownload
    }

    override fun apply() {
        val newPath = pathField?.text?.trim().orEmpty()
        val newAutoDownload = autoDownloadCheckBox?.isSelected ?: true
        val settings = NexsimSettings.getInstance()
        if (settings.lspPath != newPath || settings.autoDownload != newAutoDownload) {
            settings.lspPath = newPath
            settings.autoDownload = newAutoDownload
            restartAllProjects()
        }
    }

    override fun reset() {
        val settings = NexsimSettings.getInstance()
        pathField?.text = settings.lspPath
        autoDownloadCheckBox?.isSelected = settings.autoDownload
    }

    override fun disposeUIResources() {
        pathField = null
        autoDownloadCheckBox = null
    }

    private fun restartAllProjects() {
        for (project in ProjectManager.getInstance().openProjects) {
            if (!project.isDisposed) {
                LspClientManager.getInstance(project)
                    .stopAndRestartClientsIfNeeded(NexLspIntegrationProvider::class.java)
            }
        }
    }
}
