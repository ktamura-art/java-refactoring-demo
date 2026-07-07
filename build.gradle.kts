plugins {
    java
}

repositories {
    mavenCentral()
}

dependencies {
    testImplementation(platform("org.junit:junit-bom:5.11.3"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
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
