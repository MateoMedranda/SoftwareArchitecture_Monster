import java.util.Properties
plugins { id("com.android.application") }
val configuration=Properties().apply { rootProject.file(".env").takeIf { it.exists() }?.inputStream()?.use { load(it) } }
android {
 namespace="ec.edu.monster.ticketpremium.restful"
 compileSdk=35
 defaultConfig { applicationId="ec.edu.monster.ticketpremium.restful"; minSdk=26; targetSdk=35; versionCode=2; versionName="2.0"; buildConfigField("String","API_URL","\""+configuration.getProperty("TICKETPREMIUM_API_URL","http://10.0.2.2:9080/TICKETPREMIUM_RESTFUL/api")+"\"") }
 buildFeatures { buildConfig=true }
 compileOptions { sourceCompatibility=JavaVersion.VERSION_17; targetCompatibility=JavaVersion.VERSION_17; isCoreLibraryDesugaringEnabled=true }
}
dependencies {
 implementation("androidx.recyclerview:recyclerview:1.3.2")
 implementation("androidx.appcompat:appcompat:1.7.0")
 implementation("androidx.activity:activity:1.9.3")
 implementation("com.google.android.material:material:1.12.0")
 implementation("com.google.code.gson:gson:2.11.0")
 implementation("com.journeyapps:zxing-android-embedded:4.3.0")
 coreLibraryDesugaring("com.android.tools:desugar_jdk_libs:2.1.5")
}


