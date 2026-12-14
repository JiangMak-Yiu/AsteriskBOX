// Copyright 2026, AsteriskBOX contributors
// SPDX-License-Identifier: GPL-3.0

package ui.feedback

import android.content.Context
import android.widget.Toast
import androidx.annotation.StringRes
import app.R
import features.logs.FailureLogContext
import features.logs.GenericUserActionFailureContext
import features.logs.Severity
import features.logs.reportFailure
import features.logs.SingBoxDelayTestInterruption
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

internal class AndroidToastTipNotifier(context: Context) {
    private val appContext = context.applicationContext

    suspend fun show(message: String) {
        withContext(Dispatchers.Main.immediate) {
            Toast.makeText(appContext, message, Toast.LENGTH_SHORT).show()
        }
    }

    internal suspend fun showStartFailure(
        error: Throwable,
        runMode: Int,
        @StringRes titleRes: Int = R.string.proxy_error_dialog_title,
    ) {
        appContext.reportProxyStartFailure(error, runMode, titleRes)?.let { show(it) }
    }

    suspend fun showError(
        error: Throwable,
        fallbackMessage: String? = null,
        failureContext: FailureLogContext = GenericUserActionFailureContext,
    ) {
        val rootMessage = error.rootOperationTipMessageOrNull(appContext)
        deliverErrorFeedback(
            error = error,
            fallbackMessage = rootMessage ?: fallbackMessage,
            failureContext = failureContext,
            reportFailure = { context, cause -> reportFailure(context, cause) },
            showMessage = ::show,
        )
    }
}

internal suspend fun deliverErrorFeedback(
    error: Throwable,
    fallbackMessage: String?,
    failureContext: FailureLogContext,
    reportFailure: (FailureLogContext, Throwable) -> Unit,
    showMessage: suspend (String) -> Unit,
) {
    reportFailure(failureContext, error, severity = if (error is SingBoxDelayTestInterruption) Severity.Debug else Severity.Error)
    showMessage(error.tipMessage(fallbackMessage))
}

private fun Throwable.tipMessage(fallbackMessage: String? = null): String {
    return fallbackMessage.orEmpty().ifBlank {
        message.orEmpty().ifBlank { this::class.simpleName.orEmpty() }
    }
}
