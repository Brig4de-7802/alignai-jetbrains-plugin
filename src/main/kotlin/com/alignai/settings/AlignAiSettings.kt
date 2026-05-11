package com.alignai.settings

import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.components.PersistentStateComponent
import com.intellij.openapi.components.Service
import com.intellij.openapi.components.State
import com.intellij.openapi.components.Storage
import com.intellij.util.xmlb.XmlSerializerUtil

@Service(Service.Level.APP)
@State(
    name = "AlignAiSettings",
    storages = [Storage("AlignAI.xml")]
)
class AlignAiSettings : PersistentStateComponent<AlignAiSettings.State> {
    data class State(
        var model: String = DEFAULT_MODEL,
        var ruleFileOverride: String = ""
    )

    private var state = State()

    override fun getState(): State = state
    override fun loadState(loaded: State) {
        XmlSerializerUtil.copyBean(loaded, state)
    }

    var model: String
        get() = state.model
        set(value) { state.model = value }

    var ruleFileOverride: String
        get() = state.ruleFileOverride
        set(value) { state.ruleFileOverride = value }

    companion object {
        const val DEFAULT_MODEL = "claude-sonnet-4-6"
        val AVAILABLE_MODELS = listOf(
            "claude-opus-4-7",
            "claude-sonnet-4-6",
            "claude-haiku-4-5-20251001"
        )

        fun getInstance(): AlignAiSettings =
            ApplicationManager.getApplication().getService(AlignAiSettings::class.java)
    }
}
