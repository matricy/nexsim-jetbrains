package dev.nexsim.vhdl

import com.intellij.execution.configurations.PathEnvironmentVariableUtil
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.components.PersistentStateComponent
import com.intellij.openapi.components.State
import com.intellij.openapi.components.Storage
import com.intellij.openapi.util.SystemInfo

@State(
    name = "NexsimVhdlSettings",
    storages = [Storage("nexsim-vhdl.xml")],
)
class NexsimSettings : PersistentStateComponent<NexsimSettings.State> {

    data class State(
        var lspPath: String = "",
        var disableAutoDownload: Boolean = false,
    )

    private var state = State()

    override fun getState(): State = state

    override fun loadState(state: State) {
        this.state = state
    }

    var lspPath: String
        get() = state.lspPath
        set(value) {
            state.lspPath = value.trim()
        }

    var autoDownload: Boolean
        get() = !state.disableAutoDownload
        set(value) {
            state.disableAutoDownload = !value
        }

    fun findConfiguredOrPathExecutable(): String? {
        val configured = lspPath.trim()
        if (configured.isNotEmpty()) {
            return configured
        }
        val exeName = if (SystemInfo.isWindows) "nex-lsp.exe" else "nex-lsp"
        return PathEnvironmentVariableUtil.findInPath(exeName)?.absolutePath
    }

    companion object {
        fun getInstance(): NexsimSettings =
            ApplicationManager.getApplication().getService(NexsimSettings::class.java)
    }
}
