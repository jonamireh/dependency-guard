package com.dropbox.gradle.plugins.dependencyguard.models

public data class ArtifactDependency(
    public val group: String,
    public val artifact: String,
    public val version: String,
) : Dependency {
    override val name: String get() = "$group:$artifact:$version"
}
