package com.spectratech.soepayecrtest.soepayOfflineDemo.data

import java.io.Serializable
import java.math.BigDecimal

data class DummyTransactionRequest(
    var trace: Long? = null,
    var requestAmount: BigDecimal,
    var tranType: String,
    var preferredInstrument: String? = null,
    var tipAmount: BigDecimal? = null,
    var messageId: String,
    var tranId: String? = null,
    var paymentMethod: String? = null,
//    var location: Location? = null,
    var description: String? = null,
    var currency: String? = null,
) : Serializable