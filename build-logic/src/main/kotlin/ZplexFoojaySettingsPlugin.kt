import org.gradle.api.Plugin
import org.gradle.api.initialization.Settings

class ZplexFoojaySettingsPlugin : Plugin<Settings> {
    override fun apply(target: Settings) {
        target.pluginManager.apply("org.gradle.toolchains.foojay-resolver-convention")
    }
}
