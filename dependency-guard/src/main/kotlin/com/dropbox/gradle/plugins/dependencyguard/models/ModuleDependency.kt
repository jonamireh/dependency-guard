package com.dropbox.gradle.plugins.dependencyguard.models

public data class ModuleDependency(
    public val path: String,
    public val isTestFixture: Boolean = false,
) : Dependency {
    override val name: String get() = path
}
