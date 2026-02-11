package com.spectratech.soepayecrtest

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.Switch
import android.widget.Toast
import androidx.activity.result.ActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.PopupMenu
import androidx.core.widget.doAfterTextChanged
import androidx.databinding.DataBindingUtil
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.FirebaseApp
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.spectratech.ecrlibrary.*
import com.spectratech.ecrlibrary.model.ECRCallResult
import com.spectratech.ecrlibrary.model.EnquiryRequest
import com.spectratech.ecrlibrary.model.PosRequestData
import com.spectratech.ecrlibrary.model.TransactionModel
import com.spectratech.ecrlibrary.model.toTransactionRequest
import com.spectratech.ecrlibrary.util.UUidUtil
import com.spectratech.soepay.MainApplication
import com.spectratech.soepay.ui.view.sale.ECRActivity
import com.spectratech.soepayecrtest.databinding.ActivityMainBinding
import com.spectratech.soepayecrtest.model.*
import com.spectratech.soepayecrtest.soepayOfflineDemo.EcrManagerImpl
import com.spectratech.soepayecrtest.soepayOfflineDemo.data.DummyTransactionRequest
import com.spectratech.soepayecrtest.soepayOfflineDemo.model.RequestStatus
import com.spectratech.ecrlibrary.BUNDLE_ECR_API_KEY
import com.spectratech.ecrlibrary.BUNDLE_ECR_API_TOKEN
import com.spectratech.ecrlibrary.BUNDLE_ECR_CARD_TRAN_TIMEOUT
import com.spectratech.ecrlibrary.BUNDLE_ECR_ENFORCE_FETCH_CONFIG
import com.spectratech.ecrlibrary.BUNDLE_ECR_ENQUIRY_REQUEST
import com.spectratech.ecrlibrary.BUNDLE_ECR_PAYMENT_METHOD
import com.spectratech.ecrlibrary.BUNDLE_ECR_QR_PRESENT_INTERVAL
import com.spectratech.ecrlibrary.BUNDLE_ECR_TRANSACTION_MODEL_RESULT
import com.spectratech.ecrlibrary.BUNDLE_ECR_TRANSACTION_REQUEST
import com.spectratech.ecrlibrary.BUNDLE_ECR_USE_FRONT_CAMERA
//import com.spectratech.ecrlibrary.BUNDLE_SKIP_SHOW_RESULT
import java.io.IOException
import java.math.BigDecimal
import java.util.*
import kotlin.collections.ArrayList


