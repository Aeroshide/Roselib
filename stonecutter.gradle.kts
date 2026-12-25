plugins {
    id("dev.kikugie.stonecutter")
    id("com.modrinth.minotaur") version "2.10.0" apply false
}

stonecutter active "26.4.1"

stonecutter parameters {
    swaps["version"] = "\"${property("mod.version")}\";"
}

tasks.register("testAllRoseBush") {
    group = "verification"
    description = "Runs end-to-end Rose Bush client tests across all 21 Stonecutter versions."
    notCompatibleWithConfigurationCache("Dynamic process execution of sub-project runRoseBushTest tasks")

    doLast {
        val versions = listOf(
            "26.4.1", "26.3", "26.2", "26.1.2",
            "1.21.11", "1.21.10", "1.21.8", "1.21.5", "1.21.4", "1.21.3",
            "1.20.6", "1.20.4", "1.20.2", "1.20.1",
            "1.19.4", "1.19.2", "1.17.1", "1.16.5", "1.16.1", "1.15.2", "1.14.4"
        )
        val buildDir = file("build")
        if (!buildDir.exists()) buildDir.mkdirs()

        val isWindows = System.getProperty("os.name").lowercase().contains("win")
        val gradlewCmd = if (isWindows) "gradlew.bat" else "./gradlew"
        val results = linkedMapOf<String, String>()

        fun killProcessTree(process: Process) {
            try {
                if (isWindows) {
                    ProcessBuilder("taskkill", "/F", "/T", "/PID", process.pid().toString()).start().waitFor()
                    val psKill = ProcessBuilder(
                        "powershell", "-NoProfile", "-Command",
                        "Get-CimInstance Win32_Process | Where-Object { \$_.Name -like 'java*' -and (\$_.CommandLine -like '*KnotClient*' -or \$_.CommandLine -like '*devlaunchinjector*' -or \$_.CommandLine -like '*net.minecraft.client.main.Main*') } | ForEach-Object { Stop-Process -Id \$_.ProcessId -Force -ErrorAction SilentlyContinue }"
                    )
                    psKill.start().waitFor()
                } else {
                    process.toHandle().descendants().forEach { it.destroyForcibly() }
                    process.destroyForcibly()
                }
            } catch (ignored: Exception) {
                process.destroyForcibly()
            }
            Thread.sleep(2000)
        }

        for (v in versions) {
            println("Running :$v:runRoseBushTest ...")
            val logFile = file("build/test_rosebush_$v.log")
            if (logFile.exists()) logFile.delete()

            val processBuilder = ProcessBuilder(
                if (isWindows) listOf("cmd.exe", "/c", "$gradlewCmd --no-daemon :$v:runRoseBushTest > \"${logFile.absolutePath}\" 2>&1")
                else listOf("sh", "-c", "$gradlewCmd --no-daemon :$v:runRoseBushTest > \"${logFile.absolutePath}\" 2>&1")
            )
            processBuilder.directory(rootDir)
            val process = processBuilder.start()

            var passed = false
            var failed = false
            var reason = ""

            val startTime = System.currentTimeMillis()
            while (System.currentTimeMillis() - startTime < 180000) {
                Thread.sleep(1000)
                if (logFile.exists()) {
                    val logText = logFile.readText()
                    if (logText.contains("ROSEBUSH_TEST_PASSED")) {
                        passed = true
                        reason = "PASS"
                        val graceStart = System.currentTimeMillis()
                        while (process.isAlive && System.currentTimeMillis() - graceStart < 8000) {
                            Thread.sleep(500)
                        }
                        if (process.isAlive) killProcessTree(process)
                        break
                    }
                    if (logText.contains("ROSEBUSH_TEST_FAILED") ||
                        logText.contains("BUILD FAILED") ||
                        logText.contains("Game crashed!") ||
                        logText.contains("InvalidMixinException") ||
                        logText.contains("Mixin apply") ||
                        logText.contains("Uncaught exception")
                    ) {
                        failed = true
                        val errLines = logText.lines().filter {
                            (it.contains("ROSEBUSH_TEST_FAILED") || it.contains("Caused by:") || it.contains("AssertionError") || it.contains("Exception:") || it.contains("BUILD FAILED") || it.contains("InvalidMixinException")) &&
                                !it.contains("Fernflower") &&
                                !it.contains("NoClassDefFoundError: org/jetbrains/java/decompiler")
                        }.take(3)
                        reason = if (errLines.isNotEmpty()) errLines.joinToString(" | ") else "Test/Runtime Failure"
                        killProcessTree(process)
                        break
                    }
                }
                if (!process.isAlive) {
                    val logText = if (logFile.exists()) logFile.readText() else ""
                    if (logText.contains("ROSEBUSH_TEST_PASSED")) {
                        passed = true
                        reason = "PASS"
                    } else {
                        failed = true
                        val errLines = logText.lines().filter {
                            (it.contains("ROSEBUSH_TEST_FAILED") || it.contains("Caused by:") || it.contains("Exception:") || it.contains("BUILD FAILED")) &&
                                !it.contains("Fernflower") &&
                                !it.contains("NoClassDefFoundError: org/jetbrains/java/decompiler")
                        }.take(3)
                        reason = if (errLines.isNotEmpty()) errLines.joinToString(" | ") else "Process exited with code ${process.exitValue()}"
                    }
                    break
                }
            }

            if (!passed && !failed) {
                failed = true
                reason = "Timed out after 180s"
            }
            if (process.isAlive) {
                killProcessTree(process)
            }

            val status = if (passed) "PASS" else "FAIL"
            results[v] = "$status | $reason"
            println("[$v] -> $status | $reason (Log: build/test_rosebush_$v.log)")
        }

        println("\n================ ROSE BUSH E2E TEST SUMMARY ================")
        results.forEach { (v, res) ->
            println("${v.padEnd(10)} : $res")
        }

        val failedVersions = results.filter { it.value.startsWith("FAIL") }
        if (failedVersions.isNotEmpty()) {
            throw GradleException("Rose Bush E2E test failed for versions: ${failedVersions.keys.joinToString(", ")}")
        }
    }
}
