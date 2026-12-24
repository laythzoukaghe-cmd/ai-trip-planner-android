buildscript {
    repositories {
        google()
        mavenCentral()
        maven { url = uri("https://oss.sonatype.org/content/repositories/snapshots") }
    }
    dependencies {
        classpath("com.android.tools.build:gradle:9.1.0")
        classpath("io.realm:realm-gradle-plugin:10.18.0")
    }
}