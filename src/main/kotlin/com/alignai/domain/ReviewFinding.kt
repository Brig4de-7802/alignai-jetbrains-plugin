package com.alignai.domain

import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder

private object SeveritySerializer : KSerializer<Severity> {
    override val descriptor: SerialDescriptor =
        PrimitiveSerialDescriptor("Severity", PrimitiveKind.STRING)
    override fun serialize(encoder: Encoder, value: Severity) {
        encoder.encodeString(value.name.lowercase())
    }
    override fun deserialize(decoder: Decoder): Severity =
        Severity.fromKey(decoder.decodeString())
}

@Serializable
data class ReviewFinding(
    val file: String,
    val line: Int,
    @Serializable(with = SeveritySerializer::class) val severity: Severity,
    val rule: String,
    val message: String,
    val suggestion: String? = null
)
