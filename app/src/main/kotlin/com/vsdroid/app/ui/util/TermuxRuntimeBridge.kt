package com.vsdroid.app.ui.util

import android.app.Activity
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.withTimeoutOrNull
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicInteger

data class TermuxCommandResult(
    val stdout: String = "",
    val stderr: String = "",
    val exitCode: Int = -1,
    val errCode: Int = Activity.RESULT_OK,
    val errMsg: String = "",
)

object TermuxRuntimeBridge {
    private const val TERMUX_PACKAGE = "com.termux"
    private const val TERMUX_RUN_COMMAND_SERVICE = "com.termux.app.RunCommandService"
    private const val ACTION_RUN_COMMAND = "com.termux.RUN_COMMAND"
    private const val EXTRA_COMMAND_PATH = "com.termux.RUN_COMMAND_PATH"
    private const val EXTRA_ARGUMENTS = "com.termux.RUN_COMMAND_ARGUMENTS"
    private const val EXTRA_STDIN = "com.termux.RUN_COMMAND_STDIN"
    private const val EXTRA_WORKDIR = "com.termux.RUN_COMMAND_WORKDIR"
    private const val EXTRA_BACKGROUND = "com.termux.RUN_COMMAND_BACKGROUND"
    private const val EXTRA_COMMAND_LABEL = "com.termux.RUN_COMMAND_COMMAND_LABEL"
    private const val EXTRA_COMMAND_DESCRIPTION = "com.termux.RUN_COMMAND_COMMAND_DESCRIPTION"
    private const val EXTRA_PENDING_INTENT = "com.termux.RUN_COMMAND_PENDING_INTENT"
    private const val EXTRA_RESULT_BUNDLE = "result"
    private const val EXTRA_STDOUT = "stdout"
    private const val EXTRA_STDERR = "stderr"
    private const val EXTRA_EXIT_CODE = "exitCode"
    private const val EXTRA_ERR = "err"
    private const val EXTRA_ERRMSG = "errmsg"
    private const val TERMUX_BASH = "/data/data/com.termux/files/usr/bin/bash"
    private const val ACTION_COMMAND_RESULT = "com.vsdroid.app.action.TERMUX_COMMAND_RESULT"
    private const val EXTRA_EXECUTION_ID = "execution_id"
    private const val COMMAND_TIMEOUT_MS = 60_000L

    private val nextExecutionId = AtomicInteger(1000)
    private val pendingResults = ConcurrentHashMap<Int, CompletableDeferred<TermuxCommandResult>>()

