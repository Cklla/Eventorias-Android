import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
    alias(libs.plugins.google.services)
    alias(libs.plugins.sonarqube)
    jacoco
}

// Version de JaCoCo, partagée entre la mesure (AGP) et la génération du rapport
val jacocoToolVersion = "0.8.16"

jacoco {
    toolVersion = jacocoToolVersion
}

// Clés API lues dans local.properties
val localProperties = Properties().apply {
    val file = rootProject.file("local.properties")
    if (file.exists()) {
        file.inputStream().use { load(it) }
    }
}

// Version de l'application : propriétés -PversionName et -PversionCode (passées par la livraison), sinon valeurs par défaut
val appVersionName = (findProperty("versionName") as String?) ?: "1.0"
val appVersionCode = (findProperty("versionCode") as String?)?.toInt() ?: 1

// Informations de signature : keystore.properties en local, variables d'environnement en CI
val keystoreProperties = Properties().apply {
    val file = rootProject.file("keystore.properties")
    if (file.exists()) {
        file.inputStream().use { load(it) }
    }
}

/** Lit une valeur de signature dans keystore.properties, à défaut dans l'environnement. */
fun signingValue(propertyKey: String, environmentKey: String): String? =
    keystoreProperties.getProperty(propertyKey) ?: System.getenv(environmentKey)

val releaseStoreFile = signingValue("storeFile", "KEYSTORE_FILE")
val releaseStorePassword = signingValue("storePassword", "KEYSTORE_PASSWORD")
val releaseKeyAlias = signingValue("keyAlias", "KEY_ALIAS")
val releaseKeyPassword = signingValue("keyPassword", "KEY_PASSWORD")

// Sans ces quatre valeurs, le build release reste possible mais produit un APK non signé
val hasReleaseSigning = listOf(
    releaseStoreFile,
    releaseStorePassword,
    releaseKeyAlias,
    releaseKeyPassword
).all { !it.isNullOrBlank() }

android {
    namespace = "com.openclassrooms.eventorias"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.openclassrooms.eventorias"
        minSdk = 24
        targetSdk = 37
        versionCode = appVersionCode
        versionName = appVersionName

        testInstrumentationRunner = "com.openclassrooms.eventorias.HiltTestRunner"

        buildConfigField(
            "String",
            "GEOAPIFY_API_KEY",
            "\"${localProperties.getProperty("GEOAPIFY_API_KEY", "")}\""
        )

        buildConfigField(
            "String",
            "CLOUDINARY_CLOUD_NAME",
            "\"${localProperties.getProperty("CLOUDINARY_CLOUD_NAME", "")}\""
        )
        buildConfigField(
            "String",
            "CLOUDINARY_UPLOAD_PRESET",
            "\"${localProperties.getProperty("CLOUDINARY_UPLOAD_PRESET", "")}\""
        )

    }

    signingConfigs {
        if (hasReleaseSigning) {
            create("release") {
                storeFile = file(releaseStoreFile!!)
                storePassword = releaseStorePassword
                keyAlias = releaseKeyAlias
                keyPassword = releaseKeyPassword
            }
        }
    }

    // Version de JaCoCo utilisée pour mesurer la couverture des tests
    testCoverage {
        jacocoVersion = jacocoToolVersion
    }

    buildTypes {
        debug {
            // Mesure la couverture des tests unitaires (variante debug)
            enableUnitTestCoverage = true
            // Mesure la couverture des tests d'interface (émulateur ou appareil)
            enableAndroidTestCoverage = true
        }
        release {
            optimization {
                enable = true
            }
            if (hasReleaseSigning) {
                signingConfig = signingConfigs.getByName("release")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
    // Les faux repositories sont partagés entre les tests unitaires et les tests d'interface
    sourceSets {
        getByName("test").kotlin.directories.add("src/sharedTest/java")
        getByName("androidTest").kotlin.directories.add("src/sharedTest/java")
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(platform(libs.firebase.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.coil.compose)
    implementation(libs.coil.network.okhttp)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.hilt.lifecycle.viewmodel.compose)
    implementation(libs.androidx.hilt.work)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.work.runtime)
    implementation(libs.firebase.auth)
    implementation(libs.firebase.firestore)
    implementation(libs.firebase.messaging)
    implementation(libs.firebase.ui.auth)
    implementation(libs.hilt.android)
    implementation(libs.kotlinx.coroutines.play.services)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.kotlinx.serialization)
    ksp(libs.androidx.hilt.compiler)
    ksp(libs.hilt.compiler)
    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.turbine)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.work.testing)
    androidTestImplementation(libs.hilt.android.testing)
    kspAndroidTest(libs.hilt.compiler)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}

// Classes générées qui n'ont pas de sens dans le calcul de la couverture
val coverageExclusions = listOf(
    "**/R.class",
    "**/R$*.class",
    "**/BuildConfig.*",
    "**/Manifest*.*",
    "**/*_Factory*.*",
    "**/*_MembersInjector*.*",
    "**/*_HiltModules*.*",
    "**/Dagger*.*",
    "**/*_HiltComponents*.*",
    "**/Hilt_*.*",
    "**/*_GeneratedInjector*.*",
    "**/dagger/**",
    "**/hilt_aggregated_deps/**",
    "**/*ComposableSingletons*.*"
)

// Rapport de couverture des tests unitaires de la variante debug (XML pour Sonar, HTML pour la lecture)
tasks.register<JacocoReport>("jacocoTestReport") {
    group = "verification"
    description = "Génère le rapport de couverture JaCoCo des tests unitaires (debug)."
    dependsOn("testDebugUnitTest")

    val buildDir = layout.buildDirectory
    // Classes finales de l'app (après la transformation Hilt), celles qui s'exécutent réellement
    classDirectories.setFrom(
        files(buildDir.dir("intermediates/classes/debug/transformDebugClassesWithAsm/dirs"))
            .asFileTree.matching { exclude(coverageExclusions) }
    )
    sourceDirectories.setFrom(files("src/main/java"))
    // Couverture des tests unitaires + des tests d'interface (ignorée si ces derniers n'ont pas tourné)
    executionData.setFrom(
        files(
            buildDir.file("outputs/unit_test_code_coverage/debugUnitTest/testDebugUnitTest.exec"),
            fileTree(buildDir.dir("outputs/code_coverage/debugAndroidTest/connected")) {
                include("**/*.ec")
            }
        )
    )

    reports {
        xml.required = true
        html.required = true
    }
}

// Analyse SonarQube Cloud. Le jeton est lu dans la variable d'environnement SONAR_TOKEN.
sonar {
    properties {
        property("sonar.organization", "cklla")
        property("sonar.projectKey", "Cklla_Eventorias-Android")
        // Rapport XML produit par la tâche jacocoTestReport (chemin relatif au dossier app)
        property(
            "sonar.coverage.jacoco.xmlReportPaths",
            "build/reports/jacoco/jacocoTestReport/jacocoTestReport.xml"
        )
    }
}