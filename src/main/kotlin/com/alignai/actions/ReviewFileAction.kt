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
import com.intellij.openapi.actionSystem.CommonDataKeys
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.progress.ProgressIndicator
import com.intellij.openapi.progress.Task as ProgressTask
import com.intellij.openapi.ui.Messages
import com.intellij.openapi.wm.ToolWindowManager

class ReviewFileAction : AnAction("AlignAI: Review Current File") {
    private val runner = ReviewRunner(RuleLoader(), ClaudeApiClient(), PromptBuilder())
    private val credentials = CredentialsService()

    override fun actionPerformed(e: AnActionEvent) {
        val project = e.project ?: return
        val file = e.getData(CommonDataKeys.VIRTUAL_FILE) ?: return
        val basePath = project.basePath ?: return

        val apiKey = credentials.loadApiKey()
        if (apiKey.isNullOrBlank()) {
            Messages.showWarningDialog(project,
                "Set your Anthropic API key in Settings > Tools > AlignAI.",
                "AlignAI")
            return
        }

        val settings = AlignAiSettings.getInstance()
        val relativePath = file.path.removePrefix(basePath).removePrefix("/")
        val code = String(file.contentsToByteArray(), Charsets.UTF_8)

        ToolWindowManager.getInstance(project).getToolWindow("AlignAI")?.show()
        val holder = project.getService(ReviewToolWindowHolder::class.java)
        holder.window?.setStatus("Reviewing $relativePath…")

        object : ProgressTask.Backgroundable(project, "AlignAI: reviewing $relativePath", true) {
            override fun run(indicator: ProgressIndicator) {
                val findings = try {
                    runner.run(
                        apiKey = apiKey,
                        model = settings.model,
                        projectRoot = basePath,
                        filePath = relativePath,
                        code = code,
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
