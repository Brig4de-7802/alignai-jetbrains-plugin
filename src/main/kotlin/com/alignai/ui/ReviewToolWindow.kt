package com.alignai.ui

import com.alignai.domain.ReviewFinding
import com.intellij.openapi.fileEditor.FileEditorManager
import com.intellij.openapi.project.Project
import com.intellij.openapi.vfs.LocalFileSystem
import com.intellij.ui.components.JBScrollPane
import com.intellij.ui.table.JBTable
import java.awt.BorderLayout
import java.awt.event.MouseAdapter
import java.awt.event.MouseEvent
import javax.swing.JLabel
import javax.swing.JPanel
import javax.swing.SwingConstants
import javax.swing.table.AbstractTableModel

class ReviewToolWindow(private val project: Project) {
    private val findings = mutableListOf<ReviewFinding>()
    private val model = FindingsTableModel()
    private val table = JBTable(model).apply {
        setShowGrid(false)
        rowHeight = 24
        addMouseListener(object : MouseAdapter() {
            override fun mouseClicked(e: MouseEvent) {
                if (e.clickCount == 2) jumpToSelected()
            }
        })
    }
    private val status = JLabel("No findings.", SwingConstants.CENTER)

    val component: JPanel = JPanel(BorderLayout()).also {
        it.add(status, BorderLayout.NORTH)
        it.add(JBScrollPane(table), BorderLayout.CENTER)
    }

    fun setFindings(newFindings: List<ReviewFinding>) {
        findings.clear()
        findings.addAll(newFindings)
        model.fireTableDataChanged()
        status.text = if (newFindings.isEmpty()) "No findings." else "${newFindings.size} finding(s)."
    }

    fun setStatus(text: String) {
        status.text = text
    }

    private fun jumpToSelected() {
        val row = table.selectedRow.takeIf { it >= 0 } ?: return
        val finding = findings[row]
        val basePath = project.basePath ?: return
        val vf = com.intellij.openapi.vfs.LocalFileSystem.getInstance()
            .findFileByPath("$basePath/${finding.file}") ?: return
        com.intellij.openapi.fileEditor.OpenFileDescriptor(
            project, vf, (finding.line - 1).coerceAtLeast(0), 0
        ).navigate(true)
    }

    private inner class FindingsTableModel : AbstractTableModel() {
        private val columns = arrayOf("Severity", "File:Line", "Rule", "Message")
        override fun getRowCount(): Int = findings.size
        override fun getColumnCount(): Int = columns.size
        override fun getColumnName(col: Int): String = columns[col]
        override fun getValueAt(row: Int, col: Int): Any = findings[row].let {
            when (col) {
                0 -> it.severity.name
                1 -> "${it.file}:${it.line}"
                2 -> it.rule
                3 -> it.message
                else -> ""
            }
        }
    }
}
