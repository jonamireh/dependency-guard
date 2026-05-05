package com.dropbox.gradle.plugins.dependencyguard.models

public sealed interface Dependency {
    public val name: String
}
