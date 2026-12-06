import com.vanniktech.maven.publish.JavadocJar
import com.vanniktech.maven.publish.KotlinMultiplatform
import com.vanniktech.maven.publish.SourcesJar
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.android.multiplatform.library)
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.jetbrains.compose)
    alias(libs.plugins.maven.publish)
}

kotlin {
    android {
        namespace = "framework.cortena.ui.compose"
        compileSdk {
            version = release(libs.versions.androidCompileSdk.get().toInt()) {
                minorApiLevel = libs.versions.androidCompileSdkMinor.get().toInt()
            }
        }
        minSdk = libs.versions.androidMinSdk.get().toInt()
        compilerOptions { jvmTarget = JvmTarget.JVM_11 }
        withHostTest {}
        // Packs composeResources (the Inter font) into the AAR as Android assets
        androidResources.enable = true
    }

    sourceSets {
        commonMain.dependencies {
            api(project(":foundation"))
            api(project(":shape"))
            api(project(":motion"))
            implementation(libs.compose.runtime)
            implementation(libs.compose.foundation)
            implementation(libs.compose.ui)
            implementation(libs.compose.components.resources)
        }
        androidMain.dependencies { implementation(libs.androidx.activity.compose) }
    }
}

compose.resources { packageOfResClass = "framework.cortena.ui.compose.resources" }

mavenPublishing {
    publishToMavenCentral(automaticRelease = false)
    if (project.hasProperty("signingInMemoryKey")) {
        signAllPublications()
    }

    coordinates(
        groupId = group.toString(),
        artifactId = "ui",
        version = version.toString(),
    )

    configure(
        KotlinMultiplatform(
            javadocJar = JavadocJar.Empty(),
            sourcesJar = SourcesJar.Sources(),
            androidVariantsToPublish = listOf("release"),
        )
    )

    pom {
        name.set("CortenaUI Compose")
        description.set(
            "Compose component layer for CortenaUI: Button, Slider, Toggle, Text, Icon, " +
                "ScrollView, Theme, and the rest. Transitively pulls :foundation, :shape, and " +
                ":motion via api dependencies."
        )
        url.set("https://github.com/cortenaui/cortenaui")
        licenses {
            license {
                name.set("The Apache License, Version 2.0")
                url.set("https://www.apache.org/licenses/LICENSE-2.0.txt")
                distribution.set("repo")
            }
        }
        developers {
            developer {
                id.set("cortenaui")
                name.set("The CortenaOS Project")
                url.set("https://github.com/cortenaui")
            }
        }
        scm {
            url.set("https://github.com/cortenaui/cortenaui")
            connection.set("scm:git:git://github.com/cortenaui/cortenaui.git")
            developerConnection.set("scm:git:ssh://git@github.com/cortenaui/cortenaui.git")
        }
    }
}
