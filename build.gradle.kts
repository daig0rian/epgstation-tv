// AGP は組み込みの Kotlin で app をコンパイルする。Kotlin のバージョンは kotlin-gradle-plugin の指定で選ぶ。指定が無い場合は AGP の既定のバージョンになる
buildscript {
    dependencies {
        classpath("org.jetbrains.kotlin:kotlin-gradle-plugin:2.5.0")
    }
}
plugins {
    id("com.android.application") version "9.5.3" apply false
    id("org.jlleitschuh.gradle.ktlint") version "15.0.1"
}

// 書式は.editorconfigの設定に従ってktlintが決める。ktlintFormatで整形し、ktlintCheckで検査する
allprojects {
    apply(plugin = "org.jlleitschuh.gradle.ktlint")
    configure<org.jlleitschuh.gradle.ktlint.KtlintExtension> {
        version.set("2.0.0")
    }
}
