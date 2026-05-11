package com.alignai.ui

import com.intellij.openapi.components.Service
import com.intellij.openapi.project.Project
import com.intellij.openapi.wm.ToolWindow
import com.intellij.openapi.wm.ToolWindowFactory
import com.intellij.ui.content.ContentFactory

class ReviewToolWindowFactory : ToolWindowFactory {
    override fun createToolWindowContent(project: Project, toolWindow: ToolWindow) {
        val window = ReviewToolWindow(project)
        project.getService(ReviewToolWindowHolder::class.java).window = window
        val content = ContentFactory.getInstance().createContent(window.component, "", false)
        toolWindow.contentManager.addContent(content)
    }
}

@Service(Service.Level.PROJECT)
class ReviewToolWindowHolder {
    @Volatile var window: ReviewToolWindow? = null
}
