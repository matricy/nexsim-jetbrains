package dev.nexsim.vhdl

import com.intellij.openapi.application.PathManager
import org.jetbrains.plugins.textmate.api.TextMateBundleProvider
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption

class VhdlTextMateBundleProvider : TextMateBundleProvider {

    override fun getBundles(): List<TextMateBundleProvider.PluginBundle> {
        val bundleDir = extractBundle() ?: return emptyList()
        return listOf(TextMateBundleProvider.PluginBundle("VHDL", bundleDir))
    }

    private fun extractBundle(): Path? {
        val targetDir = Path.of(PathManager.getTempPath(), "nexsim-vhdl-textmate-0.2.0")
        val files = listOf(
            "package.json",
            "language-configuration.json",
            "syntaxes/vhdl.tmLanguage.json",
        )
        for (relativePath in files) {
            val dest = targetDir.resolve(relativePath)
            Files.createDirectories(dest.parent)
            val stream = javaClass.classLoader.getResourceAsStream("textmate/vhdl/$relativePath")
                ?: return null
            stream.use { Files.copy(it, dest, StandardCopyOption.REPLACE_EXISTING) }
        }
        return targetDir
    }
}
