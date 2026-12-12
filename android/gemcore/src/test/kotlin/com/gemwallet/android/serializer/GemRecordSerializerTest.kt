package com.gemwallet.android.serializer

import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import uniffi.gemstone.GemAmountRequest
import uniffi.gemstone.GemPaymentRecipient
import uniffi.gemstone.GemRecipient
import java.util.Base64

class GemRecordSerializerTest {

    private val payment = GemPaymentRecipient(GemRecipient(address = "0x1", name = "Gem", memo = "12345", references = listOf("ref")), amount = "10")

    @Test
    fun aRecordRoundTripsThroughTheJsonEncoder() {
        assertEquals(payment, jsonEncoder.decodeFromString<GemPaymentRecipient>(jsonEncoder.encodeToString(payment)))
    }

    @Test
    fun anAmountRequestRoundTripsThroughARoutePayload() {
        val request: GemAmountRequest = GemAmountRequest.Transfer(payment)

        assertEquals(request, unpackRoutePayload<GemAmountRequest>(requireNotNull(request.packRoutePayload())))
    }

    @Test
    fun aCorruptedPayloadDecodesToNothing() {
        val record = Base64.getDecoder().decode(jsonEncoder.encodeToString(payment).trim('"'))
        val pack = { bytes: ByteArray -> requireNotNull(Base64.getEncoder().encodeToString(bytes).packRoutePayload()) }

        assertEquals(payment, unpackRoutePayload<GemPaymentRecipient>(pack(record)))
        assertNull(unpackRoutePayload<GemPaymentRecipient>(pack(record + 0)))
        assertNull(unpackRoutePayload<GemPaymentRecipient>("invalid"))
    }
}
