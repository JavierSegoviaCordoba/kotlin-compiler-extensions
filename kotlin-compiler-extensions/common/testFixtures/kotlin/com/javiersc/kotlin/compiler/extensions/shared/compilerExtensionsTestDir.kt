package com.javiersc.kotlin.compiler.extensions.shared

import java.io.File

/** The build sets it in every test task. */
internal val compilerExtensionsTestDir: File =
    File(checkNotNull(System.getProperty("compiler.extensions.tests.dir")))
