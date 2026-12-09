package gg.essential.gradle.util

import net.fabricmc.loom.LoomGradleExtension
import net.fabricmc.loom.configuration.providers.minecraft.library.LibraryContext
import net.fabricmc.loom.configuration.providers.minecraft.library.LibraryProcessorManager
import net.fabricmc.loom.configuration.providers.minecraft.library.processors.LWJGL3UpgradeLibraryProcessor
import net.fabricmc.loom.util.Platform
import org.gradle.api.Project

internal fun Project.fixLoomLWJGLVersionParsing() {
    val loom = extensions.getByName("loom") as LoomGradleExtension
    loom.libraryProcessors.set(LibraryProcessorManager.DEFAULT_LIBRARY_PROCESSORS.map { factory ->
        LibraryProcessorManager.LibraryProcessorFactory { platform, context ->
            val processor = factory.apply(platform, context)
            if (processor is LWJGL3UpgradeLibraryProcessor) LenientLWJGL3UpgradeLibraryProcessor(platform, context) else processor
        }
    })
}

private class LenientLWJGL3UpgradeLibraryProcessor(platform: Platform, context: LibraryContext) :
    LWJGL3UpgradeLibraryProcessor(platform, context) {
    override fun getApplicationResult(): ApplicationResult =
        try {
            super.getApplicationResult()
        } catch (_: NumberFormatException) {
            ApplicationResult.DONT_APPLY
        }
}
