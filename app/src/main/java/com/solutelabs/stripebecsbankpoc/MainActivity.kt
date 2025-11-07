package com.solutelabs.stripebecsbankpoc

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.stripe.android.PaymentConfiguration
import com.stripe.android.model.ConfirmSetupIntentParams
import com.stripe.android.payments.paymentlauncher.PaymentLauncher
import com.stripe.android.payments.paymentlauncher.PaymentResult
import com.stripe.android.view.BecsDebitWidget


class MainActivity : AppCompatActivity() {

    private lateinit var becsDebitWidget: BecsDebitWidget
    private lateinit var paymentLauncher: PaymentLauncher
    private var setupIntentClientSecret: String = "" // Backend will give this value


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        becsDebitWidget = findViewById(R.id.becs_debit_widget)
        val btnSave = findViewById<Button>(R.id.btnSave)

        becsDebitWidget.validParamsCallback =
            object : BecsDebitWidget.ValidParamsCallback {
                override fun onInputChanged(isValid: Boolean) {
                    // enable saveButton if the customer's input is valid
                    btnSave.isEnabled = isValid
                }
            }

        // Init PaymentLauncher (MANDATORY)
        paymentLauncher = PaymentLauncher.Companion.create(
            this,
            PaymentConfiguration.getInstance(this).publishableKey,
            PaymentConfiguration.getInstance(this).stripeAccountId,
            ::onPaymentResult
        )

        // request SetupIntent from backend
        createSetupIntent()

        btnSave.setOnClickListener {
            saveBankAccount()
        }
    }

    private fun createSetupIntent() {
        // TODO: Replace with API call to your backend to create SetupIntent
        // For demo purpose, hardcoded (replace with API result)
        setupIntentClientSecret = "seti_1234567890_secret_abcdef"   // backend returns this
    }

    private fun saveBankAccount() {
        val params = becsDebitWidget.params ?: return
        val confirmParams = ConfirmSetupIntentParams.create(
            paymentMethodCreateParams = params,
            clientSecret = setupIntentClientSecret
        )
        paymentLauncher.confirm(confirmParams)
    }

    private fun onPaymentResult(result: PaymentResult) {
        when (result) {
            is PaymentResult.Completed -> {
                // ✅ Bank Account Saved successfully
                showToast("Setup completed ✅")
            }
            is PaymentResult.Failed -> {
                showToast("Failed: ${result.throwable.message}")
            }
            is PaymentResult.Canceled -> {
                showToast("Cancelled ❌")
            }
        }
    }

    private fun showToast(msg: String) {
        android.widget.Toast.makeText(this, msg, android.widget.Toast.LENGTH_LONG).show()
    }
}