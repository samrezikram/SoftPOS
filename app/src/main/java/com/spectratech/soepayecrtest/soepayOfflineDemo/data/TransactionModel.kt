package com.spectratech.soepayecrtest.soepayOfflineDemo.data

import java.io.Serializable
import java.math.BigDecimal

data class DummyTransactionModel(
    var tranId: String = "",
    val trace: Long? = null,
    var paymentMethod: String? = null,
    var cardData: CardData? = null,
    var currency: String? = null,
    var tranStatus: String? = null,
    var tranType: String? = null,
    var entryMode: String? = null,
    var description: String? = null,
    var totalAmount: BigDecimal? = null,
    val createTime: String? = null,
    val createTimestamp: Long? = null,
    val createByName: String? = null,
    val lineItemsData: String? = null,
    var processorReference: String? = null, // RRN
    var messageId: String? = null, //POS Ref
    var dccInfo: DccInfo? = null,
) : Serializable

data class DccInfo(
    val currency: String? = null,
    val amount: BigDecimal? = null,
    val rate: String? = null,
    val orgCurrency: String? = null,
    val orgAmount: BigDecimal? = null,
) : Serializable

data class CardData(
    var approvalCode: String? = null,
    var pan: String? = null,
    var expiry: String? = null,
    var cardHolderName: String? = null,
    var currency: String? = null,
    var appName: String? = null,
    var aid: String? = null,
    var mid: String? = null,
    var tid: String? = null,
    var tvr: String? = null,
    var tsi: String? = null,
) : Serializable