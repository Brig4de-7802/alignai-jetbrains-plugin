package com.alignai.settings

import com.alignai.infra.CredentialsService
import com.intellij.openapi.options.Configurable
import com.intellij.ui.components.JBPasswordField
import com.intellij.ui.components.JBTextField
import com.intellij.util.ui.FormBuilder
import javax.swing.JComboBox
import javax.swing.JComponent
import javax.swing.JPanel

class AlignAiSettingsConfigurable : Configurable {
    private val credentials = CredentialsService()
    private val settings get() = AlignAiSettings.getInstance()

    private val apiKeyField = JBPasswordField()
    private val modelCombo = JComboBox(AlignAiSettings.AVAILABLE_MODELS.toTypedArray())
    private val rulePathField = JBTextField()

    private var initialApiKey: String = ""

    override fun getDisplayName(): String = "AlignAI"

    override fun createComponent(): JComponent {
        initialApiKey = credentials.loadApiKey().orEmpty()
        apiKeyField.text = initialApiKey
        modelCombo.selectedItem = settings.model
        rulePathField.text = settings.ruleFileOverride

        return FormBuilder.createFormBuilder()
            .addLabeledComponent("Anthropic API key:", apiKeyField, 1, false)
            .addLabeledComponent("Model:", modelCombo, 1, false)
            .addLabeledComponent("Rule file (relative path, blank = auto):", rulePathField, 1, false)
            .addComponentFillVertically(JPanel(), 0)
            .panel
    }

    override fun isModified(): Boolean {
        val currentKey = String(apiKeyField.password)
        return currentKey != initialApiKey ||
            modelCombo.selectedItem != settings.model ||
            rulePathField.text != settings.ruleFileOverride
    }

    override fun apply() {
        val currentKey = String(apiKeyField.password)
        if (currentKey != initialApiKey) {
            if (currentKey.isBlank()) credentials.clearApiKey() else credentials.saveApiKey(currentKey)
            initialApiKey = currentKey
        }
        settings.model = modelCombo.selectedItem as String
        settings.ruleFileOverride = rulePathField.text.trim()
    }

    override fun reset() {
        apiKeyField.text = initialApiKey
        modelCombo.selectedItem = settings.model
        rulePathField.text = settings.ruleFileOverride
    }
}