class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding

    private var lastTranResult: TransactionModel? = null

    private var lastRequestMessageId: String? = null

    private var cachedExtras: Map<String, String>? = null
    private var apiKey = "edd4015645b22e2f9e16149339bc7f89fdf039ccb327ac29014566d844736ff1"
    private var apiToken = "1bcff33f074b9101bf9b1852549184097251c397166ad2ac7accaabfc41f2348"

    private val BUNDLE_SKIP_SHOW_RESULT = "BUNDLE_SKIP_SHOW_RESULT"

    private fun saveApiKeyAndApiToken() {
        val localPref = getSharedPreferences("ApiKeyToken", Context.MODE_PRIVATE)
        localPref?.edit()?.apply {
            putString("apiKey", apiKey)
            putString("apiToken", apiToken)
            apply()
        }
    }

    private fun loadApiKeyAndApiToken() {
        val localPref = getSharedPreferences("ApiKeyToken", Context.MODE_PRIVATE)
        apiKey = localPref.getString("apiKey", "").toString()
        apiToken = localPref.getString("apiToken", "").toString()
    }

    private fun parseResult(result: ActivityResult): ECRCallResult {
        val ecrResult = result.data?.extras?.getString(BUNDLE_ECR_TRANSACTION_MODEL_RESULT)

        val model = try {

            if (ecrResult != null)
                Gson().fromJson(ecrResult, TransactionModel::class.java)
            else
                null
        } catch (ex: Exception) {
            Log.d("PaymentManagerImpl", "Convert result ex:$ex")
            null
        }
        return ECRCallResult(result.resultCode, model)

    }

    private val paymentLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->

        val callResult = parseResult(result)

        var text = "code:${callResult.activityResultCode}\n"
        if (callResult.transactionModel != null) {
            text += Gson().toJson(callResult.transactionModel)
            lastTranResult = callResult.transactionModel
        }

        Log.d("Main", "result:$text")
        binding.tvResult.text = text
    }

    private val warmupLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->

        val callResult = parseResult(result)

        var text = "code:${callResult.activityResultCode}\n"
        if (callResult.transactionModel != null) {
            text += Gson().toJson(callResult.transactionModel)
            lastTranResult = callResult.transactionModel
        }

        Log.d("Main", "result:$text")
        binding.tvResult.text = text
    }



    private fun showTransactionRequestDialog(callback: (posRequestData: PosRequestData) -> Unit) {
        val dialogView = View.inflate(this, R.layout.dialog_transaction_request, null)
        val amountText =
            dialogView.findViewById<TextInputEditText>(R.id.startAmountEnter)
        val tranTypeText = dialogView.findViewById<TextInputEditText>(R.id.tranTypeEnter)
        val instrumentTypeText =
            dialogView.findViewById<TextInputEditText>(R.id.instrumentTypeEnter)
        val messageIdText = dialogView.findViewById<TextInputEditText>(R.id.messageIdEnter)
        val tranIdText = dialogView.findViewById<TextInputEditText>(R.id.tranIdEnter)
        val retrieveTranIdButton = dialogView.findViewById<Button>(R.id.buttonRetrieveTranId)
        val retrieveMessageIdButton = dialogView.findViewById<Button>(R.id.buttonLastMessageId)
        val extrasText = dialogView.findViewById<TextInputEditText>(R.id.extrasEnter)

        amountText.setText("2.5")
        tranTypeText.setText("SALE")
        instrumentTypeText.setText("CARD")

        cachedExtras?.let {
            extrasText.setText(Gson().toJson(it))
        }

        retrieveTranIdButton.setOnClickListener {
            tranIdText.setText(lastTranResult?.tranId)
        }

        retrieveMessageIdButton.setOnClickListener {
            messageIdText.setText(lastRequestMessageId)
        }
        fun showMenu(view: View) {
            val popup = PopupMenu(this, view)
            popup.menuInflater.inflate(R.menu.trantype_menu, popup.menu)

            popup.setOnMenuItemClickListener {
                tranTypeText.setText(it.title.toString())
                true
            }


            // Show the popup menu.
            popup.show()
        }

        tranTypeText.setOnFocusChangeListener { view, b ->
            if (b) {
                showMenu(view)
            }

        }
        tranTypeText.keyListener = null

        tranTypeText.setOnClickListener {
            showMenu(it)
        }


        val builder = MaterialAlertDialogBuilder(this)
            .setView(dialogView)
            .setPositiveButton("SEND") { _, _ ->

                if (messageIdText.text.isNullOrBlank()) {
                    messageIdText.setText(UUidUtil.genUUID())
                }

                try {
                    val extraMap: Map<String, String>? =
                        if (extrasText.text.toString() != "") {
                            Gson().fromJson(extrasText.text.toString(),
                                object : TypeToken<Map<String, String>>() {}.type
                            )
                        } else null

                    cachedExtras = extraMap


                    val posRequestData = PosRequestData(
                        requestAmount = BigDecimal(amountText.text.toString()),
                        preferredInstrument = instrumentTypeText.text.toString()
                            .uppercase(Locale.ENGLISH),
                        tranType = tranTypeText.text.toString().uppercase(Locale.ENGLISH),
                        messageId = messageIdText.text.toString(),
                        tranId = tranIdText.text.toString(),
                        extras = extraMap
                    )

                    lastRequestMessageId = posRequestData.messageId

                    callback.invoke(posRequestData)

                } catch (ex: Exception) {
                    Toast.makeText(this, "Invalid request", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel") { _, _ ->

            }

        val dialog = builder.create()
        //dialog.window?.attributes?.windowAnimations = R.style.BottomDialogAnimation
        dialog.show()
    }

    private fun showEnquiryRequestDialog(callback: (messageId: String, print: Boolean) -> Unit) {
        val dialogView = View.inflate(this, R.layout.dialog_enquiry_request, null)
        val messageIdText = dialogView.findViewById<TextInputEditText>(R.id.messageIdEnter)
        val retrieveMessageIdButton = dialogView.findViewById<Button>(R.id.buttonLastMessageId)
        val printAlso = dialogView.findViewById<Switch>(R.id.switchPrint)

        retrieveMessageIdButton.setOnClickListener {
            messageIdText.setText(lastRequestMessageId)
        }


        val builder = MaterialAlertDialogBuilder(this)
            .setView(dialogView)
            .setPositiveButton("SEND") { _, _ ->
                try {
                    callback.invoke(messageIdText.text.toString(), printAlso.isChecked)
                } catch (ex: Exception) {
                    Toast.makeText(this, "Invalid request", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel") { _, _ ->

            }

        val dialog = builder.create()
        //dialog.window?.attributes?.windowAnimations = R.style.BottomDialogAnimation
        dialog.show()
    }

    override fun onStop() {
        this.apiKey = binding.etApiKey.text.toString()
        this.apiToken = binding.etApiToken.text.toString()
        saveApiKeyAndApiToken()
        super.onStop()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        //setContentView(R.layout.activity_main)

        binding = DataBindingUtil.setContentView(this, R.layout.activity_main)
        loadApiKeyAndApiToken();
        binding.etApiKey.apply {
            setText(apiKey)
            doAfterTextChanged {
                apiKey = binding.etApiKey.text.toString()
                saveApiKeyAndApiToken();
            }
        }

        binding.etApiToken.apply {
            setText(apiToken)
            doAfterTextChanged {
                apiToken = binding.etApiToken.text.toString()
                saveApiKeyAndApiToken();
            }
        }

        binding.buttonEnqReq.setOnClickListener {
            showEnquiryRequestDialog { messageId, print ->
                val result = if (print) {
                    // Print not implemented yet
                } else {
                    /*
                    PaymentManagerImpl().startEnquiry(
                        messageId = messageId,
                        apiKey = binding.etApiKey.text.toString(),
                        apiToken = binding.etApiToken.text.toString(),
                        paymentLauncher
                    )
                     */
                    paymentLauncher.launch(
                        Intent(this, ECRActivity::class.java).apply {
                            setAction("com.spectratech.soepay.action.enquiry")
                            putExtra(BUNDLE_SKIP_SHOW_RESULT, true)
                            putExtra(BUNDLE_ECR_API_KEY, apiKey)
                            putExtra(BUNDLE_ECR_API_TOKEN, apiToken)
                            putExtra(BUNDLE_ECR_ENQUIRY_REQUEST, Gson().toJson(EnquiryRequest(messageId = messageId)))
                        })
                }
            }
        }

        binding.buttonTranReq.setOnClickListener {
            //binding.tvResult.text = "Sending..."

            showTransactionRequestDialog {
                paymentLauncher.launch(
                    Intent(this, ECRActivity::class.java).apply {
                        setAction("com.spectratech.soepay.action.payment")
                        putExtra(BUNDLE_SKIP_SHOW_RESULT, true)
                        putExtra(BUNDLE_ECR_TRANSACTION_REQUEST, Gson().toJson(it.toTransactionRequest()))
                        putExtra(BUNDLE_ECR_API_KEY, apiKey)
                        putExtra(BUNDLE_ECR_API_TOKEN, apiToken)
                        putExtra(BUNDLE_ECR_ENFORCE_FETCH_CONFIG, binding.switchEnforceFetch.isChecked)
                        putExtra(BUNDLE_ECR_USE_FRONT_CAMERA, false)
                        putExtra(BUNDLE_ECR_PAYMENT_METHOD, it.paymentMethod) // Should not be needed as the user can select the payment method
                        putExtra(BUNDLE_ECR_CARD_TRAN_TIMEOUT, 2 * 60 * 1000)
                        putExtra(BUNDLE_ECR_QR_PRESENT_INTERVAL, 2 * 60 * 1000)
                    })
            }
        }

        binding.buttonWarmupReq.setOnClickListener {
            // Warm up SoePay
            warmupLauncher.launch(
                Intent(this, ECRActivity::class.java).apply {
                    setAction("com.spectratech.soepay.action.warmup")
                    putExtra(BUNDLE_SKIP_SHOW_RESULT, true)
                    putExtra(BUNDLE_ECR_API_KEY, apiKey)
                    putExtra(BUNDLE_ECR_API_TOKEN, apiToken)
                })
        }

        // Init SoePayAppLib
        android.util.Log.d("BANNYT", "BEFORE init")
        MainApplication.init(applicationContext)
        android.util.Log.d("BANNYT", "After init")
    }
}