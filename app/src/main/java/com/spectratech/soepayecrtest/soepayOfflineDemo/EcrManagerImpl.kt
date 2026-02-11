package com.spectratech.soepayecrtest.soepayOfflineDemo

import android.content.ActivityNotFoundException
import android.content.Intent
import androidx.activity.result.ActivityResult
import androidx.activity.result.ActivityResultLauncher
import com.google.gson.Gson
import com.spectratech.ecrlibrary.model.ECRCallResult
import com.spectratech.ecrlibrary.model.TransactionModel
import com.spectratech.soepayecrtest.soepayOfflineDemo.data.DummyTransactionModel
import com.spectratech.soepayecrtest.soepayOfflineDemo.data.DummyTransactionRequest
import com.spectratech.soepayecrtest.soepayOfflineDemo.model.RequestStatus
import com.spectratech.soepayecrtest.soepayOfflineDemo.model.RequestStatus.*

class EcrManagerImpl : EcrManager {
    private fun doRequest(
        requestKeyString: String,
        requestValue: String,
        resultLauncher: ActivityResultLauncher<Intent>,
        action: String,
        useFrontCamera: Boolean,
    ): RequestStatus {
        Intent(action).apply {
            putExtra(requestKeyString, requestValue)
            putExtra(BUNDLE_ECR_USE_FRONT_CAMERA, useFrontCamera)
        }.also {
            return try {
                resultLauncher.launch(it)
                SUCCESS
            } catch (ex: ActivityNotFoundException) {
                FRAMEWORK_NOT_FOUND
            } catch (ex: Exception) {
                FRAMEWORK_NOT_UP_TO_DATE
            }
        }
    }

    override fun startPayment(
        transactionRequest: DummyTransactionRequest,
        useFrontCamera: Boolean?,
        resultLauncher: ActivityResultLauncher<Intent>,
    ): RequestStatus {
        return try {
            doRequest(
                requestKeyString = BUNDLE_ECR_TRANSACTION_REQUEST,
                requestValue = Gson().toJson(transactionRequest),
                resultLauncher = resultLauncher,
                action = "com.spectratech.soepay.dummy.action.payment",
                useFrontCamera = useFrontCamera ?: false
            )
        } catch (ex: ActivityNotFoundException) {
            FRAMEWORK_NOT_FOUND
        } catch (ex: Exception) {
            FRAMEWORK_NOT_UP_TO_DATE
        }
    }

    override fun dccLocalPayment(
        transactionModel: DummyTransactionModel,
        useFrontCamera: Boolean?,
        resultLauncher: ActivityResultLauncher<Intent>
    ): RequestStatus {
        return try {
            doRequest(
                requestKeyString = BUNDLE_ECR_TRANSACTION_MODEL_RESULT,
                requestValue = Gson().toJson(transactionModel),
                resultLauncher = resultLauncher,
                action = "com.spectratech.soepay.dummy.action.dcc",
                useFrontCamera = useFrontCamera ?: false
            )
        } catch (ex: ActivityNotFoundException) {
            FRAMEWORK_NOT_FOUND
        } catch (ex: Exception) {
            FRAMEWORK_NOT_UP_TO_DATE
        }
    }

    override fun parseResult(result: ActivityResult): ECRCallResult {
        val ecrResult = result.data?.extras?.getString(BUNDLE_ECR_TRANSACTION_MODEL_RESULT)

        val model = try {
            if (ecrResult != null)
                Gson().fromJson(ecrResult, TransactionModel::class.java)
            else
                null
        } catch (ex: Exception) {
            android.util.Log.i("PaymentManagerImpl", "Convert result ex:$ex")
            null
        }
        return ECRCallResult(result.resultCode, model)
    }
}