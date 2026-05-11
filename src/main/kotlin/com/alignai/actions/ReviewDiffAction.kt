package com.alignai.actions

import com.alignai.core.PromptBuilder
import com.alignai.core.ReviewRunner
import com.alignai.core.RuleLoader
import com.alignai.infra.ClaudeApiClient
import com.alignai.infra.CredentialsService
import com.alignai.settings.AlignAiSettings
import com.alignai.ui.ReviewToolWindowHolder
import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.progress.ProgressIndicator
import com.intellij.openapi.progress.Task as ProgressTask
import com.intellij.openapi.ui.Messages
import com.intellij.openapi.wm.ToolWindowManager

class ReviewDiffAction : AnAction("AlignAI: Review Git Diff") {
    private val runner = ReviewRunner(RuleLoader(), ClaudeApiClient(), PromptBuilder())
    private val credentials = CredentialsService()

    override fun actionPerformed(e: AnActionEvent) {
        val project = e.project ?: return
        val basePath = project.basePath ?: return
        val apiKey = credentials.loadApiKey()
        if (apiKey.isNullOrBlank()) {
            Messages.showWarningDialog(project,
                "Set your Anthropic API key in Settings > Tools > AlignAI.",
                "AlignAI")
            return
        }

        val settings = AlignAiSettings.getInstance()
        val workDir = java.io.File(basePath)

        // Verify this is a git repository
        val checkProc = ProcessBuilder("git", "rev-parse", "--git-dir")
            .directory(workDir)
            .redirectErrorStream(true)
            .start()
        if (checkProc.waitFor() != 0) {
            Messages.showWarningDialog(project, "No Git repository found in this project.", "AlignAI")
            return
        }

        val proc = ProcessBuilder("git", "diff", "HEAD")
            .directory(workDir)
            .redirectErrorStream(false)
            .start()
        val diff = proc.inputStream.bufferedReader().readText()
        val exitCode = proc.waitFor()
        if (exitCode != 0) {
            val err = proc.errorStream.bufferedReader().readText()
            Messages.showErrorDialog(project, "git diff failed: $err", "AlignAI")
            return
        }
        if (diff.isBlank()) {
            Messages.showInfoMessage(project, "No uncommitted changes.", "AlignAI")
            return
        }

        ToolWindowManager.getInstance(project).getToolWindow("AlignAI")?.show()
        val holder = project.getService(ReviewToolWindowHolder::class.java)
        holder.window?.setStatus("Reviewing diff (${diff.length} chars)…")

        object : ProgressTask.Backgroundable(project, "AlignAI: reviewing diff", true) {
            override fun run(indicator: ProgressIndicator) {
                val findings = try {
                    runner.run(
                        apiKey = apiKey,
                        model = settings.model,
                        projectRoot = basePath,
                        filePath = "<git diff HEAD>",
                        code = diff,
                        ruleOverride = settings.ruleFileOverride.ifBlank { null }
                    )
                } catch (t: Throwable) {
                    ApplicationManager.getApplication().invokeLater {
                        holder.window?.setStatus("Error: ${t.message}")
                    }
                    return
                }
                ApplicationManager.getApplication().invokeLater {
                    holder.window?.setFindings(findings)
                }
            }
        }.queue()
    }
}
