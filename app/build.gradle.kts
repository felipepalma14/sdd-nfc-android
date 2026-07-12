plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.hilt)
    alias(libs.plugins.ksp)
    jacoco
}

android {
    namespace = "com.felipepalma14.tap2transfer"

    compileSdk = 36

    defaultConfig {
        applicationId = "com.felipepalma14.tap2transfer"
        minSdk = 29
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        debug {
            enableAndroidTestCoverage = true
            enableUnitTestCoverage = true
        }
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }
}

dependencies {
    // AndroidX
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.core.ktx)
    implementation(libs.material)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    
    // Compose
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.icons)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.hilt.navigation.compose)
    
    // Hilt
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    
    // KotlinX Serialization
    implementation(libs.kotlinx.serialization.json)
    
    // Retrofit + OkHttp
    implementation(libs.retrofit)
    implementation(libs.retrofit.gson)
    implementation(libs.okhttp)
    implementation(libs.okhttp.logging)
    
    // Testing
    testImplementation(libs.junit)
    testImplementation(libs.kotlin.test)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.mockk)
    testImplementation(libs.androidx.core.testing)
    testImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.mockk.android)
    
    // Compose Testing
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)
}

tasks.register<JacocoReport>("jacocoTestReport") {
    dependsOn("testDebugUnitTest")

    reports {
        xml.required.set(true)
        html.required.set(true)
    }
    additionalSourceDirs.setFrom(
        fileTree("${layout.buildDirectory.get().asFile}/generated/kotlin/main") {
            include("**/*.kt")
        },
        fileTree("src/main/java") {
            include("**/*.kt")
        }
    )
    sourceDirectories.setFrom(
        fileTree("src/main/java") {
            include("**/*.kt")
        }
    )
    classDirectories.setFrom(
        fileTree(layout.buildDirectory.get().asFile.resolve("intermediates/javac/debug/classes")) {
            include("**/*.class")
        },
        fileTree(layout.buildDirectory.get().asFile.resolve("tmp/kotlin-classes/debug")) {
            include("**/*.class")
            exclude("**/R.class", "**/R\$*.class", "**/BuildConfig.*", "**/Manifest*.*")
        }
    )
    executionData.setFrom(
        fileTree(layout.buildDirectory.get().asFile) {
            include("jacoco/testDebugUnitTest.exec")
        }
    )
}

tasks.register("checkCoverage") {
    dependsOn("jacocoTestReport")

    doLast {
        val reportFile = layout.buildDirectory.get().asFile.resolve("reports/jacoco/jacocoTestReport/jacocoTestReport.xml")
        if (!reportFile.exists()) {
            throw GradleException("Jacoco report not found at ${reportFile.absolutePath}")
        }

        val document = javax.xml.parsers.DocumentBuilderFactory.newInstance()
            .newDocumentBuilder()
            .parse(reportFile)
        val counter = document.getElementsByTagName("counter").let { nodes ->
            (0 until nodes.length).map { nodes.item(it) }
                .filter { it.attributes.getNamedItem("type")?.nodeValue == "INSTRUCTION" }
                .firstOrNull()
        }

        if (counter != null) {
            val missed = counter.attributes.getNamedItem("missed")?.nodeValue?.toLong() ?: 0
            val covered = counter.attributes.getNamedItem("covered")?.nodeValue?.toLong() ?: 0
            val total = missed + covered
            val coverage = if (total > 0) (covered.toDouble() / total) * 100 else 0.0

            logger.lifecycle("Code coverage: ${"%.2f".format(coverage)}% ($covered/$total instructions covered)")

            if (coverage < 80.0) {
                throw GradleException("Code coverage ${"%.2f".format(coverage)}% is below the minimum 80% threshold")
            }
        }
    }
}

tasks.withType<Test>().configureEach {
    finalizedBy("jacocoTestReport")
}