plugins {
  java
  id("org.springframework.boot") version "3.4.1"
  id("io.spring.dependency-management") version "1.1.6"
}

group = "com.paprika"
version = "0.0.1-SNAPSHOT"

java {
  sourceCompatibility = JavaVersion.VERSION_21
  targetCompatibility = JavaVersion.VERSION_21
}

repositories {
  mavenCentral()
}

extra["springAiVersion"] = "1.1.0"

dependencyManagement {
  imports {
    mavenBom("org.springframework.ai:spring-ai-bom:${property("springAiVersion")}")
  }
}

dependencies {
  implementation("org.springframework.boot:spring-boot-starter-web")
  implementation("org.springframework.ai:spring-ai-starter-mcp-server")
  implementation("org.springframework.ai:spring-ai-starter-model-openai")

  testImplementation("org.springframework.boot:spring-boot-starter-test")
  testImplementation("org.springframework.boot:spring-boot-testcontainers")
  testImplementation("org.testcontainers:junit-jupiter")
  testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.withType<Test> {
  useJUnitPlatform()
}

tasks.bootRun {
  doFirst {
    val envFile = file(".env")
    if (envFile.exists()) {
      envFile.readLines()
        .filter { it.isNotBlank() && !it.trim().startsWith("#") }
        .forEach { line ->
          val eqIndex = line.indexOf('=')
          if (eqIndex > 0) {
            val key = line.substring(0, eqIndex).trim()
            val value = line.substring(eqIndex + 1).trim().removeSurrounding("\"", "\"")
            environment(key, value)
          }
        }
    }
  }
}
