plugins {
    java
    id("info.solidsoft.pitest") version "1.15.0"
}

repositories {
    mavenCentral()
}

dependencies {
    testImplementation(platform("org.junit:junit-bom:5.11.3"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
    testImplementation("org.pitest:pitest-junit5-plugin:1.2.1")
}

// ミューテーションテスト（PIT）: テストが「実際にバグを殺せるか」を検証する。
// ロジックを持つクラスのみ対象（record の自動生成メソッド等のノイズは除外）。
pitest {
    junit5PluginVersion.set("1.2.1")
    pitestVersion.set("1.16.1")
    targetClasses.set(listOf("shop.ShopListViewModel", "shop.ui.RowRenderer", "shop.model.SortType"))
    targetTests.set(listOf("shop.*Test"))
    threads.set(4)
    outputFormats.set(listOf("HTML", "XML"))
    timestampedReports.set(false)
    mutators.set(listOf("STRONGER"))   // 標準より厳しい変異セット
    mutationThreshold.set(100)         // 変異を1つでも取り逃したらビルド失敗
}

// 教材構成（before/ と after/）を保ったまま、1つのビルドで両方をコンパイルする。
// これにより「特性化テスト」が旧実装と新実装を同一クラスパス上で突き合わせられる。
sourceSets {
    main {
        java.setSrcDirs(listOf("before/src/main/java", "after/src/main/java"))
    }
    test {
        java.setSrcDirs(listOf("after/src/test/java", "verification/src/test/java"))
    }
}

// JDK は 26 でも、言語レベルは 21 相当をコンパイル保証（sealed / record / switchパターン）。
tasks.withType<JavaCompile>().configureEach {
    options.release.set(21)
    options.encoding = "UTF-8"
}

tasks.test {
    useJUnitPlatform()
    testLogging {
        events("passed", "failed", "skipped")
        showStandardStreams = false
    }
}
