pluginManagement {
    repositories {
        google()
        // Maven Central يرفض أجهزة GitHub أحياناً لكثرة طلباتها (429) فيفشل البناء: مرآته الرسمية من Google أولاً هناك فقط
        if (System.getenv("CI") != null) maven("https://maven-central.storage-download.googleapis.com/maven2/")
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        // Maven Central يرفض أجهزة GitHub أحياناً لكثرة طلباتها (429) فيفشل البناء: مرآته الرسمية من Google أولاً هناك فقط
        if (System.getenv("CI") != null) maven("https://maven-central.storage-download.googleapis.com/maven2/")
        mavenCentral()
    }
}
rootProject.name = "Mizan"
include(":app", ":shared")
