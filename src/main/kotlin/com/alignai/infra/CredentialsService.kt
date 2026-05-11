package com.alignai.infra

import com.intellij.credentialStore.CredentialAttributes
import com.intellij.credentialStore.Credentials
import com.intellij.credentialStore.generateServiceName
import com.intellij.ide.passwordSafe.PasswordSafe

class CredentialsService {
    private val attributes = CredentialAttributes(
        generateServiceName("AlignAI", "anthropic-api-key")
    )

    fun saveApiKey(key: String) {
        PasswordSafe.instance.set(attributes, Credentials("anthropic-api-key", key))
    }

    fun loadApiKey(): String? =
        PasswordSafe.instance.get(attributes)?.getPasswordAsString()

    fun clearApiKey() {
        PasswordSafe.instance.set(attributes, null)
    }
}