    fun isTermuxInstalled(context: Context): Boolean {
        return try {
            val packageManager = context.packageManager
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                packageManager.getPackageInfo(TERMUX_PACKAGE, PackageManager.PackageInfoFlags.of(0))
            } else {
                @Suppress("DEPRECATION")
                packageManager.getPackageInfo(TERMUX_PACKAGE, 0)
            }
            true
        } catch (_: Exception) {
            false
        }
    }

    suspend fun runCommand(
        context: Context,
        command: String,
        workingDirectory: String,
        stdin: String? = null,
        label: String = "VS Droid Command",
    ): TermuxCommandResult {
        if (!isTermuxInstalled(context)) {
            return TermuxCommandResult(
                stderr = "Termux app is not installed.",
                exitCode = 127,
                errCode = 1,
                errMsg = "Termux app is not installed.",
            )
        }

        val executionId = nextExecutionId.incrementAndGet()
        val deferred = CompletableDeferred<TermuxCommandResult>()
        pendingResults[executionId] = deferred

        val receiverIntent = Intent(context, TermuxCommandResultReceiver::class.java).apply {
            action = ACTION_COMMAND_RESULT
            putExtra(EXTRA_EXECUTION_ID, executionId)
        }

        val pendingIntentFlags = PendingIntent.FLAG_ONE_SHOT or
            (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) PendingIntent.FLAG_MUTABLE else 0)

        val resultPendingIntent = PendingIntent.getBroadcast(
            context,
            executionId,
            receiverIntent,
            pendingIntentFlags,
        )

        val intent = Intent().apply {
            setClassName(TERMUX_PACKAGE, TERMUX_RUN_COMMAND_SERVICE)
            action = ACTION_RUN_COMMAND
            putExtra(EXTRA_COMMAND_PATH, TERMUX_BASH)
            putExtra(EXTRA_ARGUMENTS, arrayOf("-lc", command))
            putExtra(EXTRA_WORKDIR, workingDirectory)
            putExtra(EXTRA_BACKGROUND, true)
            putExtra(EXTRA_COMMAND_LABEL, label)
            putExtra(EXTRA_COMMAND_DESCRIPTION, command.take(160))
            putExtra(EXTRA_PENDING_INTENT, resultPendingIntent)
            if (!stdin.isNullOrBlank()) {
                putExtra(EXTRA_STDIN, stdin)
            }
        }

        return try {
            context.startService(intent)
            withTimeoutOrNull(COMMAND_TIMEOUT_MS) {
                deferred.await()
            } ?: TermuxCommandResult(
                stderr = "Timed out waiting for Termux command result.",
                exitCode = 124,
                errCode = 124,
                errMsg = "Timed out waiting for Termux command result. Check allow-external-apps=true and the Termux RUN_COMMAND permission.",
            )
        } catch (error: Exception) {
            TermuxCommandResult(
                stderr = error.message.orEmpty(),
                exitCode = 1,
                errCode = 1,
                errMsg = error.message ?: "Failed to start Termux command.",
            )
        } finally {
            pendingResults.remove(executionId)
        }
    }

    internal fun completePendingCommand(intent: Intent) {
        val executionId = intent.getIntExtra(EXTRA_EXECUTION_ID, -1)
        if (executionId < 0) return

        val resultBundle = intent.bundleExtraCompat(EXTRA_RESULT_BUNDLE)
        val result = if (resultBundle == null) {
            TermuxCommandResult(
                stderr = "Missing Termux result bundle.",
                exitCode = 1,
                errCode = 1,
                errMsg = "Missing Termux result bundle.",
            )
        } else {
            TermuxCommandResult(
                stdout = resultBundle.getString(EXTRA_STDOUT).orEmpty(),
                stderr = resultBundle.getString(EXTRA_STDERR).orEmpty(),
                exitCode = resultBundle.getInt(EXTRA_EXIT_CODE, -1),
                errCode = resultBundle.getInt(EXTRA_ERR, Activity.RESULT_OK),
                errMsg = resultBundle.getString(EXTRA_ERRMSG).orEmpty(),
            )
        }

        pendingResults.remove(executionId)?.complete(result)
    }

    fun buildRuntimeHelpMessage(language: String, command: String, output: String): String? {
        val isPt = language == "pt"
        val lowerOutput = output.lowercase()
        val lowerCommand = command.lowercase()

        if (lowerOutput.contains("termux app is not installed")) {
            return if (isPt) {
                "O Termux não está instalado ou não está visível para o VS Droid. Instala o Termux pela F-Droid e abre-o pelo menos uma vez antes de tentar executar código."
            } else {
                "Termux is not installed or is not visible to VS Droid. Install Termux from F-Droid and open it at least once before trying to run code."
            }
        }

        if (lowerOutput.contains("allow-external-apps") || lowerOutput.contains("external apps")) {
            return if (isPt) {
                "O Termux está instalado, mas ainda não permite comandos externos. No Termux, edita ~/.termux/termux.properties, adiciona allow-external-apps=true e reinicia o Termux."
            } else {
                "Termux is installed, but external apps are not allowed yet. In Termux, edit ~/.termux/termux.properties, add allow-external-apps=true, then restart Termux."
            }
        }

        if ((lowerOutput.contains("run_command") || lowerOutput.contains("run commands in termux environment")) &&
            (lowerOutput.contains("permission") || lowerOutput.contains("denied"))) {
            return if (isPt) {
                "Falta a permissão adicional para o VS Droid executar comandos no Termux. Vai a Definições Android > Apps > VS Droid > Permissões adicionais e ativa \"Run commands in Termux environment\"."
            } else {
                "VS Droid is missing the additional permission to run commands in Termux. Open Android Settings > Apps > VS Droid > Additional permissions and enable \"Run commands in Termux environment\"."
            }
        }

        if (lowerCommand.contains("python") &&
            (lowerOutput.contains("python runtime not found") || lowerOutput.contains("python3: not found") || lowerOutput.contains("python: not found") || lowerOutput.contains("command not found"))) {
            return if (isPt) {
                "O Termux está acessível, mas o Python não está instalado. No Termux, executa: pkg install python. Depois confirma com: python3 --version"
            } else {
                "Termux is reachable, but Python is not installed. In Termux, run: pkg install python. Then confirm with: python3 --version"
            }
        }

        if ((lowerCommand.contains("node") || lowerCommand.contains(".js")) &&
            (lowerOutput.contains("node runtime not found") || lowerOutput.contains("node: not found") || lowerOutput.contains("command not found"))) {
            return if (isPt) {
                "O Termux está acessível, mas o Node.js não está instalado. No Termux, executa: pkg install nodejs. Depois confirma com: node --version"
            } else {
                "Termux is reachable, but Node.js is not installed. In Termux, run: pkg install nodejs. Then confirm with: node --version"
            }
        }

        return null
    }

    private fun Intent.bundleExtraCompat(name: String): Bundle? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            getBundleExtra(name)
        } else {
            @Suppress("DEPRECATION")
            getBundleExtra(name)
        }
    }
}