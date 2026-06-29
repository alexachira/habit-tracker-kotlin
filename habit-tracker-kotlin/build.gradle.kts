plugins {
    kotlin("jvm") version "1.9.24"
    application
}

group = "com.alexachira"
version = "1.0.0"

application {
    mainClass.set("com.alexachira.habits.MainKt")
}

kotlin {
    jvmToolchain(8)
}
