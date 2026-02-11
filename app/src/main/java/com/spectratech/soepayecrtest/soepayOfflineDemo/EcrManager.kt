package com.spectratech.soepayecrtest.soepayOfflineDemo

import android.content.Intent
import androidx.activity.result.ActivityResult
import androidx.activity.result.ActivityResultLauncher
import com.spectratech.ecrlibrary.model.ECRCallResult
import com.spectratech.soepayecrtest.soepayOfflineDemo.data.DummyTransactionModel
import com.spectratech.soepayecrtest.soepayOfflineDemo.data.DummyTransactionRequest
import com.spectratech.soepayecrtest.soepayOfflineDemo.model.RequestStatus

interface EcrManager {
    fun startPayment(
        transactionRequest: DummyTransactionRequest,
        useFrontCamera: Boolean?,
        resultLauncher: ActivityResultLauncher<Intent>,
    ): RequestStatus

    fun dccLocalPayment(
        transactionModel: DummyTransactionModel,
        useFrontCamera: Boolean?,
        resultLauncher: ActivityResultLauncher<Intent>,
    ): RequestStatus

    fun parseResult(result: ActivityResult): ECRCallResult
}